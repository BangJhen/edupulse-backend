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
import java.util.List;

/**
 * Rule-Based Early Warning System (implements Evaluatable, Aggregation terhadap Mahasiswa).
 * Mengevaluasi presensi < 75%, penyelesaian tugas < 60%, UTS < 50, IPK < 2.00, dan syarat IPK beasiswa.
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

        // Aturan 1: Presensi Kritis (< 75%)
        if (presensi < BATAS_PRESENSI_MIN) {
            skorRisiko += 3;
            daftarPeringatan.add(
                    "Presensi kritis sebesar " + AkademikHelper.formatDuaDesimal(presensi)
                            + " persen di bawah batas minimal 75 persen"
            );
            daftarRekomendasi.add(
                    "Ajukan klarifikasi ketidakhadiran ke dosen pengampu dan jadwalkan bimbingan dengan dosen wali"
            );
        } else if (presensi < 82.0) {
            skorRisiko += 1;
            daftarPeringatan.add(
                    "Presensi mendekati batas minimal sebesar " + AkademikHelper.formatDuaDesimal(presensi)
                            + " persen"
            );
            daftarRekomendasi.add("Jaga kehadiran penuh pada seluruh sisa pertemuan semester");
        }

        // Aturan 2: IPK Kritis (< 2.00) atau Waspada (< 2.75)
        if (!mahasiswa.getDaftarRekapNilai().isEmpty()) {
            if (ipk < BATAS_IPK_KRITIS) {
                skorRisiko += 3;
                daftarPeringatan.add(
                        "Proyeksi IPK kritis sebesar " + AkademikHelper.formatDuaDesimal(ipk)
                                + " di bawah batas minimal 2"
                );
                daftarRekomendasi.add(
                        "Ikuti sesi konseling akademik dan susun rencana perbaikan nilai UAS"
                );
            } else if (ipk < BATAS_IPK_WASPADA) {
                skorRisiko += 1;
                daftarPeringatan.add(
                        "Proyeksi IPK sebesar " + AkademikHelper.formatDuaDesimal(ipk)
                                + " perlu penguatan nilai"
                );
                daftarRekomendasi.add("Fokus meningkatkan capaian pada mata kuliah berbobot SKS besar");
            }
        }

        // Aturan 3 & 4: Tugas Terbengkalai (< 60%) & Nilai UTS Rendah (< 50)
        for (RekapNilaiSemester rekap : mahasiswa.getDaftarRekapNilai().values()) {
            String kode = rekap.getMataKuliah().getKodeMK();
            for (KomponenNilai komponen : rekap.getDaftarKomponen()) {
                if (komponen instanceof NilaiTugas tugas && tugas.getPersentasePenyelesaian() < BATAS_TUGAS_MIN) {
                    skorRisiko += 2;
                    daftarPeringatan.add(
                            "Penyelesaian tugas pada " + kode + " baru mencapai "
                                    + AkademikHelper.formatDuaDesimal(tugas.getPersentasePenyelesaian())
                                    + " persen"
                    );
                    daftarRekomendasi.add(
                            "Lengkapi sisa tugas yang tertunda pada mata kuliah " + kode
                    );
                }
                if (komponen instanceof NilaiUjian ujian
                        && "UTS".equalsIgnoreCase(ujian.getTipeUjian())
                        && ujian.getNilaiMentah() < BATAS_UTS_MIN) {
                    skorRisiko += 2;
                    daftarPeringatan.add(
                            "Nilai UTS rendah pada " + kode + " sebesar "
                                    + AkademikHelper.formatDuaDesimal(ujian.getNilaiMentah())
                                    + " sehingga perlu target UAS minimal 75"
                    );
                    daftarRekomendasi.add(
                            "Ikuti asistensi tambahan menjelang UAS untuk mata kuliah " + kode
                    );
                }
            }
        }

        // Aturan 5: Kontrak Khusus Mahasiswa Beasiswa
        if (mahasiswa instanceof MahasiswaBeasiswa beasiswa
                && !mahasiswa.getDaftarRekapNilai().isEmpty()
                && !beasiswa.isBeasiswaAman()) {
            skorRisiko += 2;
            daftarPeringatan.add(
                    "Evaluasi " + beasiswa.getJenisBeasiswa() + " karena IPK "
                            + AkademikHelper.formatDuaDesimal(ipk) + " di bawah syarat "
                            + AkademikHelper.formatDuaDesimal(beasiswa.getIpkMinimumSyarat())
            );
            daftarRekomendasi.add(
                    "Koordinasi dengan pembimbing akademik agar target IPK beasiswa tercapai sebelum akhir semester"
            );
        }

        if (daftarRekomendasi.isEmpty()) {
            daftarRekomendasi.add("Pertahankan konsistensi presensi dan kualitas pengerjaan tugas hingga UAS");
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
