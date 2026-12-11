package com.edupulse.domain.pelaporan;

import com.edupulse.domain.evaluasi.EarlyWarningEvaluator;
import com.edupulse.domain.model.Mahasiswa;
import com.edupulse.domain.model.MahasiswaBeasiswa;
import com.edupulse.domain.model.RekapNilaiSemester;
import com.edupulse.domain.util.AkademikHelper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kelas VisualisasiData (implements Reportable, Dependency terhadap Mahasiswa & AkademikHelper).
 * Menghasilkan ringkasan klaster, distribusi nilai, Academic Health Sheet (.txt), dan ekspor .csv.
 * PIC Modul: Muhammad Dzaki (103052430017)
 */
public class VisualisasiData implements Reportable {

    private final List<Mahasiswa> daftarMahasiswa;

    public VisualisasiData(List<Mahasiswa> daftarMahasiswa) {
        this.daftarMahasiswa = daftarMahasiswa;
    }

    public Map<String, Integer> hitungDistribusiNilaiHuruf() {
        Map<String, Integer> dist = new LinkedHashMap<>();
        for (String h : List.of("A", "AB", "B", "BC", "C", "D", "E")) {
            dist.put(h, 0);
        }
        for (Mahasiswa m : daftarMahasiswa) {
            for (RekapNilaiSemester rekap : m.getDaftarRekapNilai().values()) {
                String huruf = rekap.getNilaiHuruf();
                dist.put(huruf, dist.getOrDefault(huruf, 0) + 1);
            }
        }
        return dist;
    }

    public Map<String, Integer> hitungClusterPerforma() {
        Map<String, Integer> cluster = new LinkedHashMap<>();
        cluster.put("High Achiever", 0);
        cluster.put("On-Track", 0);
        cluster.put("Underperforming", 0);
        for (Mahasiswa m : daftarMahasiswa) {
            String key = m.getKlasterPerforma();
            cluster.put(key, cluster.getOrDefault(key, 0) + 1);
        }
        return cluster;
    }

    public String generateReportText() {
        StringBuilder sb = new StringBuilder();
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        sb.append("=========================================================================\n");
        sb.append("             EDUPULSE: STUDENT ACADEMIC HEALTH SHEET REPORT              \n");
        sb.append("          Program Studi S1 Sains Data — Telkom University Bandung        \n");
        sb.append("=========================================================================\n");
        sb.append("Waktu Cetak      : ").append(waktu).append("\n");
        sb.append("Total Mahasiswa  : ").append(daftarMahasiswa.size()).append("\n");

        Map<String, Integer> cluster = hitungClusterPerforma();
        sb.append(String.format(
                "Cluster Performa : High Achiever=%d | On-Track=%d | Underperforming=%d%n",
                cluster.get("High Achiever"),
                cluster.get("On-Track"),
                cluster.get("Underperforming")
        ));
        sb.append("-------------------------------------------------------------------------\n");
        sb.append(String.format(
                "%-14s %-26s %-10s %-6s %-8s %-10s%n",
                "NIM", "NAMA MAHASISWA", "KATEGORI", "IPK", "HADIR", "RISIKO"
        ));
        sb.append("-------------------------------------------------------------------------\n");

        for (Mahasiswa m : daftarMahasiswa) {
            EarlyWarningEvaluator eval = new EarlyWarningEvaluator(m);
            String kategori = (m instanceof MahasiswaBeasiswa) ? "Beasiswa" : "Reguler";
            sb.append(String.format(
                    "%-14s %-26s %-10s %-6s %-8s %-10s%n",
                    m.getNim(),
                    potong(m.getNama(), 25),
                    kategori,
                    AkademikHelper.formatDuaDesimal(m.hitungIPK()),
                    AkademikHelper.formatDuaDesimal(m.hitungRataRataKehadiran()) + "%",
                    eval.hitungTingkatRisiko()
            ));
            if (!eval.getPeringatanDini().isEmpty()) {
                for (String warning : eval.getPeringatanDini()) {
                    sb.append("    [!] ").append(warning).append("\n");
                }
            }
        }
        sb.append("=========================================================================\n");
        return sb.toString();
    }

    public String generateReportCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("NIM,Nama,Semester,Kategori,IPK,PresensiPersen,Klaster,TingkatRisiko,JumlahPeringatan\n");
        for (Mahasiswa m : daftarMahasiswa) {
            EarlyWarningEvaluator eval = new EarlyWarningEvaluator(m);
            String kategori = (m instanceof MahasiswaBeasiswa) ? "BEASISWA" : "REGULER";
            sb.append(String.format(
                    "%s,\"%s\",%d,%s,%s,%s,%s,%s,%d%n",
                    m.getNim(),
                    m.getNama().replace("\"", "'"),
                    m.getSemester(),
                    kategori,
                    AkademikHelper.formatDuaDesimal(m.hitungIPK()),
                    AkademikHelper.formatDuaDesimal(m.hitungRataRataKehadiran()),
                    m.getKlasterPerforma(),
                    eval.hitungTingkatRisiko(),
                    eval.getPeringatanDini().size()
            ));
        }
        return sb.toString();
    }

    @Override
    public void cetakLaporan() {
        System.out.println(generateReportText());
    }

    @Override
    public boolean exportData(String format) {
        String ext = "csv".equalsIgnoreCase(format) ? "csv" : "txt";
        String content = "csv".equals(ext) ? generateReportCsv() : generateReportText();
        Path outputPath = Path.of("edupulse_report." + ext);
        try {
            Files.writeString(outputPath, content, StandardCharsets.UTF_8);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private static String potong(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 1) + "…";
    }
}
