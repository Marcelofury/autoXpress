package com.autoxpress.dto;

import java.math.BigDecimal;

public record SaleLineRequest(Integer productId, Integer quantity, BigDecimal unitPrice) { }
