# Galaxy Shutter Mute Manager

<img src="../design/launcher.svg" width="96" alt="App icon">

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [**繁體中文**](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Shutter Mute Manager 透過 Shizuku 協助安裝、更新 [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute) 本體並授予所需權限。

## 取得與更新 Manager

您可透過 [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) 安裝或更新至最新版本，亦可自 [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases) 下載已簽署的正式版 APK 進行安裝與更新。

## 系統需求

- 執行 Android 8.0 以上版本的 Samsung Galaxy 裝置（僅支援 `arm64-v8a`，`minSdk 26`，`targetSdk 37`）。
- 已啟動的 [Shizuku](https://shizuku.rikka.app/)（v11 以上），且已授予 Manager 存取權限。
- 用於取得版本資訊及下載 APK 的網際網路連線。

## 安裝與更新 Galaxy Shutter Mute

1. 啟動 Shizuku，開啟 Galaxy Shutter Mute Manager，並允許 Manager 存取 Shizuku。
2. 點擊**安裝 Galaxy Shutter Mute** 或**更新**。若要使用儲存在裝置上的 APK，請點擊**從 APK 檔案安裝**並選取檔案。
3. 安裝完成後點擊**開啟 Galaxy Shutter Mute**。**若本體為 v1.2 以上版本，請在本體應用程式中也授予 Shizuku 存取權限。**

### APK 來源、版本比對與簽章驗證

- Manager 最多會檢查 5 頁版本清單，顯示附有 APK 的最新公開版本（略過草稿），並採用 **SemVer 2.0.0** 規則進行版本比對以偵測更新。
- 若發行說明包含多語言區塊，Manager 會自動顯示符合目前應用程式語言的區塊；無相符項目時會回退至基本語言或英文。
- 預設來源為 [OneUI Mods](https://github.com/OneUI-Mods)。如需更改，請於**設定**的 **GitHub Releases URL** 輸入目標 GitHub Releases API URL 並點擊**儲存**。
- 無論是線上線下載的 APK 或裝置內選取的 APK，Manager 均會在安裝前驗證套件名稱與簽署憑證。

## 支援語言

支援以下全部 10 種語言：

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

在 Android 13 以上裝置中，可透過系統**設定 → 應用程式 → 應用程式語言**單獨指定 Manager 的顯示語言（支援 `android:localeConfig`）。

## 設計與授權條款

- **Material You（動態色彩）**會讓 Material 3 介面配色配合桌布自動調整。於 Android 12 以上支援裝置中可在**設定**裡切換；關閉或不支援時使用標準藍色主題。
- 從**設定**開啟**開放原始碼授權**，即可在統一的全螢幕畫面檢視 Manager 本體與相依函式庫的授權條款，支援清單搜尋、全文瀏覽與複製，以及大字體顯示。

## 注意事項

- Manager 本身不會直接切換相機快門聲。本體能否變更快門聲設定取決於裝置與相機應用程式版本。
- 實機測試涵蓋至 Android 16 / One UI 8.5；Android 17 尚未於實機驗證。
- 若 Shizuku 已停止運作，請先重新啟動 Shizuku 再進行操作。
- Galaxy Shutter Mute Manager 並非 Samsung 官方應用程式。

## 問題回報與開發資訊

若發現問題，請至 [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues) 回報，並附上裝置型號、OS 版本、Manager 與 Galaxy Shutter Mute 版本及重現步驟。

為了縮減正式版 APK 大小，建置時啟用了 R8 程式碼與資源縮減，僅收錄 `arm64-v8a` ABI 以及支援的 10 種語言資源。

[開發者指南（日文）](development.md) · [建置環境](build-environment.md) · [LICENSE](../LICENSE)

## 支持開發

如果這個專案對你有幫助，歡迎透過 [GitHub Sponsors](https://github.com/sponsors/ryuya0124) 支持我的開發工作。

[![支持開發](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
