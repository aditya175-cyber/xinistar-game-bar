# Xinistar Game Bar

Otomasi profil per-gim untuk Android (API 29–35): DND, volume media, kecerahan, plus Game Bar mengambang.
Tidak ada overclock CPU/GPU, manipulasi kernel, atau akses root. Semua data lokal.

## Menjalankan
1. Buka folder ini di Android Studio (Ladybug atau lebih baru, JDK 17). Biarkan Gradle sync mengunduh Gradle 8.9.
2. Jalankan modul `app` di perangkat fisik (overlay dan foreground service tidak representatif di emulator).
3. Ikuti Permission Hub; izin wajib: Usage Access, Tampil di Atas Aplikasi Lain, Akses DND, Notifikasi.

## Arsitektur (`com.xinistar.gamebar`)
- `ui/` Compose: permission, dashboard, profile, history. ViewModel dibuat lewat `Vm` (DI manual di `AppContainer`).
- `domain/` model, kontrak repository, use case, dan `GameSessionEngine` (state machine Idle <-> InGame). Tanpa dependensi Android; dites dengan unit test biasa.
- `data/` Room (profil gim, log sesi) dan DataStore (toggle layanan, sesi aktif untuk pemulihan).
- `system/` pembungkus API Android: `PermissionChecker`, `SystemSettingsController`, `BatteryReader`, penghitung notifikasi.
- `service/` `XinistarMonitorService` (foreground `specialUse`), `ForegroundAppDetector`, `XinistarNotificationListener`.
- `overlay/` `XinistarOverlayManager` + View biasa (trigger, panel, touch guard); sengaja tanpa Compose agar ringan.

## Keterbatasan dan jalan pintas yang disengaja
- Service tidak hidup otomatis setelah reboot (tidak ada `RECEIVE_BOOT_COMPLETED`, tidak ada di PRD). Pengguna membuka aplikasi sekali.
- Detektor foreground hanya melihat 1 jam ke belakang saat service pertama berjalan (`ForegroundAppDetector.kt`).
- Setelah proses dimatikan sistem, suhu maksimum dan hitungan notifikasi sesi itu hilang; pengaturan tetap dipulihkan.
- "Notifikasi masuk" adalah jumlah notifikasi unik yang tiba selama sesi (butuh Akses Notifikasi), bukan jumlah yang benar-benar diblokir.
- Posisi pil tidak disimpan antar sesi. Daftar gim tidak menampilkan ikon aplikasi.
- Mode DND "Hening" (total silence) dapat ikut membisukan audio gim.
- Versi library di `app/build.gradle.kts` adalah yang saya ketahui stabil; naikkan sesuai kebutuhan.
