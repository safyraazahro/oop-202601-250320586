# Catatan Minggu-07.md: Koleksi

## Yang Saya Kerjakan

saya melengkapi empat metode di `JadwalPeminjaman`, yaitu `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus`. Semua peminjaman disimpan dalam satu `List` internal. Kemudian, saya menggunakan `Comparator` untuk pengurutan dan `LinkedHashMap` untuk pengelompokan jadwal berdasarkan kode aset.


## Keputusan Desain

Bentrok hanya diperiksa pada peminjaman dengan aset yang sama. Dua jadwal dianggap bentrok jika waktunya saling tumpang tindih, yaitu `lama.mulai < baru.selesai && baru.mulai < lama.selesai`.

Saya menggunakan `isBefore` agar jadwal yang bersentuhan pada batas waktu tidak dianggap bentrok. Contohnya, peminjaman yang selesai pukul 11.00 dan peminjaman berikutnya yang dimulai pukul 11.00 tidak dianggap bentrok. Keputusan ini sesuai dengan A-01 pada `docs/asumsi.md`.

Untuk struktur data, saya memilih menggunakan satu `List` sebagai penyimpanan utama. Saya tidak menambahkan Map atau Set sebagai penyimpanan internal karena `perAset()` dapat membangun `LinkedHashMap` ketika dibutuhkan. Dengan begitu, tidak ada dua struktur data yang harus diperbarui secara bersamaan.

Pada metode `semuaUrutMulai()`, saya menggunakan salinan List agar proses pengurutan tidak mengubah urutan data asli.

## Kendala

Saya sempat bingung menentukan operator perbandingan waktu yang tepat untuk mengecek bentrok. Setelah mencoba menggunakan `!isAfter`, saya menyadari bahwa batas waktu yang sama bisa ikut dianggap bentrok. Oleh karena itu, saya menggantinya dengan `isBefore` dan membuat tes tambahan untuk memastikan keputusan tersebut berjalan sesuai harapan.

## Penggunaan AI

- Alat yang dipakai: Kiro (AI agent) dan ChatGPT.
- Bagian yang dibantu AI: Penjelasan alur pengerjaan Minggu 7, implementasi empat metode di `JadwalPeminjaman`, 
- Prompt utama: "Bagaimana cara menyelesaikan Minggu 7 Koleksi pada JadwalPeminjaman?", "Mengapa masih ada kode yang error atau merah?", 
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menyesuaikan nama variabel dan komentar kode dengan gaya penulisan sendiri. Saya juga tetap menggunakan keputusan A-01 di `docs/asumsi.md`, yaitu batas waktu yang bersentuhan tidak dianggap bentrok.
- Satu hal yang saya pahami lebih baik sekarang: Saya memahami perbedaan `isBefore` dan `!isAfter` pada `LocalDateTime`, serta cara memilih List, Map, dan Set sesuai kebutuhan pengolahan data.