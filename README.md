# Galaxy Shutter Mute Manager

<img src="design/launcher.svg" width="96" alt="App icon">

[**日本語**](README.md) · [English](README.en.md) · [한국어](docs/README.ko.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [Русский](docs/README.ru.md) · [Português (Brasil)](docs/README.pt-BR.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Español](docs/README.es.md)

Galaxy Shutter Mute Manager は、Shizuku を使って [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute) 本体の導入・更新・権限付与を支援します。

## Manager の入手と更新

[OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) から最新版をインストール・更新できます。[GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases) から署名済みリリース APK をダウンロードしてインストール・更新することもできます。

## 必要なもの

- Android 8.0 以降の Samsung Galaxy 端末（`arm64-v8a` 専用、`minSdk 26`、`targetSdk 37`）。
- 起動済みの [Shizuku](https://shizuku.rikka.app/)（v11 以降）と、Manager が Shizuku にアクセスするための許可。
- リリース情報の取得や APK のダウンロードに使うインターネット接続。

## Galaxy Shutter Mute 本体の導入と更新

1. Shizuku を起動し、Galaxy Shutter Mute Manager を開いて、Manager に Shizuku へのアクセスを許可します。
2. **Galaxy Shutter Mute をインストール** または **アップデート** をタップします。端末に保存した APK を使う場合は、**APK ファイルからインストール** をタップしてファイルを選びます。
3. 導入後に **Galaxy Shutter Mute を開く** をタップします。**本体が v1.2 以降の場合は、本体側でも Shizuku へのアクセスを許可してください。**

### APK の配布元・バージョン判定・署名検証

- Manager はリリース一覧を最大 5 ページまで確認し、APK が添付された最新の公開リリースを表示します（下書きは対象外）。更新の有無は **SemVer 2.0.0** に基づいて比較・判定します。
- リリースノートが多言語セクションに分かれている場合は、アプリの表示言語に一致するセクションを自動で表示します（一致しない場合は基本言語や英語へフォールバックします）。
- 標準の配布元は [OneUI Mods](https://github.com/OneUI-Mods) です。変更するには、**設定** の **GitHub Releases URL** に配布元の GitHub Releases API URL を入力し、**保存** をタップします。
- ダウンロードした APK も端末から選んだ APK も、インストール前に Manager がパッケージ名と配布署名を検証します。

## 対応言語

以下の全 10 言語に対応しています。

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

Android 13 以降の端末では、OS の **「設定」→「アプリ」→「アプリの言語」** から Manager 単体の表示言語を変更できます（`android:localeConfig` 対応）。

## デザインとライセンス

- **Material You（Dynamic Color）** は、Material 3 で統一した画面の配色を壁紙の色に合わせます。対応端末（Android 12 以降）では **設定** で切り替えられます。オフの場合や非対応端末では標準のブルーテーマを使用します。
- **設定** の **オープンソースライセンス** から、Manager 本体と利用ライブラリのライセンスをまとめたフルスクリーン画面を開けます。一覧の検索、ライセンス本文の閲覧・コピーができ、大きな文字サイズにも対応しています。

## 注意事項

- Manager 自体はカメラのシャッター音を直接切り替えません。本体でシャッター音を設定できるかどうかは、端末とカメラアプリのバージョンに依存します。
- 実機での動作確認は Android 16 / One UI 8.5 までです。Android 17 での動作は未確認です。
- Shizuku が停止している場合は、Shizuku を再起動してから操作してください。
- Galaxy Shutter Mute Manager は Samsung の公式アプリではありません。

## 不具合報告と開発情報

不具合は [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues) に、端末名、OS・Manager・Galaxy Shutter Mute 本体のバージョン、再現手順を添えて報告してください。

リリース APK は、R8 によるコード縮小とリソース縮小に加え、対応 ABI を `arm64-v8a`、言語リソースを対応 10 ロケールに限定して軽量化しています。

[開発者向けガイド（日本語）](docs/development.md) · [ビルド環境](docs/build-environment.md) · [LICENSE](LICENSE)

## 開発を応援する

このプロジェクトが役に立ったら、[GitHub Sponsors](https://github.com/sponsors/ryuya0124) で開発を応援していただけるとうれしいです。

[![開発を応援する](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
