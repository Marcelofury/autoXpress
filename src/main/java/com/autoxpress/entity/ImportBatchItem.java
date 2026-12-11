package com.autoxpress.entity;


import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table (name = "import_batch_item")
public class ImportBatchItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private ImportBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_cost_foreign", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCostForeign;

    @Column(name = "exchange_rate", nullable = false, precision = 12, scale = 4)
    private BigDecimal exchangeRate;

    @Column(name = "unit_cost_ugx", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCostUgx;

    @Column(name = "resale_price_ugx", nullable = false, precision = 12, scale = 2)
    private BigDecimal resalePriceUgx;

    public ImportBatchItem() {

    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public ImportBatch getBatch() {
        return batch;
    }

    public void setBatch(ImportBatch batch) {
        this.batch = batch;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitCostForeign() {
        return unitCostForeign;
    }

    public void setUnitCostForeign(BigDecimal unitCostForeign) {
        this.unitCostForeign = unitCostForeign;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public BigDecimal getUnitCostUgx() {
        return unitCostUgx;
    }

    public void setUnitCostUgx(BigDecimal unitCostUgx) {
        this.unitCostUgx = unitCostUgx;
    }

    public BigDecimal getResalePriceUgx() {
        return resalePriceUgx;
    }

    public void setResalePriceUgx(BigDecimal resalePriceUgx) {
        this.resalePriceUgx = resalePriceUgx;
    }
}
