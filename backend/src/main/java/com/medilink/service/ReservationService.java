package com.medilink.service;

import com.medilink.dto.*;
import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.exception.UnauthorizedException;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ReservationItemRepository reservationItemRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PrescriptionItemRepository prescriptionItemRepository;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.medilink.core.events.EventPublisher eventPublisher;

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, User patient) {
        Pharmacy pharmacy = pharmacyRepository.findById(request.getPharmacyId())
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        String qrToken = "ML-QR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        Reservation reservation = new Reservation(
                patient,
                pharmacy,
                qrToken,
                request.getPickupSlot(),
                expiresAt
        );

        Reservation savedReservation = reservationRepository.save(reservation);
        List<ReservationItemResponse> itemResponses = new ArrayList<>();

        for (ReservationRequest.Item itemReq : request.getItems()) {
            List<Inventory> stocks = inventoryRepository.findByPharmacyIdAndMedicineId(
                    request.getPharmacyId(), itemReq.getMedicineId());

            if (stocks.isEmpty()) {
                throw new BadRequestException("Medicine ID " + itemReq.getMedicineId() + " is not in store inventory");
            }

            // Find stock batch with enough quantity
            Inventory targetStock = stocks.stream()
                    .filter(s -> s.getQuantity() >= itemReq.getQuantity())
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException("Insufficient quantity in stock for medicine ID " + itemReq.getMedicineId()));

            if (targetStock.getMedicine().getIsPrescriptionRequired()) {
                List<Prescription> userApprovedPrescriptions = prescriptionRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId());
                boolean hasApprovedPrescriptionForMed = userApprovedPrescriptions.stream()
                        .filter(p -> "APPROVED".equalsIgnoreCase(p.getStatus()))
                        .flatMap(p -> prescriptionItemRepository.findByPrescriptionId(p.getId()).stream())
                        .anyMatch(item -> item.getMedicineName().toLowerCase().contains(targetStock.getMedicine().getName().toLowerCase()) 
                                       || targetStock.getMedicine().getName().toLowerCase().contains(item.getMedicineName().toLowerCase()));

                if (!hasApprovedPrescriptionForMed) {
                    throw new BadRequestException("Prescription required for medicine: " + targetStock.getMedicine().getName() + ". Please upload your prescription first.");
                }
            }

            // Deduct inventory stock immediately
            targetStock.setQuantity(targetStock.getQuantity() - itemReq.getQuantity());
            inventoryRepository.save(targetStock);

            // Price calculation with discount
            BigDecimal discountFactor = BigDecimal.ONE.subtract(
                    targetStock.getDiscountPercentage().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
            );
            BigDecimal price = targetStock.getSellingPrice().multiply(discountFactor).setScale(2, RoundingMode.HALF_UP);

            ReservationItem resItem = new ReservationItem(
                    savedReservation,
                    targetStock.getMedicine(),
                    itemReq.getQuantity(),
                    price
            );

            ReservationItem savedItem = reservationItemRepository.save(resItem);
            itemResponses.add(new ReservationItemResponse(savedItem));

            // Low stock trigger notification to owner if inventory quantity drops below threshold
            if (targetStock.getQuantity() <= targetStock.getLowStockThreshold()) {
                Notification alert = new Notification(
                        pharmacy.getOwner(),
                        "Low Stock Alert: " + targetStock.getMedicine().getName(),
                        "Stock depleted to " + targetStock.getQuantity() + " due to booking " + qrToken,
                        "ALERT"
                );
                notificationRepository.save(alert);
            }
        }

        // Send notifications
        Notification patientNotification = new Notification(
                patient,
                "Reservation Placed successfully",
                "Your reservation " + qrToken + " is ready for pickup at " + pharmacy.getName() + ".",
                "BOOKING"
        );
        notificationRepository.save(patientNotification);

        Notification ownerNotification = new Notification(
                pharmacy.getOwner(),
                "New Booking Received",
                "A new reservation " + qrToken + " has been booked by " + patient.getName(),
                "BOOKING"
        );
        notificationRepository.save(ownerNotification);

        // Publish ReservationCreatedEvent
        eventPublisher.publish(new com.medilink.core.events.ReservationCreatedEvent(
                patient.getId(),
                savedReservation.getId(),
                patient.getId(),
                pharmacy.getId(),
                qrToken,
                expiresAt
        ));

        auditLogService.logEvent(patient, "RESERVATION_CREATE", null, null,
                "Created reservation: " + qrToken + " at pharmacy ID " + pharmacy.getId());

        return new ReservationResponse(savedReservation, itemResponses);
    }

    @Transactional
    public ReservationResponse verifyPickup(Long id, User employee) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        Pharmacy pharmacy = reservation.getPharmacy();
        if (!pharmacy.getOwner().getId().equals(employee.getId()) && employee.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized: only pharmacy staff can verify collections");
        }

        if (!"PENDING".equalsIgnoreCase(reservation.getStatus())) {
            throw new BadRequestException("Reservation is not in PENDING state (Status: " + reservation.getStatus() + ")");
        }

        reservation.setStatus("COMPLETED");
        Reservation completed = reservationRepository.save(reservation);

        List<ReservationItemResponse> itemResponses = reservationItemRepository.findByReservationId(id)
                .stream().map(ReservationItemResponse::new).collect(Collectors.toList());

        Notification clientNotification = new Notification(
                reservation.getPatient(),
                "Reservation Collected",
                "You have successfully picked up your medicine reservation " + reservation.getQrCodeToken() + ".",
                "BOOKING"
        );
        notificationRepository.save(clientNotification);

        auditLogService.logEvent(employee, "RESERVATION_COLLECT", null, null,
                "Completed collection for reservation ID: " + id);

        return new ReservationResponse(completed, itemResponses);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long id, User user) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (!reservation.getPatient().getId().equals(user.getId()) 
                && !reservation.getPharmacy().getOwner().getId().equals(user.getId()) 
                && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized access to cancel reservation");
        }

        if (!"PENDING".equalsIgnoreCase(reservation.getStatus())) {
            throw new BadRequestException("Cannot cancel non-pending reservation");
        }

        reservation.setStatus("CANCELLED");
        Reservation cancelled = reservationRepository.save(reservation);

        // Restore inventory stock count
        List<ReservationItem> items = reservationItemRepository.findByReservationId(id);
        for (ReservationItem item : items) {
            List<Inventory> stocks = inventoryRepository.findByPharmacyIdAndMedicineId(
                    reservation.getPharmacy().getId(), item.getMedicine().getId());
            if (!stocks.isEmpty()) {
                Inventory stock = stocks.get(0); // Restore to first batch
                stock.setQuantity(stock.getQuantity() + item.getQuantity());
                inventoryRepository.save(stock);
            }
        }

        List<ReservationItemResponse> itemResponses = items.stream()
                .map(ReservationItemResponse::new).collect(Collectors.toList());

        Notification clientNotification = new Notification(
                reservation.getPatient(),
                "Reservation Cancelled",
                "Reservation " + reservation.getQrCodeToken() + " has been cancelled.",
                "BOOKING"
        );
        notificationRepository.save(clientNotification);

        auditLogService.logEvent(user, "RESERVATION_CANCEL", null, null,
                "Cancelled reservation: " + reservation.getQrCodeToken());

        return new ReservationResponse(cancelled, itemResponses);
    }

    public List<ReservationResponse> getPatientReservations(Long patientId) {
        return reservationRepository.findByPatientIdOrderByCreatedAtDesc(patientId).stream()
                .map(res -> {
                    List<ReservationItemResponse> items = reservationItemRepository.findByReservationId(res.getId())
                            .stream().map(ReservationItemResponse::new).collect(Collectors.toList());
                    return new ReservationResponse(res, items);
                }).collect(Collectors.toList());
    }

    public List<ReservationResponse> getPharmacyReservations(Long pharmacyId) {
        return reservationRepository.findByPharmacyIdOrderByCreatedAtDesc(pharmacyId).stream()
                .map(res -> {
                    List<ReservationItemResponse> items = reservationItemRepository.findByReservationId(res.getId())
                            .stream().map(ReservationItemResponse::new).collect(Collectors.toList());
                    return new ReservationResponse(res, items);
                }).collect(Collectors.toList());
    }
}
