# Tanjung Sari Futsal — Sistem Booking Lapangan Futsal

Aplikasi Android untuk booking lapangan futsal **TANJUNG SARI FUTSAL**, dikembangkan oleh Kelompok 5 Program Studi Informatika Universitas Udayana (2026).

## Fitur

- **Home** — status lapangan (A–D) dalam grid, indikator Terisi/Tersedia, daftar booking aktif
- **Booking Lapangan** — form tambah booking dengan validasi input & bentrok jadwal
- **Detail Booking** — lihat, edit, dan hapus booking
- **Detail Lapangan** — status lapangan, countdown sisa waktu, jadwal per lapangan
- **Riwayat Booking** — arsip booking yang sudah selesai
- **Pengaturan Profil** — kelola username, email, dan password

## Tech Stack

| Komponen | Teknologi |
|----------|-----------|
| Bahasa | Kotlin 2.0 |
| UI | Jetpack Compose + Material3 |
| Database | Room (SQLite lokal) |
| Profil | DataStore Preferences |
| Arsitektur | MVVM (Repository + ViewModel) |
| Navigasi | Navigation Compose + Bottom Navigation |

## Cara Menjalankan

### Prasyarat

- Android Studio Ladybug atau lebih baru
- JDK 11+
- Android SDK 36

### Langkah

1. Buka folder `PBM` di Android Studio
2. Tunggu Gradle sync selesai
3. Jalankan di emulator atau perangkat fisik (minSdk 24)

Atau via terminal:

```bash
cd PBM
gradlew.bat assembleDebug      # Windows
./gradlew assembleDebug        # Linux/macOS
```

## Struktur Folder

```
app/src/main/java/com/example/bookinglapanganfutsal/
├── BookingApplication.kt       # Inisialisasi DB, seed 4 lapangan
├── MainActivity.kt             # Entry point
├── data/
│   ├── database/               # Room DAO & AppDatabase
│   ├── entity/                 # Model Lapangan & Booking
│   └── repository/             # Business logic, validasi, profil
└── ui/
    ├── components/             # AppHeader, CourtStatusCard, BookingListItem
    ├── navigation/             # NavGraph & bottom navigation
    ├── screens/                # Home, Booking, Detail, History, Profile
    ├── theme/                  # Warna biru sesuai mockup
    ├── util/                   # Formatter tanggal & waktu
    └── viewmodel/              # State management
```

## Validasi

- Semua field wajib diisi (nama, lapangan, tanggal, jam)
- Jam selesai harus setelah jam mulai
- Sistem menolak booking bentrok pada lapangan, tanggal, dan waktu yang sama

## Anggota Kelompok 5

| NIM | Nama |
|-----|------|
| 2308561084 | Ida Bagus Putu Darma Permana Jati |
| 2308561035 | I Gusti Ketut Ngurah Adi Putra |
| 2208561104 | Intara Pratama Harahap |
| 2208561128 | I Gede Landip Anggareksa |

## Catatan

- Data disimpan lokal di perangkat (offline-first)
- 4 lapangan demo (A, B, C, D) otomatis dibuat saat pertama kali dijalankan
- APK debug: `app/build/outputs/apk/debug/app-debug.apk`
