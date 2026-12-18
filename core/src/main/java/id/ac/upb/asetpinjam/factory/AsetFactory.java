package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.util.Locale;

/**
 * Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya.
 *
 * Pemanggil tidak perlu tahu konstruktor tiap subtype; cukup sebut jenisnya
 * dan atribut tambahannya sebagai teks. Semua masukan tidak valid ditolak
 * dengan IllegalArgumentException (lihat A-09 di docs/asumsi.md).
 */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Membuat aset sesuai jenisnya.
     * Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     *
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     * Validasi isi (kapasitas minimal 1, teks tidak kosong) tetap dipegang konstruktor model.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("jenis aset tidak boleh null");
        }
        if (atribut == null) {
            atribut = new String[0];
        }

        return switch (jenis) {
            case RUANG -> buatRuang(kode, nama, atribut);
            case LAPTOP -> buatLaptop(kode, nama, atribut);
            case ALAT_LAB -> buatAlatLab(kode, nama, atribut);
        };
    }

    private static Aset buatRuang(String kode, String nama, String[] atribut) {
        wajibJumlahAtribut(JenisAset.RUANG, atribut, 1, "kapasitas");

        int kapasitas;
        try {
            kapasitas = Integer.parseInt(atribut[0].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("kapasitas ruang harus angka: \"" + atribut[0] + "\"");
        }

        return new Ruang(kode, nama, kapasitas);
    }

    private static Aset buatLaptop(String kode, String nama, String[] atribut) {
        wajibJumlahAtribut(JenisAset.LAPTOP, atribut, 2, "spesifikasi, nomorInventaris");
        return new Laptop(kode, nama, atribut[0], atribut[1]);
    }

    private static Aset buatAlatLab(String kode, String nama, String[] atribut) {
        wajibJumlahAtribut(JenisAset.ALAT_LAB, atribut, 2, "laboratorium, tingkatRisiko");

        TingkatRisiko risiko;
        try {
            risiko = TingkatRisiko.valueOf(atribut[1].trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "tingkat risiko tidak dikenal: \"" + atribut[1]
                    + "\" (harus RENDAH, SEDANG, atau TINGGI)");
        }

        return new AlatLab(kode, nama, atribut[0], risiko);
    }

    private static void wajibJumlahAtribut(JenisAset jenis, String[] atribut, int diharapkan, String namaAtribut) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException(
                    jenis + " membutuhkan " + diharapkan
                    + " atribut tambahan (" + namaAtribut + "), diberikan " + atribut.length);
        }
    }
}
