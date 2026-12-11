package com.edupulse.api;

import com.edupulse.api.ApiDtos.*;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

/** Satu pintu masuk REST API (/api/v1) yang menghubungkan Frontend Next.js ke Backend Java. */
@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "${edupulse.cors.allowed-origins:http://localhost:3000}")
public class EduPulseController {

    private final EduPulseService service;

    public EduPulseController(EduPulseService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public DashboardSummaryResponse dashboard() {
        return service.getDashboardSummary();
    }

    @GetMapping("/mahasiswa")
    public List<StudentSummaryResponse> listMahasiswa(
            @RequestParam(defaultValue = "ipk") String sortBy,
            @RequestParam(defaultValue = "ALL") String risk) {
        return service.getStudents(sortBy, risk);
    }

    @GetMapping("/mahasiswa/{nim}")
    public StudentDetailResponse detailMahasiswa(@PathVariable String nim) {
        return service.getStudentDetail(nim);
    }

    @PostMapping("/mahasiswa")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentDetailResponse createMahasiswa(@Valid @RequestBody CreateStudentRequest req) {
        return service.createStudent(req);
    }

    @PutMapping("/mahasiswa/{nim}/presensi")
    public StudentDetailResponse updatePresensi(
            @PathVariable String nim, @Valid @RequestBody UpdatePresensiRequest req) {
        return service.updatePresensi(nim, req);
    }

    @PostMapping("/mahasiswa/{nim}/nilai")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentDetailResponse addNilai(
            @PathVariable String nim, @Valid @RequestBody AddKomponenNilaiRequest req) {
        return service.addKomponenNilai(nim, req);
    }

    @GetMapping("/matakuliah")
    public List<MataKuliahResponse> listMataKuliah() {
        return service.getMataKuliahList();
    }

    @PostMapping("/matakuliah")
    @ResponseStatus(HttpStatus.CREATED)
    public MataKuliahResponse createMataKuliah(@Valid @RequestBody CreateMataKuliahRequest req) {
        return service.createMataKuliah(req);
    }

    @GetMapping("/reports/preview")
    public ReportPreviewResponse previewReport(@RequestParam(defaultValue = "txt") String format) {
        return service.getReportPreview(format);
    }

    @GetMapping("/reports/export")
    public ResponseEntity<byte[]> exportReport(@RequestParam(defaultValue = "txt") String format) {
        ReportPreviewResponse report = service.getReportPreview(format);
        boolean isCsv = "csv".equalsIgnoreCase(report.format());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", isCsv ? "csv" : "plain", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(isCsv ? "edupulse_report.csv" : "edupulse_report.txt").build());
        return ResponseEntity.ok().headers(headers).body(report.content().getBytes(StandardCharsets.UTF_8));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Data tidak ditemukan");
        return pd;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadRequest(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Permintaan tidak valid");
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Periksa kembali isian formulir");
        pd.setTitle("Validasi gagal");
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        pd.setProperty("errors", errors);
        return pd;
    }
}
