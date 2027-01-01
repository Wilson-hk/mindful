"""Compare v0.2.0 with the original APK, without accessing a signing key."""
from hashlib import sha256
from pathlib import Path
import sys
from zipfile import ZipFile

RELEASE_SHA256 = "9a89952c3b3667019ce77a8c60b8e72d1ba503e45a46020835201c2cc4b59104"
ROOT = Path(__file__).resolve().parents[1]


def payload(path, signed):
    with ZipFile(path) as archive:
        names = archive.namelist()
        if len(names) != len(set(names)):
            sys.exit("Duplicate archive entries.")
        return {name: sha256(archive.read(name)).hexdigest() for name in names
                if not (signed and name.startswith("META-INF/"))}


def main():
    if len(sys.argv) != 2:
        sys.exit("Usage: python tests/verify_release.py PATH_TO_ORIGINAL_0.2.0_APK")
    original = Path(sys.argv[1])
    unsigned = ROOT / "build/Mindful-0.2.0-unsigned.apk"
    if not unsigned.is_file():
        sys.exit("Run python build.py unsigned first.")
    if not original.is_file() or sha256(original.read_bytes()).hexdigest() != RELEASE_SHA256:
        sys.exit("This is not the expected original v0.2.0 APK.")
    actual = payload(unsigned, signed=False)
    reference = payload(original, signed=True)
    changed = sorted(name for name in actual.keys() | reference.keys()
                     if actual.get(name) != reference.get(name))
    if changed:
        sys.exit("Different payload entries: " + ", ".join(changed))
    print(f"PASS: {len(actual)} payload entries match the original v0.2.0 APK.")


if __name__ == "__main__":
    main()
