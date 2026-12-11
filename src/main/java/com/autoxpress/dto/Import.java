package com.autoxpress.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ImportLineRequest(Integer productId, Integer quantity,
                                BigDecimal unitCostForeign, BigDecimal unitCostUgx, BigDecimal resalePriceUgx) { }

public record ImportBatchRequest(
        String batchNo,
        Integer supplierId,
        String originCountry,
        LocalDate importDate,
        String invoiceNo,
        String currency,
        BigDecimal exchangeRate,
        BigDecimal freightCost,
        BigDecimal customsDuty,
        String notes,
        List<ImportLineRequest> lines) { }

public record ImportBatchResponse(Integer batchId, String batchNo, Integer supplierId,
                                  LocalDate importDate, int lineCount) { }

