# 想好了没

[简体中文](README.md) · [English](README.en.md) · [作品介绍](https://mindful-by-hank.doublehymn15.chatgpt.site)

[![Android checks](https://github.com/Wilson-hk/mindful/actions/workflows/check.yml/badge.svg?branch=main)](https://github.com/Wilson-hk/mindful/actions/workflows/check.yml)
![Android 10+](https://img.shields.io/badge/Android-10%2B-267264)
[![Release v0.2.0](https://img.shields.io/badge/Release-v0.2.0-b24c13)](https://github.com/Wilson-hk/mindful/releases/tag/v0.2.0)
[![MIT License](https://img.shields.io/badge/License-MIT-555555)](LICENSE)

点开小红书准备回一条消息，一不留神却刷起了推荐。**想好了没** 会问你「这次打开，想做什么？」。选「回复消息」，如果 3 分钟后还在用它，你会看到「消息回完了吗？」。你可以选择回桌面，或延长计时。

Android 10 及以上 · 原生 Java · 无账号 · 不联网 · MIT

**[下载 Android 试用版 v0.2.0（APK）](https://github.com/Wilson-hk/mindful/releases/download/v0.2.0/Mindful-0.2.0.apk)** · [SHA-256 校验文件](https://github.com/Wilson-hk/mindful/releases/download/v0.2.0/Mindful-0.2.0.apk.sha256) · [验证签名与源码](docs/BUILD.md)

> 此包使用 `CN=Mindful local test` 测试证书签名。如果后续版本更换签名，Android 可能拒绝覆盖安装。卸载会清除本地设置和记录，请先保留需要的信息。

![界面示意：选「回复消息」，3 分钟后可回桌面或再等 3 分钟](docs/preview.svg)

*图为按 v0.2.0 界面绘制的示意图。实际显示随设备而异。*

## 先体验，再授权

1. 安装后点「预览两步提醒」。预览不需要授权，不实际计时，不改变统计。
2. 确定要使用时，开启「使用情况访问」和「显示在其他应用上层」。前者能访问其他应用的使用记录，后者允许在其他应用上显示提问。详见[权限和数据说明](docs/PRIVACY.md)。
3. 点「开启提醒」。若系统询问通知权限，选择后再点一次。通知用于显示运行状态，也能用来暂停。
4. 每个应用都可以单独选模式，或关掉提醒。首页可随时暂停全部提醒。手机重启或更新后，请再确认开关。

| 模式 | 什么时候问 | 默认使用它的应用 |
| --- | --- | --- |
| A | 打开时询问，再按目的计时 | 抖音、小红书 |
| B | 直接进入，连续使用到设定时间再问 | 默认没有，间隔为 20 分钟 |
| 关闭 | 不提醒 | 哔哩哔哩、王者荣耀 |

A 模式的默认间隔是回复消息 3 分钟、搜索信息 5 分钟、收藏与分享 10 分钟、自由娱乐 20 分钟。可在首页调整为 1 到 120 分钟。「下意识打开」会尝试返回桌面。点首次提问卡片外的暗区可以暂缓一次，不记录选择。仍在同一应用时约 10 秒后会再问。

## 0.2.0 更新

- A 模式按应用分别计时。从选好目的开始算，切走或锁屏仍计时。离开不超过 30 分钟时，回来继续原来的一轮。离开时到点，只在回到原应用后提醒。超过 30 分钟再回来，重新询问。选择回桌面、暂停提醒或更换该应用的模式会结束对应的一轮。
- 到点只保留「到这里，回桌面」和「再过 X 分钟提醒」。延长从点击那刻重新算。B 模式仍按连续使用计时，切走或锁屏后重置。
- 点首页「查看记录」按日、周、月查看，也可翻回往期。周一至周日为一周，月份按自然月计算。目的选择、延长、到点选择回桌面按各自点击日期分开统计。下意识打开并回桌面单列。B 模式没有目的选择。预览、点外侧暂缓 10 秒、短暂离开后继续均不增加选择次数。旧版仅有最后保存的一天，旧的到点回桌面总数无法细分到目的。
- 保留提醒开关。授权检查或检测暂时异常时，间隔 2、4、8、16、32 秒重试，之后每分钟重试。遇到系统回收，依赖 Android 恢复服务，打开应用也会尝试恢复。主动暂停后不会自行开启。首页「权限与运行状态」显示最近一次状态变化。
- 本地存储设置、最近运行状态、每日汇总和每个应用最近一轮的计时信息。没有网络或无障碍权限，不记录聊天或浏览内容。权限列表与上版一致。

## 使用边界

弹窗依赖系统及时报告切换事件，可能延迟。手机冻结或强制停止进程时无法保证准点，也无法保证自动恢复。重启手机后需打开应用，上一轮不跨重启。进程意外终止时，按最后成功保存的时间判断是否在半小时内。未做分身跨空间识别。

统计记录按钮选择，不代表真实使用时长或任务完成情况。

## 从源码开始

使用 Python 3.9+ 和 JDK 17 运行逻辑测试。编译 APK 还需 Android SDK Platform 35 和 Build Tools 35.0.0。设置好 `JAVA_HOME` 和 `ANDROID_HOME` 后，在仓库根目录运行以下命令。

```sh
python build.py test
python build.py dev
```

开发版显示为「想好了没 · 开发版」，包名为 `local.hank.mindful.dev`。它与 `local.hank.mindful` 的安装、权限和数据相互独立。两者同时开启会分别提醒。请只开启其中一个。

[构建及 0.2.0 安装包核对](docs/BUILD.md) · [真机验收与贡献](CONTRIBUTING.md) · [MIT 许可证](LICENSE)

## 反馈与贡献

遇到漏提醒或弹窗延迟？请在 [Issues](https://github.com/Wilson-hk/mindful/issues) 中写明机型、系统版本、提醒模式和复现步骤。请勿附账号、设备序列号、完整日志或私人消息。提交代码前请阅读[贡献指南](CONTRIBUTING.md)。
