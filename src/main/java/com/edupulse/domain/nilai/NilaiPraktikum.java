package com.edupulse.domain.nilai;

import com.edupulse.domain.util.AkademikHelper;

/**
 * Subclass NilaiPraktikum yang menggabungkan nilai laporan mingguan (60%) dan responsi (40%).
 * PIC Modul: Khilfa Fasya Najla (103052400012)
 */
public class NilaiPraktikum extends KomponenNilai {

    private final double nilaiLaporan;
    private final double nilaiResponsi;

    public NilaiPraktikum(String nama, double bobot, double nilaiLaporan, double nilaiResponsi) {
        super(nama, bobot, hitungGabungan(nilaiLaporan, nilaiResponsi));
        validasiRentang(nilaiLaporan, "Nilai laporan");
        validasiRentang(nilaiResponsi, "Nilai responsi");
        this.nilaiLaporan = nilaiLaporan;
        this.nilaiResponsi = nilaiResponsi;
    }

    private static void validasiRentang(double nilai, String label) {
        if (nilai < 0.0 || nilai > 100.0) {
            throw new IllegalArgumentException(label + " harus berada dalam rentang 0 sampai 100.");
        }
    }

    private static double hitungGabungan(double laporan, double responsi) {
        validasiRentang(laporan, "Nilai laporan");
        validasiRentang(responsi, "Nilai responsi");
        return AkademikHelper.bulatkanDuaDesimal((laporan * 0.6) + (responsi * 0.4));
    }

    public double getNilaiLaporan() {
        return nilaiLaporan;
    }

    public double getNilaiResponsi() {
        return nilaiResponsi;
    }

    @Override
    public double hitungNilaiTertimbang() {
        return AkademikHelper.bulatkanDuaDesimal(nilaiMentah * (bobotPersen / 100.0));
    }

    @Override
    public String getTipeKomponen() {
        return "PRAKTIKUM";
    }

    @Override
    public String getDetailKomponen() {
        return String.format("Laporan %.1f (60%%) + Responsi %.1f (40%%)", nilaiLaporan, nilaiResponsi);
    }
}
