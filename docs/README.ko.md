# Galaxy Shutter Mute Manager

<img src="../design/launcher.svg" width="96" alt="App icon">

[日本語](../README.md) · [English](../README.en.md) · [**한국어**](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Shutter Mute Manager는 Shizuku를 사용하여 [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute) 본체의 설치, 업데이트 및 권한 부여를 도와주는 앱입니다.

## Manager 다운로드 및 업데이트

[OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager)에서 최신 버전을 설치하거나 업데이트할 수 있습니다. 또는 [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases)에서 서명된 릴리스 APK를 직접 다운로드하여 설치·업데이트할 수 있습니다.

## 요구 사항

- Android 8.0 이상이 설치된 Samsung Galaxy 기기(`arm64-v8a` 전용, `minSdk 26`, `targetSdk 37`).
- 실행 중인 [Shizuku](https://shizuku.rikka.app/)(v11 이상) 및 Manager에 대한 Shizuku 접근 권한.
- 릴리스 정보 조회 및 APK 다운로드를 위한 인터넷 연결.

## Galaxy Shutter Mute 본체 설치 및 업데이트

1. Shizuku를 실행하고 Galaxy Shutter Mute Manager를 연 뒤 Manager의 Shizuku 접근 권한을 허용합니다.
2. **Galaxy Shutter Mute 설치** 또는 **업데이트**를 탭합니다. 기기에 저장된 APK를 사용하려면 **APK 파일에서 설치**를 탭하고 파일을 선택합니다.
3. 설치가 완료되면 **Galaxy Shutter Mute 열기**를 탭합니다. **본체가 v1.2 이상인 경우 본체 앱에서도 Shizuku 접근 권한을 허용해야 합니다.**

### APK 배포 소스, 버전 비교 및 서명 검증

- Manager는 최대 5페이지까지 릴리스 목록을 확인하여 APK가 첨부된 최신 공개 릴리스를 표시합니다(초안 제외). 업데이트 여부는 **SemVer 2.0.0** 규칙에 따라 비교합니다.
- 릴리스 노트에 다국어 섹션이 포함된 경우 현재 앱 언어에 맞는 섹션을 자동으로 표시하며, 해당 언어가 없으면 기본 언어 또는 영어로 대체합니다.
- 기본 배포 소스는 [OneUI Mods](https://github.com/OneUI-Mods)입니다. 변경하려면 **설정**의 **GitHub Releases URL**에 대상 GitHub Releases API URL을 입력하고 **저장**을 탭합니다.
- 다운로드한 APK와 기기에서 선택한 APK 모두 설치 전에 패키지 이름과 서명 인증서를 검증합니다.

## 지원 언어

다음 10개 언어를 지원합니다.

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

Android 13 이상 기기에서는 OS의 **설정 → 애플리케이션 → 앱 언어**에서 Manager의 표시 언어를 개별적으로 지정할 수 있습니다(`android:localeConfig` 지원).

## 디자인 및 라이선스

- **Material You(Dynamic Color)**는 Material 3 인터페이스의 색상을 배경화면에 맞춰 자동으로 적용합니다. Android 12 이상의 지원 기기에서는 **설정**에서 켜거나 끌 수 있으며, 비활성화하거나 미지원 기기에서는 기본 블루 테마가 사용됩니다.
- **설정**의 **오픈소스 라이선스**에서 Manager 본체와 사용 라이브러리의 라이선스를 전체 화면으로 확인할 수 있습니다. 목록 검색, 본문 열람 및 복사, 큰 글꼴 크기를 지원합니다.

## 주의 사항

- Manager 자체는 카메라 셔터음을 직접 전환하지 않습니다. 본체에서 셔터음을 변경할 수 있는지 여부는 기기와 카메라 앱 버전에 따라 달라집니다.
- 실기기 동작 확인은 Android 16 / One UI 8.5까지 완료되었으며, Android 17은 아직 검증되지 않았습니다.
- Shizuku가 중지된 경우 Shizuku를 다시 시작한 후 조작해 주세요.
- Galaxy Shutter Mute Manager는 Samsung 공식 앱이 아닙니다.

## 버그 제보 및 개발 정보

버그는 [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues)에 기기 모델명, OS·Manager·Galaxy Shutter Mute 본체 버전, 재현 절차를 함께 적어 제보해 주세요.

릴리스 APK는 R8 코드 축소 및 리소스 축소에 더해, 대상 ABI를 `arm64-v8a`로, 언어 리소스를 지원 10개 로케일로 한정하여 용량을 최소화했습니다.

[개발자 가이드(일본어)](development.md) · [빌드 환경](build-environment.md) · [LICENSE](../LICENSE)

## 개발 후원하기

이 프로젝트가 도움이 되었다면 [GitHub Sponsors](https://github.com/sponsors/ryuya0124)를 통해 개발을 후원해 주세요.

[![개발 후원하기](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
