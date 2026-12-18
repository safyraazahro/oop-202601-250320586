package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.time.Duration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk minggu 10 (pola Factory dan Strategy).
 *
 * Yang dibuktikan:
 * - AsetFactory menghasilkan subtype yang benar dan menolak masukan tidak valid (A-09).
 * - LayananDenda memakai strategi yang disuntikkan, bukan hardcode satu rumus.
 * - Pembulatan keterlambatan sebagian hari ke atas (A-02).
 * - Denda tiap jenis aset mengikuti tarif varian saya (A-08).
 */
@Tag("week10")
class PabrikAsetDanDendaTest {

    // ---------- Factory: hasil benar ----------

    @Test
    void factoryMembuatRuangDenganKapasitas() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-01", "Aula Baru", "80");

        assertThat(a).isInstanceOf(Ruang.class);
        assertThat(a.getKode()).isEqualTo("R-01");
        assertThat(a.getNama()).isEqualTo("Aula Baru");
        assertThat(((Ruang) a).getKapasitas()).isEqualTo(80);
        assertThat(a.getJenis()).isEqualTo(JenisAset.RUANG);
    }

    @Test
    void factoryMembuatLaptopDenganSpesifikasiDanInventaris() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-01", "Laptop Kampus", "i7/32GB", "INV-07");

        assertThat(a).isInstanceOf(Laptop.class);
        assertThat(((Laptop) a).getSpesifikasi()).isEqualTo("i7/32GB");
        assertThat(((Laptop) a).getNomorInventaris()).isEqualTo("INV-07");
        assertThat(a.getJenis()).isEqualTo(JenisAset.LAPTOP);
    }

    @Test
    void factoryMenerimaRisikoHurufKecil() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-01", "Mikroskop", "Lab Fisika", "tinggi");

        assertThat(a).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) a).getLaboratorium()).isEqualTo("Lab Fisika");
        assertThat(((AlatLab) a).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
        assertThat(a.getJenis()).isEqualTo(JenisAset.ALAT_LAB);
    }

    @Test
    void hasilFactorySamaDenganKonstruksiLangsung() {
        Laptop dariFactory = (Laptop) AsetFactory.buat(JenisAset.LAPTOP, "L-09", "Laptop", "i5/8GB", "INV-09");
        Laptop langsung = new Laptop("L-09", "Laptop", "i5/8GB", "INV-09");

        assertThat(dariFactory.getKode()).isEqualTo(langsung.getKode());
        assertThat(dariFactory.getNama()).isEqualTo(langsung.getNama());
        assertThat(dariFactory.getSpesifikasi()).isEqualTo(langsung.getSpesifikasi());
        assertThat(dariFactory.getNomorInventaris()).isEqualTo(langsung.getNomorInventaris());
    }

    @Test
    void semuaHasilFactoryLayakDipinjamSebagaiAset() {
        // Pemanggil hanya melihat Aset; factory tetap menghasilkan subtype polimorfik yang benar.
        Aset[] semua = {
            AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang", "12"),
            AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", "INV-1"),
            AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Kimia", "RENDAH")
        };

        for (Aset a : semua) {
            assertThat(a.bisaDipinjam()).isTrue();
        }
        assertThat(semua[0].getJenis()).isEqualTo(JenisAset.RUANG);
        assertThat(semua[1].getJenis()).isEqualTo(JenisAset.LAPTOP);
        assertThat(semua[2].getJenis()).isEqualTo(JenisAset.ALAT_LAB);
    }

    // ---------- Factory: masukan tidak valid ditolak ----------

    @Test
    void factoryMenolakJenisNull() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X-1", "Apa pun"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("jenis");
    }

    @Test
    void factoryMenolakKapasitasBukanAngka() {
        assertThatThrownBy(() ->
                AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "banyak"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("angka");
    }

    @Test
    void factoryMenolakKapasitasTidakLebihDariNol() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "-3"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakAtributLaptopKosong() {
        assertThatThrownBy(() ->
                AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "  ", "INV-1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Spesifikasi");
        assertThatThrownBy(() ->
                AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i7", ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Nomor inventaris");
    }

    @Test
    void factoryMenolakRisikoTidakDikenal() {
        assertThatThrownBy(() ->
                AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Biologi", "EKSTREM"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tingkat risiko");
    }

    @Test
    void factoryMenolakJumlahAtributSalah() {
        // RUANG butuh 1 atribut, LAPTOP dan ALAT_LAB butuh 2.
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1 atribut");
        assertThatThrownBy(() ->
                AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "20", "lantai-3"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1 atribut");
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Saja"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("2 atribut");
    }

    // ---------- Strategy: LayananDenda ----------

    @Test
    void layananDendaMenolakAturanNull() {
        assertThatThrownBy(() -> new LayananDenda(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }

    @Test
    void layananDendaMengikutiStrategiYangDisuntikkan() {
        Ruang aula = new Ruang("R-1", "Aula", 10);

        // Strategi apa pun bisa dipakai tanpa mengubah LayananDenda.
        assertThat(new LayananDenda((aset, hari) -> 42L).hitung(aula, 3)).isEqualTo(42L);

        // DendaFlat berperilaku sama dengan rumus aset.
        assertThat(new LayananDenda(new DendaFlat()).hitung(aula, 3))
                .isEqualTo(aula.hitungDenda(3));

        // DendaProgresif tidak pernah lebih murah dari DendaFlat (A-08).
        assertThat(new LayananDenda(new DendaProgresif()).hitung(aula, 3))
                .isGreaterThanOrEqualTo(new LayananDenda(new DendaFlat()).hitung(aula, 3));
    }

    @Test
    void layananDendaMembulatkanKeterlambatanKeAtas() {
        // Keputusan A-02: 1 menit = 1 hari, 25 jam = 2 hari.
        LayananDenda layanan = new LayananDenda(new DendaFlat());
        Ruang aula = new Ruang("R-1", "Aula", 10);

        assertThat(layanan.hitung(aula, Duration.ofMinutes(1)))
                .isEqualTo(layanan.hitung(aula, 1));
        assertThat(layanan.hitung(aula, Duration.ofHours(25)))
                .isEqualTo(layanan.hitung(aula, 2));
        assertThat(layanan.hitung(aula, Duration.ZERO)).isZero();
    }

    @Test
    void layananDendaMenolakDurasiNegatifAtauNull() {
        LayananDenda layanan = new LayananDenda(new DendaFlat());
        Ruang aula = new Ruang("R-1", "Aula", 10);

        assertThatThrownBy(() -> layanan.hitung(aula, Duration.ofMinutes(-5)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> layanan.hitung(aula, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dendaTiapJenisMengikutiTarifVarianSaya() {
        // Varian saya (NIM berakhiran 6): tarif dasar 7500; laptop 2x, alat lab 4x (A-08).
        long tarif = Varian.aktif().dendaPerHari;
        LayananDenda layanan = new LayananDenda(new DendaFlat());
        int hari = 2;

        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang", "10");
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", "INV-1");
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", "RENDAH");

        assertThat(layanan.hitung(ruang, hari)).isEqualTo(tarif * hari);
        assertThat(layanan.hitung(laptop, hari)).isEqualTo(tarif * 2 * hari);
        assertThat(layanan.hitung(alat, hari)).isEqualTo(tarif * 4 * hari);
    }
}
