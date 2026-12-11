package com.autoxpress.dto;
import java.math.BigDecimal;

public record ProductRequest(
        String sku,
        String name,
        String productType,
        Integer categoryId,
        String brand,
        String vehicleType,
        String sizeSpec,
        String unit,
        Integer reorderLevel,
        BigDecimal resalePrice,
        Boolean active) { }

public record ProductResponse(
        Integer productId,
        String sku,
        String name,
        String productType,
        Integer categoryId,
        String categoryName,
        String brand,
        String vehicleType,
        String sizeSpec,
        String unit,
        Integer reorderLevel,
        BigDecimal resalePrice,
        Integer quantityOnHand,
        Boolean active) { }
