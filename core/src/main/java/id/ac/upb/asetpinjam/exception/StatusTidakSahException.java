package id.ac.upb.asetpinjam.exception;

import id.ac.upb.asetpinjam.model.StatusPeminjaman;

/**
 * Minggu 9: perpindahan status peminjaman tidak sah.
 * Pesan menyebut status asal dan status tujuan supaya jelas langkah mana yang ditolak.
 */
public class StatusTidakSahException extends AsetPinjamException {

    public StatusTidakSahException(StatusPeminjaman asal, StatusPeminjaman tujuan) {
        super("Perpindahan status peminjaman dari " + asal + " ke " + tujuan
                + " tidak sah menurut aturan bisnis");
    }

    /** Dipakai bila status asal atau tujuan tidak diketahui saat exception dibuat. */
    public StatusTidakSahException(String pesan) {
        super(pesan);
    }
}
