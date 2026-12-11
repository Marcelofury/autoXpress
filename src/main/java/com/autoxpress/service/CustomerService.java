package com.autoxpress.service;

import com.autoxpress.dto.CustomerRequest;
import com.autoxpress.dto.CustomerResponse;
import com.autoxpress.entity.Customer;
import com.autoxpress.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<CustomerResponse> list() {
        return customerRepository.findByActiveTrueOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CustomerResponse create(CustomerRequest req) {
        if (req.name() == null || req.name().isBlank()) throw new IllegalArgumentException("Name is required");
        Customer c = new Customer();
        c.setCustomerType(req.customerType() == null ? "INDIVIDUAL" : req.customerType());
        c.setName(req.name().trim());
        c.setPhone(req.phone());
        c.setEmail(req.email());
        c.setAddress(req.address());
        c.setTinNo(req.tinNo());
        c.setCreditLimit(req.creditLimit() == null ? BigDecimal.ZERO : req.creditLimit());
        c.setActive(req.active() == null || req.active());
        return toResponse(customerRepository.save(c));
    }

    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(c.getCustomerId(), c.getCustomerType(), c.getName(), c.getPhone(),
                c.getEmail(), c.getAddress(), c.getTinNo(), c.getCreditLimit(), c.getActive());
    }
}
