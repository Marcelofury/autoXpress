package com.autoxpress.dto;

import java.math.BigDecimal;

public record ClinicJobLineRequest(Integer productId, Integer quantity, BigDecimal unitPrice) { }
