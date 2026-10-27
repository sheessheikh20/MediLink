package com.medilink.repository;

import com.medilink.model.Pharmacy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {
    
    @Query(value = "SELECT p.*, " +
            "(6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * " +
            "cos(radians(p.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
            "sin(radians(p.latitude)))) AS distance " +
            "FROM pharmacies p " +
            "WHERE p.is_verified = true " +
            "AND (6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * " +
            "cos(radians(p.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
            "sin(radians(p.latitude)))) <= :radius " +
            "ORDER BY distance ASC", 
            nativeQuery = true)
    List<Pharmacy> findNearbyPharmacies(
            @Param("lat") Double lat, 
            @Param("lng") Double lng, 
            @Param("radius") Double radius);

    Page<Pharmacy> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    List<Pharmacy> findByOwnerId(Long ownerId);
    
    List<Pharmacy> findByIsVerifiedFalse();
}
