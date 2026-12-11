package com.edupulse.domain.nilai;

import com.edupulse.domain.util.AkademikHelper;

/**
 * Subclass NilaiUjian untuk evaluasi UTS/UAS beserta status remidial.
 * PIC Modul: Khilfa Fasya Najla (103052400012)
 */
public class NilaiUjian extends KomponenNilai {

    private final String tipeUjian;
    private boolean remidial;

    public NilaiUjian(String nama, double bobot, double nilai, String tipeUjian) {
        this(nama, bobot, nilai, tipeUjian, false);
    }

    public NilaiUjian(String nama, double bobot, double nilai, String tipeUjian, boolean remidial) {
        super(nama, bobot, nilai);
        if (tipeUjian == null || tipeUjian.isBlank()) {
            throw new IllegalArgumentException("Tipe ujian (UTS/UAS) tidak boleh kosong.");
        }
        this.tipeUjian = tipeUjian.trim().toUpperCase();
        this.remidial = remidial;
    }

    public String getTipeUjian() {
        return tipeUjian;
    }

    public boolean isRemidial() {
        return remidial;
    }

    public void setRemidial(boolean remidial) {
        this.remidial = remidial;
    }

    @Override
    public double hitungNilaiTertimbang() {
        // Jika remidial, nilai efektif dibatasi maksimal 75 sesuai kebijakan akademik umum
        double skorEfektif = remidial ? Math.min(nilaiMentah, 75.0) : nilaiMentah;
        return AkademikHelper.bulatkanDuaDesimal(skorEfektif * (bobotPersen / 100.0));
    }

    @Override
    public String getTipeKomponen() {
        return "UJIAN";
    }

    @Override
    public String getDetailKomponen() {
        return remidial ? tipeUjian + " (Status Remidial)" : tipeUjian + " (Reguler)";
    }
}
