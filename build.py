"""Offline build. Only a disposable development application is signed here."""
import argparse
import os
from pathlib import Path
import secrets
import shutil
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
import zipfile

ROOT = Path(__file__).resolve().parent
APP = ROOT / "app"
OUT = ROOT / "build"
EXE = ".exe" if os.name == "nt" else ""
ANDROID = "{http://schemas.android.com/apk/res/android}"
MANIFEST = ET.parse(APP / "AndroidManifest.xml").getroot()
PACKAGE = MANIFEST.attrib["package"]
VERSION = MANIFEST.attrib[ANDROID + "versionName"]
MIN_API = MANIFEST.find("uses-sdk").attrib[ANDROID + "minSdkVersion"]


def run(*args, env=None, capture=False):
    result = subprocess.run([str(a) for a in args], check=True, env=env,
                            stdout=subprocess.PIPE if capture else None)
    return result.stdout.decode("utf-8", "replace") if capture else None


def require_file(path):
    if not path.is_file():
        sys.exit(f"Missing {path}. Check the paths in docs/BUILD.md.")
    return path


def jdk_tool(name):
    if os.getenv("JAVA_HOME"):
        return require_file(Path(os.environ["JAVA_HOME"]) / "bin" / (name + EXE))
    found = shutil.which(name)
    if not found:
        sys.exit(f"Missing {name}. Set JAVA_HOME to a JDK 17 directory.")
    return Path(found)


def test(work):
    # These are plain Java programs. They require neither Android nor a device.
    classes = work / "tests"
    classes.mkdir()
    tests = sorted((ROOT / "tests").glob("*Test.java"))
    if not tests:
        sys.exit("No Java tests found.")
    run(jdk_tool("javac"), "-encoding", "UTF-8", "-d", classes,
        APP / "src/Foreground.java", APP / "src/History.java", APP / "src/Reminder.java", *tests)
    for case in tests:
        run(jdk_tool("java"), "-ea", "-cp", classes, PACKAGE + "." + case.stem)


def dev_identity():
    local = ROOT / ".local-signing"
    local.mkdir(mode=0o700, exist_ok=True)
    key = local / "dev.p12"
    password = local / "dev.pass"
    if key.exists() != password.exists():
        sys.exit("Incomplete development signing files. Restore the matching pair.")
    if not key.exists():
        # Never generate, look up or replace a distribution signing key.
        secret = secrets.token_urlsafe(32)
        with tempfile.TemporaryDirectory(dir=local) as folder:
            pending = Path(folder) / "dev.p12"
            run(jdk_tool("keytool"), "-genkeypair", "-keystore", pending,
                "-storetype", "PKCS12", "-alias", "dev",
                "-keyalg", "RSA", "-keysize", "2048", "-validity", "3650",
                "-dname", "CN=Mindful Local Development", "-noprompt",
                "-storepass:env", "MINDFUL_DEV_PASSWORD",
                env=dict(os.environ, MINDFUL_DEV_PASSWORD=secret))
            with password.open("x", encoding="ascii") as output:
                output.write(secret + "\n")
            password.chmod(0o600)
            pending.replace(key)
    return key, password


def build(options, work):
    sdk = options.sdk
    if not sdk and not (options.build_tools and options.android_jar):
        sys.exit("Set ANDROID_HOME, use --sdk, or pass --build-tools and --android-jar.")
    tools = options.build_tools or sdk / "build-tools/35.0.0"
    android = require_file(options.android_jar or sdk / "platforms/android-35/android.jar")
    aapt = require_file(tools / ("aapt2" + EXE))
    align = require_file(tools / ("zipalign" + EXE))
    d8 = require_file(tools / "lib/d8.jar")
    java = jdk_tool("java")
    dev = options.target == "dev"
    package = PACKAGE + ".dev" if dev else PACKAGE
    res = APP / "res"
    flags = []
    if dev:
        res = shutil.copytree(res, work / "dev-res")
        strings = res / "values/strings.xml"
        tree = ET.parse(strings)
        label = tree.find("string[@name='app_name']")
        label.text += " · 开发版"
        tree.write(strings, encoding="utf-8")
        # Preserve Java namespaces and expand relative component names.
        flags = ["--rename-manifest-package", package, "--custom-package", PACKAGE]
    raw = work / "raw.apk"
    aligned = work / "aligned.apk"
    run(aapt, "compile", "--dir", res, "-o", work / "resources.zip")
    run(aapt, "link", "--manifest", APP / "AndroidManifest.xml", "-I", android,
        "--java", work, *flags, "-o", raw, work / "resources.zip")
    run(jdk_tool("javac"), "-encoding", "UTF-8", "-source", "8", "-target", "8",
        "-classpath", android, "-d", work, *sorted((APP / "src").glob("*.java")),
        *work.rglob("R.java"))
    run(java, "-cp", d8, "com.android.tools.r8.D8", "--min-api", MIN_API,
        "--lib", android, "--output", work, *sorted(work.rglob("*.class")))
    with zipfile.ZipFile(raw, "a") as apk:
        apk.write(work / "classes.dex", "classes.dex")
    run(align, "-f", "4", raw, aligned)
    artifact = aligned
    if dev:
        signer = require_file(tools / "lib/apksigner.jar")
        key, password = dev_identity()
        artifact = work / "dev.apk"
        run(java, "-jar", signer, "sign", "--ks", key, "--ks-pass",
            "file:" + str(password), "--out", artifact, aligned)
        run(java, "-jar", signer, "verify", "--print-certs", artifact)
    run(align, "-c", "4", artifact)
    info = run(aapt, "dump", "badging", artifact, capture=True)
    if f"package: name='{package}'" not in info or f"launchable-activity: name='{PACKAGE}.Main'" not in info:
        sys.exit("Unexpected application ID or launcher.")
    if "android.permission.INTERNET" in info:
        sys.exit("Internet permission is outside this app's privacy policy.")
    out = OUT / f"Mindful-{VERSION}-{options.target}.apk"
    artifact.replace(out)
    print(f"Built {out.name} ({package}) in build/")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("target", choices=["test", "dev", "unsigned"], nargs="?", default="dev")
    parser.add_argument("--sdk", type=Path, default=os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT"))
    parser.add_argument("--build-tools", type=Path, help="Directory containing aapt2 and zipalign")
    parser.add_argument("--android-jar", type=Path, help="Path to API 35 android.jar")
    options = parser.parse_args()
    OUT.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=OUT) as folder:
        if options.target == "test":
            test(Path(folder))
        else:
            build(options, Path(folder))


if __name__ == "__main__":
    try:
        main()
    except (OSError, subprocess.CalledProcessError) as error:
        sys.exit(f"Build failed: {error}")
