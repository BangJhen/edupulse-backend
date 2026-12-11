package com.edupulse.api.controller;

import com.edupulse.api.dto.ApiDtos.AddKomponenNilaiRequest;
import com.edupulse.api.dto.ApiDtos.CreateStudentRequest;
import com.edupulse.api.dto.ApiDtos.StudentDetailResponse;
import com.edupulse.api.dto.ApiDtos.StudentSummaryResponse;
import com.edupulse.api.dto.ApiDtos.UpdatePresensiRequest;
import com.edupulse.api.service.EduPulseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mahasiswa")
public class MahasiswaController {

    private final EduPulseService service;

    public MahasiswaController(EduPulseService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentSummaryResponse> list(
            @RequestParam(defaultValue = "ipk") String sortBy,
            @RequestParam(defaultValue = "ALL") String risk
    ) {
        return service.getStudents(sortBy, risk);
    }

    @GetMapping("/{nim}")
    public StudentDetailResponse detail(@PathVariable String nim) {
        return service.getStudentDetail(nim);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentDetailResponse create(@Valid @RequestBody CreateStudentRequest request) {
        return service.createStudent(request);
    }

    @PutMapping("/{nim}/presensi")
    public StudentDetailResponse updatePresensi(
            @PathVariable String nim,
            @Valid @RequestBody UpdatePresensiRequest request
    ) {
        return service.updatePresensi(nim, request);
    }

    @PostMapping("/{nim}/nilai")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentDetailResponse addNilai(
            @PathVariable String nim,
            @Valid @RequestBody AddKomponenNilaiRequest request
    ) {
        return service.addKomponenNilai(nim, request);
    }
}
