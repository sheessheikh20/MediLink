package com.medilink.repository;

import com.medilink.model.SupplierProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierProductRepository extends JpaRepository<SupplierProduct, Long> {
    List<SupplierProduct> findBySupplierId(Long supplierId);
    List<SupplierProduct> findByMedicineId(Long medicineId);
    Optional<SupplierProduct> findBySupplierIdAndMedicineId(Long supplierId, Long medicineId);
    Optional<SupplierProduct> findFirstByMedicineIdOrderByPriceAsc(Long medicineId);
}
