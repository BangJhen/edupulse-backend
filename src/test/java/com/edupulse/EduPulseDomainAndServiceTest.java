package com.edupulse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.edupulse.api.dto.ApiDtos.DashboardSummaryResponse;
import com.edupulse.api.dto.ApiDtos.ReportPreviewResponse;
import com.edupulse.api.dto.ApiDtos.StudentDetailResponse;
import com.edupulse.api.service.EduPulseService;
import com.edupulse.domain.evaluasi.EarlyWarningEvaluator;
import com.edupulse.domain.model.MahasiswaBeasiswa;
import com.edupulse.domain.model.MahasiswaReguler;
import com.edupulse.domain.model.MataKuliah;
import com.edupulse.domain.model.Presensi;
import com.edupulse.domain.model.RekapNilaiSemester;
import com.edupulse.domain.nilai.KomponenNilai;
import com.edupulse.domain.nilai.NilaiPraktikum;
import com.edupulse.domain.nilai.NilaiTugas;
import com.edupulse.domain.nilai.NilaiUjian;
import org.junit.jupiter.api.Test;

class EduPulseDomainAndServiceTest {

    @Test
    void shouldEnforceEncapsulationAndPolymorphicScoring() {
        Presensi presensi = new Presensi(14, 10, 0, 0, 4);
        assertFalse(presensi.isMemenuhiSyaratUjian());

        assertThrows(IllegalArgumentException.class, () -> new NilaiTugas("Tugas", 25.0, 120.0, 5, 5));

        KomponenNilai tugas = new NilaiTugas("Tugas", 25.0, 80.0, 5, 5);
        KomponenNilai praktikum = new NilaiPraktikum("Praktikum", 25.0, 80.0, 90.0);
        KomponenNilai ujian = new NilaiUjian("UTS", 50.0, 45.0, "UTS");

        MataKuliah mk = new MataKuliah("DS301", "PBO", 4, "Dr. Rendra");
        RekapNilaiSemester rekap = new RekapNilaiSemester(mk);
        rekap.tambahKomponen(tugas);
        rekap.tambahKomponen(praktikum);
        rekap.tambahKomponen(ujian);

        assertTrue(rekap.hitungNilaiAkhirNumerik() > 0.0);
    }

    @Test
    void shouldTriggerScholarshipAndAttendanceWarnings() {
        MahasiswaBeasiswa mhs = new MahasiswaBeasiswa(
                "103052499999",
                "Test Beasiswa",
                5,
                "Beasiswa Unggulan",
                3.25,
                new Presensi(14, 9, 0, 1, 4)
        );
        MataKuliah mk = new MataKuliah("DS301", "PBO", 4, "Dr. Rendra");
        RekapNilaiSemester rekap = new RekapNilaiSemester(mk);
        rekap.tambahKomponen(new NilaiTugas("Tugas", 30.0, 55.0, 2, 5));
        rekap.tambahKomponen(new NilaiUjian("UTS", 70.0, 45.0, "UTS"));
        mhs.tambahRekapSemester("DS301", rekap);

        EarlyWarningEvaluator evaluator = new EarlyWarningEvaluator(mhs);
        assertEquals("CRITICAL", evaluator.hitungTingkatRisiko());
        assertFalse(evaluator.evaluasiKelulusan());
        assertFalse(mhs.isBeasiswaAman());
    }

    @Test
    void shouldServeSeededDashboardAndReportsFromService() {
        EduPulseService service = new EduPulseService();
        DashboardSummaryResponse dashboard = service.getDashboardSummary();
        assertEquals(6, dashboard.totalMahasiswaTerdaftar());
        assertTrue(dashboard.jumlahAtRisk() >= 2);

        StudentDetailResponse detail = service.getStudentDetail("103052400009");
        assertEquals("BEASISWA", detail.tipe());
        assertEquals("LOW", detail.tingkatRisiko());

        ReportPreviewResponse txt = service.getReportPreview("txt");
        assertTrue(txt.content().contains("EDUPULSE"));

        ReportPreviewResponse csv = service.getReportPreview("csv");
        assertTrue(csv.content().contains("NIM"));
    }

    @Test
    void shouldSupportRegularStudentStatus() {
        MahasiswaReguler reguler = new MahasiswaReguler(
                "103052488888",
                "Test Reguler",
                5,
                "SNBT",
                new Presensi(14, 14, 0, 0, 0)
        );
        assertTrue(reguler.getPresensi().isMemenuhiSyaratUjian());
    }
}
