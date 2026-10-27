package com.medilink.repository;

import com.medilink.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Reservation> findByPharmacyIdOrderByCreatedAtDesc(Long pharmacyId);
    Optional<Reservation> findByQrCodeToken(String qrCodeToken);
    List<Reservation> findByStatusAndExpiresAtBefore(String status, LocalDateTime threshold);
}
