package com.autoxpress.service;

import com.autoxpress.dto.ProductRequest;
import com.autoxpress.dto.ProductResponse;
import com.autoxpress.entity.Category;
import com.autoxpress.entity.Inventory;
import com.autoxpress.entity.Product;
import com.autoxpress.repository.CategoryRepository;
import com.autoxpress.repository.InventoryRepository;
import com.autoxpress.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public List<ProductResponse> list(String q) {
        List<Product> products = (q == null || q.isBlank())
                ? productRepository.findByActiveTrueOrderByNameAsc()
                : productRepository.findByActiveTrueAndNameContainingIgnoreCase(q.trim());
        return products.stream().map(this::toResponse).toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        if (req.sku() == null || req.sku().isBlank()) throw new IllegalArgumentException("SKU is required");
        if (req.name() == null || req.name().isBlank()) throw new IllegalArgumentException("Name is required");
        if (productRepository.existsBySku(req.sku().trim())) throw new IllegalArgumentException("SKU already exists");
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        Product p = new Product();
        p.setSku(req.sku().trim());
        p.setName(req.name().trim());
        p.setProductType(req.productType());
        p.setCategory(category);
        p.setBrand(req.brand());
        p.setVehicleType(req.vehicleType());
        p.setSizeSpec(req.sizeSpec());
        p.setUnit(req.unit() == null ? "PIECE" : req.unit());
        p.setReorderLevel(req.reorderLevel() == null ? 10 : req.reorderLevel());
        p.setResalePrice(req.resalePrice() == null ? BigDecimal.ZERO : req.resalePrice());
        p.setActive(req.active() == null || req.active());
        Product saved = productRepository.save(p);

        Inventory inv = new Inventory();
        inv.setProduct(saved);
        inv.setQuantityOnHand(0);
        inv.setAvgCostUgx(BigDecimal.ZERO);
        inventoryRepository.save(inv);

        return toResponse(saved);
    }

    private ProductResponse toResponse(Product p) {
        Inventory inv = inventoryRepository.findById(p.getProductId()).orElse(null);
        return new ProductResponse(p.getProductId(), p.getSku(), p.getName(), p.getProductType(),
                p.getCategory().getCategoryId(), p.getCategory().getName(),
                p.getBrand(), p.getVehicleType(), p.getSizeSpec(), p.getUnit(), p.getReorderLevel(),
                p.getResalePrice(), inv == null ? 0 : inv.getQuantityOnHand(), p.getActive());
    }
}

