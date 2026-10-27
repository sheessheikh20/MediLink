package com.medilink.repository;

import com.medilink.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Order> findByPharmacyIdOrderByCreatedAtDesc(Long pharmacyId);
    List<Order> findByStatusOrderByCreatedAtDesc(String status);
    List<Order> findByStatusAndDeliveryPartnerIsNullOrderByCreatedAtDesc(String status);
    List<Order> findByDeliveryPartnerIdOrderByCreatedAtDesc(Long partnerId);
    List<Order> findByStatusAndPaymentStatusAndCreatedAtBefore(String status, String paymentStatus, java.time.LocalDateTime threshold);
}
