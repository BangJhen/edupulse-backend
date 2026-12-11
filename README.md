# EduPulse Analytics — Backend (Java 17 + Spring Boot 3)

Backend REST API dan inti logika **Pemrograman Berorientasi Objek (PBO)** untuk **EduPulse Analytics System** (*Student Performance Analytics*), Tugas Besar PBO Semester 5 — S1 Sains Data, Fakultas Informatika, Universitas Telkom Bandung (Kelompok 2).

---

## Prasyarat

- **Java Development Kit (JDK) 17 atau 21** (`java -version`).
- **Tidak perlu install Maven secara manual** — repositori ini sudah menyertakan **Maven Wrapper (`./mvnw` / `mvnw.cmd`)**.
- *(Opsional)* **Docker** jika ingin menjalankan dalam kontainer.

---

## Cara Menjalankan (Lokal)

### macOS / Linux
```bash
./mvnw spring-boot:run
```

### Windows (PowerShell / CMD)
```bat
mvnw.cmd spring-boot:run
```

Server akan berjalan di: **`http://localhost:8080`**  
Base path REST API: **`http://localhost:8080/api/v1`**

### Menjalankan Unit Test
```bash
./mvnw test
```

### Menjalankan dengan Docker
```bash
docker build -t edupulse-backend .
docker run -p 8080:8080 -e EDUPULSE_CORS_ALLOWED_ORIGINS=http://localhost:3000 edupulse-backend
```

---

## Struktur Modul (Arsitektur Modular)

```text
src/main/java/com/edupulse/
├── EduPulseApplication.java          # Entry point Spring Boot
├── domain/                           # PURE OOP (tanpa dependensi Spring)
│   ├── model/                        # Mahasiswa, MahasiswaReguler, MahasiswaBeasiswa, MataKuliah, Presensi, RekapNilaiSemester
│   ├── nilai/                        # KomponenNilai (abstract), NilaiTugas, NilaiUjian, NilaiPraktikum
│   ├── analisis/                     # AnalisisAkademik (abstract), AnalisisNilaiAkademik, AnalisisKehadiran
│   ├── evaluasi/                     # Evaluatable (interface), EarlyWarningEvaluator
│   ├── pelaporan/                    # Reportable (interface), VisualisasiData
│   ├── util/                         # AkademikHelper (konstanta & helper static)
│   └── system/                       # StudentPerformanceSystem (manajemen Collection Framework)
└── api/                              # REST API Adapter (Spring Boot Web)
    ├── config/CorsConfig.java        # Konfigurasi CORS untuk Frontend Next.js
    ├── controller/                   # DashboardController, MahasiswaController, MataKuliahController, ReportController
    ├── dto/ApiDtos.java              # Java Records untuk request/response JSON
    ├── exception/                    # GlobalExceptionHandler (RFC 9457 ProblemDetail)
    └── service/EduPulseService.java  # Orkestrasi Core OOP + data awal (seed)
```

---

## Pemetaan 7 Konsep Wajib OOP

| No | Konsep OOP | Implementasi di `com.edupulse.domain` |
|---|---|---|
| 1 | **Class & Object** | `Mahasiswa`, `MataKuliah`, `Presensi`, `RekapNilaiSemester`, `KomponenNilai`, `VisualisasiData`, `StudentPerformanceSystem` |
| 2 | **Encapsulation** | Seluruh atribut `private`/`protected` dengan validasi ketat di constructor/setter (rentang nilai `0–100`, bobot `0–100%`, SKS `1–6`, presensi valid) |
| 3 | **Class Relation** | *Composition* (`Mahasiswa` memiliki `Presensi` & `RekapNilaiSemester`), *Aggregation* (`StudentPerformanceSystem` mengelompokkan `MataKuliah` & `Mahasiswa`), *Dependency* (`VisualisasiData` memproses `List<Mahasiswa>`) |
| 4 | **Inheritance** | `Mahasiswa` → `MahasiswaReguler`, `MahasiswaBeasiswa`; `KomponenNilai` → `NilaiTugas`, `NilaiUjian`, `NilaiPraktikum` |
| 5 | **Abstract Class & Interface** | `abstract class AnalisisAkademik`, `abstract class KomponenNilai`, `interface Evaluatable`, `interface Reportable` |
| 6 | **Static Keyword** | `AkademikHelper.BATAS_MIN_KEHADIRAN`, `AkademikHelper.konversiNilaiKeHuruf()`, `AkademikHelper.hitungRataRata()`, counter `Mahasiswa.getTotalMahasiswa()` |
| 7 | **Collection Framework** | `List<Mahasiswa>`, `Map<String, MataKuliah>`, `Map<String, RekapNilaiSemester>`, `Set<String>` (kategori risiko & peringatan unik) |

---

## Daftar Endpoint REST API (`/api/v1`)

| Method | Endpoint | Deskripsi |
|---|---|---|
| `GET` | `/api/v1/dashboard` | Ringkasan KPI, distribusi klaster, tren IPK, distribusi huruf, dan daftar peringatan dini |
| `GET` | `/api/v1/mahasiswa?sortBy=ipk&risk=ALL` | Daftar mahasiswa (mendukung sorting `ipk`/`nim` dan filter risiko `LOW`/`MEDIUM`/`HIGH`/`CRITICAL`) |
| `GET` | `/api/v1/mahasiswa/{nim}` | Detail profil mahasiswa, presensi, komponen nilai, analisis akademik, dan evaluasi risiko |
| `POST` | `/api/v1/mahasiswa` | Registrasi mahasiswa baru (`REGULER` atau `BEASISWA`) |
| `PUT` | `/api/v1/mahasiswa/{nim}/presensi` | Perbarui data kehadiran (hadir, izin, sakit, alpa) |
| `POST` | `/api/v1/mahasiswa/{nim}/nilai` | Tambah komponen nilai polimorfis (`TUGAS`, `UJIAN`, `PRAKTIKUM`) |
| `GET` | `/api/v1/matakuliah` | Daftar mata kuliah beserta rata-rata nilai dan distribusi huruf |
| `POST` | `/api/v1/matakuliah` | Tambah mata kuliah baru ke katalog |
| `GET` | `/api/v1/reports/preview?format=txt\|csv` | Pratinjau laporan akademik |
| `GET` | `/api/v1/reports/export?format=txt\|csv` | Unduh file laporan `.txt` atau `.csv` |

---

## Konfigurasi Environment

Atur melalui `src/main/resources/application.properties` atau environment variable:
- `SERVER_PORT` (default: `8080`)
- `EDUPULSE_CORS_ALLOWED_ORIGINS` (default: `http://localhost:3000,http://127.0.0.1:3000`)

---

## Tim Pengembang (Kelompok 2)
1. **Muhammad Ammar Ridho** (`103052400009`) — Manajemen Entitas Mahasiswa & Akademik
2. **Khilfa Fasya Najla** (`103052400012`) — Kalkulasi Komponen Nilai & Evaluasi IPK/Presensi
3. **Muhammad Al Abrar** (`103052400001`) — Engine Analisis Akademik & Abstract Processing
4. **Ruth Irene Caristha Sihombing** (`103052400045`) — Prediksi Risiko Akademik & Rule-Based Evaluator
5. **Muhammad Dzaki** (`103052430017`) — Visualisasi Data, Pelaporan, & Interface Exporter
