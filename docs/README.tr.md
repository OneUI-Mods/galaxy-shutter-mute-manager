# Galaxy Shutter Mute Manager

<img src="../design/launcher.svg" width="96" alt="App icon">

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [**Türkçe**](README.tr.md) · [Español](README.es.md)

Galaxy Shutter Mute Manager, [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute) uygulamasını kurmanıza, güncellemenize ve gerekli izinleri vermenize yardımcı olmak için Shizuku kullanır.

## Manager uygulamasını edinme ve güncelleme

En son sürümü [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) üzerinden kurup güncelleyebilir veya imzalı sürüm APK dosyasını [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases) sayfasından indirip yükleyebilirsiniz.

## Gereksinimler

- Android 8.0 veya üzeri çalışan bir Samsung Galaxy cihazı (yalnızca `arm64-v8a`, `minSdk 26`, `targetSdk 37`).
- Çalışır durumda [Shizuku](https://shizuku.rikka.app/) (v11 veya üzeri) ve Manager için verilmiş Shizuku erişim izni.
- Sürüm bilgilerini almak ve APK indirmek için internet bağlantısı.

## Galaxy Shutter Mute kurulumu ve güncelleme

1. Shizuku'yu başlatın, Galaxy Shutter Mute Manager'ı açın ve Manager'a Shizuku erişim izni verin.
2. **Galaxy Shutter Mute'u Yükle** veya **Güncelle** seçeneğine dokunun. Cihazda kayıtlı bir APK kullanmak için **APK dosyasından yükle** seçeneğine dokunup dosyayı seçin.
3. Kurulumdan sonra **Galaxy Shutter Mute'u Aç** seçeneğine dokunun. **Ana uygulama v1.2 veya üzeriyse, ana uygulama içinde de Shizuku erişim iznini verin.**

### APK kaynağı, sürüm karşılaştırması ve imza doğrulama

- Manager, APK ekli en son herkese açık sürümü bulmak için en fazla beş sayfa sürüm kaydını kontrol eder (taslaklar atlanır) ve güncellemeleri **SemVer 2.0.0** sürüm karşılaştırmasıyla algılar.
- Sürüm notları çok dilli bölümler içeriyorsa, Manager mevcut uygulama diline uygun bölümü otomatik olarak gösterir; eşleşme bulunamazsa temel dile veya İngilizceye geri döner.
- Varsayılan kaynak [OneUI Mods](https://github.com/OneUI-Mods)'dur. Değiştirmek için **Ayarlar** içindeki **GitHub Releases URL** alanına hedef GitHub Releases API URL'sini girip **Kaydet**'e dokunun.
- Manager, ister indirilen ister cihazdan seçilen tüm APK'ların paket adını ve imza sertifikasını kurulumdan önce doğrular.

## Desteklenen diller

Uygulama aşağıdaki 10 dilin tamamını destekler:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

Android 13 ve üzeri cihazlarda, **Ayarlar → Uygulamalar → Uygulama dilleri** üzerinden Manager için uygulama bazlı dil seçebilirsiniz (`android:localeConfig` desteği).

## Tasarım ve lisanslar

- **Material You (Dynamic Color)**, Material 3 arayüzünün renklerini duvar kağıdınıza uyarlar. Android 12 ve üzeri desteklenen cihazlarda **Ayarlar** altından açıp kapatabilirsiniz; kapalıyken veya desteklenmeyen cihazlarda standart mavi tema kullanılır.
- **Ayarlar** altındaki **Açık kaynak lisansları** ekranı, Manager ve kullandığı kütüphanelerin lisanslarını tek bir tam ekran görünümünde sunar; arama, tam metni okuma/kopyalama ve büyük yazı tipi desteği sağlar.

## Önemli notlar

- Manager kamera deklanşör sesini doğrudan değiştirmez. Ayarın değiştirilebilmesi cihaz modeline ve kamera uygulaması sürümüne bağlıdır.
- Fiziksel cihaz testleri Android 16 / One UI 8.5 sürümüne kadar yapılmıştır; Android 17 henüz doğrulanmamıştır.
- Shizuku durduysa, işlem yapmadan önce Shizuku'yu yeniden başlatın.
- Galaxy Shutter Mute Manager resmi bir Samsung uygulaması değildir.

## Hata bildirimi ve geliştirme

Hataları cihaz modeli, OS sürümü, Manager ve Galaxy Shutter Mute sürümleri ile yeniden oluşturma adımlarını ekleyerek [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues) sayfasından bildirin.

Sürüm APK boyutunu küçük tutmak için R8 kod ve kaynak küçültme kullanılır; yalnızca `arm64-v8a` ABI'si ve desteklenen 10 dilin kaynakları paketlenir.

[Geliştirici kılavuzu (Japonca)](development.md) · [Derleme ortamı](build-environment.md) · [LICENSE](../LICENSE)

## Geliştirmeye destek olun

Bu projeyi yararlı bulduysanız çalışmalarıma [GitHub Sponsors](https://github.com/sponsors/ryuya0124) üzerinden destek olabilirsiniz.

[![Geliştirmeye destek olun](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
