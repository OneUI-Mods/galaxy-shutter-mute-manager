# Galaxy Shutter Mute Manager

<img src="design/launcher.svg" width="96" alt="App icon">

[日本語](README.md) · [English](README.en.md)

Galaxy Shutter Mute Manager は、Shizuku を使って [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute) 本体の導入・更新・権限付与を支援します。

## Manager の入手と更新

このソースのバージョンは **v1.2.18** です。[OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) からインストール・更新できます。[GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases) から APK をダウンロードしてインストール・更新することもできます。

## 必要なもの

- Android 8 以降の Samsung Galaxy 端末（`arm64-v8a` 専用、`minSdk 26`、`targetSdk 37`）。
- 起動済みの [Shizuku](https://shizuku.rikka.app/)（v11 以降）と、Manager が Shizuku にアクセスするための許可。
- リリース情報の取得や APK のダウンロードに使うインターネット接続。

## Galaxy Shutter Mute 本体の導入と更新

1. Shizuku を起動し、Galaxy Shutter Mute Manager を開いて、Manager に Shizuku へのアクセスを許可します。
2. **Galaxy Shutter Mute をインストール** または **アップデート** をタップします。端末に保存した APK を使う場合は、**APK ファイルからインストール** をタップしてファイルを選びます。
3. 導入後に **Galaxy Shutter Mute を開く** をタップします。**本体が 1.2 以降の場合は、本体側でも Shizuku へのアクセスを許可してください。**

### APK の配布元と署名検証

- Manager はリリース一覧を最大5ページまで確認し、APK が添付された最新の公開リリースを表示します。下書きは対象外です。
- 標準の配布元は [OneUI Mods](https://github.com/OneUI-Mods) です。変更するには、**設定** の **GitHub Releases URL** に配布元の GitHub Releases API URL を入力し、**保存** をタップします。
- ダウンロードした APK も端末から選んだ APK も、インストール前に Manager がパッケージ名と配布署名を検証します。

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

リリース APK は、R8 によるコード縮小とリソース縮小に加え、対応 ABI を `arm64-v8a`、言語リソースを英語・日本語に限定して軽量化しています。

[開発者向けガイド（日本語）](docs/development.md) · [ビルド環境](docs/build-environment.md) · [LICENSE](LICENSE)
