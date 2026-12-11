package com.autoxpress.controller;

import com.autoxpress.dto.SaleRequest;
import com.autoxpress.service.SaleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
public class SaleController {
    private final SaleService saleService;
    public SaleController(SaleService saleService) { this.saleService = saleService; }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody SaleRequest request) { return ResponseEntity.ok(saleService.createSale(request)); }
}
