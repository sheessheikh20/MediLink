package com.medilink.repository;

import com.medilink.model.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findByPharmacyIdOrderByCreatedAtDesc(Long pharmacyId);
    List<PurchaseOrder> findBySupplierIdOrderByCreatedAtDesc(Long supplierId);

    @Query("SELECT CASE WHEN COUNT(po) > 0 THEN true ELSE false END FROM PurchaseOrder po " +
           "JOIN PurchaseOrderItem poi ON poi.purchaseOrder.id = po.id " +
           "WHERE po.pharmacy.id = :pharmacyId AND poi.medicine.id = :medicineId " +
           "AND po.status IN ('PENDING', 'APPROVED', 'SHIPPED')")
    boolean existsActivePOForPharmacyAndMedicine(
            @Param("pharmacyId") Long pharmacyId,
            @Param("medicineId") Long medicineId);
}
