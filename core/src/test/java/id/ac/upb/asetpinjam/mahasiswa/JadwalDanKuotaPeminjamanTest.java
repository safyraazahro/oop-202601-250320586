package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes tambahan untuk keputusan A-07 di docs/asumsi.md.
 *
 * Keputusan:
 * DITOLAK dan DIBATALKAN tidak lagi menempati jadwal.
 * DIAJUKAN masih menempati jadwal supaya waktu itu tidak dipakai dua kali,
 * tetapi DIAJUKAN tidak dihitung dalam kuota laptop.
 */
@Tag("week9")
class JadwalDanKuotaPeminjamanTest {

    private JadwalPeminjaman jadwalBaru() {
        return new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = jadwalBaru();

        Peminjaman lama = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        lama.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(lama);

        // Waktu 10-12 tumpang tindih, tetapi pengajuan lama sudah ditolak
        assertThatCode(() ->
                jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12))
        ).doesNotThrowAnyException();

        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = jadwalBaru();

        Peminjaman lama = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        lama.ubahStatus(StatusPeminjaman.DISETUJUI);
        lama.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(lama);

        assertThatCode(() ->
                jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12))
        ).doesNotThrowAnyException();

        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void diajukanMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal = jadwalBaru();

        // Masih berstatus DIAJUKAN, jadi waktunya masih dipakai
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));

        assertThatThrownBy(() ->
                jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12))
        ).isInstanceOf(PeminjamanBentrokException.class);

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = jadwalBaru();
        var budi = peminjam("P-BUDI");

        // Semua laptop masih DIAJUKAN sehingga tidak menghabiskan kuota
        for (int i = 1; i <= kuota; i++) {
            jadwal.tambah(pinjam("k" + i, budi, laptop("L-" + i), 8, 9));
        }

        assertThatCode(() ->
                jadwal.ajukan(pinjam("ekstra", budi, laptop("L-EKSTRA"), 10, 11))
        ).doesNotThrowAnyException();

        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);
    }

    @Test
    void dipinjamTetapDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = jadwalBaru();
        var budi = peminjam("P-BUDI");

        // Laptop pertama sudah DIPINJAM sehingga kuota terisi
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("k" + i, budi, laptop("L-" + i), 8, 9);
            p.ubahStatus(StatusPeminjaman.DISETUJUI);
            p.ubahStatus(StatusPeminjaman.DIPINJAM);
            jadwal.tambah(p);
        }

        assertThatThrownBy(() ->
                jadwal.ajukan(pinjam("ekstra", budi, laptop("L-EKSTRA"), 20, 21))
        ).isInstanceOf(KuotaHabisException.class)
                .hasMessageContaining("P-BUDI");
    }
}
