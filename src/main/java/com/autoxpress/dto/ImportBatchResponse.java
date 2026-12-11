package com.autoxpress.dto;

import java.time.LocalDate;

public record ImportBatchResponse(Integer batchId, String batchNo, Integer supplierId,
                                  LocalDate importDate, int lineCount) { }
