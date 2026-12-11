package com.edupulse.domain.system;

import com.edupulse.domain.evaluasi.EarlyWarningEvaluator;
import com.edupulse.domain.model.Mahasiswa;
import com.edupulse.domain.model.MataKuliah;
import com.edupulse.domain.pelaporan.VisualisasiData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Orchestrator utama sistem menggunakan Java Collection Framework:
 * - List<Mahasiswa> (ArrayList) dengan Collections.sort() berbasis Comparable
 * - Map<String, MataKuliah> (LinkedHashMap) untuk lookup O(1)
 * - Static variable totalSesiSistem
 * PIC Modul: Muhammad Dzaki (103052430017)
 */
public class StudentPerformanceSystem {

    public static int totalSesiSistem = 0;

    private final List<Mahasiswa> katalogMahasiswa;
    private final Map<String, MataKuliah> katalogMataKuliah;

    public StudentPerformanceSystem() {
        this.katalogMahasiswa = new ArrayList<>();
        this.katalogMataKuliah = new LinkedHashMap<>();
        totalSesiSistem++;
    }

    public void registrasiMahasiswa(Mahasiswa mahasiswa) {
        if (mahasiswa == null) {
            throw new IllegalArgumentException("Objek mahasiswa tidak boleh null.");
        }
        if (cariMahasiswaByNim(mahasiswa.getNim()).isPresent()) {
            throw new IllegalArgumentException("Mahasiswa dengan NIM " + mahasiswa.getNim() + " sudah terdaftar.");
        }
        katalogMahasiswa.add(mahasiswa);
    }

    public void registrasiMataKuliah(MataKuliah mataKuliah) {
        if (mataKuliah == null) {
            throw new IllegalArgumentException("Objek mata kuliah tidak boleh null.");
        }
        String kode = mataKuliah.getKodeMK();
        if (katalogMataKuliah.containsKey(kode)) {
            throw new IllegalArgumentException("Mata kuliah dengan kode " + kode + " sudah terdaftar.");
        }
        katalogMataKuliah.put(kode, mataKuliah);
    }

    public Optional<Mahasiswa> cariMahasiswaByNim(String nim) {
        if (nim == null) return Optional.empty();
        return katalogMahasiswa.stream()
                .filter(m -> m.getNim().equalsIgnoreCase(nim.trim()))
                .findFirst();
    }

    public Optional<MataKuliah> cariMataKuliahByKode(String kodeMK) {
        if (kodeMK == null) return Optional.empty();
        return Optional.ofNullable(katalogMataKuliah.get(kodeMK.trim().toUpperCase()));
    }

    public List<Mahasiswa> getKatalogMahasiswa() {
        return Collections.unmodifiableList(katalogMahasiswa);
    }

    public Map<String, MataKuliah> getKatalogMataKuliah() {
        return Collections.unmodifiableMap(katalogMataKuliah);
    }

    public void urutkanBerdasarkanIPK() {
        Collections.sort(katalogMahasiswa);
    }

    public List<Mahasiswa> filterMahasiswaKritis() {
        List<Mahasiswa> kritis = new ArrayList<>();
        for (Mahasiswa m : katalogMahasiswa) {
            EarlyWarningEvaluator eval = new EarlyWarningEvaluator(m);
            String level = eval.hitungTingkatRisiko();
            if ("HIGH".equals(level) || "CRITICAL".equals(level)) {
                kritis.add(m);
            }
        }
        return kritis;
    }

    public VisualisasiData buatVisualisasi() {
        return new VisualisasiData(getKatalogMahasiswa());
    }
}
