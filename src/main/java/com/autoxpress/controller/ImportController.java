package com.autoxpress.controller;

import com.autoxpress.dto.ImportBatchRequest;
import com.autoxpress.service.ImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/imports")
public class ImportController {
    private final ImportService importService;
    public ImportController(ImportService importService) { this.importService = importService; }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ImportBatchRequest request) { return ResponseEntity.ok(importService.createImport(request)); }
}
