package com.autoxpress.controller;

import com.autoxpress.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;
    public ReportController(ReportService reportService) { this.reportService = reportService; }

    @GetMapping("/low-stock")
    public ResponseEntity<?> lowStock() { return ResponseEntity.ok(reportService.lowStock()); }
}
