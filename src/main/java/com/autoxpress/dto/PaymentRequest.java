package com.autoxpress.dto;

import java.math.BigDecimal;

public record PaymentRequest(
        Integer saleId,
        BigDecimal amount,
        String method,
        Integer receivedBy,
        String note) { }
