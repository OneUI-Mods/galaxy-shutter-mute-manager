# Galaxy Shutter Mute Manager

<img src="../design/launcher.svg" width="96" alt="App icon">

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [**Bahasa Indonesia**](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Shutter Mute Manager menggunakan Shizuku untuk membantu memasang, memperbarui, dan memberikan izin yang diperlukan kepada aplikasi [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute).

## Mendapatkan atau memperbarui Manager

Anda dapat memasang atau memperbarui versi terbaru melalui [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) atau mengunduh APK rilis bertanda tangan dari [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases).

## Persyaratan

- Perangkat Samsung Galaxy dengan Android 8.0 atau lebih baru (khusus `arm64-v8a`, `minSdk 26`, `targetSdk 37`).
- [Shizuku](https://shizuku.rikka.app/) (v11 atau lebih baru) yang sedang berjalan dan telah memberikan akses kepada Manager.
- Koneksi internet untuk mengambil informasi rilis dan mengunduh APK.

## Memasang atau memperbarui Galaxy Shutter Mute

1. Jalankan Shizuku, buka Galaxy Shutter Mute Manager, lalu izinkan Manager mengakses Shizuku.
2. Ketuk **Pasang Galaxy Shutter Mute** atau **Perbarui**. Untuk menggunakan APK yang tersimpan di perangkat, ketuk **Pasang dari file APK** lalu pilih filenya.
3. Setelah pemasangan selesai, ketuk **Buka Galaxy Shutter Mute**. **Untuk Galaxy Shutter Mute v1.2 atau lebih baru, berikan izin akses Shizuku juga di aplikasi utamanya.**

### Sumber APK, perbandingan versi, dan verifikasi tanda tangan

- Manager memeriksa hingga lima halaman rilis untuk menampilkan rilis publik terbaru yang melampirkan APK (draf dilewati), serta mendeteksi pembaruan menggunakan perbandingan versi **SemVer 2.0.0**.
- Jika catatan rilis memiliki bagian multibahasa, Manager otomatis memilih bagian yang sesuai dengan bahasa aplikasi saat ini (atau kembali ke bahasa dasar / bahasa Inggris jika tidak tersedia).
- Sumber bawaan adalah [OneUI Mods](https://github.com/OneUI-Mods). Untuk mengubahnya, buka **Pengaturan**, masukkan URL GitHub Releases API pada **URL GitHub Releases**, lalu ketuk **Simpan**.
- Sebelum memasang APK apa pun—baik yang diunduh maupun yang dipilih dari perangkat—Manager memverifikasi nama paket dan sertifikat tanda tangannya.

## Bahasa yang didukung

Aplikasi ini mendukung semua 10 bahasa berikut:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

Di Android 13 atau lebih baru, Anda dapat mengatur bahasa khusus untuk Manager melalui **Pengaturan → Aplikasi → Bahasa aplikasi** (`android:localeConfig`).

## Desain dan lisensi

- **Material You (Dynamic Color)** menyesuaikan warna antarmuka Material 3 dengan wallpaper Anda. Di perangkat Android 12 atau lebih baru yang mendukung, opsi ini dapat diatur di **Pengaturan**; jika nonaktif atau tidak didukung, tema biru standar digunakan.
- Buka **Pengaturan** lalu ketuk **Lisensi sumber terbuka** untuk melihat daftar lisensi Manager beserta pustakanya dalam satu layar penuh, lengkap dengan pencarian, salin teks lisensi, dan dukungan ukuran teks besar.

## Catatan penting

- Manager sendiri tidak langsung mengubah suara rana kamera. Kemampuan untuk mengubah pengaturan tersebut bergantung pada perangkat dan versi aplikasi kamera.
- Pengujian pada perangkat fisik mencakup hingga Android 16 / One UI 8.5. Android 17 belum diverifikasi.
- Jika Shizuku berhenti, mulai ulang Shizuku sebelum menggunakan Manager.
- Galaxy Shutter Mute Manager bukan aplikasi resmi Samsung.

## Laporan bug dan pengembangan

Laporkan bug melalui [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues) dengan menyertakan model perangkat, versi OS, versi Manager dan Galaxy Shutter Mute, serta langkah reproduksi.

Untuk menjaga ukuran APK rilis tetap kecil, proses build menerapkan penyusutan kode dan sumber daya R8, hanya menyertakan ABI `arm64-v8a`, dan membatasi sumber daya bahasa pada 10 lokal yang didukung.

[Panduan pengembang (Jepang)](development.md) · [Lingkungan build](build-environment.md) · [LICENSE](../LICENSE)

## Dukung pengembangan

Jika proyek ini bermanfaat bagi Anda, Anda bisa mendukung pengembangannya melalui [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Dukung pengembangan](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
