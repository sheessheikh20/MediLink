package com.medilink.service;

import com.medilink.dto.InventoryRequest;
import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.exception.UnauthorizedException;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.medilink.core.events.EventPublisher eventPublisher;

    @Transactional
    public Inventory addStock(Long pharmacyId, InventoryRequest request, User user) {
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        if (!pharmacy.getOwner().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized access to modify pharmacy inventory");
        }

        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found in catalog"));

        if (request.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Cannot add expired batch to inventory");
        }

        Optional<Inventory> existing = inventoryRepository
                .findByPharmacyIdAndMedicineIdAndBatchNumber(pharmacyId, request.getMedicineId(), request.getBatchNumber());

        Inventory item;
        if (existing.isPresent()) {
            item = existing.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            item.setSellingPrice(request.getSellingPrice());
            item.setDiscountPercentage(request.getDiscountPercentage());
        } else {
            item = new Inventory(
                    pharmacy,
                    medicine,
                    request.getQuantity(),
                    request.getBatchNumber(),
                    request.getExpiryDate(),
                    request.getPurchasePrice(),
                    request.getSellingPrice(),
                    request.getDiscountPercentage(),
                    request.getLowStockThreshold()
            );
        }

        Inventory saved = inventoryRepository.save(item);

        // Low stock notification trigger
        if (saved.getQuantity() <= saved.getLowStockThreshold()) {
            Notification alert = new Notification(
                    pharmacy.getOwner(),
                    "Low Stock Alert: " + medicine.getName(),
                    "Your pharmacy stock for " + medicine.getName() + " (Batch: " + saved.getBatchNumber() + ") is low. Quantity left: " + saved.getQuantity(),
                    "ALERT"
            );
            notificationRepository.save(alert);
            
            // Publish low stock event
            eventPublisher.publish(new com.medilink.core.events.InventoryLowEvent(
                    user.getId(), saved.getId(), pharmacy.getId(), medicine.getId(), saved.getQuantity(), saved.getLowStockThreshold()
            ));
        }

        // Publish update event
        eventPublisher.publish(new com.medilink.core.events.InventoryUpdatedEvent(
                user.getId(), saved.getId(), pharmacy.getId(), medicine.getId(), saved.getQuantity()
        ));

        auditLogService.logEvent(user, "INVENTORY_STOCK_ADD", null, null,
                "Added " + request.getQuantity() + " to medicine ID " + request.getMedicineId() + " in pharmacy ID " + pharmacyId);

        return saved;
    }

    @Transactional
    public Inventory updateInventoryItem(Long pharmacyId, Long id, InventoryRequest request, User user) {
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        if (!pharmacy.getOwner().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized access to modify pharmacy inventory");
        }

        Inventory item = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found"));

        item.setQuantity(request.getQuantity());
        item.setSellingPrice(request.getSellingPrice());
        item.setDiscountPercentage(request.getDiscountPercentage());
        item.setLowStockThreshold(request.getLowStockThreshold());

        Inventory saved = inventoryRepository.save(item);

        // Publish update event
        eventPublisher.publish(new com.medilink.core.events.InventoryUpdatedEvent(
                user.getId(), saved.getId(), pharmacy.getId(), saved.getMedicine().getId(), saved.getQuantity()
        ));

        // Low stock notification trigger on update
        if (saved.getQuantity() <= saved.getLowStockThreshold()) {
            eventPublisher.publish(new com.medilink.core.events.InventoryLowEvent(
                    user.getId(), saved.getId(), pharmacy.getId(), saved.getMedicine().getId(), saved.getQuantity(), saved.getLowStockThreshold()
            ));
        }

        auditLogService.logEvent(user, "INVENTORY_STOCK_UPDATE", null, null,
                "Updated stock details for inventory item ID " + id);

        return saved;
    }

    @Transactional
    public void deleteInventoryItem(Long pharmacyId, Long id, User user) {
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        if (!pharmacy.getOwner().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized access to modify pharmacy inventory");
        }

        Inventory item = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found"));

        inventoryRepository.delete(item);
        auditLogService.logEvent(user, "INVENTORY_STOCK_DELETE", null, null,
                "Deleted inventory item ID " + id + " from pharmacy ID " + pharmacyId);
    }

    public Page<Inventory> getPharmacyInventory(Long pharmacyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return inventoryRepository.findByPharmacyId(pharmacyId, pageable);
    }

    public List<Inventory> getPharmacyInventoryRaw(Long pharmacyId) {
        return inventoryRepository.findByPharmacyId(pharmacyId);
    }
}
