
package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.model.Peminjaman;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.LinkedHashMap;

/**
 * Jadwal peminjaman di memori.
 *
 * Minggu 7: bentrok, semuaUrutMulai, perAset, hapus.
 * Minggu 9: ajukan (melempar exception).
 *
 * tambah() disediakan dan sengaja tidak memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah peminjaman tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * Mengecek apakah peminjaman baru bentrok dengan
     * peminjaman yang sudah ada untuk aset yang sama.
     *
     * Batas waktu yang bersentuhan tidak dianggap bentrok.
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman lama : daftar) {

            // Memeriksa apakah kode aset sama
            if (!lama.getAset().getKode().equals(baru.getAset().getKode())) {
                continue;
            }

            // Memeriksa apakah waktu peminjaman tumpang tindih
            boolean tumpangTindih =
                    lama.getMulai().isBefore(baru.getSelesai())
                    && baru.getMulai().isBefore(lama.getSelesai());

            if (tumpangTindih) {
                return true;
            }
        }

        return false;
    }

    /** Mengurutkan seluruh peminjaman berdasarkan waktu mulai. */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> urut = new ArrayList<>(daftar);

        urut.sort(
            Comparator.comparing(Peminjaman::getMulai)
                      .thenComparing(Peminjaman::getId)
        );

        return urut;
    }

    /** Mengelompokkan peminjaman berdasarkan kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> peta = new LinkedHashMap<>();

        for (Peminjaman p : daftar) {
            peta.computeIfAbsent(
                p.getAset().getKode(),
                k -> new ArrayList<>()
            ).add(p);
        }

        return peta;
    }

    /** Menghapus peminjaman berdasarkan ID. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * TODO minggu 9: periksa lalu tambahkan.
     * Bentrok: PeminjamanBentrokException.
     * Kuota laptop: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
        throw new UnsupportedOperationException("TODO minggu 9: ajukan");
    }
}
