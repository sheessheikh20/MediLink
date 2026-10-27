package com.medilink.modules.doctor.repository;

import com.medilink.modules.doctor.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctorIdOrderByScheduledAtAsc(Long doctorId);
    List<Appointment> findByPatientIdOrderByScheduledAtDesc(Long patientId);
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, String status);

    /** Conflict detection — is the doctor already booked within 30-min window? */
    @Query("SELECT COUNT(a) > 0 FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.status NOT IN ('CANCELLED') " +
           "AND a.scheduledAt BETWEEN :from AND :to")
    boolean existsConflict(@Param("doctorId") Long doctorId,
                           @Param("from") LocalDateTime from,
                           @Param("to") LocalDateTime to);

    /** Doctor calendar — all appointments for a date range */
    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.scheduledAt BETWEEN :from AND :to ORDER BY a.scheduledAt ASC")
    List<Appointment> findDoctorCalendar(@Param("doctorId") Long doctorId,
                                          @Param("from") LocalDateTime from,
                                          @Param("to") LocalDateTime to);
}
