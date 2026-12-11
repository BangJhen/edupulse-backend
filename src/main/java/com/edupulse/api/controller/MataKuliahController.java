package com.edupulse.api.controller;

import com.edupulse.api.dto.ApiDtos.CreateMataKuliahRequest;
import com.edupulse.api.dto.ApiDtos.MataKuliahResponse;
import com.edupulse.api.service.EduPulseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/matakuliah")
public class MataKuliahController {

    private final EduPulseService service;

    public MataKuliahController(EduPulseService service) {
        this.service = service;
    }

    @GetMapping
    public List<MataKuliahResponse> list() {
        return service.getMataKuliahList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MataKuliahResponse create(@Valid @RequestBody CreateMataKuliahRequest request) {
        return service.createMataKuliah(request);
    }
}
