package com.autoxpress.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SaleRequest(
        Integer customerId,
        String paymentMode,      // CASH / DEFERRED
        BigDecimal discount,
        BigDecimal amountPaid,
        String method,
        Integer userId,
        LocalDate dueDate,
        List<SaleLineRequest> lines) { }
