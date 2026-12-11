package com.autoxpress.controller;

import com.autoxpress.dto.PaymentRequest;
import com.autoxpress.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;
    public PaymentController(PaymentService paymentService) { this.paymentService = paymentService; }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody PaymentRequest request) { return ResponseEntity.ok(paymentService.recordPayment(request)); }
}
