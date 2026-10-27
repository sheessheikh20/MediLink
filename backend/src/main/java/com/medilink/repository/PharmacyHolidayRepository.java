package com.medilink.repository;

import com.medilink.model.PharmacyHoliday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PharmacyHolidayRepository extends JpaRepository<PharmacyHoliday, Long> {
    List<PharmacyHoliday> findByPharmacyId(Long pharmacyId);
}
