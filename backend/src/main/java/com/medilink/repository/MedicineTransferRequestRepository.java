package com.medilink.repository;

import com.medilink.model.MedicineTransferRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineTransferRequestRepository extends JpaRepository<MedicineTransferRequest, Long> {
    List<MedicineTransferRequest> findByRequestingPharmacyIdOrderByCreatedAtDesc(Long pharmacyId);
    List<MedicineTransferRequest> findByFulfillmentPharmacyIdOrderByCreatedAtDesc(Long pharmacyId);
    List<MedicineTransferRequest> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<MedicineTransferRequest> findByFulfillmentPharmacyIdAndStatus(Long pharmacyId, String status);
    List<MedicineTransferRequest> findByStatusInAndExpiresAtBefore(List<String> statuses, java.time.LocalDateTime now);
}
