package com.medilink.repository;

import com.medilink.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByPharmacyId(Long pharmacyId);
    List<Employee> findByUserId(Long userId);
}
