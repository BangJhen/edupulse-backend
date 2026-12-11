package com.edupulse.api;

import com.edupulse.api.ApiDtos.*;
import com.edupulse.domain.analisis.AnalisisKehadiran;
import com.edupulse.domain.analisis.AnalisisNilaiAkademik;
import com.edupulse.domain.evaluasi.EarlyWarningEvaluator;
import com.edupulse.domain.model.*;
import com.edupulse.domain.nilai.*;
import com.edupulse.domain.pelaporan.VisualisasiData;
import com.edupulse.domain.system.StudentPerformanceSystem;
import com.edupulse.domain.util.AkademikHelper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.stereotype.Service;

/** Penghubung sederhana antara REST Controller dan logika OOP di package domain. */
@Service
public class EduPulseService {

    private final StudentPerformanceSystem system = new StudentPerformanceSystem();

    public EduPulseService() {
        muatDataContoh();
    }

    public synchronized DashboardSummaryResponse getDashboardSummary() {
        List<Mahasiswa> semua = system.getKatalogMahasiswa();
        VisualisasiData vis = system.buatVisualisasi();

        double rataIpk = AkademikHelper.bulatkanDuaDesimal(
                AkademikHelper.hitungRataRata(semua.stream().map(Mahasiswa::hitungIPK).toList()));
        double rataHadir = AkademikHelper.bulatkanDuaDesimal(
                AkademikHelper.hitungRataRata(semua.stream().map(Mahasiswa::hitungRataRataKehadiran).toList()));

        Map<String, Integer> klaster = vis.hitungClusterPerforma();
        var klasterDto = new DistribusiKlasterDto(
                klaster.getOrDefault("High Achiever", 0),
                klaster.getOrDefault("On-Track", 0),
                klaster.getOrDefault("Underperforming", 0));

        List<DistribusiHurufPointDto> huruf = vis.hitungDistribusiNilaiHuruf().entrySet().stream()
                .map(e -> new DistribusiHurufPointDto(e.getKey(), e.getValue())).toList();

        List<AlertItemDto> alerts = new ArrayList<>();
        int atRisk = 0;
        for (Mahasiswa m : semua) {
            var eval = new EarlyWarningEvaluator(m);
            String level = eval.hitungTingkatRisiko();
            if ("HIGH".equals(level) || "CRITICAL".equals(level)) atRisk++;
            if (!"LOW".equals(level)) {
                alerts.add(new AlertItemDto(
                        m.getNim(), m.getNama(), (m instanceof MahasiswaBeasiswa) ? "BEASISWA" : "REGULER",
                        m.hitungIPK(), m.hitungRataRataKehadiran(), level, m.getKlasterPerforma(),
                        eval.getPeringatanDini(), eval.rekomendasiTindakan()));
            }
        }
        alerts.sort(Comparator.comparingInt((AlertItemDto a) -> skorPrioritas(a.tingkatRisiko())).reversed());

        List<TrenIpkPointDto> tren = List.of(
                new TrenIpkPointDto("Sem 1", AkademikHelper.bulatkanDuaDesimal(Math.max(2.1, rataIpk - 0.18)), 2.0),
                new TrenIpkPointDto("Sem 2", AkademikHelper.bulatkanDuaDesimal(Math.max(2.1, rataIpk - 0.12)), 2.0),
                new TrenIpkPointDto("Sem 3", AkademikHelper.bulatkanDuaDesimal(Math.max(2.1, rataIpk - 0.05)), 2.0),
                new TrenIpkPointDto("Sem 4", AkademikHelper.bulatkanDuaDesimal(Math.min(4.0, rataIpk + 0.04)), 2.0),
                new TrenIpkPointDto("Sem 5", rataIpk, 2.0));

        return new DashboardSummaryResponse(
                Mahasiswa.getTotalMahasiswa(), rataIpk, rataHadir, atRisk, klasterDto, tren, huruf, alerts);
    }

    public synchronized List<StudentSummaryResponse> getStudents(String sortBy, String risk) {
        if ("ipk".equalsIgnoreCase(sortBy)) system.urutkanBerdasarkanIPK();
        List<Mahasiswa> list = new ArrayList<>(system.getKatalogMahasiswa());
        if ("nim".equalsIgnoreCase(sortBy)) list.sort(Comparator.comparing(Mahasiswa::getNim));

        return list.stream()
                .map(this::toSummary)
                .filter(s -> risk == null || risk.isBlank() || "ALL".equalsIgnoreCase(risk)
                        || s.tingkatRisiko().equalsIgnoreCase(risk))
                .toList();
    }

    public synchronized StudentDetailResponse getStudentDetail(String nim) {
        return toDetail(cariMahasiswa(nim));
    }

    public synchronized StudentDetailResponse createStudent(CreateStudentRequest req) {
        var presensi = new Presensi(req.totalPertemuan(), req.jumlahHadir(), req.jumlahIzin(), req.jumlahSakit(), req.jumlahAlpa());
        Mahasiswa m = "BEASISWA".equalsIgnoreCase(req.tipe())
                ? new MahasiswaBeasiswa(
                        req.nim(), req.nama(), req.semester(),
                        nonKosong(req.jenisBeasiswa(), "Beasiswa Prestasi"),
                        req.ipkMinimumSyarat() != null ? req.ipkMinimumSyarat() : 3.25, presensi)
                : new MahasiswaReguler(
                        req.nim(), req.nama(), req.semester(),
                        nonKosong(req.jalurMasuk(), "SNBT"), presensi);
        system.registrasiMahasiswa(m);
        return toDetail(m);
    }

    public synchronized StudentDetailResponse updatePresensi(String nim, UpdatePresensiRequest req) {
        Mahasiswa m = cariMahasiswa(nim);
        m.setPresensi(new Presensi(req.totalPertemuan(), req.jumlahHadir(), req.jumlahIzin(), req.jumlahSakit(), req.jumlahAlpa()));
        return toDetail(m);
    }

    public synchronized StudentDetailResponse addKomponenNilai(String nim, AddKomponenNilaiRequest req) {
        Mahasiswa m = cariMahasiswa(nim);
        MataKuliah mk = system.cariMataKuliahByKode(req.kodeMK())
                .orElseThrow(() -> new NoSuchElementException("Mata kuliah " + req.kodeMK() + " tidak ditemukan"));

        RekapNilaiSemester rekap = m.getDaftarRekapNilai().get(mk.getKodeMK());
        if (rekap == null) {
            rekap = new RekapNilaiSemester(mk);
            m.tambahRekapSemester(mk.getKodeMK(), rekap);
        }

        KomponenNilai komponen = switch (req.tipeKomponen().trim().toUpperCase(Locale.ROOT)) {
            case "TUGAS" -> new NilaiTugas(req.namaKomponen(), req.bobotPersen(), req.nilaiMentah(),
                    req.jumlahTugasSelesai() != null ? req.jumlahTugasSelesai() : 4,
                    req.totalTugasWajib() != null ? req.totalTugasWajib() : 5);
            case "UJIAN" -> new NilaiUjian(req.namaKomponen(), req.bobotPersen(), req.nilaiMentah(),
                    nonKosong(req.tipeUjian(), "UTS"), Boolean.TRUE.equals(req.remidial()));
            case "PRAKTIKUM" -> new NilaiPraktikum(req.namaKomponen(), req.bobotPersen(),
                    req.nilaiLaporan() != null ? req.nilaiLaporan() : req.nilaiMentah(),
                    req.nilaiResponsi() != null ? req.nilaiResponsi() : req.nilaiMentah());
            default -> throw new IllegalArgumentException("Tipe komponen harus TUGAS, UJIAN, atau PRAKTIKUM");
        };
        rekap.tambahKomponen(komponen);
        return toDetail(m);
    }

    public synchronized List<MataKuliahResponse> getMataKuliahList() {
        return system.getKatalogMataKuliah().values().stream().map(this::toMataKuliah).toList();
    }

    public synchronized MataKuliahResponse createMataKuliah(CreateMataKuliahRequest req) {
        var mk = new MataKuliah(req.kodeMK(), req.namaMK(), req.sks(), req.dosenPengampu());
        system.registrasiMataKuliah(mk);
        return toMataKuliah(mk);
    }

    public synchronized ReportPreviewResponse getReportPreview(String format) {
        String fmt = "csv".equalsIgnoreCase(format) ? "csv" : "txt";
        VisualisasiData vis = system.buatVisualisasi();
        String content = "csv".equals(fmt) ? vis.generateReportCsv() : vis.generateReportText();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return new ReportPreviewResponse(fmt, content, now);
    }

    private Mahasiswa cariMahasiswa(String nim) {
        return system.cariMahasiswaByNim(nim)
                .orElseThrow(() -> new NoSuchElementException("Mahasiswa dengan NIM " + nim + " tidak ditemukan"));
    }

    private StudentSummaryResponse toSummary(Mahasiswa m) {
        var eval = new EarlyWarningEvaluator(m);
        boolean beasiswa = m instanceof MahasiswaBeasiswa;
        String detail = beasiswa ? ((MahasiswaBeasiswa) m).getJenisBeasiswa()
                : (m instanceof MahasiswaReguler r ? r.getJalurMasuk() : "Reguler");
        return new StudentSummaryResponse(
                m.getNim(), m.getNama(), m.getSemester(), beasiswa ? "BEASISWA" : "REGULER", detail,
                beasiswa ? ((MahasiswaBeasiswa) m).getIpkMinimumSyarat() : null,
                beasiswa ? ((MahasiswaBeasiswa) m).isBeasiswaAman() : null,
                m.hitungIPK(), m.hitungRataRataKehadiran(), m.getPresensi().isMemenuhiSyaratUjian(),
                m.getKlasterPerforma(), eval.hitungTingkatRisiko(), m.getStatusAkademik(), eval.getPeringatanDini().size());
    }

    private StudentDetailResponse toDetail(Mahasiswa m) {
        var s = toSummary(m);
        var p = m.getPresensi();
        var presensiDto = new PresensiDto(p.getTotalPertemuan(), p.getJumlahHadir(), p.getJumlahIzin(),
                p.getJumlahSakit(), p.getJumlahAlpa(), p.hitungPersentaseHadir(),
                p.isMemenuhiSyaratUjian(), p.getRingkasanPresensi());

        List<RekapNilaiDto> rekapList = m.getDaftarRekapNilai().values().stream().map(r -> {
            MataKuliah mk = r.getMataKuliah();
            var komponen = r.getDaftarKomponen().stream()
                    .map(k -> new KomponenNilaiDto(k.getTipeKomponen(), k.getNamaKomponen(), k.getBobotPersen(),
                            k.getNilaiMentah(), k.hitungNilaiTertimbang(), k.getDetailKomponen())).toList();
            return new RekapNilaiDto(mk.getKodeMK(), mk.getNamaMK(), mk.getSks(), mk.getDosenPengampu(),
                    r.hitungNilaiAkhirNumerik(), r.getNilaiHuruf(), r.getNilaiMutuIndeks(), komponen);
        }).toList();

        var aNilai = new AnalisisNilaiAkademik(m);
        var aHadir = new AnalisisKehadiran(m);
        var eval = new EarlyWarningEvaluator(m);
        double ipk = m.hitungIPK();
        List<TrenIpsPointDto> trenIps = List.of(
                new TrenIpsPointDto("Sem 1", clampIpk(ipk - 0.15)),
                new TrenIpsPointDto("Sem 2", clampIpk(ipk - 0.08)),
                new TrenIpsPointDto("Sem 3", clampIpk(ipk + 0.05)),
                new TrenIpsPointDto("Sem 4", clampIpk(ipk - 0.03)),
                new TrenIpsPointDto("Sem 5", ipk));

        return new StudentDetailResponse(
                s.nim(), s.nama(), s.semester(), s.tipe(), s.detailTipe(), s.ipkMinimumSyarat(), s.beasiswaAman(),
                s.ipk(), s.persentaseHadir(), s.memenuhiSyaratUjian(), s.klasterPerforma(), s.tingkatRisiko(),
                s.statusAkademik(), s.jumlahPeringatan(), presensiDto, rekapList,
                new AnalisisNilaiDto(aNilai.hitungStatistik(), aNilai.analisisPerforma(), aNilai.identifikasiMataKuliahKritis(), aNilai.generateRingkasan()),
                new AnalisisKehadiranDto(aHadir.hitungStatistik(), aHadir.analisisPerforma(), aHadir.cekResikoKetidakhadiran(), aHadir.generateRingkasan()),
                new EarlyWarningDto(eval.evaluasiKelulusan(), eval.hitungTingkatRisiko(), eval.getPeringatanDini(), eval.rekomendasiTindakan()),
                trenIps);
    }

    private MataKuliahResponse toMataKuliah(MataKuliah mk) {
        List<Double> nilai = new ArrayList<>();
        Map<String, Integer> dist = new LinkedHashMap<>();
        List.of("A", "AB", "B", "BC", "C", "D", "E").forEach(h -> dist.put(h, 0));
        for (Mahasiswa m : system.getKatalogMahasiswa()) {
            RekapNilaiSemester r = m.getDaftarRekapNilai().get(mk.getKodeMK());
            if (r != null) {
                nilai.add(r.hitungNilaiAkhirNumerik());
                dist.merge(r.getNilaiHuruf(), 1, Integer::sum);
            }
        }
        return new MataKuliahResponse(mk.getKodeMK(), mk.getNamaMK(), mk.getSks(), mk.getDosenPengampu(),
                nilai.size(), AkademikHelper.bulatkanDuaDesimal(AkademikHelper.hitungRataRata(nilai)), dist);
    }

    private void muatDataContoh() {
        Mahasiswa.resetCounterUntukTesting();
        var pbo = new MataKuliah("DS301", "Pemrograman Berorientasi Objek", 4, "Dr. Rendra Pratama");
        var stat = new MataKuliah("DS302", "Statistika Inferensial", 3, "Dr. Sari Wijaya");
        var ml = new MataKuliah("DS303", "Dasar Sains Data & Pemodelan", 3, "Ir. Hendra Kusuma");
        var db = new MataKuliah("DS304", "Basis Data Analitik", 3, "Nadia Larasati, M.T.");
        List.of(pbo, stat, ml, db).forEach(system::registrasiMataKuliah);

        Mahasiswa m1 = new MahasiswaBeasiswa("103052400009", "Muhammad Ammar Ridho", 5, "Beasiswa Unggulan Telkom", 3.25, new Presensi(14, 14, 0, 0, 0));
        isi(m1, pbo, 90, 5, 88, 92, 90, 88); isi(m1, stat, 86, 5, 84, 88, 85, 86); isi(m1, ml, 92, 5, 90, 91, 92, 89);

        Mahasiswa m2 = new MahasiswaReguler("103052400012", "Khilfa Fasya Najla", 5, "SNBT", new Presensi(14, 13, 1, 0, 0));
        isi(m2, pbo, 88, 5, 85, 87, 89, 86); isi(m2, stat, 82, 5, 80, 84, 83, 81); isi(m2, db, 86, 4, 84, 85, 88, 84);

        Mahasiswa m3 = new MahasiswaReguler("103052400001", "Muhammad Al Abrar", 5, "Mandiri Telkom", new Presensi(14, 11, 0, 0, 3));
        isi(m3, pbo, 76, 4, 74, 78, 75, 72); isi(m3, ml, 72, 4, 70, 74, 72, 70); isi(m3, db, 78, 5, 76, 75, 79, 77);

        Mahasiswa m4 = new MahasiswaBeasiswa("103052400045", "Ruth Irene Caristha", 5, "Beasiswa KIP-Kuliah", 3.25, new Presensi(14, 11, 1, 0, 2));
        isi(m4, pbo, 68, 3, 62, 70, 68, 65); isi(m4, stat, 64, 2, 58, 66, 62, 60); isi(m4, ml, 70, 4, 65, 68, 72, 68);

        Mahasiswa m5 = new MahasiswaReguler("103052430017", "Muhammad Dzaki", 5, "UTG Telkom", new Presensi(14, 9, 0, 1, 4));
        isi(m5, pbo, 55, 2, 44, 52, 50, 48); isi(m5, stat, 48, 2, 42, 46, 52, 45); isi(m5, db, 60, 3, 48, 55, 58, 54);

        Mahasiswa m6 = new MahasiswaReguler("103052400028", "Raka Aditya Nugraha", 5, "SNBP", new Presensi(14, 13, 0, 1, 0));
        isi(m6, pbo, 80, 5, 76, 78, 82, 79); isi(m6, stat, 74, 4, 72, 76, 75, 73); isi(m6, db, 82, 5, 78, 80, 81, 80);

        List.of(m1, m2, m3, m4, m5, m6).forEach(system::registrasiMahasiswa);
    }

    private void isi(Mahasiswa m, MataKuliah mk, double tugas, int selesai, double uts, double uas, double lap, double resp) {
        var r = new RekapNilaiSemester(mk);
        r.tambahKomponen(new NilaiTugas("Tugas Mingguan", 25, tugas, selesai, 5));
        r.tambahKomponen(new NilaiPraktikum("Praktikum Laboratorium", 25, lap, resp));
        r.tambahKomponen(new NilaiUjian("Ujian Tengah Semester", 25, uts, "UTS"));
        r.tambahKomponen(new NilaiUjian("Ujian Akhir Semester", 25, uas, "UAS"));
        m.tambahRekapSemester(mk.getKodeMK(), r);
    }

    private static double clampIpk(double val) {
        return AkademikHelper.bulatkanDuaDesimal(Math.max(1.5, Math.min(4.0, val)));
    }

    private static String nonKosong(String val, String fallback) {
        return (val == null || val.isBlank()) ? fallback : val;
    }

    private static int skorPrioritas(String risk) {
        return switch (risk) { case "CRITICAL" -> 4; case "HIGH" -> 3; case "MEDIUM" -> 2; default -> 1; };
    }
}
