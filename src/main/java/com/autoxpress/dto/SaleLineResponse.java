package com.autoxpress.dto;

import java.math.BigDecimal;

public record SaleLineResponse(Integer productId, String productName, Integer quantity,
                               BigDecimal unitPrice, BigDecimal lineTotal) { }
