package com.medilink.repository;

import com.medilink.model.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Page<Inventory> findByPharmacyId(Long pharmacyId, Pageable pageable);
    
    List<Inventory> findByPharmacyId(Long pharmacyId);

    Optional<Inventory> findByPharmacyIdAndMedicineIdAndBatchNumber(Long pharmacyId, Long medicineId, String batchNumber);

    List<Inventory> findByPharmacyIdAndMedicineId(Long pharmacyId, Long medicineId);

    @Query(value = "SELECT i.* FROM inventory i " +
            "JOIN pharmacies p ON i.pharmacy_id = p.id " +
            "JOIN medicines m ON i.medicine_id = m.id " +
            "WHERE p.is_verified = true AND i.quantity > 0 " +
            "AND (LOWER(m.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(m.generic_name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(m.brand_name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(m.composition) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(m.category) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND (6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * " +
            "cos(radians(p.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
            "sin(radians(p.latitude)))) <= :radius", 
            nativeQuery = true)
    List<Inventory> searchNearbyInventory(
            @Param("lat") Double lat, 
            @Param("lng") Double lng, 
            @Param("radius") Double radius, 
            @Param("query") String query);

    @Query(value = "SELECT i.* FROM inventory i " +
            "JOIN pharmacies p ON i.pharmacy_id = p.id " +
            "WHERE p.is_verified = true AND i.medicine_id = :medicineId AND i.quantity >= :requiredQty " +
            "AND i.pharmacy_id <> :excludePharmacyId " +
            "ORDER BY (6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * " +
            "cos(radians(p.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
            "sin(radians(p.latitude)))) ASC LIMIT 5",
            nativeQuery = true)
    List<Inventory> findNearbyPharmaciesWithMedicine(
            @Param("medicineId") Long medicineId,
            @Param("requiredQty") Integer requiredQty,
            @Param("lat") Double lat,
            @Param("lng") Double lng,
            @Param("excludePharmacyId") Long excludePharmacyId);
}
