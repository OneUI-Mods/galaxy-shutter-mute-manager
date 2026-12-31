# Galaxy Shutter Mute Manager

<img src="../design/launcher.svg" width="96" alt="App icon">

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [**Русский**](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Shutter Mute Manager использует Shizuku для установки, обновления и выдачи необходимых разрешений приложению [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute).

## Установка и обновление Manager

Последнюю версию можно установить или обновить через [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) либо скачать подписанный релизный APK из [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases).

## Требования

- Устройство Samsung Galaxy с Android 8.0 или новее (только `arm64-v8a`, `minSdk 26`, `targetSdk 37`).
- Запущенный [Shizuku](https://shizuku.rikka.app/) (v11 или новее) с выданным разрешением для Manager.
- Подключение к интернету для получения информации о релизах и загрузки APK.

## Установка и обновление Galaxy Shutter Mute

1. Запустите Shizuku, откройте Galaxy Shutter Mute Manager и предоставьте ему доступ к Shizuku.
2. Нажмите **Установить Galaxy Shutter Mute** или **Обновить**. Чтобы установить локальный файл, нажмите **Установить из файла APK** и выберите APK на устройстве.
3. После установки нажмите **Открыть Galaxy Shutter Mute**. **Для Galaxy Shutter Mute версии 1.2 и выше предоставьте доступ к Shizuku также и в самом основном приложении.**

### Источник APK, сравнение версий и проверка подписи

- Manager проверяет до пяти страниц списка релизов, отображает последний опубликованный релиз с прикреплённым APK (черновики пропускаются) и определяет наличие обновлений с помощью сравнения версий **SemVer 2.0.0**.
- Если описание релиза разделено на языковые разделы, Manager автоматически выбирает раздел на текущем языке приложения (при отсутствии — переходит к базовому языку или английскому).
- Источник по умолчанию — [OneUI Mods](https://github.com/OneUI-Mods). Чтобы изменить его, откройте **Настройки**, введите URL GitHub Releases API в поле **URL GitHub Releases** и нажмите **Сохранить**.
- Перед установкой любого APK (загруженного из сети или выбранного локально) Manager проверяет имя пакета и сертификат подписи.

## Поддерживаемые языки

Приложение поддерживает все 10 языков:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

На устройствах с Android 13 и выше язык отображения Manager можно задать отдельно в системных настройках: **Настройки → Приложения → Языки приложений** (`android:localeConfig`).

## Дизайн и лицензии

- **Material You (Dynamic Color)** подстраивает палитру интерфейса Material 3 под цвета обоев. На поддерживаемых устройствах с Android 12 и выше параметр можно переключить в **Настройках**; при отключении или отсутствии поддержки используется стандартная синяя тема.
- В разделе **Настройки → Лицензии с открытым исходным кодом** открывается полноэкранный просмотр лицензий самого Manager и используемых библиотек с поиском, копированием текста и поддержкой крупного шрифта.

## Важные примечания

- Сам Manager не переключает звук затвора камеры напрямую. Возможность изменить эту настройку зависит от модели устройства и версии приложения камеры.
- Проверка на реальных устройствах выполнена до Android 16 / One UI 8.5; работа на Android 17 пока не подтверждена.
- Если служба Shizuku остановлена, перезапустите её перед использованием Manager.
- Galaxy Shutter Mute Manager не является официальным приложением Samsung.

## Сообщения об ошибках и разработка

Об ошибках сообщайте в [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues), указав модель устройства, версии ОС, Manager и Galaxy Shutter Mute, а также шаги воспроизведения.

Для уменьшения размера релизного APK используются сжатие кода и ресурсов R8, сборка только под `arm64-v8a` и включение языковых ресурсов только для 10 поддерживаемых локалей.

[Руководство разработчика (японский)](development.md) · [Среда сборки](build-environment.md) · [LICENSE](../LICENSE)

## Поддержать разработку

Если этот проект вам полезен, вы можете поддержать мою работу через [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Поддержать разработку](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
