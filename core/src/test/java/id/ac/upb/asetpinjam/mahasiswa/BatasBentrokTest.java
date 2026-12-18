
package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes tambahan untuk keputusan batas waktu bentrok.
 *
 * Keputusan:
 * Peminjaman yang selesai tepat ketika peminjaman berikutnya dimulai
 * tidak dianggap bentrok.
 */
@Tag("week9")
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulai() {

        JadwalPeminjaman jadwal =
                new JadwalPeminjaman(Varian.aktif().kuotaLaptop);

        var p = TestSupport.peminjam("P1");

        // Peminjaman pertama: 09.00 - 11.00
        jadwal.tambah(pinjam(
                "1", p, TestSupport.ruang("R-1"), 9, 11
        ));

        // Peminjaman kedua: 11.00 - 13.00
        var baru = pinjam(
                "2", p, TestSupport.ruang("R-1"), 11, 13
        );

        // Kedua jadwal tidak dianggap bentrok
        assertThat(jadwal.bentrok(baru)).isFalse();
    }
}
