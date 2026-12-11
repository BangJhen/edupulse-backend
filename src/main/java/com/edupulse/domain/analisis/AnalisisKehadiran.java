package com.edupulse.domain.analisis;

import com.edupulse.domain.model.Mahasiswa;
import com.edupulse.domain.model.Presensi;
import com.edupulse.domain.util.AkademikHelper;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Subclass AnalisisKehadiran untuk mendeteksi stabilitas presensi dan risiko diskualifikasi UAS.
 * PIC Modul: Muhammad Al Abrar (103052400001)
 */
public class AnalisisKehadiran extends AnalisisAkademik {

    private final double batasPresensiKritis;

    public AnalisisKehadiran(Mahasiswa mahasiswaTarget) {
        this(mahasiswaTarget, AkademikHelper.BATAS_MIN_PRESENSI);
    }

    public AnalisisKehadiran(Mahasiswa mahasiswaTarget, double batasPresensiKritis) {
        super(mahasiswaTarget);
        this.batasPresensiKritis = batasPresensiKritis;
    }

    @Override
    public Map<String, Double> hitungStatistik() {
        Presensi p = mahasiswaTarget.getPresensi();
        Map<String, Double> stats = new LinkedHashMap<>();
        stats.put("persentaseHadir", p.hitungPersentaseHadir());
        stats.put("jumlahHadir", (double) p.getJumlahHadir());
        stats.put("jumlahAlpa", (double) p.getJumlahAlpa());
        stats.put("totalPertemuan", (double) p.getTotalPertemuan());
        return stats;
    }

    @Override
    public String analisisPerforma() {
        double persen = mahasiswaTarget.hitungRataRataKehadiran();
        if (persen >= 85.0) {
            return "Kehadiran Sangat Disiplin (" + AkademikHelper.formatDuaDesimal(persen) + "%)";
        }
        if (persen >= batasPresensiKritis) {
            return "Kehadiran Memenuhi Syarat (" + AkademikHelper.formatDuaDesimal(persen) + "%)";
        }
        return "Risiko Diskualifikasi UAS (" + AkademikHelper.formatDuaDesimal(persen) + "% < 75%)";
    }

    public boolean cekResikoKetidakhadiran() {
        return mahasiswaTarget.hitungRataRataKehadiran() < batasPresensiKritis
                || mahasiswaTarget.getPresensi().getJumlahAlpa() >= 3;
    }
}
