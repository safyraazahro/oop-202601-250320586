# Catatan Minggu-09: Exception Handling

## Yang Saya Kerjakan

saya melengkapi tiga exception domain supaya pesannya benar-benar menjelaskan kejadian, yaitu `StatusTidakSahException`, `PeminjamanBentrokException`, dan `KuotaHabisException`. Setelah itu saya mengisi `ubahStatus` pada `Peminjaman` dengan daftar perpindahan status yang sah dan mengisi `ajukan` pada `JadwalPeminjaman` yang memeriksa bentrok lebih dulu, lalu kuota laptop, sebelum peminjaman baru ditambahkan.

## Keputusan Desain

Perpindahan status saya simpan dalam `EnumMap` yang nilainya `Set<StatusPeminjaman>`. Dengan begitu pengecekan hanya satu kali `contains`, dan status akhir seperti DITOLAK otomatis tidak punya tujuan sehingga tidak bisa berpindah lagi. Saat perpindahan ditolak, saya tidak mengubah field `status` sebelum melempar exception, jadi keadaan objek tetap konsisten.

Untuk `ajukan`, saya memeriksa bentrok sebelum kuota karena bentrok berhubungan langsung dengan aset yang sama, sedangkan kuota hanya berlaku untuk laptop. Pesan `PeminjamanBentrokException` menyebut kode aset dan pesan `KuotaHabisException` menyebut id peminjam beserta angka kuotanya, sesuai aturan pasti di `docs/minggu-09.md`.

Keputusan ambigu A-07 tetap saya pakai: peminjaman berstatus DITOLAK dan DIBATALKAN tidak lagi menempati jadwal, sedangkan DIAJUKAN masih menempati jadwal tetapi tidak dihitung dalam kuota laptop. Konsekuensinya, method `bentrok` saya tambahi saringan status, dan kuota hanya menghitung peminjaman laptop milik peminjam yang sama dengan status DISETUJUI atau DIPINJAM. Kuota laptop saya ambil dari `Varian.aktif().kuotaLaptop`, untuk varian saya (NIM berakhiran 6) nilainya 2.

## Kendala

Kendala saya ada di urutan pemeriksaan pada `ajukan`. Awalnya saya ingin cek kuota lebih dulu, tetapi tes kuota memakai laptop yang berbeda-beda sehingga dua pemeriksaan bisa sama-sama relevan dan hasil tes jadi bergantung urutan. Akhirnya saya tetapkan cek bentrok dulu supaya kasus waktu bentrok selalu ketahuan lebih dulu, lalu saya buat tes tambahan di folder mahasiswa untuk memastikan keduanya berjalan sesuai keputusan tersebut.

Saya juga sempat lupa bahwa `tambah` tidak memeriksa apa pun, padahal tes dosen memakai `tambah` untuk mengisi jadwal lalu memakai `ajukan` untuk pengajuan berikutnya. Karena itu saya tidak mengubah perilaku `tambah` dan semua pemeriksaan hanya ada di `ajukan`.

## Penggunaan AI

- Alat yang dipakai: Kiro (AI agent) dan ChatGPT.
- Bagian yang dibantu AI: Implementasi `ubahStatus` pada `Peminjaman`, implementasi `ajukan` beserta hitungan kuota laptop pada `JadwalPeminjaman`, serta penyusunan tes `JadwalDanKuotaPeminjamanTest`.
- Prompt utama: "kerjakan minggu-09 sesuaikan pengerjaan pada file docs/minggu-09.md", "bagaimana cara membuat pesan exception yang menyebut status asal dan tujuan?", "mengapa tes kuota laptop saya masih gagal?".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menyesuaikan penamaan variabel dan komentar dengan gaya penulisan saya sendiri. Saya juga tetap memakai keputusan A-07 di `docs/asumsi.md`, yaitu DIAJUKAN menempati jadwal tetapi tidak dihitung dalam kuota, meskipun saran AI sempat mengusulkan menghitung semua status.
- Satu hal yang saya pahami lebih baik sekarang: Saya memahami cara menjaga keadaan objek tetap konsisten saat exception dilempar, yaitu semua validasi dilakukan sebelum field diubah, sehingga kegagalan tidak meninggalkan data setengah berubah.
