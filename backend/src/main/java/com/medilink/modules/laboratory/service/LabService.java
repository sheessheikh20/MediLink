package com.medilink.modules.laboratory.service;

import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.User;
import com.medilink.modules.laboratory.dto.*;
import com.medilink.core.events.EventPublisher;
import com.medilink.core.events.LabBookingCreatedEvent;
import com.medilink.core.events.LabReportUploadedEvent;
import com.medilink.modules.laboratory.model.Lab;
import com.medilink.modules.laboratory.model.LabBooking;
import com.medilink.modules.laboratory.model.LabReport;
import com.medilink.modules.laboratory.model.LabTest;
import com.medilink.modules.laboratory.repository.LabBookingRepository;
import com.medilink.modules.laboratory.repository.LabReportRepository;
import com.medilink.modules.laboratory.repository.LabRepository;
import com.medilink.modules.laboratory.repository.LabTestRepository;
import com.medilink.repository.UserRepository;
import com.medilink.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LabService {

    @Autowired
    private LabRepository labRepository;

    @Autowired
    private LabTestRepository labTestRepository;

    @Autowired
    private LabBookingRepository labBookingRepository;

    @Autowired
    private LabReportRepository labReportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventPublisher eventPublisher;

    @Autowired
    private AuditLogService auditLogService;

    public Lab getMyLab(User owner) {
        return labRepository.findByOwnerId(owner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No lab associated with this user account"));
    }

    public List<LabResponse> findNearbyLabs(Double lat, Double lng, Double radius) {
        return labRepository.findNearbyLabs(lat, lng, radius)
                .stream().map(LabResponse::new).collect(Collectors.toList());
    }

    public List<LabTestResponse> getLabTests(Long labId) {
        return labTestRepository.findByLabId(labId)
                .stream().map(LabTestResponse::new).collect(Collectors.toList());
    }

    @Transactional
    public LabBookingResponse bookTest(LabBookingRequest req, User patient) {
        Lab lab = labRepository.findById(req.getLabId())
                .orElseThrow(() -> new ResourceNotFoundException("Lab not found"));
        LabTest test = labTestRepository.findById(req.getTestId())
                .orElseThrow(() -> new ResourceNotFoundException("Lab test not found"));

        if (!test.getLab().getId().equals(lab.getId())) {
            throw new BadRequestException("Requested test does not belong to the selected lab");
        }

        LabBooking booking = new LabBooking(
                patient,
                lab,
                test,
                req.getScheduledDate(),
                req.getIsHomeCollection(),
                req.getCollectionAddress()
        );

        LabBooking saved = labBookingRepository.save(booking);

        // Publish event to decouple notifications
        eventPublisher.publish(new LabBookingCreatedEvent(
                patient.getId(),
                saved.getId(),
                patient.getId(),
                lab.getId(),
                lab.getName(),
                test.getId(),
                test.getName(),
                saved.getScheduledDate()
        ));

        auditLogService.logEvent(patient, "LAB_BOOKING_CREATE", null, null,
                "Booked lab test: " + test.getName() + " at " + lab.getName());

        return new LabBookingResponse(saved, null);
    }

    public List<LabBookingResponse> getPatientBookings(User patient) {
        return labBookingRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId())
                .stream()
                .map(b -> {
                    LabReport report = labReportRepository.findByLabBookingId(b.getId()).orElse(null);
                    return new LabBookingResponse(b, report);
                }).collect(Collectors.toList());
    }

    public List<LabBookingResponse> getLabBookings(Long labId) {
        return labBookingRepository.findByLabIdOrderByCreatedAtDesc(labId)
                .stream()
                .map(b -> {
                    LabReport report = labReportRepository.findByLabBookingId(b.getId()).orElse(null);
                    return new LabBookingResponse(b, report);
                }).collect(Collectors.toList());
    }

    @Transactional
    public LabBookingResponse collectSample(Long bookingId, User staff) {
        LabBooking booking = labBookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab booking not found"));

        // Verify ownership/staff role
        if (!booking.getLab().getOwner().getId().equals(staff.getId())) {
            throw new BadRequestException("Unauthorized access to this laboratory booking");
        }

        if (!"PENDING".equalsIgnoreCase(booking.getStatus())) {
            throw new BadRequestException("Cannot collect sample: status is not PENDING");
        }

        booking.setStatus("SAMPLE_COLLECTED");
        booking.setSampleCollectedAt(java.time.LocalDateTime.now());
        LabBooking saved = labBookingRepository.save(booking);

        auditLogService.logEvent(staff, "LAB_SAMPLE_COLLECT", null, null,
                "Collected sample for booking #" + bookingId);

        LabReport report = labReportRepository.findByLabBookingId(bookingId).orElse(null);
        return new LabBookingResponse(saved, report);
    }

    @Transactional
    public LabBookingResponse uploadReport(Long bookingId, LabReportUploadRequest req, User staff) {
        LabBooking booking = labBookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab booking not found"));

        if (!booking.getLab().getOwner().getId().equals(staff.getId())) {
            throw new BadRequestException("Unauthorized access to this laboratory booking");
        }

        booking.setStatus("COMPLETED");
        LabBooking savedBooking = labBookingRepository.save(booking);

        LabReport report = labReportRepository.findByLabBookingId(bookingId).orElse(new LabReport());
        report.setLabBooking(savedBooking);
        report.setReportUrl(req.getReportUrl());
        report.setNotes(req.getNotes());
        report.setVerifiedBy(staff);
        report.setUploadedAt(java.time.LocalDateTime.now());
        LabReport savedReport = labReportRepository.save(report);

        // Publish report uploaded event
        eventPublisher.publish(new LabReportUploadedEvent(
                staff.getId(),
                savedReport.getId(),
                savedBooking.getId(),
                savedBooking.getPatient().getId(),
                savedBooking.getLab().getId(),
                savedBooking.getLabTest().getName(),
                savedReport.getReportUrl(),
                savedReport.getNotes()
        ));

        auditLogService.logEvent(staff, "LAB_REPORT_UPLOAD", null, null,
                "Uploaded report for booking #" + bookingId);

        return new LabBookingResponse(savedBooking, savedReport);
    }
}
