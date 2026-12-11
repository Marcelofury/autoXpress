package com.autoxpress.dto;

import java.math.BigDecimal;
import java.util.List;

public record SaleResponse(Integer saleId, String saleNo, Integer customerId, String customerName,
                           String paymentMode, BigDecimal subtotal, BigDecimal discount, BigDecimal total,
                           BigDecimal amountPaid, BigDecimal balance, String status,
                           List<SaleLineResponse> lines) { }
