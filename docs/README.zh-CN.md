# Galaxy Shutter Mute Manager

<img src="../design/launcher.svg" width="96" alt="App icon">

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [**简体中文**](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Shutter Mute Manager 通过 Shizuku 协助安装、更新 [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute) 本体并为其授予所需权限。

## 获取与更新 Manager

您可以通过 [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) 安装或更新至最新版本，也可以从 [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases) 下载已签名的正式版 APK 进行安装或更新。

## 使用要求

- 运行 Android 8.0 及以上版本的 Samsung Galaxy 设备（仅限 `arm64-v8a`，`minSdk 26`，`targetSdk 37`）。
- 已启动的 [Shizuku](https://shizuku.rikka.app/)（v11 及以上版本），并已向 Manager 授予访问权限。
- 用于获取发布信息及下载 APK 的网络连接。

## 安装与更新 Galaxy Shutter Mute

1. 启动 Shizuku，打开 Galaxy Shutter Mute Manager，并允许 Manager 访问 Shizuku。
2. 点击**安装 Galaxy Shutter Mute**或**更新**。如需使用设备本地保存的 APK，请点击**从 APK 文件安装**并选择文件。
3. 安装完成后点击**打开 Galaxy Shutter Mute**。**若本体为 v1.2 及以上版本，请在本体应用中也授予 Shizuku 访问权限。**

### APK 来源、版本比较与签名校验

- Manager 最多会检查 5 页发布列表，显示附带 APK 的最新公开发布版本（跳过草稿），并基于 **SemVer 2.0.0** 规范比较版本以检测更新。
- 当更新日志包含多语言章节时，Manager 会自动选择与当前应用语言匹配的章节；如无匹配项，则回退至基础语言或英语。
- 默认来源为 [OneUI Mods](https://github.com/OneUI-Mods)。如需更改，请在**设置**的 **GitHub Releases URL** 中输入目标 GitHub Releases API URL 并点击**保存**。
- 无论是在线下载的 APK 还是从本地选择的 APK，Manager 都会在安装前校验包名与签名证书。

## 支持语言

本应用支持以下全部 10 种语言：

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

在 Android 13 及以上设备上，您可以通过系统**设置 → 应用 → 应用语言**为 Manager 单独指定显示语言（支持 `android:localeConfig`）。

## 界面设计与许可协议

- **Material You（动态取色）**可让 Material 3 界面配色随壁纸自动变化。在 Android 12 及以上支持设备上可在**设置**中切换；关闭或设备不支持时使用标准蓝色主题。
- 在**设置**中打开**开源许可**，即可在统一的全屏页面查看 Manager 及所依赖库的许可协议，支持列表搜索、正文查看与复制，并适配大号字体。

## 注意事项

- Manager 本身不会直接切换相机快门音。本体能否更改快门音设置取决于设备型号与相机应用版本。
- 真机测试覆盖至 Android 16 / One UI 8.5；Android 17 尚未在真机上验证。
- 如果 Shizuku 已停止运行，请先重新启动 Shizuku 再进行操作。
- Galaxy Shutter Mute Manager 并非 Samsung 官方应用。

## 问题反馈与开发信息

如遇问题，请在 [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues) 提交反馈，并附上设备型号、系统版本、Manager 与 Galaxy Shutter Mute 版本以及复现步骤。

为了缩减正式版 APK 体积，构建时启用了 R8 代码压缩与资源压缩，仅包含 `arm64-v8a` ABI 以及所支持的 10 种语言资源。

[开发者指南（日语）](development.md) · [构建环境](build-environment.md) · [LICENSE](../LICENSE)

## 支持开发

如果这个项目对你有帮助，欢迎通过 [GitHub Sponsors](https://github.com/sponsors/ryuya0124) 支持我的开发工作。

[![支持开发](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
