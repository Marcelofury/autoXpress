package com.autoxpress.dto;
import java.math.BigDecimal;
import java.util.List;

public record ClinicJobLineRequest(Integer productId, Integer quantity, BigDecimal unitPrice) { }

public record ClinicJobRequest(
        Integer customerId,
        String vehiclePlate,
        String vehicleModel,
        String serviceType,
        String description,
        BigDecimal laborFee,
        BigDecimal amountPaid,
        Integer technicianId,
        List<ClinicJobLineRequest> parts) { }

public record ClinicJobResponse(Integer jobId, String jobNo, Integer customerId, String vehiclePlate,
                                String serviceType, BigDecimal laborFee, BigDecimal partsTotal, BigDecimal total,
                                BigDecimal amountPaid, String status) { }
