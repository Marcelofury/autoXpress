package com.autoxpress.repository;

import com.autoxpress.entity.ImportBatchItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ImportBatchItemRepository extends JpaRepository<ImportBatchItem, Integer> {
    List<ImportBatchItem> findByBatch_BatchId(Integer batchId);
}