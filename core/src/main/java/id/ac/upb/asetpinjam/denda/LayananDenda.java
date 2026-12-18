package id.ac.upb.asetpinjam.denda;

import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;
import java.time.Duration;

/**
 * Minggu 10: konteks pola Strategy. Aturan denda DISUNTIKKAN lewat konstruktor
 * (bukan dibuat di dalam kelas ini), sehingga bisa diganti tanpa mengubah kelas ini.
 *
 * Kelas ini juga yang mengubah durasi keterlambatan menjadi hari bulat
 * sebelum diserahkan ke strategi (keputusan A-02 di docs/asumsi.md).
 */
public class LayananDenda {

    private static final long MENIT_PER_HARI = 24L * 60L;

    private final AturanDenda aturan;

    /** Aturan tidak boleh null; satu-satunya tempat strategi masuk ke kelas ini. */
    public LayananDenda(AturanDenda aturan) {
        if (aturan == null) {
            throw new IllegalArgumentException("aturan denda tidak boleh null");
        }
        this.aturan = aturan;
    }

    /** Delegasi murni ke strategi yang disuntikkan. */
    public long hitung(Aset aset, int hariTerlambat) {
        return aturan.hitung(aset, hariTerlambat);
    }

    /**
     * Menghitung denda dari durasi keterlambatan apa adanya.
     * Keterlambatan sebagian hari dibulatkan ke atas (A-02):
     * 1 menit dihitung 1 hari, 25 jam dihitung 2 hari.
     */
    public long hitung(Aset aset, Duration keterlambatan) {
        if (keterlambatan == null) {
            throw new IllegalArgumentException("keterlambatan tidak boleh null");
        }
        if (keterlambatan.isNegative()) {
            throw new IllegalArgumentException("keterlambatan tidak boleh negatif");
        }

        long hari = (keterlambatan.toMinutes() + MENIT_PER_HARI - 1) / MENIT_PER_HARI;
        return hitung(aset, (int) hari);
    }
}
