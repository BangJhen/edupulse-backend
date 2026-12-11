package com.edupulse.domain.model;

import com.edupulse.domain.util.AkademikHelper;

/**
 * Entitas Presensi (relasi Composition dari Mahasiswa).
 * Memvalidasi kehadiran minimal 75% sesuai regulasi Telkom University.
 * PIC Modul: Muhammad Ammar Ridho (103052400009)
 */
public class Presensi {

    private int totalPertemuan;
    private int jumlahHadir;
    private int jumlahIzin;
    private int jumlahSakit;
    private int jumlahAlpa;

    public Presensi() {
        this(14, 14, 0, 0, 0);
    }

    public Presensi(int totalPertemuan, int jumlahHadir, int jumlahIzin, int jumlahSakit, int jumlahAlpa) {
        if (totalPertemuan <= 0) {
            throw new IllegalArgumentException("Total pertemuan harus lebih dari 0.");
        }
        if (jumlahHadir < 0 || jumlahIzin < 0 || jumlahSakit < 0 || jumlahAlpa < 0) {
            throw new IllegalArgumentException("Jumlah hadir, izin, sakit, dan alpa tidak boleh negatif.");
        }
        int totalTercatat = jumlahHadir + jumlahIzin + jumlahSakit + jumlahAlpa;
        if (totalTercatat > totalPertemuan) {
            throw new IllegalArgumentException(
                    "Jumlah hadir + izin + sakit + alpa (" + totalTercatat + ") melebihi total pertemuan (" + totalPertemuan + ")."
            );
        }
        this.totalPertemuan = totalPertemuan;
        this.jumlahHadir = jumlahHadir;
        this.jumlahIzin = jumlahIzin;
        this.jumlahSakit = jumlahSakit;
        this.jumlahAlpa = jumlahAlpa;
    }

    public int getTotalPertemuan() {
        return totalPertemuan;
    }

    public int getJumlahHadir() {
        return jumlahHadir;
    }

    public int getJumlahIzin() {
        return jumlahIzin;
    }

    public int getJumlahSakit() {
        return jumlahSakit;
    }

    public int getJumlahAlpa() {
        return jumlahAlpa;
    }

    public double hitungPersentaseHadir() {
        if (totalPertemuan == 0) {
            return 0.0;
        }
        // Hadir + sakit/izin resmi tidak dihitung alpa; persentase kehadiran efektif:
        double efektif = jumlahHadir + (0.5 * (jumlahIzin + jumlahSakit));
        double persen = Math.min(100.0, (efektif / totalPertemuan) * 100.0);
        return AkademikHelper.bulatkanDuaDesimal(persen);
    }

    public boolean isMemenuhiSyaratUjian() {
        return hitungPersentaseHadir() >= AkademikHelper.BATAS_MIN_PRESENSI;
    }

    public String getRingkasanPresensi() {
        return String.format(
                "Hadir %d/%d (Izin: %d, Sakit: %d, Alpa: %d) — %.1f%% [%s]",
                jumlahHadir,
                totalPertemuan,
                jumlahIzin,
                jumlahSakit,
                jumlahAlpa,
                hitungPersentaseHadir(),
                isMemenuhiSyaratUjian() ? "Layak UAS" : "Tidak Layak UAS"
        );
    }
}
