# EduPulse Backend (Otak & Perhitungan Java)

Proyek ini adalah **Backend** untuk aplikasi **EduPulse Analytics** (Tugas Besar PBO Kelompok 2, S1 Sains Data, Universitas Telkom Bandung).

---

## 1. Penjelasan Sederhana (Untuk Orang Awam)

Bayangkan aplikasi kita seperti sebuah **restoran**:
- **Frontend (`edupulse-frontend`)** adalah **Ruang Makan & Buku Menu** — yang dilihat dan diklik oleh pengguna di browser.
- **Backend (`edupulse-backend`, proyek ini)** adalah **Dapur** — tempat semua data mahasiswa disimpan dan semua hitungan dilakukan (menghitung IPK, persentase hadir, mengelompokkan performa, dan mendeteksi risiko).
- **REST API** adalah **Pelayan** — yang mengantar permintaan dari browser ke dapur Java, lalu membawa hasil hitungannya kembali ke layar.

Jadi, proyek ini **tidak punya tampilan halaman web sendiri**. Tugasnya adalah menghitung dengan benar menggunakan **Java OOP**, lalu mengirim hasilnya ke Frontend.

---

## 2. Cara Menjalankan (Cukup 2 Langkah)

Pastikan di laptop sudah terpasang **Java 17 atau Java 21** (cek dengan mengetik `java -version` di Terminal). Kamu **tidak perlu install Maven** karena sudah disediakan langsung di folder ini.

1. Buka Terminal / Command Prompt di dalam folder `edupulse-backend`.
2. Jalankan perintah berikut:
   - **Di Mac / Linux**:
     ```bash
     ./mvnw spring-boot:run
     ```
   - **Di Windows**:
     ```bat
     mvnw.cmd spring-boot:run
     ```
3. Tunggu sampai muncul tulisan `Started EduPulseApplication` dan `Tomcat started on port 8080`. Biarkan terminal ini tetap menyala selama kamu membuka website Frontend.

### Cara Mengecek Apakah Kode Aman (Tes Otomatis)
```bash
./mvnw test
```
Jika muncul tulisan **`BUILD SUCCESS`**, berarti seluruh rumus OOP dan layanan berjalan normal.

### Cara Menjalankan via Docker (Opsional)
```bash
docker build -t edupulse-backend .
docker run -p 8080:8080 edupulse-backend
```

---

## 3. Peta Folder & Penjelasan Setiap File

Semua kode Java ada di dalam folder `src/main/java/com/edupulse/`. Hanya terbagi menjadi **2 bagian besar**:

### Bagian A: `domain/` — Logika Inti PBO (Sesuai 100% Class Diagram)
Bagian ini adalah kode Java murni yang dinilai untuk mata kuliah PBO:

| Folder | Nama File | Fungsi (Bahasa Sederhana) | PIC Kelompok 2 |
| :--- | :--- | :--- | :--- |
| `domain/model/` | `Mahasiswa.java` | Data utama mahasiswa (NIM, nama, semester, presensi, nilai) dan rumus hitung IPK | Muhammad Ammar Ridho |
| `domain/model/` | `MahasiswaReguler.java` | Turunan mahasiswa jalur reguler (SNBT, SNBP, Mandiri) | Muhammad Ammar Ridho |
| `domain/model/` | `MahasiswaBeasiswa.java` | Turunan mahasiswa penerima beasiswa + pengecekan syarat IPK minimal | Muhammad Ammar Ridho |
| `domain/model/` | `MataKuliah.java` | Data mata kuliah (kode, nama, jumlah SKS, nama dosen) | Muhammad Ammar Ridho |
| `domain/model/` | `Presensi.java` | Catatan hadir, izin, sakit, alpa + cek syarat minimal hadir 75 persen | Khilfa Fasya Najla |
| `domain/model/` | `RekapNilaiSemester.java` | Menggabungkan seluruh komponen nilai dalam 1 mata kuliah menjadi nilai huruf (A sampai E) | Khilfa Fasya Najla |
| `domain/nilai/` | `KomponenNilai.java` | Cetakan dasar (abstract) untuk semua jenis penilaian | Khilfa Fasya Najla |
| `domain/nilai/` | `NilaiTugas.java` | Menghitung bobot nilai tugas beserta persentase tugas selesai | Khilfa Fasya Najla |
| `domain/nilai/` | `NilaiUjian.java` | Menghitung bobot nilai UTS / UAS beserta status remidial | Khilfa Fasya Najla |
| `domain/nilai/` | `NilaiPraktikum.java` | Menghitung nilai praktikum gabungan laporan (60%) dan responsi (40%) | Khilfa Fasya Najla |
| `domain/analisis/` | `AnalisisAkademik.java` | Cetakan dasar (abstract) untuk semua fitur analisis | Muhammad Al Abrar |
| `domain/analisis/` | `AnalisisNilaiAkademik.java` | Menganalisis rata-rata nilai dan mencari mata kuliah dengan nilai rendah | Muhammad Al Abrar |
| `domain/analisis/` | `AnalisisKehadiran.java` | Menganalisis tingkat kehadiran dan risiko absensi mahasiswa | Muhammad Al Abrar |
| `domain/evaluasi/` | `Evaluatable.java` | Kontrak (interface) untuk kelas pengecek kelulusan dan risiko | Ruth Irene Caristha |
| `domain/evaluasi/` | `EarlyWarningEvaluator.java` | Mesin deteksi dini: memisahkan peringatan Urgen (presensi/IPK/beasiswa) dan Perhatian (tugas/UTS) | Ruth Irene Caristha |
| `domain/pelaporan/` | `Reportable.java` | Kontrak (interface) untuk kelas pembuat laporan | Muhammad Dzaki |
| `domain/pelaporan/` | `VisualisasiData.java` | Mengelompokkan performa (Unggul/Stabil/Rentan), distribusi huruf, dan ekspor laporan TXT/CSV | Muhammad Dzaki |
| `domain/util/` | `AkademikHelper.java` | Kumpulan rumus bantu statis (rata-rata, konversi angka ke huruf A/AB/B/BC/C/D/E) | Bersama |
| `domain/system/` | `StudentPerformanceSystem.java` | Pusat penyimpanan daftar mahasiswa (`List`) dan katalog mata kuliah (`Map`) | Bersama |

### Bagian B: `api/` — Jembatan ke Website Frontend
Bagian ini hanya bertugas menerima klik dari browser dan mengirim jawaban data JSON:

- `api/controller/` — Pintu masuk permintaan dari website (`DashboardController`, `MahasiswaController`, `MataKuliahController`, `ReportController`).
- `api/service/EduPulseService.java` — Penghubung yang memanggil kelas-kelas di `domain/` sekaligus mengisi 6 data mahasiswa contoh saat server baru menyala.
- `api/dto/ApiDtos.java` — Format paket data JSON yang dikirim ke Frontend.
- `api/config/CorsConfig.java` — Izin agar browser di `http://localhost:3000` boleh mengambil data dari `http://localhost:8080`.
- `api/exception/` — Penangan pesan error yang rapi jika input pengguna tidak valid atau NIM tidak ditemukan.

---

## 4. Alur Kerja Saat Aplikasi Dipakai

1. Pengguna membuka `http://localhost:3000` di browser.
2. Frontend mengirim permintaan ke `http://localhost:8080/api/v1/dashboard`.
3. `DashboardController` menerima permintaan lalu meneruskannya ke `EduPulseService`.
4. `EduPulseService` memanggil `StudentPerformanceSystem`, `VisualisasiData`, dan `EarlyWarningEvaluator` di folder `domain/`.
5. Hasil perhitungan (IPK, presensi, klaster, peringatan dini) dikemas menjadi JSON dan dikirim balik ke Frontend untuk ditampilkan dalam grafik dan tabel.

---

## 5. Ringkasan 7 Konsep Wajib PBO (Bekal Presentasi)

| No | Konsep PBO | Lokasi di Kode |
| :--- | :--- | :--- |
| 1 | **Class dan Object** | Semua 19 file di folder `domain/` |
| 2 | **Encapsulation** | Semua atribut memakai `private`/`protected` dan divalidasi (contoh: nilai harus `0` sampai `100`) |
| 3 | **Class Relation** | Composition (`Mahasiswa` memiliki `Presensi` & `RekapNilaiSemester`), Aggregation (`StudentPerformanceSystem` menampung `Mahasiswa` & `MataKuliah`), Dependency (`VisualisasiData` memakai `AkademikHelper`) |
| 4 | **Inheritance** | `Mahasiswa` → `MahasiswaReguler`, `MahasiswaBeasiswa`; `KomponenNilai` → `NilaiTugas`, `NilaiUjian`, `NilaiPraktikum` |
| 5 | **Abstract Class dan Interface** | Abstract: `KomponenNilai`, `AnalisisAkademik`. Interface: `Evaluatable`, `Reportable`, `Comparable<Mahasiswa>` |
| 6 | **Static Keyword** | Konstanta & rumus di `AkademikHelper`, penghitung `totalMahasiswaTerdaftar` di `Mahasiswa` |
| 7 | **Collection Framework** | `List<Mahasiswa>`, `Map<String, MataKuliah>`, `Map<String, RekapNilaiSemester>`, `Set<String>` di `EarlyWarningEvaluator` |

---

## 6. Library yang Digunakan
Sengaja dibuat sangat ringan — hanya **2 library utama** di `pom.xml`:
1. `spring-boot-starter-web` (untuk menjalankan server API lokal di port 8080)
2. `spring-boot-starter-validation` (untuk mengecek kelengkapan data input dari formulir)
