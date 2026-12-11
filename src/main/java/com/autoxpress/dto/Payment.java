package com.autoxpress.dto;
import java.math.BigDecimal;

public record PaymentRequest(
        Integer saleId,
        BigDecimal amount,
        String method,
        String reference,
        Integer receivedBy,
        String note) { }

public record PaymentResponse(Integer paymentId, Integer saleId, BigDecimal amount,
                              String method, String reference, String note) { }
