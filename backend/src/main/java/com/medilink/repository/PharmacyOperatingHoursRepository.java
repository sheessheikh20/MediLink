package com.medilink.repository;

import com.medilink.model.PharmacyOperatingHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PharmacyOperatingHoursRepository extends JpaRepository<PharmacyOperatingHours, Long> {
    List<PharmacyOperatingHours> findByPharmacyId(Long pharmacyId);
    void deleteByPharmacyId(Long pharmacyId);
}
