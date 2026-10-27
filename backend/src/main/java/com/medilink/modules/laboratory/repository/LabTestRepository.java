package com.medilink.modules.laboratory.repository;

import com.medilink.modules.laboratory.model.LabTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabTestRepository extends JpaRepository<LabTest, Long> {
    List<LabTest> findByLabId(Long labId);
    List<LabTest> findByLabIdAndCategory(Long labId, String category);
}
