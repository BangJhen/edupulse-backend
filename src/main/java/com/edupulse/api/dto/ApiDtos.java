package com.edupulse.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * Kumpulan immutable Java records untuk kontrak Request & Response REST API (/api/v1).
 */
public final class ApiDtos {

    private ApiDtos() {}

    // ---------------- Dashboard ----------------

    public record DistribusiKlasterDto(int highAchiever, int onTrack, int underperforming) {}

    public record TrenIpkPointDto(String semester, double rataRataIpk, double batasKritis) {}

    public record DistribusiHurufPointDto(String huruf, int jumlah) {}

    public record AlertItemDto(
            String nim,
            String nama,
            String tipe,
            double ipk,
            double presensi,
            String tingkatRisiko,
            String klaster,
            List<String> peringatan,
            List<String> rekomendasi
    ) {}

    public record DashboardSummaryResponse(
            int totalMahasiswaTerdaftar,
            double rataRataIpk,
            double rataRataKehadiran,
            int jumlahAtRisk,
            DistribusiKlasterDto distribusiKlaster,
            List<TrenIpkPointDto> trenIpkSemester,
            List<DistribusiHurufPointDto> distribusiNilaiHuruf,
            List<AlertItemDto> daftarPeringatan
    ) {}

    // ---------------- Mahasiswa ----------------

    public record StudentSummaryResponse(
            String nim,
            String nama,
            int semester,
            String tipe,
            String detailTipe,
            Double ipkMinimumSyarat,
            Boolean beasiswaAman,
            double ipk,
            double persentaseHadir,
            boolean memenuhiSyaratUjian,
            String klasterPerforma,
            String tingkatRisiko,
            String statusAkademik,
            int jumlahPeringatan
    ) {}

    public record PresensiDto(
            int totalPertemuan,
            int jumlahHadir,
            int jumlahIzin,
            int jumlahSakit,
            int jumlahAlpa,
            double persentaseHadir,
            boolean memenuhiSyaratUjian,
            String ringkasan
    ) {}

    public record KomponenNilaiDto(
            String tipe,
            String namaKomponen,
            double bobotPersen,
            double nilaiMentah,
            double nilaiTertimbang,
            String detail
    ) {}

    public record RekapNilaiDto(
            String kodeMK,
            String namaMK,
            int sks,
            String dosenPengampu,
            double nilaiAkhir,
            String nilaiHuruf,
            double nilaiMutu,
            List<KomponenNilaiDto> komponen
    ) {}

    public record AnalisisNilaiDto(
            Map<String, Double> statistik,
            String performa,
            List<String> mataKuliahKritis,
            String ringkasan
    ) {}

    public record AnalisisKehadiranDto(
            Map<String, Double> statistik,
            String performa,
            boolean risikoKetidakhadiran,
            String ringkasan
    ) {}

    public record EarlyWarningDto(
            boolean lulus,
            String tingkatRisiko,
            List<String> peringatanDini,
            List<String> rekomendasiTindakan
    ) {}

    public record TrenIpsPointDto(String semester, double ips) {}

    public record StudentDetailResponse(
            String nim,
            String nama,
            int semester,
            String tipe,
            String detailTipe,
            Double ipkMinimumSyarat,
            Boolean beasiswaAman,
            double ipk,
            double persentaseHadir,
            boolean memenuhiSyaratUjian,
            String klasterPerforma,
            String tingkatRisiko,
            String statusAkademik,
            int jumlahPeringatan,
            PresensiDto presensi,
            List<RekapNilaiDto> rekapNilai,
            AnalisisNilaiDto analisisNilai,
            AnalisisKehadiranDto analisisKehadiran,
            EarlyWarningDto earlyWarning,
            List<TrenIpsPointDto> trenIps
    ) {}

    public record CreateStudentRequest(
            @NotBlank(message = "NIM wajib diisi") String nim,
            @NotBlank(message = "Nama wajib diisi") String nama,
            @Min(1) @Max(14) int semester,
            @NotBlank(message = "Tipe mahasiswa wajib diisi (REGULER/BEASISWA)") String tipe,
            String jalurMasuk,
            String jenisBeasiswa,
            Double ipkMinimumSyarat,
            @Min(1) int totalPertemuan,
            @Min(0) int jumlahHadir,
            @Min(0) int jumlahIzin,
            @Min(0) int jumlahSakit,
            @Min(0) int jumlahAlpa
    ) {}

    public record UpdatePresensiRequest(
            @Min(1) int totalPertemuan,
            @Min(0) int jumlahHadir,
            @Min(0) int jumlahIzin,
            @Min(0) int jumlahSakit,
            @Min(0) int jumlahAlpa
    ) {}

    public record AddKomponenNilaiRequest(
            @NotBlank(message = "Kode mata kuliah wajib diisi") String kodeMK,
            @NotBlank(message = "Tipe komponen wajib diisi (TUGAS/UJIAN/PRAKTIKUM)") String tipeKomponen,
            @NotBlank(message = "Nama komponen wajib diisi") String namaKomponen,
            @DecimalMin("1.0") @DecimalMax("100.0") double bobotPersen,
            @DecimalMin("0.0") @DecimalMax("100.0") double nilaiMentah,
            Integer jumlahTugasSelesai,
            Integer totalTugasWajib,
            String tipeUjian,
            Boolean remidial,
            Double nilaiLaporan,
            Double nilaiResponsi
    ) {}

    // ---------------- Mata Kuliah ----------------

    public record MataKuliahResponse(
            String kodeMK,
            String namaMK,
            int sks,
            String dosenPengampu,
            int jumlahPeserta,
            double rataRataNilai,
            Map<String, Integer> distribusiHuruf
    ) {}

    public record CreateMataKuliahRequest(
            @NotBlank(message = "Kode mata kuliah wajib diisi") String kodeMK,
            @NotBlank(message = "Nama mata kuliah wajib diisi") String namaMK,
            @NotNull @Min(1) @Max(6) Integer sks,
            @NotBlank(message = "Dosen pengampu wajib diisi") String dosenPengampu
    ) {}

    // ---------------- Reports ----------------

    public record ReportPreviewResponse(String format, String content, String generatedAt) {}
}
