package com.autoxpress.dto;

import java.math.BigDecimal;

public record ImportLineRequest(Integer productId, Integer quantity,
                                BigDecimal unitCostForeign, BigDecimal unitCostUgx, BigDecimal resalePriceUgx) { }
