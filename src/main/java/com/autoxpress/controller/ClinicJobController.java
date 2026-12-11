package com.autoxpress.controller;

import com.autoxpress.dto.ClinicJobRequest;
import com.autoxpress.service.ClinicService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clinic-jobs")
public class ClinicJobController {
    private final ClinicService clinicService;
    public ClinicJobController(ClinicService clinicService) { this.clinicService = clinicService; }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ClinicJobRequest request) { return ResponseEntity.ok(clinicService.createJob(request)); }
}
