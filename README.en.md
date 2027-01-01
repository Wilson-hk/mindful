# Mindful · 想好了没

[简体中文](README.md) · English · [Project overview in Chinese](https://mindful-by-hank.doublehymn15.chatgpt.site)

[![Android checks](https://github.com/Wilson-hk/mindful/actions/workflows/check.yml/badge.svg?branch=main)](https://github.com/Wilson-hk/mindful/actions/workflows/check.yml)
![Android 10+](https://img.shields.io/badge/Android-10%2B-267264)
[![Release v0.2.0](https://img.shields.io/badge/Release-v0.2.0-b24c13)](https://github.com/Wilson-hk/mindful/releases/tag/v0.2.0)
[![MIT License](https://img.shields.io/badge/License-MIT-555555)](LICENSE)

You open Xiaohongshu to answer a message and end up scrolling through your feed. Mindful asks what you came to do. Choose “Reply to a message” and, three minutes later, it asks whether you’re done. Go back to the home screen or give yourself a little more time.

Native Java for Android 10 and later. The app uses Chinese labels, works offline and requires no account.

**[Download the v0.2.0 trial APK](https://github.com/Wilson-hk/mindful/releases/download/v0.2.0/Mindful-0.2.0.apk)** · [SHA-256 checksum](https://github.com/Wilson-hk/mindful/releases/download/v0.2.0/Mindful-0.2.0.apk.sha256) · [Release notes](https://github.com/Wilson-hk/mindful/releases/tag/v0.2.0)

> [!IMPORTANT]
> **Xiaomi / Redmi (HyperOS)** can freeze Mindful even while its notification says reminders are on.
>
> 1. Long-press the Mindful icon → App info → Battery saver → **No restrictions (无限制)**. On some phones, look under battery or background power settings. Change this for Mindful only.
> 2. **Reopen Mindful**, grant usage access and permission to display over other apps, then tap **开启提醒**. If a notification prompt appears, respond and tap **开启提醒** again. Check that the status reads **提醒已开启**.
> 3. Set Douyin to **mode A**, go home, then open the main Douyin app. If you already chose a purpose, returning within 30 minutes resumes the timer without asking again.
>
> Developer options and USB debugging are unnecessary.

> This APK is signed with the `CN=Mindful local test` test certificate. Android may block an in-place update if a later release uses a different signing key. Uninstalling erases local settings and history. Keep a separate copy of anything you need before uninstalling.

![Illustration of the Chinese intent picker and follow-up reminder](docs/preview.svg)

*Illustration based on v0.2.0. Layout varies by device.*

## Try it before granting access

1. Tap **预览两步提醒** to preview both prompts. The preview skips the timer and leaves your stats untouched.
2. To use live reminders, grant usage access and permission to display over other apps. Usage access lets Mindful see app usage events. The overlay shows the prompt. Mindful has no Internet or accessibility service permission.
3. Tap **开启提醒**. If Android asks about notifications, respond and tap again. The notification lets you pause reminders. Check the switch after restarting your phone or updating the app.

## Pick a mode for each app

| Mode | What happens | Defaults |
| --- | --- | --- |
| A | Choose an intent when opening the app. Each app has its own timer. | Douyin and Xiaohongshu |
| B | Start immediately and get a reminder after continuous use. Leaving resets the timer. | 20 minutes, no apps enabled by default |
| Off | No prompts | Bilibili and Honor of Kings |

Mode A defaults to 3 minutes for replies, 5 for searches, 10 for saving or sharing, and 20 for entertainment. Adjust each interval from 1 to 120 minutes. The timer keeps running while away or locked. Come back within 30 minutes to resume. If time ran out, the reminder appears when you return.

Daily, weekly and monthly summaries count choices, including extensions and returns to the home screen. They do not measure screen time or prove you finished a task. Settings and summaries stay on the device. Android may delay events or stop the service. Reopen Mindful after a reboot. See the [permissions and data notes in Chinese](docs/PRIVACY.md).

## Build and verify

Use Python 3.9+ and JDK 17 for tests. For builds, install Android SDK Platform 35 and Build Tools 35.0.0 and set `JAVA_HOME` and `ANDROID_HOME`. From the repository root, run the following commands.

```sh
python build.py test
python build.py dev
```

The development build uses `local.hank.mindful.dev` and a locally generated key. The trial uses `local.hank.mindful`. Enable reminders in only one at a time.

To verify the trial APK, check out tag `v0.2.0`, put the downloaded APK in the project root and run the commands below with Android Build Tools on your PATH.

```sh
apksigner verify --verbose --print-certs Mindful-0.2.0.apk
python build.py unsigned
python tests/verify_release.py Mindful-0.2.0.apk
```

Expected signing certificate SHA-256: `54aaa078987cc81475223627c6a9c82247ee61b38a1ecd1b7f1874dd2f92c810`. The verification script checks the APK digest and compares unpacked payloads, excluding signature records. Tool versions can affect build output. See [build notes in Chinese](docs/BUILD.md).

## Contribute

[Report an issue](https://github.com/Wilson-hk/mindful/issues) with your device model, Android version, mode and reproduction steps. Leave out account details, device IDs, private messages and full logs. For pull requests, include a test for changed timer behavior and describe which devices you tested. See the [contribution guide in Chinese](CONTRIBUTING.md) and [MIT license](LICENSE).
