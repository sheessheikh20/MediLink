package com.medilink.repository;

import com.medilink.model.PharmacyImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PharmacyImageRepository extends JpaRepository<PharmacyImage, Long> {
    List<PharmacyImage> findByPharmacyId(Long pharmacyId);
}
