# Laporan Singkat Minggu 10: Design Pattern dan Testing

## 1. Tujuan dan ruang lingkup

Minggu ini saya menerapkan dua pola desain pada modul core dan menambah lapisan tes buatan sendiri. Yang dikerjakan: method `AsetFactory.buat` sebagai satu pintu pembuatan aset dari jenisnya, `LayananDenda` sebagai konteks Strategy yang menerima `AturanDenda` lewat konstruktor, method pembantu `hitung(Aset, Duration)` yang membulatkan keterlambatan sebagian hari ke atas, serta 14 tes baru dalam `PabrikAsetDanDendaTest` di folder `mahasiswa/`. Di luar lingkup: DAO dan API tidak disentuh.

## 2. Desain

`AsetFactory` adalah factory sederhana berupa static method. Pemanggil hanya menyebut `JenisAset`, kode, nama, dan atribut tambahan sebagai teks, sehingga pemanggil tidak perlu menghafal konstruktor tiap subtype. Parsing per jenis saya pisah ke method privat (`buatRuang`, `buatLaptop`, `buatAlatLab`) supaya satu method `buat` tetap pendek.

`LayananDenda` adalah konteks pola Strategy. Strategi `AturanDenda` disimpan dalam field `final` yang hanya diisi konstruktor, dengan penolakan null, dan `hitung(Aset, int)` murni mendelegasikan. Menambah rumus denda baru cukup menulis kelas implementasi `AturanDenda` tanpa mengubah `LayananDenda`. Overload `hitung(Aset, Duration)` menjadi satu-satunya tempat konversi durasi menjadi hari (A-02 di `docs/asumsi.md`).

Pembagian validasi saya jaga tetap tunggal: jumlah atribut, jenis null, angka kapasitas, dan nama enum diperiksa factory; aturan isi (kapasitas minimal 1, teks tidak kosong) tetap di konstruktor model sejak minggu 2-3.

## 3. Hasil

`.\scripts\uji.ps1` menjalankan tes minggu 1 sampai 10 (`groups: week1 | ... | week10`) dan lulus semua, termasuk `Minggu10PatternTest` yang memeriksa hasil factory, penolakan strategi null, dan minimal delapan tes buatan sendiri di folder `mahasiswa/`. Folder tersebut kini memuat `BatasBentrokTest`, `JadwalDanKuotaPeminjamanTest`, dan `PabrikAsetDanDendaTest` (14 tes). Bukti lengkap ada pada commit berjudul `minggu-10: ...` dan status CI hijau pada commit itu.

## 4. Keputusan dan asumsi

Tes saya mengikat keputusan berikut dari `docs/asumsi.md`: A-01 (batas bentrok, diuji `BatasBentrokTest.selesaiSamaDenganMulai`), A-02 (pembulatan 1 menit menjadi 1 hari dan 25 jam menjadi 2 hari, diuji `layananDendaMembulatkanKeterlambatanKeAtas`), A-08 (denda progresif tidak lebih murah dari flat dan tarif mengikuti varian NIM berakhiran 6, diuji `layananDendaMengikutiStrategiYangDisuntikkan` dan `dendaTiapJenisMengikutiTarifVarianSaya`). Entri baru A-09 mencatat pembagian validasi antara factory dan konstruktor model.

Tes yang saya anggap paling penting, beserta alasannya:

1. `factoryMenolakJumlahAtributSalah`, `factoryMenolakKapasitasBukanAngka`, `factoryMenolakRisikoTidakDikenal`: factory adalah pintu masuk data dari luar, jadi kesalahan bentuk masukan harus gagal cepat dengan `IllegalArgumentException` yang berpesan, bukan menyusup menjadi aset rusak setengah jadi.
2. `layananDendaMembulatkanKeterlambatanKeAtas`: durasi telat di dunia nyata hampir tidak pernah bulat dalam hari; tanpa tes ini, bug pembulatan ke bawah membuat denda satu menit menjadi nol.
3. `layananDendaMengikutiStrategiYangDisuntikkan`: tes inilah yang membuktikan Strategy benar-benar dipakai, bukan hanya ada interfacenya; lambda yang mengembalikan nilai tetap akan gagal bila `LayananDenda` diam-diam memakai rumus sendiri.
4. `dendaTiapJenisMengikutiTarifVarianSaya`: menjaga angka denda tetap cocok dengan varian saya (tarif 7.500, laptop 2x, alat lab 4x), sekaligus menguji factory dan strategy dalam satu alur.

## 5. Kendala dan solusi

- Pembulatan hari dari `Duration` saya awalnya tulis `toHours() / 24`, yang membuat keterlambatan satu menit dihitung nol hari dan bertentangan dengan A-02. Solusinya hitung dari menit dengan pembagian membulat ke atas, lalu tambahkan tes kasus satu menit dan 25 jam.
- Nama tingkat risiko dari pemanggil tidak selalu kapital. Solusinya normalkan dengan `trim()` dan `toUpperCase` sebelum `TingkatRisiko.valueOf`, tetap tolak nilai tak dikenal dengan pesan yang menyebut pilihan sah.
- Tes penghitung `@Test` dosen memindai seluruh folder `mahasiswa/` sehingga tes minggu 9 ikut terhitung. Supaya syarat delapan tes buatan sendiri tidak meragukan, saya tulis 14 tes minggu 10 dalam satu kelas baru, melebihi batas minimal.

## 6. Refleksi

Manfaat testing yang saya rasakan minggu ini adalah keberanian mengubah kode. Saat memperbaiki rumus pembulatan dan menambah parsing huruf kecil, saya tidak perlu membaca ulang kelas model satu per satu karena tes minggu 2 sampai 9 langsung memberi tahu bila saya merusak sesuatu. Tes juga memaksa saya menuliskan keputusan ambigu (A-02, A-08) sebagai perilaku yang bisa dijalankan, bukan kalimat yang bisa ditafsir beda. Bila mengulang, sejak awal semester saya akan menulis tes penolakan masukan bersamaan dengan validasinya, bukan menumpuknya di minggu 10, karena saat itulah celah kesalahan paling murah ditutup.
