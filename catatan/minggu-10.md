# Catatan Minggu-10: Design Pattern dan Testing

## Yang Saya Kerjakan

saya mengisi `AsetFactory.buat` supaya satu method saja cukup untuk membuat ruang, laptop, atau alat lab dari jenisnya beserta atribut teks yang menyertainya, termasuk penolakan untuk jenis null, jumlah atribut salah, angka kapasitas tidak valid, dan nama tingkat risiko yang tidak dikenal. Setelah itu saya melengkapi `LayananDenda` agar aturan denda masuk lewat konstruktor sebagai `AturanDenda`, ditolak bila null, lalu method `hitung` hanya mendelegasikan ke strategi tersebut. Terakhir saya menulis kelas tes baru `PabrikAsetDanDendaTest` berisi 16 tes buatan saya sendiri di folder `mahasiswa/`.

## Keputusan Desain

Untuk factory, saya memilih membagi parsing tiap jenis ke method privat (`buatRuang`, `buatLaptop`, `buatAlatLab`) supaya `buat` tetap pendek dan tiap jenis mudah dibaca. Pemeriksaan jumlah atribut dan jenis null saya letakkan di factory, tetapi validasi isi seperti kapasitas minimal satu dan teks yang tidak boleh kosong tetap saya biarkan di konstruktor model. Alasannya aturan isi hanya punya satu tempat kebenaran sehingga factory tidak menduplikasi validasi minggu 2 dan 3. Semua masukan buruk keluar sebagai `IllegalArgumentException` sesuai aturan pasti minggu 10, dan parsing angka serta enum saya bungkus dengan pesan Indonesia yang menyebut atribut mana yang salah.

Untuk `LayananDenda` saya menaruh `AturanDenda` dalam field `final` karena strateginya memang tidak seharusnya berubah setelah layanan dibuat; mengganti rumus cukup membuat objek `LayananDenda` baru. Saya juga menambah method `hitung(Aset, Duration)` yang membulatkan keterlambatan sebagian hari ke atas sebelum masuk ke strategi, sesuai keputusan A-02 di `docs/asumsi.md`, yaitu telat satu menit dihitung satu hari dan telat 25 jam dihitung dua hari. Tes saya mencakup keputusan itu, keputusan A-08 soal denda progresif yang tidak boleh lebih murah dari denda flat, dan A-01 soal batas bentrok yang sudah diuji `BatasBentrokTest`.

Tes yang saya anggap paling penting adalah tes penolakan masukan tidak valid dan tes pembulatan keterlambatan, karena dua-duanya menjaga batas sistem yang paling sering dilanggar pemakai: data aset masuk dari luar lewat factory, dan durasi telat hampir tidak pernah bulat persis dalam hitungan hari.

## Kendala

Kendala pertama ada di cara menghitung hari dari `Duration`. Saya awalnya memakai `toHours() / 24` sehingga telat satu menit menghasilkan nol hari dan denda nol. Setelah sadar itu bertentangan dengan A-02, saya menghitung dari menit dengan pembagian yang membulat ke atas, lalu menambah tes satu menit dan 25 jam supaya kesalahan itu tidak terulang.

Kendala kedua adalah nama tingkat risiko yang dikirim pemanggil tidak selalu huruf kapital. Karena dosen memakai `"TINGGI"` sedangkan pemanggil bisa saja menulis `"tinggi"`, saya menormalkan dengan `trim()` dan `toUpperCase` sebelum `valueOf`, dan tetap menolak nama seperti `"EKSTREM"` dengan pesan yang menyebut tiga nilai sah.

Kendala ketiga, tes penghitung `@Test` milik dosen memindai seluruh folder `mahasiswa/`, jadi tes minggu 9 saya ikut terhitung. Supaya syarat delapan tes buatan sendiri tidak ambigu, saya tetap menulis 16 tes minggu 10 dalam satu kelas baru, lebih dari delapan yang diminta.

## Penggunaan AI

- Alat yang dipakai: Kiro (AI agent).
- Bagian yang dibantu AI: Implementasi `AsetFactory.buat` beserta parsing dan validasinya, implementasi `LayananDenda` dengan field strategi dan pembulatan durasi, kelas `PabrikAsetDanDendaTest`, serta pembaruan `docs/asumsi.md` dan laporan singkat.
- Prompt utama: "bagaimana membulatkan durasi keterlambatan sebagian hari ke atas di Java?", "tes mana yang paling penting untuk pola Factory dan Strategy?".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menulis ulang komentar dan pesan exception, dan saya menolak memvalidasi isi (kapasitas, teks kosong) di dalam factory karena validasi itu sudah ada di konstruktor model sejak minggu 2 dan 3, jadi menduplikasinya berisiko dua aturan yang berbeda.
- Satu hal yang saya pahami lebih baik sekarang: Pattern itu keuntungan pemakai kode, bukan sekadar nama. Factory menyembunyikan pilihan konstruktor dari pemanggil, dan Strategy membuat rumus denda bisa ditukar tanpa menyentuh `LayananDenda`, dan tes yang menolak strategi null serta masukan rusak adalah yang menjaga janji itu tetap berlaku.
