package com.autoxpress.service;

import com.autoxpress.dto.SaleLineRequest;
import com.autoxpress.dto.SaleLineResponse;
import com.autoxpress.dto.SaleRequest;
import com.autoxpress.dto.SaleResponse;
import com.autoxpress.entity.*;
import com.autoxpress.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class SaleService {
    private final SaleRepository saleRepo;
    private final SaleItemRepository saleItemRepo;
    private final PaymentRepository paymentRepo;
    private final ProductRepository productRepo;
    private final InventoryRepository inventoryRepo;
    private final CustomerRepository customerRepo;
    private final UserRepository userRepo;

    public SaleService(SaleRepository saleRepo, SaleItemRepository saleItemRepo,
                       PaymentRepository paymentRepo, ProductRepository productRepo,
                       InventoryRepository inventoryRepo, CustomerRepository customerRepo,
                       UserRepository userRepo) {
        this.saleRepo = saleRepo;
        this.saleItemRepo = saleItemRepo;
        this.paymentRepo = paymentRepo;
        this.productRepo = productRepo;
        this.inventoryRepo = inventoryRepo;
        this.customerRepo = customerRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public SaleResponse createSale(SaleRequest req) {
        if (req.lines() == null || req.lines().isEmpty()) throw new IllegalArgumentException("Cart is empty");
        Customer customer = customerRepo.findById(req.customerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        User user = req.userId() == null ? null : userRepo.findById(req.userId()).orElse(null);

        BigDecimal discount = req.discount() == null ? BigDecimal.ZERO : req.discount();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (SaleLineRequest line : req.lines()) {
            if (line.quantity() == null || line.quantity() <= 0) throw new IllegalArgumentException("Quantity must be > 0");
            subtotal = subtotal.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        if (discount.compareTo(subtotal) > 0) throw new IllegalArgumentException("Discount cannot exceed subtotal");
        BigDecimal total = subtotal.subtract(discount);
        BigDecimal paid = req.amountPaid() == null ? BigDecimal.ZERO : req.amountPaid();
        if (paid.compareTo(total) > 0) throw new IllegalArgumentException("Amount paid cannot exceed total");
        if ("DEFERRED".equals(req.paymentMode()) && req.dueDate() == null)
            throw new IllegalArgumentException("Deferred sale needs a due date");

        Sale sale = new Sale();
        sale.setSaleNo("SAL-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")) + "-" + (System.nanoTime() % 100000));
        sale.setCustomer(customer); sale.setPaymentMode(req.paymentMode());
        sale.setSubtotal(subtotal); sale.setDiscount(discount); sale.setTotal(total);
        sale.setAmountPaid(paid); sale.setBalance(total.subtract(paid));
        sale.setDueDate("DEFERRED".equals(req.paymentMode()) ? req.dueDate() : null);
        sale.setStatus(computeStatus(total, paid)); sale.setCreatedBy(user);
        Sale savedSale = saleRepo.save(sale);

        List<SaleLineResponse> lineResponses = new ArrayList<>();
        for (SaleLineRequest line : req.lines()) {
            Product product = productRepo.findById(line.productId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + line.productId()));
            Inventory inv = inventoryRepo.findByProduct_ProductId(product.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("No inventory row for product " + product.getName()));
            if (inv.getQuantityOnHand() < line.quantity())
                throw new IllegalArgumentException("Not enough stock for " + product.getName());
            inv.setQuantityOnHand(inv.getQuantityOnHand() - line.quantity());
            inv.setLastUpdated(LocalDateTime.now());
            inventoryRepo.save(inv);

            SaleItem item = new SaleItem();
            item.setSale(savedSale); item.setProduct(product); item.setQuantity(line.quantity());
            item.setUnitPrice(line.unitPrice());
            item.setLineTotal(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
            saleItemRepo.save(item);
            lineResponses.add(new SaleLineResponse(product.getProductId(), product.getName(),
                    line.quantity(), line.unitPrice(), item.getLineTotal()));
        }

        if (paid.compareTo(BigDecimal.ZERO) > 0) {
            Payment payment = new Payment();
            payment.setSale(savedSale); payment.setAmount(paid);
            payment.setMethod(req.method() == null ? "CASH" : req.method());
            payment.setReceivedBy(user); payment.setNote("Initial payment at sale time");
            paymentRepo.save(payment);
        }
        return new SaleResponse(savedSale.getSaleId(), savedSale.getSaleNo(), customer.getCustomerId(),
                customer.getName(), savedSale.getPaymentMode(), subtotal, discount, total, paid,
                savedSale.getBalance(), savedSale.getStatus(), lineResponses);
    }

    private String computeStatus(BigDecimal total, BigDecimal paid) {
        if (paid.compareTo(BigDecimal.ZERO) <= 0) return "UNPAID";
        if (paid.compareTo(total) >= 0) return "PAID";
        return "PARTIAL";
    }
}
