package com.medilink.modules.laboratory.repository;

import com.medilink.modules.laboratory.model.LabReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabReportRepository extends JpaRepository<LabReport, Long> {
    Optional<LabReport> findByLabBookingId(Long bookingId);
    List<LabReport> findByLabBookingPatientIdOrderByUploadedAtDesc(Long patientId);
}
