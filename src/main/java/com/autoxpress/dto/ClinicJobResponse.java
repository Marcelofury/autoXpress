package com.autoxpress.dto;

import java.math.BigDecimal;

public record ClinicJobResponse(Integer jobId, String jobNo, Integer customerId, String vehiclePlate,
                                String serviceType, BigDecimal laborFee, BigDecimal partsTotal, BigDecimal total,
                                BigDecimal amountPaid, String status) { }
