package com.edupulse.domain.analisis;

import com.edupulse.domain.model.Mahasiswa;
import java.time.LocalDate;
import java.util.Map;

/**
 * Abstract Class AnalisisAkademik dengan relasi Aggregation terhadap Mahasiswa.
 * PIC Modul: Muhammad Al Abrar (103052400001)
 */
public abstract class AnalisisAkademik {

    protected final Mahasiswa mahasiswaTarget;
    protected final String tanggalAnalisis;

    protected AnalisisAkademik(Mahasiswa mahasiswaTarget) {
        if (mahasiswaTarget == null) {
            throw new IllegalArgumentException("Mahasiswa target tidak boleh null.");
        }
        this.mahasiswaTarget = mahasiswaTarget;
        this.tanggalAnalisis = LocalDate.now().toString();
    }

    public Mahasiswa getMahasiswaTarget() {
        return mahasiswaTarget;
    }

    public String getTanggalAnalisis() {
        return tanggalAnalisis;
    }

    public String generateRingkasan() {
        return String.format(
                "[%s] %s (%s) — Hasil: %s",
                tanggalAnalisis,
                mahasiswaTarget.getNama(),
                mahasiswaTarget.getNim(),
                analisisPerforma()
        );
    }

    public abstract Map<String, Double> hitungStatistik();

    public abstract String analisisPerforma();
}
