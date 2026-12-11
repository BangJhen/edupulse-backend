package com.edupulse.domain.nilai;

import com.edupulse.domain.util.AkademikHelper;

/**
 * Subclass NilaiTugas yang menghitung skor tertimbang berdasarkan rasio penyelesaian tugas.
 * PIC Modul: Khilfa Fasya Najla (103052400012)
 */
public class NilaiTugas extends KomponenNilai {

    private final int jumlahTugasSelesai;
    private final int totalTugasWajib;

    public NilaiTugas(String nama, double bobot, double nilai, int jumlahTugasSelesai, int totalTugasWajib) {
        super(nama, bobot, nilai);
        if (totalTugasWajib <= 0) {
            throw new IllegalArgumentException("Total tugas wajib harus lebih dari 0.");
        }
        if (jumlahTugasSelesai < 0 || jumlahTugasSelesai > totalTugasWajib) {
            throw new IllegalArgumentException("Jumlah tugas selesai harus antara 0 dan total tugas wajib.");
        }
        this.jumlahTugasSelesai = jumlahTugasSelesai;
        this.totalTugasWajib = totalTugasWajib;
    }

    public int getJumlahTugasSelesai() {
        return jumlahTugasSelesai;
    }

    public int getTotalTugasWajib() {
        return totalTugasWajib;
    }

    public double getPersentasePenyelesaian() {
        return AkademikHelper.bulatkanDuaDesimal(((double) jumlahTugasSelesai / totalTugasWajib) * 100.0);
    }

    @Override
    public double hitungNilaiTertimbang() {
        double rasio = (double) jumlahTugasSelesai / totalTugasWajib;
        double skorEfektif = nilaiMentah * (0.4 + 0.6 * rasio);
        return AkademikHelper.bulatkanDuaDesimal(skorEfektif * (bobotPersen / 100.0));
    }

    @Override
    public String getTipeKomponen() {
        return "TUGAS";
    }

    @Override
    public String getDetailKomponen() {
        return String.format(
                "Selesai %d/%d tugas (%.0f%%)",
                jumlahTugasSelesai,
                totalTugasWajib,
                getPersentasePenyelesaian()
        );
    }
}
