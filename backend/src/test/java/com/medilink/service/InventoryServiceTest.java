package com.medilink.service;

import com.medilink.dto.InventoryRequest;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private PharmacyRepository pharmacyRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private com.medilink.core.events.EventPublisher eventPublisher;

    @InjectMocks
    private InventoryService inventoryService;

    private User owner;
    private Pharmacy pharmacy;
    private Medicine medicine;
    private Inventory inventory;

    @BeforeEach
    void setUp() {
        owner = new User("Alex Owner", "owner@medilink.com", "hash", "555-001", Role.OWNER);
        owner.setId(2L);

        pharmacy = new Pharmacy();
        pharmacy.setId(10L);
        pharmacy.setOwner(owner);
        pharmacy.setName("Central Pharma");

        medicine = new Medicine();
        medicine.setId(100L);
        medicine.setName("Paracetamol 500mg");

        inventory = new Inventory();
        inventory.setId(500L);
        inventory.setPharmacy(pharmacy);
        inventory.setMedicine(medicine);
        inventory.setBatchNumber("BATCH-100");
        inventory.setQuantity(100);
        inventory.setSellingPrice(new BigDecimal("4.99"));
        inventory.setExpiryDate(LocalDate.now().plusYears(1));
    }

    @Test
    void testAddStockSuccess() {
        InventoryRequest req = new InventoryRequest();
        req.setMedicineId(100L);
        req.setBatchNumber("BATCH-100");
        req.setQuantity(50);
        req.setPurchasePrice(new BigDecimal("2.50"));
        req.setSellingPrice(new BigDecimal("4.99"));
        req.setExpiryDate(LocalDate.now().plusYears(1));

        when(pharmacyRepository.findById(10L)).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findById(100L)).thenReturn(Optional.of(medicine));
        when(inventoryRepository.findByPharmacyIdAndMedicineIdAndBatchNumber(10L, 100L, "BATCH-100"))
                .thenReturn(Optional.empty());
        when(inventoryRepository.save(any(Inventory.class))).thenAnswer(i -> i.getArgument(0));

        Inventory result = inventoryService.addStock(10L, req, owner);

        assertNotNull(result);
        assertEquals(50, result.getQuantity());
        verify(inventoryRepository, times(1)).save(any(Inventory.class));
    }
}
