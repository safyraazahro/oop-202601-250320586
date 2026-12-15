package id.ac.upb.asetpinjam.exception;

/**
 * Minggu 9: jadwal peminjaman bentrok.
 * Pesan menyebut kode aset yang bentrok agar penurus tahu aset mana yang bermasalah.
 */
public class PeminjamanBentrokException extends AsetPinjamException {

    public PeminjamanBentrokException(String kodeAset) {
        super("Pengajuan bentrok: aset " + kodeAset
                + " sudah dipakai pada rentang waktu yang diminta");
    }

    /** Dipakai bila detail aset tidak tersedia saat exception dibuat. */
    public PeminjamanBentrokException(String kodeAset, String idPeminjamanBaru) {
        super("Pengajuan " + idPeminjamanBaru + " bentrok dengan jadwal aset " + kodeAset);
    }
}
