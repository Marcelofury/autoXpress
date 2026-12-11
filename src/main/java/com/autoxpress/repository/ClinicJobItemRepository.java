package com.autoxpress.repository;

import com.autoxpress.entity.ClinicJobItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClinicJobItemRepository extends JpaRepository<ClinicJobItem, Integer> {
    List<ClinicJobItem> findByJob_JobId(Integer jobId);
}