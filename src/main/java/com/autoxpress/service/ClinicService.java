package com.autoxpress.service;

import com.autoxpress.dto.ClinicJobRequest;
import com.autoxpress.dto.ClinicJobResponse;
import com.autoxpress.dto.ClinicJobLineRequest;
import com.autoxpress.entity.*;
import com.autoxpress.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


@Service
public class ClinicService {
    private final ClinicJobRepository jobRepo;
    private final ClinicJobItemRepository itemRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;
    private final InventoryRepository inventoryRepo;
    private final UserRepository userRepo;

    public ClinicService(ClinicJobRepository jobRepo, ClinicJobItemRepository itemRepo, CustomerRepository customerRepo,
                         ProductRepository productRepo, InventoryRepository inventoryRepo, UserRepository userRepo) {
        this.jobRepo = jobRepo; this.itemRepo = itemRepo; this.customerRepo = customerRepo;
        this.productRepo = productRepo; this.inventoryRepo = inventoryRepo; this.userRepo = userRepo;
    }

    @Transactional
    public ClinicJobResponse createJob(ClinicJobRequest req) {
        Customer customer = req.customerId() == null ? null : customerRepo.findById(req.customerId()).orElse(null);
        User tech = req.technicianId() == null ? null : userRepo.findById(req.technicianId()).orElse(null);
        BigDecimal labor = req.laborFee() == null ? BigDecimal.ZERO : req.laborFee();
        BigDecimal partsTotal = BigDecimal.ZERO;

        ClinicJob job = new ClinicJob();
        job.setJobNo("JOB-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")) + "-" + (System.nanoTime() % 100000));
        job.setCustomer(customer); job.setVehiclePlate(req.vehiclePlate()); job.setVehicleModel(req.vehicleModel());
        job.setServiceType(req.serviceType()); job.setDescription(req.description()); job.setLaborFee(labor);
        job.setTechnician(tech); job.setAmountPaid(req.amountPaid() == null ? BigDecimal.ZERO : req.amountPaid());
        job.setPartsTotal(BigDecimal.ZERO); job.setTotal(labor);
        ClinicJob savedJob = jobRepo.save(job);

        if (req.parts() != null) {
            for (ClinicJobLineRequest line : req.parts()) {
                Product product = productRepo.findById(line.productId()).orElseThrow(() -> new IllegalArgumentException("Product not found: " + line.productId()));
                Inventory inv = inventoryRepo.findByProduct_ProductId(product.getProductId()).orElseThrow(() -> new IllegalArgumentException("No inventory row for " + product.getName()));
                if (inv.getQuantityOnHand() < line.quantity()) throw new IllegalArgumentException("Not enough stock for " + product.getName());
                inv.setQuantityOnHand(inv.getQuantityOnHand() - line.quantity());
                inv.setLastUpdated(LocalDateTime.now()); inventoryRepo.save(inv);

                ClinicJobItem item = new ClinicJobItem();
                item.setJob(savedJob); item.setProduct(product); item.setQuantity(line.quantity());
                item.setUnitPrice(line.unitPrice());
                item.setLineTotal(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
                itemRepo.save(item);
                partsTotal = partsTotal.add(item.getLineTotal());
            }
        }
        BigDecimal total = labor.add(partsTotal);
        BigDecimal paid = savedJob.getAmountPaid();
        if (paid.compareTo(total) > 0) throw new IllegalArgumentException("Amount paid cannot exceed total");
        savedJob.setPartsTotal(partsTotal); savedJob.setTotal(total);
        savedJob.setStatus(paid.compareTo(BigDecimal.ZERO) <= 0 ? "UNPAID" : (paid.compareTo(total) >= 0 ? "PAID" : "PARTIAL"));
        jobRepo.save(savedJob);
        return new ClinicJobResponse(savedJob.getJobId(), savedJob.getJobNo(), customer == null ? null : customer.getCustomerId(),
                savedJob.getVehiclePlate(), savedJob.getServiceType(), labor, partsTotal, total, paid, savedJob.getStatus());
    }
}
