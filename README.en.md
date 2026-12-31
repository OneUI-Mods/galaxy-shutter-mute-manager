# Galaxy Shutter Mute Manager

<img src="design/launcher.svg" width="96" alt="App icon">

[日本語](README.md) · [**English**](README.en.md) · [한국어](docs/README.ko.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [Русский](docs/README.ru.md) · [Português (Brasil)](docs/README.pt-BR.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Español](docs/README.es.md)

Galaxy Shutter Mute Manager uses Shizuku to help you install and update [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute) and grant it the permissions it needs.

## Get or update the Manager

You can install or update the latest version through [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) or by downloading and installing the signed release APK from [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases).

## Requirements

- A Samsung Galaxy device running Android 8.0 or later (`arm64-v8a` only, `minSdk 26`, `targetSdk 37`).
- A running [Shizuku](https://shizuku.rikka.app/) instance (v11 or later) with access granted to the Manager.
- An internet connection to fetch release information and download APKs.

## Install or update Galaxy Shutter Mute

1. Start Shizuku, open Galaxy Shutter Mute Manager, and allow the Manager to access Shizuku.
2. Tap **Install Galaxy Shutter Mute** or **Update**. To use an APK saved on your device, tap **Install from APK file** and select the file.
3. After installation, tap **Open Galaxy Shutter Mute**. **For Galaxy Shutter Mute v1.2 or later, grant Shizuku access in the main app as well.**

### APK source, version comparison, and signature verification

- The Manager checks up to five pages for the latest published release with an APK attached (drafts are skipped) and detects updates using **SemVer 2.0.0** version comparison.
- When release notes contain localized sections, the Manager automatically selects the section matching your current app language, falling back to the base language or English if unavailable.
- The default source is [OneUI Mods](https://github.com/OneUI-Mods). To change it, open **Settings**, enter the source’s GitHub Releases API URL in **GitHub Releases URL**, and tap **Save**.
- The Manager verifies the package name and signing certificate before installing any APK, whether downloaded or selected from your device.

## Supported languages

The app supports all 10 languages below:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

On Android 13 and later, you can set a per-app language for the Manager in Android **Settings → Apps → App languages** (`android:localeConfig`).

## Design and licenses

- **Material You (Dynamic Color)** matches the colors of the Material 3 interface to your wallpaper. You can toggle it in **Settings** on supported devices running Android 12 or later. The Manager uses the standard blue theme when the toggle is off or the device is unsupported.
- Open **Settings** and tap **Open-source licenses** to see the licenses for the Manager and its libraries in one full-screen view. You can search the list, read and copy the full license text, and use large font sizes.

## Important notes

- The Manager does not directly toggle the camera shutter sound. Whether Galaxy Shutter Mute can change that setting depends on your device and camera app version.
- Testing on physical devices covers up to Android 16 / One UI 8.5. Android 17 remains unverified.
- If Shizuku has stopped, restart it before using the Manager.
- Galaxy Shutter Mute Manager is not an official Samsung app.

## Bug reports and development

Report bugs in [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues). Include your device model, OS version, Manager and Galaxy Shutter Mute versions, and steps to reproduce the problem.

To keep the release APK small, the build uses R8 code shrinking and resource shrinking, targets only `arm64-v8a`, and includes language resources only for the 10 supported locales.

[Developer guide (Japanese)](docs/development.md) · [Build environment](docs/build-environment.md) · [LICENSE](LICENSE)

## Support development

If this project helps you, consider supporting my work on [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Support development](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
