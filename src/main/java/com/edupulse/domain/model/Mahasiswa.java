package com.edupulse.domain.model;

import com.edupulse.domain.util.AkademikHelper;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Superclass Mahasiswa:
 * - Implements Comparable<Mahasiswa> untuk pengurutan berbasis IPK
 * - Static counter totalMahasiswaTerdaftar
 * - Composition terhadap Presensi & Map<String, RekapNilaiSemester>
 * PIC Modul: Muhammad Ammar Ridho (103052400009)
 */
public class Mahasiswa implements Comparable<Mahasiswa> {

    public static int totalMahasiswaTerdaftar = 0;

    protected String nim;
    protected String nama;
    protected int semester;
    protected Map<String, RekapNilaiSemester> daftarRekapNilai;
    protected Presensi presensiAkademik;
    private boolean statusAktif;

    public Mahasiswa(String nim, String nama, int semester) {
        this(nim, nama, semester, new Presensi());
    }

    public Mahasiswa(String nim, String nama, int semester, Presensi presensiAkademik) {
        setNim(nim);
        setNama(nama);
        setSemester(semester);
        this.daftarRekapNilai = new LinkedHashMap<>();
        this.presensiAkademik = presensiAkademik != null ? presensiAkademik : new Presensi();
        this.statusAktif = true;
        totalMahasiswaTerdaftar++;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong.");
        }
        this.nim = nim.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama mahasiswa tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        if (semester < 1 || semester > 14) {
            throw new IllegalArgumentException("Semester harus berada dalam rentang 1 sampai 14.");
        }
        this.semester = semester;
    }

    public Presensi getPresensi() {
        return presensiAkademik;
    }

    public void setPresensi(Presensi presensi) {
        if (presensi == null) {
            throw new IllegalArgumentException("Objek presensi tidak boleh null.");
        }
        this.presensiAkademik = presensi;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(boolean statusAktif) {
        this.statusAktif = statusAktif;
    }

    public Map<String, RekapNilaiSemester> getDaftarRekapNilai() {
        return Collections.unmodifiableMap(daftarRekapNilai);
    }

    public void tambahRekapSemester(String kodeMK, RekapNilaiSemester rekap) {
        if (kodeMK == null || kodeMK.isBlank() || rekap == null) {
            throw new IllegalArgumentException("Kode mata kuliah dan rekap nilai tidak boleh kosong.");
        }
        daftarRekapNilai.put(kodeMK.trim().toUpperCase(), rekap);
    }

    public double hitungIPS(int targetSemester) {
        if (daftarRekapNilai.isEmpty()) {
            return 0.0;
        }
        double totalBobotMutu = 0.0;
        int totalSks = 0;
        for (RekapNilaiSemester rekap : daftarRekapNilai.values()) {
            int sks = rekap.getMataKuliah().getSks();
            totalBobotMutu += rekap.getNilaiMutuIndeks() * sks;
            totalSks += sks;
        }
        if (totalSks == 0) {
            return 0.0;
        }
        return AkademikHelper.bulatkanDuaDesimal(totalBobotMutu / totalSks);
    }

    public double hitungIPK() {
        return hitungIPS(this.semester);
    }

    public double hitungRataRataKehadiran() {
        return presensiAkademik.hitungPersentaseHadir();
    }

    public String getStatusAkademik() {
        double ipk = hitungIPK();
        if (!presensiAkademik.isMemenuhiSyaratUjian() || ipk < AkademikHelper.BATAS_IPK_KRITIS) {
            return "Peringatan Akademik (Evaluasi)";
        }
        if (ipk >= 3.50) {
            return "Aktif — Berprestasi (Cum Laude Track)";
        }
        return "Aktif — Baik";
    }

    public String getKlasterPerforma() {
        double ipk = hitungIPK();
        double hadir = hitungRataRataKehadiran();
        if (ipk >= 3.50 && hadir >= 85.0) {
            return "High Achiever";
        }
        if (ipk >= 2.75 && hadir >= AkademikHelper.BATAS_MIN_PRESENSI) {
            return "On-Track";
        }
        return "Underperforming";
    }

    @Override
    public int compareTo(Mahasiswa other) {
        // Urutkan IPK tertinggi lebih dahulu (descending), lalu NIM ascending
        int cmp = Double.compare(other.hitungIPK(), this.hitungIPK());
        if (cmp != 0) {
            return cmp;
        }
        return this.nim.compareTo(other.nim);
    }

    public static int getTotalMahasiswa() {
        return totalMahasiswaTerdaftar;
    }

    public static void resetCounterUntukTesting() {
        totalMahasiswaTerdaftar = 0;
    }
}
