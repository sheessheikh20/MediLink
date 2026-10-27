package com.medilink.modules.laboratory.repository;

import com.medilink.modules.laboratory.model.LabBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabBookingRepository extends JpaRepository<LabBooking, Long> {
    List<LabBooking> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<LabBooking> findByLabIdOrderByCreatedAtDesc(Long labId);
    List<LabBooking> findByLabIdAndStatusOrderByCreatedAtDesc(Long labId, String status);
}
