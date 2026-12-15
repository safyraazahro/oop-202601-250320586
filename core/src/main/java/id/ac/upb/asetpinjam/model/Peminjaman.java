package id.ac.upb.asetpinjam.model;

import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Satu pengajuan peminjaman aset oleh seorang peminjam pada rentang waktu tertentu.
 * Konstruktor dan getter DISEDIAKAN dosen. Anda mengerjakan ubahStatus (minggu 9).
 */
public class Peminjaman {

    private final String id;
    private final Peminjam peminjam;
    private final Aset aset;
    private final LocalDateTime mulai;
    private final LocalDateTime selesai;
    private StatusPeminjaman status = StatusPeminjaman.DIAJUKAN;

    public Peminjaman(String id, Peminjam peminjam, Aset aset, LocalDateTime mulai, LocalDateTime selesai) {
        if (id == null || id.isBlank() || peminjam == null || aset == null || mulai == null || selesai == null) {
            throw new IllegalArgumentException("semua data peminjaman wajib diisi");
        }
        if (!selesai.isAfter(mulai)) {
            throw new IllegalArgumentException("waktu selesai harus setelah waktu mulai");
        }
        this.id = id;
        this.peminjam = peminjam;
        this.aset = aset;
        this.mulai = mulai;
        this.selesai = selesai;
    }

    public String getId() {
        return id;
    }

    public Peminjam getPeminjam() {
        return peminjam;
    }

    public Aset getAset() {
        return aset;
    }

    public LocalDateTime getMulai() {
        return mulai;
    }

    public LocalDateTime getSelesai() {
        return selesai;
    }

    public StatusPeminjaman getStatus() {
        return status;
    }

    /** Dipakai DAO saat memuat data dari database. Tidak memvalidasi perpindahan. */
    public void setStatusDariPenyimpanan(StatusPeminjaman status) {
        this.status = status;
    }

    /**
     * Daftar perpindahan status yang sah, mengikuti docs/aturan-bisnis.md.
     * Status akhir (DITOLAK, DIBATALKAN, DIKEMBALIKAN) tidak punya tujuan.
     */
    private static final Map<StatusPeminjaman, Set<StatusPeminjaman>> PERPINDAHAN_SAH =
            new EnumMap<>(StatusPeminjaman.class);

    static {
        PERPINDAHAN_SAH.put(StatusPeminjaman.DIAJUKAN,
                Set.of(StatusPeminjaman.DISETUJUI, StatusPeminjaman.DITOLAK));
        PERPINDAHAN_SAH.put(StatusPeminjaman.DISETUJUI,
                Set.of(StatusPeminjaman.DIPINJAM, StatusPeminjaman.DIBATALKAN));
        PERPINDAHAN_SAH.put(StatusPeminjaman.DIPINJAM,
                Set.of(StatusPeminjaman.DIKEMBALIKAN, StatusPeminjaman.TERLAMBAT));
        PERPINDAHAN_SAH.put(StatusPeminjaman.TERLAMBAT,
                Set.of(StatusPeminjaman.DIKEMBALIKAN));
    }

    /**
     * Memindahkan status hanya bila perpindahannya sah menurut docs/aturan-bisnis.md.
     * Bila tidak sah, status lama tetap dipertahankan dan dilempar StatusTidakSahException
     * yang pesannya menyebut status asal dan status tujuan.
     */
    public void ubahStatus(StatusPeminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("status baru tidak boleh null");
        }

        Set<StatusPeminjaman> tujuanSah =
                PERPINDAHAN_SAH.getOrDefault(this.status, Set.of());

        if (!tujuanSah.contains(baru)) {
            throw new StatusTidakSahException(this.status, baru);
        }

        this.status = baru;
    }
}
