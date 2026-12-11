package com.autoxpress.controller;

import com.autoxpress.dto.CustomerRequest;
import com.autoxpress.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;
    public CustomerController(CustomerService customerService) { this.customerService = customerService; }

    @GetMapping
    public ResponseEntity<?> list() { return ResponseEntity.ok(customerService.list()); }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CustomerRequest request) { return ResponseEntity.ok(customerService.create(request)); }
}
