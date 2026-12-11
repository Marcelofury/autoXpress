package com.autoxpress.repository;

import com.autoxpress.entity.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SaleItemRepository extends JpaRepository<SaleItem, Integer> {
    List<SaleItem> findBySale_SaleId(Integer saleId);
}


