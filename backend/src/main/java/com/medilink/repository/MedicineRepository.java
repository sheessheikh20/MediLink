package com.medilink.repository;

import com.medilink.model.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findByBarcode(String barcode);

    @Query("SELECT m FROM Medicine m WHERE " +
            "LOWER(m.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(m.genericName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(m.brandName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(m.composition) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(m.category) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Medicine> searchCatalog(@Param("query") String query, Pageable pageable);

    List<Medicine> findByGenericNameIgnoreCase(String genericName);
}
