# Checklist uji perangkat fisik

## Matriks minimal
| Perangkat | API | Catatan |
|---|---|---|
| Perangkat apa pun | 29 | batas bawah; pembacaan ukuran layar jalur lama |
| Perangkat apa pun | 33 | izin POST_NOTIFICATIONS baru |
| Perangkat apa pun | 34 | wajib tipe foreground service |
| Perangkat apa pun | 35 | target SDK |
| Xiaomi/Redmi/POCO | terbaru | pembatasan latar belakang paling agresif |
| Oppo/Realme atau Vivo | terbaru | idem |
| Samsung | terbaru | "Aplikasi tidur" |
| Layar berponi/punch-hole | - | trigger tidak tertutup poni di landscape |

## Fungsional
1. Install bersih: tanpa izin, layar awal = Permission Hub; tombol lanjut nonaktif sampai 4 izin wajib aktif.
2. Cabut satu izin wajib dari Settings, kembali ke app: banner "Izin belum lengkap" muncul, toggle layanan nonaktif.
3. Tambah 1 gim, atur DND Prioritas + kecerahan 30% + volume 40%. Aktifkan layanan.
4. Buka gim: DND/kecerahan/volume berubah <= 3 detik; pil muncul di tepi kanan.
5. Keluar ke Home: semua kembali ke nilai awal, pil hilang, riwayat bertambah satu sesi.
6. Seret pil ke kiri lalu lepas: menempel ke tepi kiri. Putar ke landscape: pil tetap di dalam layar.
7. Ketuk pil: panel terbuka. Ketuk di luar panel: tertutup. Ketuk pil saat panel terbuka: tertutup (tidak terbuka lagi).
8. Geser slider kecerahan dan volume, nyalakan DND dari panel, lalu keluar gim: semuanya kembali ke nilai awal sebelum gim.
9. Touch Guard: layar gelap, sentuhan ke gim tidak masuk, tahan layar untuk membuka. Keluar gim saat guard aktif: guard hilang.
10. Dengan Akses Notifikasi aktif: kirim 3 notifikasi dari aplikasi lain saat bermain; panel menunjukkan 3, riwayat mencatat 3.
11. Pembaruan notifikasi yang sama (mis. progress unduhan) tidak menambah hitungan.
12. Matikan layar 1 menit lalu nyalakan: sesi tetap benar; saat layar mati tidak ada polling.
13. Matikan layanan dari toggle saat sedang bermain: pengaturan langsung dipulihkan.
14. Simulasi proses mati saat bermain (`adb shell am force-stop com.xinistar.gamebar`), ubah kecerahan manual, buka app: pengaturan awal terpulihkan.
15. Hapus profil gim yang punya riwayat: riwayat tetap tampil dengan nama paket.

## Performa (target PRD: RAM < 45 MB saat service aktif)
```
adb shell dumpsys meminfo com.xinistar.gamebar          # lihat TOTAL PSS, dengan overlay tampil
adb shell dumpsys activity services com.xinistar.gamebar # pastikan service berjalan sebagai foreground
adb shell dumpsys batterystats --reset
# bermain 30 menit dengan layar menyala, lalu:
adb shell dumpsys batterystats com.xinistar.gamebar     # bandingkan konsumsi dengan sesi tanpa Xinistar
```
Catat: PSS idle, PSS saat panel terbuka, dan selisih baterai per 30 menit.

## Pintasan pemberian izin untuk pengujian berulang
Perintah bisa berbeda antar versi Android.
```
adb shell appops set com.xinistar.gamebar GET_USAGE_STATS allow
adb shell appops set com.xinistar.gamebar SYSTEM_ALERT_WINDOW allow
adb shell appops set com.xinistar.gamebar WRITE_SETTINGS allow
adb shell cmd notification allow_dnd com.xinistar.gamebar
adb shell cmd notification allow_listener com.xinistar.gamebar/com.xinistar.gamebar.service.XinistarNotificationListener
```

## Kriteria lulus M4
Semua butir fungsional lulus di minimal API 29, 34, dan satu perangkat Xiaomi/Oppo/Vivo; PSS service < 45 MB.
