# 构建与核对

仓库包含 Java 源码、Android 资源、测试和一个 Python 构建脚本。运行脚本不需要第三方 Python 包、Gradle、网络或维护者的签名文件。构建前自行安装所需工具。以下命令在仓库根目录运行，在使用 `python3` 的系统中替换命令名即可。

## 准备

- Python 3.9 或更高版本、JDK 17（包含 java、javac、keytool）。设置 `JAVA_HOME` 指向 JDK 根目录，或让命令能在 PATH 中找到。
- 构建 APK 需 [Android SDK](https://developer.android.com/tools/sdkmanager) 中的 `platforms;android-35` 和 `build-tools;35.0.0`。可在 SDK Manager 选择这两项，或运行以下命令。

```sh
sdkmanager "platforms;android-35" "build-tools;35.0.0"
```

设 `ANDROID_HOME` 为 SDK 根目录。脚本也支持 `--sdk` 指定根目录，或者同时提供 `--build-tools` 和 `--android-jar`，适用于分开放置的平台和构建工具。

## 三种命令

```sh
python build.py test
python build.py dev
python build.py unsigned
```

| 目标 | 结果 |
| --- | --- |
| test | 只需 Python 和 JDK。自动运行 tests 中所有以 Test.java 结尾的 Java 测试。 |
| dev | 在 build 目录生成 Mindful-0.2.0-dev.apk。首次使用自动生成本地开发签名，后续复用。 |
| unsigned | 在 build 目录生成 Mindful-0.2.0-unsigned.apk。它沿用试用版包名，无签名，不能直接安装。 |

使用单独存放的工具时可运行以下示例，请将示例路径换成实际路径。

```sh
python build.py dev --build-tools "/path/to/build-tools/35.0.0" --android-jar "/path/to/platforms/android-35/android.jar"
```

### 开发版

构建脚本在临时目录中修改应用标签，通过 AAPT2 调整开发版包名。Java 类路径保持不变。开发签名存放在本次工作副本的 `.local-signing/`，仅用于本地测试。密钥和随机口令在同一目录，不应用于公开发布，不要上传。保留两者可在同一设备上更新本地开发版。不同工作副本的签名默认不同。

已授权测试设备可通过以下命令安装开发版。日常用户不需要运行这些命令。

```sh
adb install -r build/Mindful-0.2.0-dev.apk
adb shell am start -n local.hank.mindful.dev/local.hank.mindful.Main
```

如果提示签名不匹配，请先核对设备上的应用 ID 和使用的开发签名。不要为了测试直接卸载已有应用。开发版与试用版需要分别授权，记得暂停另一个版本。

### 核对试用版 0.2.0

原版 APK 的 SHA-256 为 `9a89952c3b3667019ce77a8c60b8e72d1ba503e45a46020835201c2cc4b59104`。

签名证书 SHA-256 为 `54aaa078987cc81475223627c6a9c82247ee61b38a1ecd1b7f1874dd2f92c810`。

如果你已从可信来源收到原版 APK，可用 Android Build Tools 提供的 [apksigner](https://developer.android.com/tools/apksigner) 验证签名。然后用本地编译的未签名版本核对其中的程序清单、资源和 DEX 文件。请在没有修改源码的 0.2.0 版本运行。

```sh
apksigner verify --verbose --print-certs /path/to/Mindful-0.2.0.apk
python build.py unsigned
python tests/verify_release.py /path/to/Mindful-0.2.0.apk
```

验证程序先检查原版文件摘要，再逐项比较解压后的内容，排除原版 META-INF 签名记录。它不比较 ZIP 时间戳、对齐填充或 APK 签名块。此对照在 Windows、Microsoft JDK 17.0.21.1、Android Platform 35 revision 2、Build Tools 35.0.0 下通过。换工具版本后结果可能不同，出现差异时请先检查版本与源文件。源码比对不能替代发布者身份验证和真机测试。
