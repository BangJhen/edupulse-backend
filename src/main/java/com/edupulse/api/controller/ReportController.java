package com.edupulse.api.controller;

import com.edupulse.api.dto.ApiDtos.ReportPreviewResponse;
import com.edupulse.api.service.EduPulseService;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final EduPulseService service;

    public ReportController(EduPulseService service) {
        this.service = service;
    }

    @GetMapping("/preview")
    public ReportPreviewResponse preview(@RequestParam(defaultValue = "txt") String format) {
        return service.getReportPreview(format);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(defaultValue = "txt") String format) {
        ReportPreviewResponse report = service.getReportPreview(format);
        boolean isCsv = "csv".equalsIgnoreCase(report.format());
        String filename = isCsv ? "edupulse_report.csv" : "edupulse_report.txt";
        MediaType mediaType = isCsv
                ? new MediaType("text", "csv", StandardCharsets.UTF_8)
                : new MediaType("text", "plain", StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(report.content().getBytes(StandardCharsets.UTF_8));
    }
}
