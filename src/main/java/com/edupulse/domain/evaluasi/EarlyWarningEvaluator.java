package com.edupulse.domain.evaluasi;

import com.edupulse.domain.model.Mahasiswa;
import com.edupulse.domain.model.MahasiswaBeasiswa;
import com.edupulse.domain.model.RekapNilaiSemester;
import com.edupulse.domain.nilai.KomponenNilai;
import com.edupulse.domain.nilai.NilaiTugas;
import com.edupulse.domain.nilai.NilaiUjian;
import com.edupulse.domain.util.AkademikHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Rule-Based Early Warning System (implements Evaluatable, Aggregation terhadap Mahasiswa).
 * Memisahkan peringatan Urgen (presensi < 75%, IPK < 2.00, kontrak beasiswa) dan Perhatian (tugas, UTS).
 * PIC Modul: Ruth Irene Caristha Sihombing (103052400045)
 */
public class EarlyWarningEvaluator implements Evaluatable {

    public static final double BATAS_IPK_KRITIS = 2.00;
    public static final double BATAS_IPK_WASPADA = 2.75;
    public static final double BATAS_PRESENSI_MIN = 75.0;
    public static final double BATAS_TUGAS_MIN = 60.0;
    public static final double BATAS_UTS_MIN = 50.0;

    private final Mahasiswa mahasiswa;
    private final List<String> daftarPeringatan;
    private final List<String> daftarRekomendasi;
    private int skorRisiko;

    public EarlyWarningEvaluator(Mahasiswa mahasiswa) {
        if (mahasiswa == null) {
            throw new IllegalArgumentException("Objek mahasiswa tidak boleh null.");
        }
        this.mahasiswa = mahasiswa;
        this.daftarPeringatan = new ArrayList<>();
        this.daftarRekomendasi = new ArrayList<>();
        this.skorRisiko = 0;
        jalankanEvaluasiAturan();
    }

    private void jalankanEvaluasiAturan() {
        double presensi = mahasiswa.hitungRataRataKehadiran();
        double ipk = mahasiswa.hitungIPK();

        // 1. Peringatan URGEN (mengancam syarat UAS, status akademik, atau beasiswa)
        if (presensi < BATAS_PRESENSI_MIN) {
            skorRisiko += 3;
            daftarPeringatan.add(
                    "URGEN Presensi " + AkademikHelper.formatDuaDesimal(presensi)
                            + " persen di bawah batas minimal 75 persen sehingga berisiko tidak dapat ikut UAS"
            );
            daftarRekomendasi.add(
                    "Ajukan klarifikasi ketidakhadiran ke dosen pengampu dan jadwalkan bimbingan dosen wali"
            );
        }

        if (!mahasiswa.getDaftarRekapNilai().isEmpty() && ipk < BATAS_IPK_KRITIS) {
            skorRisiko += 3;
            daftarPeringatan.add(
                    "URGEN IPK " + AkademikHelper.formatDuaDesimal(ipk)
                            + " di bawah batas minimal 2 sehingga masuk evaluasi akademik"
            );
            daftarRekomendasi.add(
                    "Ikuti sesi konseling akademik dan susun target perbaikan nilai UAS"
            );
        }

        if (mahasiswa instanceof MahasiswaBeasiswa beasiswa
                && !mahasiswa.getDaftarRekapNilai().isEmpty()
                && !beasiswa.isBeasiswaAman()) {
            skorRisiko += 2;
            daftarPeringatan.add(
                    "URGEN IPK " + AkademikHelper.formatDuaDesimal(ipk)
                            + " di bawah syarat " + beasiswa.getJenisBeasiswa() + " sebesar "
                            + AkademikHelper.formatDuaDesimal(beasiswa.getIpkMinimumSyarat())
            );
            daftarRekomendasi.add(
                    "Koordinasi dengan pembimbing akademik agar target IPK beasiswa tercapai"
            );
        }

        // 2. Peringatan PERHATIAN (peringatan dini yang dikelompokkan agar tidak berulang)
        if (presensi >= BATAS_PRESENSI_MIN && presensi < 82.0) {
            skorRisiko += 1;
            daftarPeringatan.add(
                    "PERHATIAN Presensi " + AkademikHelper.formatDuaDesimal(presensi)
                            + " persen mendekati batas minimal 75 persen"
            );
            daftarRekomendasi.add("Jaga kehadiran penuh pada seluruh sisa pertemuan semester");
        }

        if (!mahasiswa.getDaftarRekapNilai().isEmpty() && ipk >= BATAS_IPK_KRITIS && ipk < BATAS_IPK_WASPADA) {
            skorRisiko += 1;
            daftarPeringatan.add(
                    "PERHATIAN IPK " + AkademikHelper.formatDuaDesimal(ipk)
                            + " masih di bawah target nyaman 2.75"
            );
            daftarRekomendasi.add("Fokus meningkatkan nilai pada mata kuliah berbobot SKS besar");
        }

        Set<String> mkTugasTertunda = new LinkedHashSet<>();
        Set<String> mkUtsRendah = new LinkedHashSet<>();

        for (RekapNilaiSemester rekap : mahasiswa.getDaftarRekapNilai().values()) {
            String kode = rekap.getMataKuliah().getKodeMK();
            for (KomponenNilai komponen : rekap.getDaftarKomponen()) {
                if (komponen instanceof NilaiTugas tugas && tugas.getPersentasePenyelesaian() < BATAS_TUGAS_MIN) {
                    skorRisiko += 2;
                    mkTugasTertunda.add(kode);
                }
                if (komponen instanceof NilaiUjian ujian
                        && "UTS".equalsIgnoreCase(ujian.getTipeUjian())
                        && ujian.getNilaiMentah() < BATAS_UTS_MIN) {
                    skorRisiko += 2;
                    mkUtsRendah.add(kode);
                }
            }
        }

        if (!mkTugasTertunda.isEmpty()) {
            String daftarMk = String.join(" ", mkTugasTertunda);
            daftarPeringatan.add(
                    "PERHATIAN Penyelesaian tugas di bawah 60 persen pada " + daftarMk
            );
            daftarRekomendasi.add(
                    "Lengkapi seluruh tugas tertunda pada mata kuliah " + daftarMk
            );
        }

        if (!mkUtsRendah.isEmpty()) {
            String daftarMk = String.join(" ", mkUtsRendah);
            daftarPeringatan.add(
                    "PERHATIAN Nilai UTS di bawah 50 pada " + daftarMk
                            + " sehingga perlu target UAS minimal 75"
            );
            daftarRekomendasi.add(
                    "Ikuti asistensi tambahan menjelang UAS untuk mata kuliah " + daftarMk
            );
        }

        if (daftarRekomendasi.isEmpty()) {
            daftarRekomendasi.add("Pertahankan konsistensi presensi dan kualitas tugas hingga UAS");
        }
    }

    @Override
    public boolean evaluasiKelulusan() {
        return mahasiswa.getPresensi().isMemenuhiSyaratUjian()
                && (mahasiswa.getDaftarRekapNilai().isEmpty() || mahasiswa.hitungIPK() >= BATAS_IPK_KRITIS);
    }

    @Override
    public String hitungTingkatRisiko() {
        if (skorRisiko >= 5 || !mahasiswa.getPresensi().isMemenuhiSyaratUjian()
                || (!mahasiswa.getDaftarRekapNilai().isEmpty() && mahasiswa.hitungIPK() < BATAS_IPK_KRITIS)) {
            return "CRITICAL";
        }
        if (skorRisiko >= 3) {
            return "HIGH";
        }
        if (skorRisiko >= 1) {
            return "MEDIUM";
        }
        return "LOW";
    }

    @Override
    public List<String> getPeringatanDini() {
        return Collections.unmodifiableList(daftarPeringatan);
    }

    public List<String> rekomendasiTindakan() {
        return Collections.unmodifiableList(daftarRekomendasi);
    }
}
