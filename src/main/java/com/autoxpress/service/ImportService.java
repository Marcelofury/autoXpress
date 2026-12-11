package com.autoxpress.service;

import com.autoxpress.dto.ImportBatchRequest;
import com.autoxpress.dto.ImportBatchResponse;
import com.autoxpress.dto.ImportLineRequest;
import com.autoxpress.entity.*;
import com.autoxpress.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class ImportService {
    private final ImportBatchRepository batchRepo;
    private final ImportBatchItemRepository itemRepo;
    private final SupplierRepository supplierRepo;
    private final ProductRepository productRepo;
    private final InventoryRepository inventoryRepo;

    public ImportService(ImportBatchRepository batchRepo, ImportBatchItemRepository itemRepo,
                         SupplierRepository supplierRepo, ProductRepository productRepo, InventoryRepository inventoryRepo) {
        this.batchRepo = batchRepo; this.itemRepo = itemRepo; this.supplierRepo = supplierRepo;
        this.productRepo = productRepo; this.inventoryRepo = inventoryRepo;
    }

    @Transactional
    public ImportBatchResponse createImport(ImportBatchRequest req) {
        if (req.lines() == null || req.lines().isEmpty()) throw new IllegalArgumentException("Import batch must have at least one line");
        Supplier supplier = supplierRepo.findById(req.supplierId()).orElseThrow(() -> new IllegalArgumentException("Supplier not found"));

        ImportBatch batch = new ImportBatch();
        batch.setBatchNo(req.batchNo()); batch.setSupplier(supplier); batch.setOriginCountry(req.originCountry());
        batch.setImportDate(req.importDate()); batch.setInvoiceNo(req.invoiceNo());
        batch.setCurrency(req.currency() == null ? "USD" : req.currency());
        batch.setExchangeRate(req.exchangeRate() == null ? BigDecimal.ONE : req.exchangeRate());
        batch.setFreightCost(req.freightCost() == null ? BigDecimal.ZERO : req.freightCost());
        batch.setCustomsDuty(req.customsDuty() == null ? BigDecimal.ZERO : req.customsDuty());
        batch.setNotes(req.notes());
        ImportBatch savedBatch = batchRepo.save(batch);

        for (ImportLineRequest line : req.lines()) {
            if (line.quantity() == null || line.quantity() <= 0) throw new IllegalArgumentException("Quantity must be > 0");
            Product product = productRepo.findById(line.productId()).orElseThrow(() -> new IllegalArgumentException("Product not found: " + line.productId()));
            Inventory inv = inventoryRepo.findByProduct_ProductId(product.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("No inventory row for product " + product.getName()));

            BigDecimal unitCostUgx = line.unitCostUgx() != null ? line.unitCostUgx() : line.unitCostForeign().multiply(batch.getExchangeRate());
            ImportBatchItem item = new ImportBatchItem();
            item.setBatch(savedBatch); item.setProduct(product); item.setQuantity(line.quantity());
            item.setUnitCostForeign(line.unitCostForeign()); item.setExchangeRate(batch.getExchangeRate());
            item.setUnitCostUgx(unitCostUgx); item.setResalePriceUgx(line.resalePriceUgx());
            itemRepo.save(item);

            BigDecimal oldQty = BigDecimal.valueOf(inv.getQuantityOnHand());
            BigDecimal newQty = BigDecimal.valueOf(line.quantity());
            BigDecimal oldTotal = oldQty.multiply(inv.getAvgCostUgx() == null ? BigDecimal.ZERO : inv.getAvgCostUgx());
            BigDecimal newTotal = newQty.multiply(unitCostUgx);
            BigDecimal denom = oldQty.add(newQty);
            BigDecimal newAvg = denom.compareTo(BigDecimal.ZERO) == 0 ? unitCostUgx : oldTotal.add(newTotal).divide(denom, 2, RoundingMode.HALF_UP);

            inv.setQuantityOnHand(inv.getQuantityOnHand() + line.quantity());
            inv.setAvgCostUgx(newAvg); inv.setLastUpdated(LocalDateTime.now());
            inventoryRepo.save(inv);
            product.setResalePrice(line.resalePriceUgx());
            productRepo.save(product);
        }
        return new ImportBatchResponse(savedBatch.getBatchId(), savedBatch.getBatchNo(), supplier.getSupplierId(), savedBatch.getImportDate(), req.lines().size());
    }
}
