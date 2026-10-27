package com.medilink.core.scheduler;

import com.medilink.model.Reservation;
import com.medilink.model.ReservationItem;
import com.medilink.model.Inventory;
import com.medilink.model.Notification;
import com.medilink.model.Order;
import com.medilink.model.MedicineTransferRequest;
import com.medilink.model.TransferItem;
import com.medilink.repository.ReservationRepository;
import com.medilink.repository.ReservationItemRepository;
import com.medilink.repository.InventoryRepository;
import com.medilink.repository.NotificationRepository;
import com.medilink.repository.OrderRepository;
import com.medilink.repository.MedicineTransferRequestRepository;
import com.medilink.repository.TransferItemRepository;
import com.medilink.service.OrderService;
import com.medilink.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class SchedulerService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ReservationItemRepository reservationItemRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private MedicineTransferRequestRepository transferRepository;

    @Autowired
    private TransferItemRepository transferItemRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.medilink.core.events.EventPublisher eventPublisher;

    /** Expire reservations past expiresAt */
    @Scheduled(cron = "${medilink.scheduler.reservation-expiry.cron:0 */15 * * * *}")
    @Transactional
    public void expireReservations() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> expired = reservationRepository.findByStatusAndExpiresAtBefore("PENDING", now);
        for (Reservation r : expired) {
            r.setStatus("EXPIRED");
            reservationRepository.save(r);

            // Restore stock
            List<ReservationItem> items = reservationItemRepository.findByReservationId(r.getId());
            for (ReservationItem item : items) {
                List<Inventory> stocks = inventoryRepository.findByPharmacyIdAndMedicineId(
                        r.getPharmacy().getId(), item.getMedicine().getId());
                if (!stocks.isEmpty()) {
                    Inventory stock = stocks.get(0);
                    stock.setQuantity(stock.getQuantity() + item.getQuantity());
                    inventoryRepository.save(stock);
                }
            }

            // Notify patient
            Notification notify = new Notification(
                    r.getPatient(),
                    "Reservation Expired",
                    "Your reservation " + r.getQrCodeToken() + " has expired.",
                    "SYSTEM"
            );
            notificationRepository.save(notify);

            // Publish Event
            eventPublisher.publish(new com.medilink.core.events.ReservationExpiredEvent(
                    null,
                    r.getId(),
                    r.getPatient() != null ? r.getPatient().getId() : null,
                    r.getQrCodeToken()
            ));

            auditLogService.logEvent(null, "RESERVATION_AUTO_EXPIRE", null, null, "Auto-expired reservation: " + r.getQrCodeToken());
        }
    }

    /** Cancel unpaid orders after 30 minutes */
    @Scheduled(cron = "${medilink.scheduler.unpaid-order.cron:0 */30 * * * *}")
    public void cancelUnpaidOrders() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(30);
        List<Order> unpaid = orderRepository.findByStatusAndPaymentStatusAndCreatedAtBefore("PENDING", "PENDING", threshold);
        for (Order order : unpaid) {
            try {
                orderService.cancelExpiredOrder(order.getId());
            } catch (Exception e) {
                // log or ignore
            }
        }
    }

    /** Expire transfer requests past expiresAt */
    @Scheduled(cron = "${medilink.scheduler.transfer-expiry.cron:0 */15 * * * *}")
    @Transactional
    public void expireTransfers() {
        LocalDateTime now = LocalDateTime.now();
        List<MedicineTransferRequest> expired = transferRepository.findByStatusInAndExpiresAtBefore(
                Arrays.asList("PENDING", "ACCEPTED"), now);
        for (MedicineTransferRequest tr : expired) {
            tr.setStatus("EXPIRED");
            transferRepository.save(tr);

            // Restore the reserved stock
            List<TransferItem> items = transferItemRepository.findByTransferRequestId(tr.getId());
            for (TransferItem item : items) {
                if (item.getReservedInventory() != null) {
                    Inventory inv = item.getReservedInventory();
                    inv.setQuantity(inv.getQuantity() + item.getQuantity());
                    inventoryRepository.save(inv);
                }
            }

            // Notify patient
            if (tr.getPatient() != null) {
                Notification notify = new Notification(
                        tr.getPatient(),
                        "Transfer Request Expired",
                        "Your inter-pharmacy transfer request #" + tr.getId() + " has expired.",
                        "SYSTEM"
                );
                notificationRepository.save(notify);
            }
            auditLogService.logEvent(null, "TRANSFER_AUTO_EXPIRE", null, null, "Auto-expired transfer request #" + tr.getId());
        }
    }
}
