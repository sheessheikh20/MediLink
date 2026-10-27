package com.medilink.service;

import com.medilink.dto.PrescriptionItemResponse;
import com.medilink.dto.PrescriptionResponse;
import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.exception.UnauthorizedException;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PrescriptionItemRepository prescriptionItemRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.medilink.core.events.EventPublisher eventPublisher;

    private final Path fileStorageLocation = Paths.get("uploads/prescriptions").toAbsolutePath().normalize();

    public PrescriptionService() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @Transactional
    public PrescriptionResponse uploadPrescription(MultipartFile file, User patient) {
        if (file.isEmpty()) {
            throw new BadRequestException("Failed to store empty file.");
        }

        // Store file locally
        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        try {
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BadRequestException("Could not store file " + fileName + ". Please try again!");
        }

        // Mock OCR text extraction
        String ocrText = "EXTRACTED PRESCRIPTION TEXT:\n" +
                "Date: 2026-07-18\n" +
                "Prescriber: Dr. Sarah Smith (MD, Cardiology)\n" +
                "Rx:\n" +
                "1. Amoxicillin 500mg - 1 capsule daily for 5 days\n" +
                "2. Paracetamol 650mg - 1 tablet twice daily for 3 days";

        // Mock AI clinical report analysis
        List<String> warnings = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();

        // Check patient allergens
        com.medilink.model.Patient patientDetails = patientRepository.findById(patient.getId()).orElse(null);
        if (patientDetails != null && patientDetails.getMedicalHistory() != null && 
            patientDetails.getMedicalHistory().toLowerCase().contains("allergy")) {
            warnings.add("[CRITICAL ALLERGY ALERT] Patient history indicates medication allergy. Cross-check penicillin compatibility.");
        }

        // Perform mock interactions checks
        warnings.add("[INFO CHECK] No severe drug-to-drug interactions detected between Amoxicillin and Paracetamol.");
        suggestions.add("Suggest generic Amoxicillin brand Calpol/Amoxil for cheaper price holds.");

        String aiReportJson = String.format(
                "{\"warnings\": %s, \"suggestions\": %s}",
                warnings.stream().map(w -> "\"" + w + "\"").collect(Collectors.toList()).toString(),
                suggestions.stream().map(s -> "\"" + s + "\"").collect(Collectors.toList()).toString()
        );

        Prescription prescription = new Prescription(
                patient,
                "Dr. Sarah Smith",
                fileName,
                ocrText,
                aiReportJson
        );

        Prescription saved = prescriptionRepository.save(prescription);

        // Add extracted items
        List<PrescriptionItem> items = new ArrayList<>();
        items.add(new PrescriptionItem(saved, "Amoxicillin", "500mg", "1 capsule daily", "5 days"));
        items.add(new PrescriptionItem(saved, "Paracetamol", "650mg", "1 tablet twice daily", "3 days"));
        
        for (PrescriptionItem item : items) {
            prescriptionItemRepository.save(item);
        }

        List<PrescriptionItemResponse> itemResponses = items.stream()
                .map(PrescriptionItemResponse::new)
                .collect(Collectors.toList());

        // Notify patient
        Notification note = new Notification(
                patient,
                "Prescription Uploaded",
                "Prescription document stored and parsed successfully. Awaiting pharmacist approval.",
                "INFO"
        );
        notificationRepository.save(note);

        // Publish event
        eventPublisher.publish(new com.medilink.core.events.PrescriptionUploadedEvent(
                patient.getId(),
                saved.getId(),
                patient.getId(),
                fileName
        ));

        auditLogService.logEvent(patient, "PRESCRIPTION_UPLOAD", null, null,
                "Uploaded prescription document: " + file.getOriginalFilename());

        return new PrescriptionResponse(saved, itemResponses);
    }

    @Transactional
    public PrescriptionResponse approvePrescription(Long id, User employee) {
        if (employee.getRole() != Role.PHARMACIST && employee.getRole() != Role.OWNER && employee.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized to verify medical prescriptions");
        }

        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found"));

        prescription.setStatus("APPROVED");
        Prescription saved = prescriptionRepository.save(prescription);

        List<PrescriptionItemResponse> items = prescriptionItemRepository.findByPrescriptionId(id)
                .stream().map(PrescriptionItemResponse::new).collect(Collectors.toList());

        // Notify patient
        Notification note = new Notification(
                prescription.getPatient(),
                "Prescription Approved",
                "Your prescription document has been approved by our pharmacy pharmacist.",
                "INFO"
        );
        notificationRepository.save(note);

        // Publish event
        eventPublisher.publish(new com.medilink.core.events.PrescriptionApprovedEvent(
                employee.getId(),
                saved.getId(),
                prescription.getPatient() != null ? prescription.getPatient().getId() : null,
                employee.getId()
        ));

        auditLogService.logEvent(employee, "PRESCRIPTION_APPROVE", null, null,
                "Approved prescription ID: " + id);

        return new PrescriptionResponse(saved, items);
    }

    @Transactional
    public PrescriptionResponse rejectPrescription(Long id, User employee) {
        if (employee.getRole() != Role.PHARMACIST && employee.getRole() != Role.OWNER && employee.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized to verify medical prescriptions");
        }

        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found"));

        prescription.setStatus("REJECTED");
        Prescription saved = prescriptionRepository.save(prescription);

        List<PrescriptionItemResponse> items = prescriptionItemRepository.findByPrescriptionId(id)
                .stream().map(PrescriptionItemResponse::new).collect(Collectors.toList());

        // Notify patient
        Notification note = new Notification(
                prescription.getPatient(),
                "Prescription Rejected",
                "Your prescription document was rejected. Please upload a clear image of your doctor's script.",
                "ALERT"
        );
        notificationRepository.save(note);

        auditLogService.logEvent(employee, "PRESCRIPTION_REJECT", null, null,
                "Rejected prescription ID: " + id);

        return new PrescriptionResponse(saved, items);
    }

    public List<PrescriptionResponse> getPatientHistory(Long patientId) {
        return prescriptionRepository.findByPatientIdOrderByCreatedAtDesc(patientId).stream()
                .map(p -> {
                    List<PrescriptionItemResponse> items = prescriptionItemRepository.findByPrescriptionId(p.getId())
                            .stream().map(PrescriptionItemResponse::new).collect(Collectors.toList());
                    return new PrescriptionResponse(p, items);
                }).collect(Collectors.toList());
    }

    public List<PrescriptionResponse> getPendingReview() {
        return prescriptionRepository.findByStatusOrderByCreatedAtDesc("PENDING_REVIEW").stream()
                .map(p -> {
                    List<PrescriptionItemResponse> items = prescriptionItemRepository.findByPrescriptionId(p.getId())
                            .stream().map(PrescriptionItemResponse::new).collect(Collectors.toList());
                    return new PrescriptionResponse(p, items);
                }).collect(Collectors.toList());
    }
}
