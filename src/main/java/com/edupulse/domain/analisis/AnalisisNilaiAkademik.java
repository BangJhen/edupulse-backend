package com.edupulse.domain.analisis;

import com.edupulse.domain.model.Mahasiswa;
import com.edupulse.domain.model.RekapNilaiSemester;
import com.edupulse.domain.util.AkademikHelper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Subclass AnalisisNilaiAkademik untuk statistik nilai dan identifikasi mata kuliah kritis.
 * PIC Modul: Muhammad Al Abrar (103052400001)
 */
public class AnalisisNilaiAkademik extends AnalisisAkademik {

    private final double ambangBatasKelulusan;

    public AnalisisNilaiAkademik(Mahasiswa mahasiswaTarget) {
        this(mahasiswaTarget, 60.0);
    }

    public AnalisisNilaiAkademik(Mahasiswa mahasiswaTarget, double ambangBatasKelulusan) {
        super(mahasiswaTarget);
        this.ambangBatasKelulusan = ambangBatasKelulusan;
    }

    @Override
    public Map<String, Double> hitungStatistik() {
        Map<String, Double> stats = new LinkedHashMap<>();
        List<Double> skorList = new ArrayList<>();

        for (RekapNilaiSemester rekap : mahasiswaTarget.getDaftarRekapNilai().values()) {
            skorList.add(rekap.hitungNilaiAkhirNumerik());
        }

        if (skorList.isEmpty()) {
            stats.put("rataRata", 0.0);
            stats.put("tertinggi", 0.0);
            stats.put("terendah", 0.0);
            stats.put("variansi", 0.0);
            return stats;
        }

        double mean = AkademikHelper.hitungRataRata(skorList);
        double max = skorList.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        double min = skorList.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
        double variance = skorList.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .average()
                .orElse(0.0);

        stats.put("rataRata", AkademikHelper.bulatkanDuaDesimal(mean));
        stats.put("tertinggi", AkademikHelper.bulatkanDuaDesimal(max));
        stats.put("terendah", AkademikHelper.bulatkanDuaDesimal(min));
        stats.put("variansi", AkademikHelper.bulatkanDuaDesimal(variance));
        return stats;
    }

    @Override
    public String analisisPerforma() {
        double ipk = mahasiswaTarget.hitungIPK();
        if (ipk >= 3.50) {
            return "High Achiever (Sangat Memuaskan)";
        }
        if (ipk >= 2.75) {
            return "On-Track (Stabil)";
        }
        if (ipk >= AkademikHelper.BATAS_IPK_KRITIS) {
            return "Perlu Penguatan Akademik";
        }
        return "Underperforming (Kritis)";
    }

    public List<String> identifikasiMataKuliahKritis() {
        List<String> mkKritis = new ArrayList<>();
        for (RekapNilaiSemester rekap : mahasiswaTarget.getDaftarRekapNilai().values()) {
            if (rekap.hitungNilaiAkhirNumerik() < ambangBatasKelulusan) {
                mkKritis.add(
                        rekap.getMataKuliah().getKodeMK() + " - " + rekap.getMataKuliah().getNamaMK()
                                + " (" + AkademikHelper.formatDuaDesimal(rekap.hitungNilaiAkhirNumerik()) + ")"
                );
            }
        }
        return mkKritis;
    }
}
