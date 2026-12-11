package com.autoxpress.service;

import com.autoxpress.dto.PaymentRequest;
import com.autoxpress.dto.PaymentResponse;
import com.autoxpress.entity.Payment;
import com.autoxpress.entity.Sale;
import com.autoxpress.entity.User;
import com.autoxpress.repository.PaymentRepository;
import com.autoxpress.repository.SaleRepository;
import com.autoxpress.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final SaleRepository saleRepository;
    private final UserRepository userRepository;

    public PaymentService(PaymentRepository paymentRepository, SaleRepository saleRepository, UserRepository userRepository) {
        this.paymentRepository = paymentRepository; this.saleRepository = saleRepository; this.userRepository = userRepository;
    }

    @Transactional
    public PaymentResponse recordPayment(PaymentRequest req) {
        Sale sale = saleRepository.findById(req.saleId()).orElseThrow(() -> new IllegalArgumentException("Sale not found"));
        if (req.amount() == null || req.amount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be > 0");
        if (req.amount().compareTo(sale.getBalance()) > 0) throw new IllegalArgumentException("Payment exceeds balance");

        User user = req.receivedBy() == null ? null : userRepository.findById(req.receivedBy()).orElse(null);
        Payment p = new Payment();
        p.setSale(sale); p.setAmount(req.amount()); p.setMethod(req.method() == null ? "CASH" : req.method());
        p.setReference(req.reference()); p.setReceivedBy(user); p.setNote(req.note());
        Payment saved = paymentRepository.save(p);

        BigDecimal newPaid = sale.getAmountPaid().add(req.amount());
        sale.setAmountPaid(newPaid); sale.setBalance(sale.getTotal().subtract(newPaid));
        if (newPaid.compareTo(BigDecimal.ZERO) <= 0) sale.setStatus("UNPAID");
        else if (newPaid.compareTo(sale.getTotal()) >= 0) sale.setStatus("PAID");
        else sale.setStatus("PARTIAL");
        saleRepository.save(sale);
        return new PaymentResponse(saved.getPaymentId(), sale.getSaleId(), saved.getAmount(), saved.getMethod(), saved.getReference(), saved.getNote());
    }
}
