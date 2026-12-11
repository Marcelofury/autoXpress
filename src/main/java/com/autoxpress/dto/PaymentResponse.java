package com.autoxpress.dto;

import java.math.BigDecimal;

public record PaymentResponse(Integer paymentId, Integer saleId, BigDecimal amount,
                              String method, String note) { }
