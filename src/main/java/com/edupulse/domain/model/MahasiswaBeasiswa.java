package com.edupulse.domain.model;

/**
 * Subclass MahasiswaBeasiswa (Inheritance dari Mahasiswa) dengan evaluasi kontrak IPK minimum.
 * PIC Modul: Muhammad Ammar Ridho (103052400009)
 */
public class MahasiswaBeasiswa extends Mahasiswa {

    private final String jenisBeasiswa;
    private final double ipkMinimumSyarat;

    public MahasiswaBeasiswa(String nim, String nama, int semester, String jenisBeasiswa, double ipkMinimumSyarat) {
        this(nim, nama, semester, jenisBeasiswa, ipkMinimumSyarat, new Presensi());
    }

    public MahasiswaBeasiswa(
            String nim,
            String nama,
            int semester,
            String jenisBeasiswa,
            double ipkMinimumSyarat,
            Presensi presensi
    ) {
        super(nim, nama, semester, presensi);
        if (jenisBeasiswa == null || jenisBeasiswa.isBlank()) {
            throw new IllegalArgumentException("Jenis beasiswa tidak boleh kosong.");
        }
        if (ipkMinimumSyarat < 2.0 || ipkMinimumSyarat > 4.0) {
            throw new IllegalArgumentException("Syarat IPK minimum beasiswa harus antara 2.00 dan 4.00.");
        }
        this.jenisBeasiswa = jenisBeasiswa.trim();
        this.ipkMinimumSyarat = ipkMinimumSyarat;
    }

    public String getJenisBeasiswa() {
        return jenisBeasiswa;
    }

    public double getIpkMinimumSyarat() {
        return ipkMinimumSyarat;
    }

    public boolean isBeasiswaAman() {
        return hitungIPK() >= ipkMinimumSyarat && presensiAkademik.isMemenuhiSyaratUjian();
    }

    @Override
    public String getStatusAkademik() {
        String statusKontrak = isBeasiswaAman()
                ? "Kontrak Beasiswa Aman"
                : "Peringatan Evaluasi Beasiswa (IPK < " + String.format("%.2f", ipkMinimumSyarat) + ")";
        return super.getStatusAkademik() + " · " + statusKontrak;
    }
}
