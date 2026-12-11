package com.edupulse.domain.nilai;

/**
 * Abstract Class KomponenNilai sebagai superclass polimorfis untuk NilaiTugas, NilaiUjian, dan NilaiPraktikum.
 * PIC Modul: Khilfa Fasya Najla (103052400012)
 */
public abstract class KomponenNilai {

    protected String namaKomponen;
    protected double bobotPersen;
    protected double nilaiMentah;

    protected KomponenNilai(String namaKomponen, double bobotPersen, double nilaiMentah) {
        if (namaKomponen == null || namaKomponen.isBlank()) {
            throw new IllegalArgumentException("Nama komponen nilai tidak boleh kosong.");
        }
        if (bobotPersen <= 0 || bobotPersen > 100) {
            throw new IllegalArgumentException("Bobot persentase harus berada di rentang 1 sampai 100.");
        }
        this.namaKomponen = namaKomponen.trim();
        this.bobotPersen = bobotPersen;
        setNilaiMentah(nilaiMentah);
    }

    public String getNamaKomponen() {
        return namaKomponen;
    }

    public double getBobotPersen() {
        return bobotPersen;
    }

    public double getNilaiMentah() {
        return nilaiMentah;
    }

    public void setNilaiMentah(double nilai) {
        if (nilai < 0.0 || nilai > 100.0) {
            throw new IllegalArgumentException("Nilai mentah harus berada dalam rentang 0 sampai 100.");
        }
        this.nilaiMentah = nilai;
    }

    public abstract double hitungNilaiTertimbang();

    public abstract String getTipeKomponen();

    public abstract String getDetailKomponen();
}
