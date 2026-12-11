package com.autoxpress.controller;

import com.autoxpress.dto.ProductRequest;
import com.autoxpress.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;
    public ProductController(ProductService productService) { this.productService = productService; }

    @GetMapping
    public ResponseEntity<?> list(@RequestParam(required = false) String q) { return ResponseEntity.ok(productService.list(q)); }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ProductRequest request) { return ResponseEntity.ok(productService.create(request)); }}
