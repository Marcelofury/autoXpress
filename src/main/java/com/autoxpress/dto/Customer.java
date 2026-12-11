package com.autoxpress.dto;
import java.math.BigDecimal;

public record CustomerRequest(
        String customerType,
        String name,
        String phone,
        String email,
        String address,
        String tinNo,
        BigDecimal creditLimit,
        Boolean active) { }

public record CustomerResponse(
        Integer customerId,
        String customerType,
        String name,
        String phone,
        String email,
        String address,
        String tinNo,
        BigDecimal creditLimit,
        Boolean active) { }
