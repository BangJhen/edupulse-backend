package com.edupulse.api.service;

import com.edupulse.api.dto.ApiDtos.*;
import com.edupulse.api.exception.ResourceNotFoundException;
import com.edupulse.domain.analisis.AnalisisKehadiran;
import com.edupulse.domain.analisis.AnalisisNilaiAkademik;
import com.edupulse.domain.evaluasi.EarlyWarningEvaluator;
import com.edupulse.domain.model.Mahasiswa;
import com.edupulse.domain.model.MahasiswaBeasiswa;
import com.edupulse.domain.model.MahasiswaReguler;
import com.edupulse.domain.model.MataKuliah;
import com.edupulse.domain.model.Presensi;
import com.edupulse.domain.model.RekapNilaiSemester;
import com.edupulse.domain.nilai.KomponenNilai;
import com.edupulse.domain.nilai.NilaiPraktikum;
import com.edupulse.domain.nilai.NilaiTugas;
import com.edupulse.domain.nilai.NilaiUjian;
import com.edupulse.domain.pelaporan.VisualisasiData;
import com.edupulse.domain.system.StudentPerformanceSystem;
import com.edupulse.domain.util.AkademikHelper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Service layer yang menghubungkan REST Controller dengan Core OOP StudentPerformanceSystem.
 */
@Service
public class EduPulseService {

    private final StudentPerformanceSystem system;

    public EduPulseService() {
        this.system = new StudentPerformanceSystem();
        muatDataAwal();
    }

    public synchronized DashboardSummaryResponse getDashboardSummary() {
        List<Mahasiswa> semua = system.getKatalogMahasiswa();
        VisualisasiData visualisasi = system.buatVisualisasi();

        List<Double> ipkList = semua.stream().map(Mahasiswa::hitungIPK).toList();
        List<Double> hadirList = semua.stream().map(Mahasiswa::hitungRataRataKehadiran).toList();

        double rataIpk = AkademikHelper.bulatkanDuaDesimal(AkademikHelper.hitungRataRata(ipkList));
        double rataHadir = AkademikHelper.bulatkanDuaDesimal(AkademikHelper.hitungRataRata(hadirList));

        Map<String, Integer> clusterMap = visualisasi.hitungClusterPerforma();
        DistribusiKlasterDto klasterDto = new DistribusiKlasterDto(
                clusterMap.getOrDefault("High Achiever", 0),
                clusterMap.getOrDefault("On-Track", 0),
                clusterMap.getOrDefault("Underperforming", 0)
        );

        Map<String, Integer> hurufMap = visualisasi.hitungDistribusiNilaiHuruf();
        List<DistribusiHurufPointDto> hurufPoints = hurufMap.entrySet().stream()
                .map(e -> new DistribusiHurufPointDto(e.getKey(), e.getValue()))
                .toList();

        List<AlertItemDto> alerts = new ArrayList<>();
        int atRiskCount = 0;

        for (Mahasiswa m : semua) {
            EarlyWarningEvaluator eval = new EarlyWarningEvaluator(m);
            String level = eval.hitungTingkatRisiko();
            if ("HIGH".equals(level) || "CRITICAL".equals(level)) {
                atRiskCount++;
            }
            if (!"LOW".equals(level)) {
                alerts.add(new AlertItemDto(
                        m.getNim(),
                        m.getNama(),
                        (m instanceof MahasiswaBeasiswa) ? "BEASISWA" : "REGULER",
                        m.hitungIPK(),
                        m.hitungRataRataKehadiran(),
                        level,
                        m.getKlasterPerforma(),
                        eval.getPeringatanDini(),
                        eval.rekomendasiTindakan()
                ));
            }
        }

        alerts.sort(Comparator.comparingInt((AlertItemDto a) -> prioritasRisiko(a.tingkatRisiko())).reversed());

        List<TrenIpkPointDto> trenIpk = List.of(
                new TrenIpkPointDto("Sem 1", AkademikHelper.bulatkanDuaDesimal(Math.max(2.1, rataIpk - 0.18)), 2.00),
                new TrenIpkPointDto("Sem 2", AkademikHelper.bulatkanDuaDesimal(Math.max(2.1, rataIpk - 0.12)), 2.00),
                new TrenIpkPointDto("Sem 3", AkademikHelper.bulatkanDuaDesimal(Math.max(2.1, rataIpk - 0.05)), 2.00),
                new TrenIpkPointDto("Sem 4", AkademikHelper.bulatkanDuaDesimal(Math.min(4.0, rataIpk + 0.04)), 2.00),
                new TrenIpkPointDto("Sem 5", rataIpk, 2.00)
        );

        return new DashboardSummaryResponse(
                Mahasiswa.getTotalMahasiswa(),
                rataIpk,
                rataHadir,
                atRiskCount,
                klasterDto,
                trenIpk,
                hurufPoints,
                alerts
        );
    }

    public synchronized List<StudentSummaryResponse> getStudents(String sortBy, String riskFilter) {
        if ("ipk".equalsIgnoreCase(sortBy)) {
            system.urutkanBerdasarkanIPK();
        }
        List<Mahasiswa> list = new ArrayList<>(system.getKatalogMahasiswa());
        if ("nim".equalsIgnoreCase(sortBy)) {
            list.sort(Comparator.comparing(Mahasiswa::getNim));
        }

        List<StudentSummaryResponse> result = new ArrayList<>();
        for (Mahasiswa m : list) {
            StudentSummaryResponse summary = mapToSummary(m);
            if (riskFilter == null || riskFilter.isBlank() || "ALL".equalsIgnoreCase(riskFilter)
                    || summary.tingkatRisiko().equalsIgnoreCase(riskFilter)) {
                result.add(summary);
            }
        }
        return result;
    }

    public synchronized StudentDetailResponse getStudentDetail(String nim) {
        Mahasiswa m = findMahasiswaOrThrow(nim);
        return mapToDetail(m);
    }

    public synchronized StudentDetailResponse createStudent(CreateStudentRequest req) {
        Presensi presensi = new Presensi(
                req.totalPertemuan(),
                req.jumlahHadir(),
                req.jumlahIzin(),
                req.jumlahSakit(),
                req.jumlahAlpa()
        );

        Mahasiswa mahasiswa;
        if ("BEASISWA".equalsIgnoreCase(req.tipe())) {
            String jenis = (req.jenisBeasiswa() == null || req.jenisBeasiswa().isBlank())
                    ? "Beasiswa Prestasi"
                    : req.jenisBeasiswa();
            double minIpk = req.ipkMinimumSyarat() != null ? req.ipkMinimumSyarat() : 3.25;
            mahasiswa = new MahasiswaBeasiswa(req.nim(), req.nama(), req.semester(), jenis, minIpk, presensi);
        } else {
            String jalur = (req.jalurMasuk() == null || req.jalurMasuk().isBlank())
                    ? "SNBT"
                    : req.jalurMasuk();
            mahasiswa = new MahasiswaReguler(req.nim(), req.nama(), req.semester(), jalur, presensi);
        }

        system.registrasiMahasiswa(mahasiswa);
        return mapToDetail(mahasiswa);
    }

    public synchronized StudentDetailResponse updatePresensi(String nim, UpdatePresensiRequest req) {
        Mahasiswa m = findMahasiswaOrThrow(nim);
        Presensi presensiBaru = new Presensi(
                req.totalPertemuan(),
                req.jumlahHadir(),
                req.jumlahIzin(),
                req.jumlahSakit(),
                req.jumlahAlpa()
        );
        m.setPresensi(presensiBaru);
        return mapToDetail(m);
    }

    public synchronized StudentDetailResponse addKomponenNilai(String nim, AddKomponenNilaiRequest req) {
        Mahasiswa m = findMahasiswaOrThrow(nim);
        MataKuliah mk = system.cariMataKuliahByKode(req.kodeMK())
                .orElseThrow(() -> new ResourceNotFoundException("Mata kuliah " + req.kodeMK() + " tidak ditemukan."));

        RekapNilaiSemester rekap = m.getDaftarRekapNilai().get(mk.getKodeMK());
        if (rekap == null) {
            rekap = new RekapNilaiSemester(mk);
            m.tambahRekapSemester(mk.getKodeMK(), rekap);
        }

        KomponenNilai komponen = buatKomponenPolimorfis(req);
        rekap.tambahKomponen(komponen);
        return mapToDetail(m);
    }

    public synchronized List<MataKuliahResponse> getMataKuliahList() {
        List<MataKuliahResponse> list = new ArrayList<>();
        for (MataKuliah mk : system.getKatalogMataKuliah().values()) {
            list.add(mapMataKuliah(mk));
        }
        return list;
    }

    public synchronized MataKuliahResponse createMataKuliah(CreateMataKuliahRequest req) {
        MataKuliah mk = new MataKuliah(req.kodeMK(), req.namaMK(), req.sks(), req.dosenPengampu());
        system.registrasiMataKuliah(mk);
        return mapMataKuliah(mk);
    }

    public synchronized ReportPreviewResponse getReportPreview(String format) {
        String normalized = "csv".equalsIgnoreCase(format) ? "csv" : "txt";
        VisualisasiData visualisasi = system.buatVisualisasi();
        String content = "csv".equals(normalized)
                ? visualisasi.generateReportCsv()
                : visualisasi.generateReportText();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return new ReportPreviewResponse(normalized, content, timestamp);
    }

    private KomponenNilai buatKomponenPolimorfis(AddKomponenNilaiRequest req) {
        String tipe = req.tipeKomponen().trim().toUpperCase(Locale.ROOT);
        return switch (tipe) {
            case "TUGAS" -> new NilaiTugas(
                    req.namaKomponen(),
                    req.bobotPersen(),
                    req.nilaiMentah(),
                    req.jumlahTugasSelesai() != null ? req.jumlahTugasSelesai() : 4,
                    req.totalTugasWajib() != null ? req.totalTugasWajib() : 5
            );
            case "UJIAN" -> new NilaiUjian(
                    req.namaKomponen(),
                    req.bobotPersen(),
                    req.nilaiMentah(),
                    req.tipeUjian() != null ? req.tipeUjian() : "UTS",
                    Boolean.TRUE.equals(req.remidial())
            );
            case "PRAKTIKUM" -> new NilaiPraktikum(
                    req.namaKomponen(),
                    req.bobotPersen(),
                    req.nilaiLaporan() != null ? req.nilaiLaporan() : req.nilaiMentah(),
                    req.nilaiResponsi() != null ? req.nilaiResponsi() : req.nilaiMentah()
            );
            default -> throw new IllegalArgumentException(
                    "Tipe komponen tidak dikenali: " + req.tipeKomponen() + ". Gunakan TUGAS, UJIAN, atau PRAKTIKUM."
            );
        };
    }

    private Mahasiswa findMahasiswaOrThrow(String nim) {
        return system.cariMahasiswaByNim(nim)
                .orElseThrow(() -> new ResourceNotFoundException("Mahasiswa dengan NIM " + nim + " tidak ditemukan."));
    }

    private StudentSummaryResponse mapToSummary(Mahasiswa m) {
        EarlyWarningEvaluator eval = new EarlyWarningEvaluator(m);
        boolean isBeasiswa = m instanceof MahasiswaBeasiswa;
        String detailTipe = isBeasiswa
                ? ((MahasiswaBeasiswa) m).getJenisBeasiswa()
                : (m instanceof MahasiswaReguler r ? r.getJalurMasuk() : "Reguler");
        Double syaratIpk = isBeasiswa ? ((MahasiswaBeasiswa) m).getIpkMinimumSyarat() : null;
        Boolean amanBeasiswa = isBeasiswa ? ((MahasiswaBeasiswa) m).isBeasiswaAman() : null;

        return new StudentSummaryResponse(
                m.getNim(),
                m.getNama(),
                m.getSemester(),
                isBeasiswa ? "BEASISWA" : "REGULER",
                detailTipe,
                syaratIpk,
                amanBeasiswa,
                m.hitungIPK(),
                m.hitungRataRataKehadiran(),
                m.getPresensi().isMemenuhiSyaratUjian(),
                m.getKlasterPerforma(),
                eval.hitungTingkatRisiko(),
                m.getStatusAkademik(),
                eval.getPeringatanDini().size()
        );
    }

    private StudentDetailResponse mapToDetail(Mahasiswa m) {
        StudentSummaryResponse s = mapToSummary(m);
        Presensi p = m.getPresensi();
        PresensiDto presensiDto = new PresensiDto(
                p.getTotalPertemuan(),
                p.getJumlahHadir(),
                p.getJumlahIzin(),
                p.getJumlahSakit(),
                p.getJumlahAlpa(),
                p.hitungPersentaseHadir(),
                p.isMemenuhiSyaratUjian(),
                p.getRingkasanPresensi()
        );

        List<RekapNilaiDto> rekapList = new ArrayList<>();
        for (RekapNilaiSemester rekap : m.getDaftarRekapNilai().values()) {
            List<KomponenNilaiDto> komponenDtos = rekap.getDaftarKomponen().stream()
                    .map(k -> new KomponenNilaiDto(
                            k.getTipeKomponen(),
                            k.getNamaKomponen(),
                            k.getBobotPersen(),
                            k.getNilaiMentah(),
                            k.hitungNilaiTertimbang(),
                            k.getDetailKomponen()
                    ))
                    .toList();
            MataKuliah mk = rekap.getMataKuliah();
            rekapList.add(new RekapNilaiDto(
                    mk.getKodeMK(),
                    mk.getNamaMK(),
                    mk.getSks(),
                    mk.getDosenPengampu(),
                    rekap.hitungNilaiAkhirNumerik(),
                    rekap.getNilaiHuruf(),
                    rekap.getNilaiMutuIndeks(),
                    komponenDtos
            ));
        }

        AnalisisNilaiAkademik analisisNilai = new AnalisisNilaiAkademik(m);
        AnalisisKehadiran analisisKehadiran = new AnalisisKehadiran(m);
        EarlyWarningEvaluator evaluator = new EarlyWarningEvaluator(m);

        double ipk = m.hitungIPK();
        List<TrenIpsPointDto> trenIps = List.of(
                new TrenIpsPointDto("Sem 1", AkademikHelper.bulatkanDuaDesimal(Math.max(1.5, Math.min(4.0, ipk - 0.15)))),
                new TrenIpsPointDto("Sem 2", AkademikHelper.bulatkanDuaDesimal(Math.max(1.5, Math.min(4.0, ipk - 0.08)))),
                new TrenIpsPointDto("Sem 3", AkademikHelper.bulatkanDuaDesimal(Math.max(1.5, Math.min(4.0, ipk + 0.05)))),
                new TrenIpsPointDto("Sem 4", AkademikHelper.bulatkanDuaDesimal(Math.max(1.5, Math.min(4.0, ipk - 0.03)))),
                new TrenIpsPointDto("Sem 5", ipk)
        );

        return new StudentDetailResponse(
                s.nim(), s.nama(), s.semester(), s.tipe(), s.detailTipe(),
                s.ipkMinimumSyarat(), s.beasiswaAman(), s.ipk(), s.persentaseHadir(),
                s.memenuhiSyaratUjian(), s.klasterPerforma(), s.tingkatRisiko(),
                s.statusAkademik(), s.jumlahPeringatan(),
                presensiDto,
                rekapList,
                new AnalisisNilaiDto(
                        analisisNilai.hitungStatistik(),
                        analisisNilai.analisisPerforma(),
                        analisisNilai.identifikasiMataKuliahKritis(),
                        analisisNilai.generateRingkasan()
                ),
                new AnalisisKehadiranDto(
                        analisisKehadiran.hitungStatistik(),
                        analisisKehadiran.analisisPerforma(),
                        analisisKehadiran.cekResikoKetidakhadiran(),
                        analisisKehadiran.generateRingkasan()
                ),
                new EarlyWarningDto(
                        evaluator.evaluasiKelulusan(),
                        evaluator.hitungTingkatRisiko(),
                        evaluator.getPeringatanDini(),
                        evaluator.rekomendasiTindakan()
                ),
                trenIps
        );
    }

    private MataKuliahResponse mapMataKuliah(MataKuliah mk) {
        List<Double> nilaiPeserta = new ArrayList<>();
        Map<String, Integer> dist = new LinkedHashMap<>();
        for (String h : List.of("A", "AB", "B", "BC", "C", "D", "E")) {
            dist.put(h, 0);
        }

        for (Mahasiswa m : system.getKatalogMahasiswa()) {
            RekapNilaiSemester rekap = m.getDaftarRekapNilai().get(mk.getKodeMK());
            if (rekap != null) {
                nilaiPeserta.add(rekap.hitungNilaiAkhirNumerik());
                String h = rekap.getNilaiHuruf();
                dist.put(h, dist.getOrDefault(h, 0) + 1);
            }
        }

        return new MataKuliahResponse(
                mk.getKodeMK(),
                mk.getNamaMK(),
                mk.getSks(),
                mk.getDosenPengampu(),
                nilaiPeserta.size(),
                AkademikHelper.bulatkanDuaDesimal(AkademikHelper.hitungRataRata(nilaiPeserta)),
                dist
        );
    }

    private static int prioritasRisiko(String risk) {
        return switch (risk) {
            case "CRITICAL" -> 4;
            case "HIGH" -> 3;
            case "MEDIUM" -> 2;
            default -> 1;
        };
    }

    private void muatDataAwal() {
        Mahasiswa.resetCounterUntukTesting();

        MataKuliah pbo = new MataKuliah("DS301", "Pemrograman Berorientasi Objek", 4, "Dr. Rendra Pratama");
        MataKuliah stat = new MataKuliah("DS302", "Statistika Inferensial", 3, "Dr. Sari Wijaya");
        MataKuliah ml = new MataKuliah("DS303", "Dasar Sains Data & Pemodelan", 3, "Ir. Hendra Kusuma");
        MataKuliah db = new MataKuliah("DS304", "Basis Data Analitik", 3, "Nadia Larasati, M.T.");

        system.registrasiMataKuliah(pbo);
        system.registrasiMataKuliah(stat);
        system.registrasiMataKuliah(ml);
        system.registrasiMataKuliah(db);

        // 1. Mahasiswa Beasiswa — High Achiever (LOW RISK)
        Mahasiswa m1 = new MahasiswaBeasiswa(
                "103052400009", "Muhammad Ammar Ridho", 5, "Beasiswa Unggulan Telkom", 3.25,
                new Presensi(14, 14, 0, 0, 0)
        );
        isiNilai(m1, pbo, 90, 5, 5, 88, 92, 90, 88);
        isiNilai(m1, stat, 86, 5, 5, 84, 88, 85, 86);
        isiNilai(m1, ml, 92, 5, 5, 90, 91, 92, 89);
        system.registrasiMahasiswa(m1);

        // 2. Mahasiswa Reguler — High Achiever (LOW RISK)
        Mahasiswa m2 = new MahasiswaReguler(
                "103052400012", "Khilfa Fasya Najla", 5, "SNBT",
                new Presensi(14, 13, 1, 0, 0)
        );
        isiNilai(m2, pbo, 88, 5, 5, 85, 87, 89, 86);
        isiNilai(m2, stat, 82, 5, 5, 80, 84, 83, 81);
        isiNilai(m2, db, 86, 4, 5, 84, 85, 88, 84);
        system.registrasiMahasiswa(m2);

        // 3. Mahasiswa Reguler — On-Track (MEDIUM RISK: presensi mendekati batas)
        Mahasiswa m3 = new MahasiswaReguler(
                "103052400001", "Muhammad Al Abrar", 5, "Mandiri Telkom",
                new Presensi(14, 11, 0, 0, 3)
        );
        isiNilai(m3, pbo, 76, 4, 5, 74, 78, 75, 72);
        isiNilai(m3, ml, 72, 4, 5, 70, 74, 72, 70);
        isiNilai(m3, db, 78, 5, 5, 76, 75, 79, 77);
        system.registrasiMahasiswa(m3);

        // 4. Mahasiswa Beasiswa — HIGH RISK (IPK di bawah kontrak beasiswa 3.25 & tugas kurang)
        Mahasiswa m4 = new MahasiswaBeasiswa(
                "103052400045", "Ruth Irene Caristha", 5, "Beasiswa KIP-Kuliah", 3.25,
                new Presensi(14, 11, 1, 0, 2)
        );
        isiNilai(m4, pbo, 68, 3, 5, 62, 70, 68, 65);
        isiNilai(m4, stat, 64, 2, 5, 58, 66, 62, 60);
        isiNilai(m4, ml, 70, 4, 5, 65, 68, 72, 68);
        system.registrasiMahasiswa(m4);

        // 5. Mahasiswa Reguler — CRITICAL RISK (Presensi < 75%, UTS < 50, Tugas terbengkalai)
        Mahasiswa m5 = new MahasiswaReguler(
                "103052430017", "Muhammad Dzaki", 5, "UTG Telkom",
                new Presensi(14, 9, 0, 1, 4)
        );
        isiNilai(m5, pbo, 55, 2, 5, 44, 52, 50, 48);
        isiNilai(m5, stat, 48, 2, 5, 42, 46, 52, 45);
        isiNilai(m5, db, 60, 3, 5, 48, 55, 58, 54);
        system.registrasiMahasiswa(m5);

        // 6. Mahasiswa Reguler — On-Track (LOW RISK)
        Mahasiswa m6 = new MahasiswaReguler(
                "103052400028", "Raka Aditya Nugraha", 5, "SNBP",
                new Presensi(14, 13, 0, 1, 0)
        );
        isiNilai(m6, pbo, 80, 5, 5, 76, 78, 82, 79);
        isiNilai(m6, stat, 74, 4, 5, 72, 76, 75, 73);
        isiNilai(m6, db, 82, 5, 5, 78, 80, 81, 80);
        system.registrasiMahasiswa(m6);
    }

    private void isiNilai(
            Mahasiswa m,
            MataKuliah mk,
            double nilaiTugas,
            int selesai,
            int totalTugas,
            double nilaiUts,
            double nilaiUas,
            double nilaiLap,
            double nilaiResp
    ) {
        RekapNilaiSemester rekap = new RekapNilaiSemester(mk);
        rekap.tambahKomponen(new NilaiTugas("Tugas Mingguan", 25.0, nilaiTugas, selesai, totalTugas));
        rekap.tambahKomponen(new NilaiPraktikum("Praktikum Laboratorium", 25.0, nilaiLap, nilaiResp));
        rekap.tambahKomponen(new NilaiUjian("Ujian Tengah Semester", 25.0, nilaiUts, "UTS"));
        rekap.tambahKomponen(new NilaiUjian("Ujian Akhir Semester", 25.0, nilaiUas, "UAS"));
        m.tambahRekapSemester(mk.getKodeMK(), rekap);
    }
}
