# Kopi Mandailing V2

Aplikasi Android bertema **Liquid Glass & Black Kopi** dengan orientasi *Customer-Centric Coffee App* dan dukungan hak akses ganda (**User** & **Admin**), dibuat sebagai proyek **Ujian Tengah Semester (UTS)** Mata Kuliah **Pemrograman Bergerak**.

## Identitas Mahasiswa
- **Nama:** Ahmad Rifai
- **Program Studi:** PJJ Informatika (Kelas IF702)
- **Universitas:** Universitas Siber Asia (UNSIA)
- **Mata Kuliah:** Pemrograman Bergerak
- **Dosen Pengampu:** Andi Asvin Mahersatillah Suradi, S.Kom., M.T.

---

## Akun Uji Coba (Default Login)

Pastikan **Username**, **Password**, dan pilihan **Status Akses (Spinner)** sesuai dengan tabel berikut:

| Role / Status Akses | Username | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **User** | `user` *(atau `Ahmad Rifai`)* | `user123` | Melihat promo & katalog, membuat pesanan, mengelola favorit, menukar poin reward, melihat info kedai. |
| **Admin** | `admin` | `admin123` | Semua fitur User + tambah/edit/hapus menu, rekap omzet & konfirmasi pesanan selesai, ubah status stok, tambah poin & voucher, edit info kedai. |

> **Catatan:** Anda juga dapat mendaftarkan akun baru melalui halaman **Register** (`RegisterActivity`). Data akun baru disimpan secara lokal menggunakan `UserModel` & `SharedPreferences` dan langsung dapat digunakan untuk login sebagai **User**.

---

## Arsitektur & Fitur Aplikasi
- **Bahasa & SDK:** Java & XML, Minimum SDK API 24 (Android 7.0)
- **4 Activity:**
  1. `SplashScreenActivity` — Layar pembuka selama 3 detik (`3000 ms`).
  2. `LoginActivity` — Autentikasi berbasis peran (`User` / `Admin`) dengan validasi default & `UserModel`.
  3. `RegisterActivity` — Form pendaftaran member dengan tombol **Register** (`SharedPreferences`) dan **Reset**.
  4. `DashboardActivity` — Header profil pengguna, tombol **Logout**, dan `BottomNavigationView` (5 tab).
- **5 Fragment:**
  1. `HomeFragment` — Banner promo & katalog kopi Mandailing (klik **Pesan** otomatis masuk ke daftar pesanan).
  2. `OrderFragment` — Form pesanan cepat, daftar pesanan aktif (selesai & hapus), dan rekap omzet Admin.
  3. `WishlistFragment` — Daftar kopi favorit dan status stok biji kopi (*Tersedia* / *Habis*).
  4. `MemberFragment` — Kartu VIP digital, saldo poin (`Mandailing Beans`), dan penukaran voucher diskon.
  5. `InfoFragment` — Profil kedai, alamat, jam operasional, dan fasilitas.
