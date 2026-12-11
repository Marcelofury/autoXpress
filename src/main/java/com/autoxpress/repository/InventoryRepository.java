package com.autoxpress.repository;

import com.autoxpress.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {
    Optional<Inventory> findByProduct_ProductId(Integer productId);
    List<Inventory> findByQuantityOnHandLessThanEqualOrderByQuantityOnHandAsc(Integer threshold);
}
