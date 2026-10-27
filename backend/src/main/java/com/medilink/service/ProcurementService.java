package com.medilink.service;

import com.medilink.dto.PurchaseOrderRequest;
import com.medilink.dto.PurchaseOrderResponse;
import com.medilink.dto.PurchaseOrderItemResponse;
import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProcurementService {

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private PurchaseOrderItemRepository purchaseOrderItemRepository;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private SupplierProductRepository supplierProductRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public PurchaseOrderResponse createPurchaseOrder(PurchaseOrderRequest request) {
        Pharmacy pharmacy = pharmacyRepository.findById(request.getPharmacyId())
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        BigDecimal total = BigDecimal.ZERO;
        List<PurchaseOrderItem> itemsToSave = new ArrayList<>();

        for (PurchaseOrderRequest.Item itemReq : request.getItems()) {
            SupplierProduct sp = supplierProductRepository.findBySupplierIdAndMedicineId(
                    supplier.getId(), itemReq.getMedicineId())
                    .orElseThrow(() -> new BadRequestException("Supplier does not supply medicine ID " + itemReq.getMedicineId()));

            BigDecimal linePrice = sp.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(linePrice);

            PurchaseOrderItem item = new PurchaseOrderItem(null, sp.getMedicine(), itemReq.getQuantity(), sp.getPrice());
            itemsToSave.add(item);
        }

        PurchaseOrder po = new PurchaseOrder(pharmacy, supplier, total);
        PurchaseOrder saved = purchaseOrderRepository.save(po);

        for (PurchaseOrderItem poi : itemsToSave) {
            poi.setPurchaseOrder(saved);
            purchaseOrderItemRepository.save(poi);
        }

        // Notify Supplier
        Notification sNote = new Notification(
                supplier.getOwner(),
                "Purchase Order Received",
                "New Purchase Order #" + saved.getId() + " from " + pharmacy.getName() + " for total: $" + total,
                "SYSTEM"
        );
        notificationRepository.save(sNote);

        auditLogService.logEvent(pharmacy.getOwner(), "PO_CREATE", null, null,
                "Created Purchase Order ID: " + saved.getId() + " to Supplier: " + supplier.getName());

        List<PurchaseOrderItemResponse> mappedItems = itemsToSave.stream()
                .map(PurchaseOrderItemResponse::new)
                .collect(Collectors.toList());

        return new PurchaseOrderResponse(saved, mappedItems);
    }

    @Transactional
    public PurchaseOrderResponse updatePOStatus(Long poId, String status, User user) {
        PurchaseOrder po = purchaseOrderRepository.findById(poId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order not found"));

        po.setStatus(status.toUpperCase());
        po.setUpdatedAt(LocalDateTime.now());
        PurchaseOrder saved = purchaseOrderRepository.save(po);

        // Replenish stock when status transitions to RECEIVED
        if ("RECEIVED".equalsIgnoreCase(status)) {
            List<PurchaseOrderItem> items = purchaseOrderItemRepository.findByPurchaseOrderId(poId);
            for (PurchaseOrderItem item : items) {
                List<Inventory> stocks = inventoryRepository.findByPharmacyIdAndMedicineId(
                        po.getPharmacy().getId(), item.getMedicine().getId());

                if (stocks.isEmpty()) {
                    // Create new inventory batch
                    Inventory newInv = new Inventory(
                            po.getPharmacy(),
                            item.getMedicine(),
                            item.getQuantity(),
                            "BATCH-PO-" + poId,
                            LocalDateTime.now().plusYears(2).toLocalDate(),
                            item.getPriceAtOrder(),
                            item.getPriceAtOrder().multiply(BigDecimal.valueOf(1.5)), // 50% mark up markup selling price
                            BigDecimal.ZERO,
                            10
                    );
                    inventoryRepository.save(newInv);
                } else {
                    // Increment existing batch quantity
                    Inventory existing = stocks.get(0);
                    existing.setQuantity(existing.getQuantity() + item.getQuantity());
                    inventoryRepository.save(existing);
                }
            }

            // Notify Supplier
            Notification sNote = new Notification(
                    po.getSupplier().getOwner(),
                    "Purchase Order Received By Pharmacy",
                    "Purchase Order #" + poId + " has been marked as received by " + po.getPharmacy().getName(),
                    "SYSTEM"
            );
            notificationRepository.save(sNote);
        }

        // Notify Pharmacy Owner
        Notification pNote = new Notification(
                po.getPharmacy().getOwner(),
                "Purchase Order Status Updated",
                "Your Purchase Order #" + poId + " to " + po.getSupplier().getName() + " is now: " + status,
                "SYSTEM"
        );
        notificationRepository.save(pNote);

        auditLogService.logEvent(user, "PO_STATUS_UPDATE", null, null,
                "Updated Purchase Order ID: " + poId + " status to: " + status);

        List<PurchaseOrderItemResponse> mappedItems = purchaseOrderItemRepository.findByPurchaseOrderId(poId)
                .stream().map(PurchaseOrderItemResponse::new).collect(Collectors.toList());

        return new PurchaseOrderResponse(saved, mappedItems);
    }

    @Transactional
    public void triggerAutoProcurement(Long pharmacyId, Long medicineId, Integer currentQty, Integer threshold) {
        if (currentQty >= threshold) {
            return;
        }

        // 1. Avoid duplicates by checking if active PO is already in transit
        boolean existsActive = purchaseOrderRepository.existsActivePOForPharmacyAndMedicine(pharmacyId, medicineId);
        if (existsActive) {
            return;
        }

        // 2. Identify cheapest supplier
        supplierProductRepository.findFirstByMedicineIdOrderByPriceAsc(medicineId).ifPresent(sp -> {
            Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId).orElse(null);
            if (pharmacy == null) return;

            Supplier supplier = sp.getSupplier();
            Integer orderQty = 50; // Default replenishment size
            BigDecimal lineTotal = sp.getPrice().multiply(BigDecimal.valueOf(orderQty));

            PurchaseOrder po = new PurchaseOrder(pharmacy, supplier, lineTotal);
            po.setStatus("PENDING");
            PurchaseOrder saved = purchaseOrderRepository.save(po);

            PurchaseOrderItem item = new PurchaseOrderItem(saved, sp.getMedicine(), orderQty, sp.getPrice());
            purchaseOrderItemRepository.save(item);

            // Notify Pharmacy Owner
            Notification pNote = new Notification(
                    pharmacy.getOwner(),
                    "Auto Procurement Triggered",
                    "Inventory levels for " + sp.getMedicine().getName() + " fell below threshold (" + currentQty + "/" + threshold + "). Generated PO #" + saved.getId() + " to " + supplier.getName() + " for 50 units.",
                    "SYSTEM"
            );
            notificationRepository.save(pNote);

            // Notify Supplier
            Notification sNote = new Notification(
                    supplier.getOwner(),
                    "Auto Purchase Order Received",
                    "Auto Procurement loop generated PO #" + saved.getId() + " from " + pharmacy.getName() + " for 50 units of " + sp.getMedicine().getName(),
                    "SYSTEM"
            );
            notificationRepository.save(sNote);

            auditLogService.logEvent(pharmacy.getOwner(), "PO_AUTO_TRIGGER", null, null,
                    "Auto Procurement triggered PO ID: " + saved.getId() + " for medicine: " + sp.getMedicine().getName());
        });
    }

    public List<PurchaseOrderResponse> getPharmacyPOList(Long pharmacyId) {
        return purchaseOrderRepository.findByPharmacyIdOrderByCreatedAtDesc(pharmacyId).stream()
                .map(po -> {
                    List<PurchaseOrderItemResponse> items = purchaseOrderItemRepository.findByPurchaseOrderId(po.getId())
                            .stream().map(PurchaseOrderItemResponse::new).collect(Collectors.toList());
                    return new PurchaseOrderResponse(po, items);
                }).collect(Collectors.toList());
    }

    public List<PurchaseOrderResponse> getSupplierPOList(Long supplierId) {
        return purchaseOrderRepository.findBySupplierIdOrderByCreatedAtDesc(supplierId).stream()
                .map(po -> {
                    List<PurchaseOrderItemResponse> items = purchaseOrderItemRepository.findByPurchaseOrderId(po.getId())
                            .stream().map(PurchaseOrderItemResponse::new).collect(Collectors.toList());
                    return new PurchaseOrderResponse(po, items);
                }).collect(Collectors.toList());
    }
}
