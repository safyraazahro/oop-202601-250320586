package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Set;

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

    /**
     * Status yang masih menempati jadwal (keputusan A-07 di docs/asumsi.md).
     * DITOLAK, DIBATALKAN, dan DIKEMBALIKAN sudah tidak memakai aset
     * sehingga tidak perlu diperiksa saat cek bentrok.
     */
    private static final Set<StatusPeminjaman> MENEMPATI_JADWAL = EnumSet.of(
            StatusPeminjaman.DIAJUKAN,
            StatusPeminjaman.DISETUJUI,
            StatusPeminjaman.DIPINJAM,
            StatusPeminjaman.TERLAMBAT);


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
     * Peminjaman berstatus DITOLAK, DIBATALKAN, atau DIKEMBALIKAN
     * sudah tidak menempati jadwal sehingga dilewati (A-07).
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman lama : daftar) {

            // Peminjaman yang sudah selesai atau dibatalkan tidak menempati jadwal
            if (!MENEMPATI_JADWAL.contains(lama.getStatus())) {
                continue;
            }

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
     * Memeriksa pengajuan baru lalu menambahkannya bila semua aturan lolos.
     *
     * Urutan pemeriksaan: bentrok jadwal lebih dulu, baru kuota laptop.
     * Bila ada yang gagal, exception domain dilempar dan isi jadwal tidak berubah.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }

        if (baru.getAset().getJenis() == JenisAset.LAPTOP
                && laptopAktif(baru.getPeminjam().id()) >= kuotaLaptop) {
            throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
        }

        daftar.add(baru);
    }

    /**
     * Menghitung laptop aktif (status DISETUJUI atau DIPINJAM) milik satu peminjam.
     * DIAJUKAN sengaja tidak dihitung karena belum pasti disetujui (A-07).
     */
    private int laptopAktif(String idPeminjam) {
        int jumlah = 0;

        for (Peminjaman p : daftar) {
            boolean laptopMilikPeminjam =
                    p.getAset().getJenis() == JenisAset.LAPTOP
                    && p.getPeminjam().id().equals(idPeminjam);
            boolean masihAktif =
                    p.getStatus() == StatusPeminjaman.DISETUJUI
                    || p.getStatus() == StatusPeminjaman.DIPINJAM;

            if (laptopMilikPeminjam && masihAktif) {
                jumlah++;
            }
        }

        return jumlah;
    }
}
