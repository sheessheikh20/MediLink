package com.medilink.modules.doctor.service;

import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.Doctor;
import com.medilink.model.Notification;
import com.medilink.model.Role;
import com.medilink.model.User;
import com.medilink.modules.doctor.dto.AppointmentRequest;
import com.medilink.modules.doctor.dto.AppointmentResponse;
import com.medilink.modules.doctor.dto.CompleteAppointmentRequest;
import com.medilink.modules.doctor.model.Appointment;
import com.medilink.modules.doctor.repository.AppointmentRepository;
import com.medilink.repository.DoctorRepository;
import com.medilink.repository.NotificationRepository;
import com.medilink.repository.UserRepository;
import com.medilink.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogService auditLogService;

    public List<AppointmentResponse> listDoctors() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.DOCTOR)
                .map(u -> {
                    AppointmentResponse r = new AppointmentResponse();
                    r.setDoctorId(u.getId());
                    r.setDoctorName(u.getName());
                    r.setDoctorEmail(u.getEmail());
                    doctorRepository.findById(u.getId()).ifPresent(d -> {
                        r.setSpecialization(d.getSpecialization());
                        r.setConsultationFee(d.getConsultationFee());
                    });
                    return r;
                }).collect(Collectors.toList());
    }

    @Transactional
    public AppointmentResponse book(AppointmentRequest req, User patient) {
        User doctor = userRepository.findById(req.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        if (doctor.getRole() != Role.DOCTOR) {
            throw new BadRequestException("Requested user is not a registered doctor.");
        }

        // Conflict detection — 30-minute slots
        LocalDateTime from = req.getScheduledAt();
        LocalDateTime to = req.getScheduledAt().plusMinutes(30);
        boolean conflict = appointmentRepository.existsConflict(doctor.getId(), from, to);
        if (conflict) {
            throw new BadRequestException("This slot is already booked. Please choose a different time.");
        }

        // Get doctor's fee from their profile
        java.math.BigDecimal fee = doctorRepository.findById(doctor.getId())
                .map(Doctor::getConsultationFee)
                .orElse(java.math.BigDecimal.ZERO);

        Appointment appointment = new Appointment(doctor, patient, req.getScheduledAt(), fee,
                req.getChiefComplaint(), req.getIsTeleconsult());
        Appointment saved = appointmentRepository.save(appointment);

        // Notify doctor
        Notification notify = new Notification(doctor,
                "New Appointment Booked",
                "Patient " + patient.getName() + " has booked an appointment on " +
                        req.getScheduledAt() + ". Complaint: " + req.getChiefComplaint(),
                "SYSTEM");
        notificationRepository.save(notify);

        auditLogService.logEvent(patient, "APPOINTMENT_BOOK", null, null,
                "Appointment #" + saved.getId() + " booked with Dr. " + doctor.getName());

        return new AppointmentResponse(saved);
    }

    @Transactional
    public AppointmentResponse confirm(Long id, User doctor) {
        Appointment a = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        a.setStatus("CONFIRMED");
        Appointment saved = appointmentRepository.save(a);

        Notification notify = new Notification(a.getPatient(),
                "Appointment Confirmed",
                "Your appointment with Dr. " + doctor.getName() + " on " + a.getScheduledAt() + " has been confirmed.",
                "SYSTEM");
        notificationRepository.save(notify);

        return new AppointmentResponse(saved);
    }

    @Transactional
    public AppointmentResponse complete(Long id, CompleteAppointmentRequest req, User doctor) {
        Appointment a = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        a.setStatus("COMPLETED");
        a.setNotes(req.getNotes());
        Appointment saved = appointmentRepository.save(a);

        Notification notify = new Notification(a.getPatient(),
                "Consultation Completed",
                "Your consultation with Dr. " + doctor.getName() + " is complete. Notes: " + req.getNotes(),
                "SYSTEM");
        notificationRepository.save(notify);

        auditLogService.logEvent(doctor, "APPOINTMENT_COMPLETE", null, null,
                "Appointment #" + id + " completed.");

        return new AppointmentResponse(saved);
    }

    @Transactional
    public AppointmentResponse cancel(Long id, User user) {
        Appointment a = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        a.setStatus("CANCELLED");
        return new AppointmentResponse(appointmentRepository.save(a));
    }

    public List<AppointmentResponse> getDoctorCalendar(User doctor) {
        LocalDateTime from = LocalDateTime.now().minusDays(7);
        LocalDateTime to = LocalDateTime.now().plusDays(30);
        return appointmentRepository.findDoctorCalendar(doctor.getId(), from, to)
                .stream().map(AppointmentResponse::new).collect(Collectors.toList());
    }

    public List<AppointmentResponse> getPatientHistory(User patient) {
        return appointmentRepository.findByPatientIdOrderByScheduledAtDesc(patient.getId())
                .stream().map(AppointmentResponse::new).collect(Collectors.toList());
    }
}
