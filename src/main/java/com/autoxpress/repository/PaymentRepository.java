package com.autoxpress.repository;

import com.autoxpress.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    List<Payment> findBySale_SaleId(Integer saleId);
}