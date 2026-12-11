package com.autoxpress.dto;

import java.math.BigDecimal;
import java.util.List;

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
