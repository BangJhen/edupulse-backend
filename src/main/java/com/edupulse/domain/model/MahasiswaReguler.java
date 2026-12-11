package com.edupulse.domain.model;

/**
 * Subclass MahasiswaReguler (Inheritance dari Mahasiswa).
 * PIC Modul: Muhammad Ammar Ridho (103052400009)
 */
public class MahasiswaReguler extends Mahasiswa {

    private final String jalurMasuk;

    public MahasiswaReguler(String nim, String nama, int semester, String jalurMasuk) {
        super(nim, nama, semester);
        this.jalurMasuk = (jalurMasuk == null || jalurMasuk.isBlank()) ? "Reguler" : jalurMasuk.trim();
    }

    public MahasiswaReguler(String nim, String nama, int semester, String jalurMasuk, Presensi presensi) {
        super(nim, nama, semester, presensi);
        this.jalurMasuk = (jalurMasuk == null || jalurMasuk.isBlank()) ? "Reguler" : jalurMasuk.trim();
    }

    public String getJalurMasuk() {
        return jalurMasuk;
    }

    public String evaluasiStatusRegistrasi() {
        return isStatusAktif()
                ? "Terdaftar Aktif (Jalur " + jalurMasuk + ")"
                : "Non-Aktif / Cuti Akademik";
    }

    @Override
    public String getStatusAkademik() {
        return super.getStatusAkademik() + " · " + evaluasiStatusRegistrasi();
    }
}
