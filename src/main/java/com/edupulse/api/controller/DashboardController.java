package com.edupulse.api.controller;

import com.edupulse.api.dto.ApiDtos.DashboardSummaryResponse;
import com.edupulse.api.service.EduPulseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final EduPulseService service;

    public DashboardController(EduPulseService service) {
        this.service = service;
    }

    @GetMapping
    public DashboardSummaryResponse summary() {
        return service.getDashboardSummary();
    }
}
