# EduPulse Backend — Java Spring Boot & Core OOP

Repositori backend untuk aplikasi **Student Performance Analytics (*EduPulse Analytics System*)**, Tugas Besar Pemrograman Berorientasi Objek (PBO) Semester 5 — S1 Sains Data, Fakultas Informatika, Telkom University Bandung (Kelompok 2).

## Tech Stack
- **Java**: OpenJDK 17 (LTS) / 21
- **Framework**: Spring Boot 3.x (`spring-boot-starter-web`, `spring-boot-starter-validation`)
- **Build Tool**: Maven Wrapper (`./mvnw`)
- **Penyimpanan Data**: In-Memory Java Collection Framework (`ArrayList`, `HashMap`) + ekspor `.txt` / `.csv`
- **Containerization**: Docker

## Mengapa Spring Boot?
- **Pure OOP Friendly**: Seluruh 7 konsep OOP (Encapsulation, Inheritance, Abstract Class, Interface, Static, Collections, Class Relations) tetap ditulis sebagai kelas Java murni di package `domain`.
- **Integrasi Mulus ke Next.js**: Menyediakan REST API JSON dengan serialisasi Jackson otomatis dan konfigurasi CORS bawaan untuk berkomunikasi dengan `edupulse-frontend` (port `3000`).
- **Standar Industri & Ringan**: Cukup memakai `spring-boot-starter-web` tanpa perlu database eksternal (DBMS).

## Rencana Endpoint API (`/api/v1`)
- `GET /api/v1/dashboard/summary` — Ringkasan metrik KPI, klaster performa, dan daftar peringatan dini.
- `GET /api/v1/mahasiswa` — Daftar seluruh mahasiswa (mendukung sorting IPK & filter status risiko).
- `POST /api/v1/mahasiswa` — Registrasi `MahasiswaReguler` atau `MahasiswaBeasiswa`.
- `GET /api/v1/mahasiswa/{nim}` — Detail profil, presensi, rekap nilai, analisis, dan early warning.
- `POST /api/v1/mahasiswa/{nim}/nilai` — Tambah komponen nilai (`NilaiTugas`, `NilaiUjian`, `NilaiPraktikum`).
- `GET /api/v1/matakuliah` & `POST /api/v1/matakuliah` — Katalog mata kuliah.
- `GET /api/v1/reports/export?format=csv|txt` — Ekspor laporan performa melalui interface `Reportable`.

## Status Repositori
Repositori ini baru diinisialisasi (`git init`) dan siap untuk tahap scaffolding proyek Spring Boot 3 (Java 17/21) beserta implementasi 7 konsep OOP.
