package com.medilink.service;

import com.medilink.dto.TransferRequestDto;
import com.medilink.dto.TransferRequestResponse;
import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class TransferService {

    @Autowired
    private MedicineTransferRequestRepository transferRepository;

    @Autowired
    private TransferItemRepository transferItemRepository;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.medilink.core.events.EventPublisher eventPublisher;

    /** Find nearby pharmacies that stock the requested medicine with sufficient quantity */
    public List<TransferRequestResponse.TransferItemDto> searchFulfillmentOptions(Long requestingPharmacyId, Long medicineId, Integer quantity) {
        Pharmacy requestingPharmacy = pharmacyRepository.findById(requestingPharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        List<Inventory> options = inventoryRepository.findNearbyPharmaciesWithMedicine(
                medicineId, quantity,
                requestingPharmacy.getLatitude(), requestingPharmacy.getLongitude(),
                requestingPharmacyId);

        return options.stream().map(inv -> {
            TransferRequestResponse.TransferItemDto dto = new TransferRequestResponse.TransferItemDto();
            dto.setMedicineId(inv.getMedicine().getId());
            dto.setMedicineName(inv.getMedicine().getName());
            dto.setQuantity(inv.getQuantity());
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public TransferRequestResponse createTransferRequest(TransferRequestDto req, User patient) {
        Pharmacy requesting = pharmacyRepository.findById(req.getRequestingPharmacyId())
                .orElseThrow(() -> new ResourceNotFoundException("Requesting pharmacy not found"));

        Medicine medicine = medicineRepository.findById(req.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found"));

        // Find best fulfillment pharmacy (nearest with adequate stock)
        List<Inventory> options = inventoryRepository.findNearbyPharmaciesWithMedicine(
                req.getMedicineId(), req.getQuantity(),
                requesting.getLatitude(), requesting.getLongitude(),
                requesting.getId());

        if (options.isEmpty()) {
            throw new BadRequestException("No nearby pharmacies found with sufficient stock of this medicine.");
        }

        Inventory fulfillmentStock = options.get(0);
        Pharmacy fulfillmentPharmacy = fulfillmentStock.getPharmacy();

        // Reserve stock at fulfillment pharmacy
        fulfillmentStock.setQuantity(fulfillmentStock.getQuantity() - req.getQuantity());
        inventoryRepository.save(fulfillmentStock);

        // Create transfer request
        MedicineTransferRequest transfer = new MedicineTransferRequest(requesting, fulfillmentPharmacy, patient);
        String otp = String.valueOf(1000 + new Random().nextInt(9000));
        transfer.setPickupOtp(otp);
        MedicineTransferRequest savedTransfer = transferRepository.save(transfer);

        // Create transfer item line
        TransferItem item = new TransferItem(savedTransfer, medicine, req.getQuantity(), fulfillmentStock);
        transferItemRepository.save(item);

        // Notify fulfillment pharmacy
        Notification notify = new Notification(
                fulfillmentPharmacy.getOwner(),
                "Incoming Transfer Request",
                "Patient " + (patient != null ? patient.getName() : "Unknown") + " needs " + req.getQuantity() +
                        " unit(s) of " + medicine.getName() + " via transfer from " + requesting.getName() +
                        ". Transfer ID: #" + savedTransfer.getId(),
                "ALERT"
        );
        notificationRepository.save(notify);

        // Publish event
        eventPublisher.publish(new com.medilink.core.events.TransferRequestedEvent(
                patient != null ? patient.getId() : null,
                savedTransfer.getId(),
                requesting.getId(),
                fulfillmentPharmacy.getId(),
                patient != null ? patient.getId() : null
        ));

        auditLogService.logEvent(patient, "TRANSFER_REQUEST_CREATE", null, null,
                "Transfer request #" + savedTransfer.getId() + " created for " + medicine.getName());

        return buildResponse(savedTransfer);
    }

    @Transactional
    public TransferRequestResponse updateTransferStatus(Long transferId, String status, User user) {
        MedicineTransferRequest transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new ResourceNotFoundException("Transfer request not found"));

        String previousStatus = transfer.getStatus();
        transfer.setStatus(status.toUpperCase());

        // If REJECTED — restore the reserved stock
        if ("REJECTED".equalsIgnoreCase(status)) {
            List<TransferItem> items = transferItemRepository.findByTransferRequestId(transferId);
            for (TransferItem item : items) {
                if (item.getReservedInventory() != null) {
                    Inventory inv = item.getReservedInventory();
                    inv.setQuantity(inv.getQuantity() + item.getQuantity());
                    inventoryRepository.save(inv);
                }
            }
        }

        transferRepository.save(transfer);

        // Notify patient
        if (transfer.getPatient() != null) {
            Notification notify = new Notification(
                    transfer.getPatient(),
                    "Transfer Request #" + transferId + " Update",
                    "Your inter-pharmacy transfer for " + transfer.getFulfillmentPharmacy().getName() +
                            " has been updated to: " + status.toUpperCase() +
                            (status.equalsIgnoreCase("ACCEPTED") ? ". Your pickup OTP is: " + transfer.getPickupOtp() : ""),
                    "SYSTEM"
            );
            notificationRepository.save(notify);
        }

        // Publish event if complete/rejected/expired
        if ("COMPLETED".equalsIgnoreCase(status) || "REJECTED".equalsIgnoreCase(status) || "EXPIRED".equalsIgnoreCase(status)) {
            eventPublisher.publish(new com.medilink.core.events.TransferCompletedEvent(
                    user.getId(),
                    transfer.getId(),
                    transfer.getRequestingPharmacy().getId(),
                    transfer.getFulfillmentPharmacy().getId(),
                    status.toUpperCase()
            ));
        }

        auditLogService.logEvent(user, "TRANSFER_STATUS_UPDATE", null, null,
                "Transfer #" + transferId + " updated from " + previousStatus + " to " + status);

        return buildResponse(transfer);
    }

    public List<TransferRequestResponse> getIncomingTransfers(Long pharmacyId) {
        return transferRepository.findByFulfillmentPharmacyIdOrderByCreatedAtDesc(pharmacyId)
                .stream().map(this::buildResponse).collect(Collectors.toList());
    }

    public List<TransferRequestResponse> getOutgoingTransfers(Long pharmacyId) {
        return transferRepository.findByRequestingPharmacyIdOrderByCreatedAtDesc(pharmacyId)
                .stream().map(this::buildResponse).collect(Collectors.toList());
    }

    public List<TransferRequestResponse> getPatientTransfers(Long patientId) {
        return transferRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream().map(this::buildResponse).collect(Collectors.toList());
    }

    private TransferRequestResponse buildResponse(MedicineTransferRequest transfer) {
        List<TransferRequestResponse.TransferItemDto> items = transferItemRepository
                .findByTransferRequestId(transfer.getId())
                .stream()
                .map(TransferRequestResponse.TransferItemDto::new)
                .collect(Collectors.toList());
        return new TransferRequestResponse(transfer, items);
    }
}
