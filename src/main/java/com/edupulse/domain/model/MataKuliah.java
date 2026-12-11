package com.edupulse.domain.model;

/**
 * Entitas MataKuliah dengan enkapsulasi ketat dan relasi asosiasi terhadap dosen pengampu.
 * PIC Modul: Khilfa Fasya Najla (103052400012)
 */
public class MataKuliah {

    private String kodeMK;
    private String namaMK;
    private int sks;
    private String dosenPengampu;

    public MataKuliah(String kodeMK, String namaMK, int sks, String dosenPengampu) {
        setKodeMK(kodeMK);
        setNamaMK(namaMK);
        setSks(sks);
        setDosenPengampu(dosenPengampu);
    }

    public String getKodeMK() {
        return kodeMK;
    }

    public void setKodeMK(String kodeMK) {
        if (kodeMK == null || kodeMK.isBlank()) {
            throw new IllegalArgumentException("Kode mata kuliah tidak boleh kosong.");
        }
        this.kodeMK = kodeMK.trim().toUpperCase();
    }

    public String getNamaMK() {
        return namaMK;
    }

    public void setNamaMK(String namaMK) {
        if (namaMK == null || namaMK.isBlank()) {
            throw new IllegalArgumentException("Nama mata kuliah tidak boleh kosong.");
        }
        this.namaMK = namaMK.trim();
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        if (sks < 1 || sks > 6) {
            throw new IllegalArgumentException("Bobot SKS harus berada dalam rentang 1 sampai 6.");
        }
        this.sks = sks;
    }

    public String getDosenPengampu() {
        return dosenPengampu;
    }

    public void setDosenPengampu(String dosenPengampu) {
        if (dosenPengampu == null || dosenPengampu.isBlank()) {
            throw new IllegalArgumentException("Nama dosen pengampu tidak boleh kosong.");
        }
        this.dosenPengampu = dosenPengampu.trim();
    }
}
