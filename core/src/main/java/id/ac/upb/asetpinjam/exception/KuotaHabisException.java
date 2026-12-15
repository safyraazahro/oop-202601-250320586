package id.ac.upb.asetpinjam.exception;

/**
 * Minggu 9: kuota peminjaman laptop peminjam sudah habis.
 * Pesan menyebut id peminjam dan jumlah kuota laptopnya.
 */
public class KuotaHabisException extends AsetPinjamException {

    public KuotaHabisException(String idPeminjam, int kuotaLaptop) {
        super("Peminjam " + idPeminjam + " sudah memegang " + kuotaLaptop
                + " laptop aktif sehingga kuota laptop (maksimal " + kuotaLaptop + ") habis");
    }
}
