package com.autoxpress.service;

import com.autoxpress.entity.Inventory;
import com.autoxpress.entity.Product;
import com.autoxpress.repository.InventoryRepository;
import com.autoxpress.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public ReportService(InventoryRepository inventoryRepository, ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository; this.productRepository = productRepository;
    }

    public List<Map<String, Object>> lowStock() {
        List<Product> products = productRepository.findByActiveTrueOrderByNameAsc();
        return products.stream().map(p -> {
            Inventory inv = inventoryRepository.findById(p.getProductId()).orElse(null);
            int onHand = inv == null ? 0 : inv.getQuantityOnHand();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("productId", p.getProductId()); row.put("sku", p.getSku()); row.put("name", p.getName());
            row.put("quantityOnHand", onHand); row.put("reorderLevel", p.getReorderLevel());
            row.put("avgCostUgx", inv == null ? null : inv.getAvgCostUgx());
            return row;
        }).filter(m -> ((Integer) m.get("quantityOnHand")) <= ((Integer) m.get("reorderLevel"))).toList();
    }
}
