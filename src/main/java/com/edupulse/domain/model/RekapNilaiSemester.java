package com.edupulse.domain.model;

import com.edupulse.domain.nilai.KomponenNilai;
import com.edupulse.domain.util.AkademikHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * RekapNilaiSemester:
 * - Aggregation terhadap MataKuliah
 * - Composition terhadap List<KomponenNilai> (wadah polimorfis)
 * PIC Modul: Khilfa Fasya Najla (103052400012)
 */
public class RekapNilaiSemester {

    private final MataKuliah mataKuliah;
    private final List<KomponenNilai> daftarKomponen;

    public RekapNilaiSemester(MataKuliah mataKuliah) {
        if (mataKuliah == null) {
            throw new IllegalArgumentException("MataKuliah tidak boleh null.");
        }
        this.mataKuliah = mataKuliah;
        this.daftarKomponen = new ArrayList<>();
    }

    public MataKuliah getMataKuliah() {
        return mataKuliah;
    }

    public List<KomponenNilai> getDaftarKomponen() {
        return Collections.unmodifiableList(daftarKomponen);
    }

    public void tambahKomponen(KomponenNilai komponen) {
        if (komponen == null) {
            throw new IllegalArgumentException("Komponen nilai tidak boleh null.");
        }
        double totalBobotSaatIni = daftarKomponen.stream()
                .mapToDouble(KomponenNilai::getBobotPersen)
                .sum();
        if (totalBobotSaatIni + komponen.getBobotPersen() > 100.01) {
            throw new IllegalArgumentException(
                    "Total bobot komponen untuk " + mataKuliah.getKodeMK() + " melebihi 100% (saat ini: "
                            + totalBobotSaatIni + "%)."
            );
        }
        daftarKomponen.add(komponen);
    }

    public double hitungNilaiAkhirNumerik() {
        if (daftarKomponen.isEmpty()) {
            return 0.0;
        }
        double totalTertimbang = 0.0;
        double totalBobot = 0.0;
        for (KomponenNilai komponen : daftarKomponen) {
            totalTertimbang += komponen.hitungNilaiTertimbang();
            totalBobot += komponen.getBobotPersen();
        }
        if (totalBobot <= 0.0) {
            return 0.0;
        }
        // Normalisasi jika total bobot berjalan < 100% agar proyeksi nilai semester berjalan akurat
        double nilaiProyeksi = (totalTertimbang / totalBobot) * 100.0;
        return AkademikHelper.bulatkanDuaDesimal(Math.min(100.0, nilaiProyeksi));
    }

    public String getNilaiHuruf() {
        return AkademikHelper.konversiNilaiKeHuruf(hitungNilaiAkhirNumerik());
    }

    public double getNilaiMutuIndeks() {
        return AkademikHelper.konversiHurufKeBobot(getNilaiHuruf());
    }
}
