package com.autoxpress.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SaleLineRequest(Integer productId, Integer quantity, BigDecimal unitPrice) { }

public record SaleRequest(
        Integer customerId,
        String paymentMode,      // CASH / DEFERRED
        BigDecimal discount,
        BigDecimal amountPaid,
        String method,
        Integer userId,
        LocalDate dueDate,
        List<SaleLineRequest> lines) { }

public record SaleLineResponse(Integer productId, String productName, Integer quantity,
                               BigDecimal unitPrice, BigDecimal lineTotal) { }

public record SaleResponse(Integer saleId, String saleNo, Integer customerId, String customerName,
                           String paymentMode, BigDecimal subtotal, BigDecimal discount, BigDecimal total,
                           BigDecimal amountPaid, BigDecimal balance, String status,
                           List<SaleLineResponse> lines) { }
