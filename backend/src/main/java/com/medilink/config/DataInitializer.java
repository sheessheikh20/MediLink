package com.medilink.config;

import com.medilink.model.*;
import com.medilink.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            logger.info("Database already contains data. Skipping DataInitializer.");
            return;
        }

        logger.info("Seeding initial MediLink demo dataset...");

        String encodedPassword = passwordEncoder.encode("Password123!");

        // 1. Core Users
        User admin = userRepository.save(new User("Super Administrator", "admin@medilink.com", encodedPassword, "555-010-0001", Role.ADMIN));
        admin.setIsVerified(true);
        userRepository.save(admin);

        User owner = userRepository.save(new User("Alex Owner", "owner@medilink.com", encodedPassword, "555-010-0002", Role.OWNER));
        owner.setIsVerified(true);
        userRepository.save(owner);

        User patient = userRepository.save(new User("John Doe", "john.doe@medilink.com", encodedPassword, "555-010-0003", Role.PATIENT));
        patient.setIsVerified(true);
        userRepository.save(patient);

        User doctor = userRepository.save(new User("Dr. Sarah Connor", "sarah.doc@medilink.com", encodedPassword, "555-010-0004", Role.DOCTOR));
        doctor.setIsVerified(true);
        userRepository.save(doctor);

        User labTech = userRepository.save(new User("Lab Manager Bob", "bob.lab@medilink.com", encodedPassword, "555-010-0005", Role.LAB_TECHNICIAN));
        labTech.setIsVerified(true);
        userRepository.save(labTech);

        User supplierUser = userRepository.save(new User("Supplier Apex", "supplier@medilink.com", encodedPassword, "555-010-0006", Role.SUPPLIER));
        supplierUser.setIsVerified(true);
        userRepository.save(supplierUser);

        User delivery = userRepository.save(new User("Delivery Agent Mike", "mike.rider@medilink.com", encodedPassword, "555-010-0007", Role.DELIVERY_PARTNER));
        delivery.setIsVerified(true);
        userRepository.save(delivery);

        // 2. Sample Pharmacies
        Pharmacy pharma1 = new Pharmacy();
        pharma1.setOwner(owner);
        pharma1.setName("MediCare Central Pharma");
        pharma1.setLicenseNumber("LIC-MED-1001");
        pharma1.setAddress("100 Main Street, Medical District");
        pharma1.setPhoneNumber("555-200-0001");
        pharma1.setLatitude(40.7128);
        pharma1.setLongitude(-74.0060);
        pharma1.setOpenTime(LocalTime.of(8, 0));
        pharma1.setCloseTime(LocalTime.of(22, 0));
        pharma1.setRating(BigDecimal.valueOf(4.8));
        pharma1.setIsVerified(true);
        pharmacyRepository.save(pharma1);

        Pharmacy pharma2 = new Pharmacy();
        pharma2.setOwner(owner);
        pharma2.setName("HealthFirst Community Pharmacy");
        pharma2.setLicenseNumber("LIC-MED-1002");
        pharma2.setAddress("45 Park Avenue, Midtown");
        pharma2.setPhoneNumber("555-200-0002");
        pharma2.setLatitude(40.7306);
        pharma2.setLongitude(-73.9352);
        pharma2.setOpenTime(LocalTime.of(8, 0));
        pharma2.setCloseTime(LocalTime.of(22, 0));
        pharma2.setRating(BigDecimal.valueOf(4.6));
        pharma2.setIsVerified(true);
        pharmacyRepository.save(pharma2);

        // 3. Core Medicines
        Medicine med1 = new Medicine();
        med1.setName("Paracetamol 500mg");
        med1.setGenericName("Acetaminophen");
        med1.setBrandName("Panadol");
        med1.setCategory("Analgesic");
        med1.setIsPrescriptionRequired(false);
        medicineRepository.save(med1);

        Medicine med2 = new Medicine();
        med2.setName("Amoxicillin 500mg");
        med2.setGenericName("Amoxicillin Trihydrate");
        med2.setBrandName("Amoxil");
        med2.setCategory("Antibiotic");
        med2.setIsPrescriptionRequired(true);
        medicineRepository.save(med2);

        Medicine med3 = new Medicine();
        med3.setName("Metformin 500mg");
        med3.setGenericName("Metformin Hydrochloride");
        med3.setBrandName("Glucophage");
        med3.setCategory("Diabetology");
        med3.setIsPrescriptionRequired(true);
        medicineRepository.save(med3);

        Medicine med4 = new Medicine();
        med4.setName("Atorvastatin 10mg");
        med4.setGenericName("Atorvastatin Calcium");
        med4.setBrandName("Lipitor");
        med4.setCategory("Cardiovascular");
        med4.setIsPrescriptionRequired(true);
        medicineRepository.save(med4);

        // 4. Inventory Batches
        Inventory inv1 = new Inventory();
        inv1.setPharmacy(pharma1);
        inv1.setMedicine(med1);
        inv1.setBatchNumber("BATCH-P500-01");
        inv1.setQuantity(250);
        inv1.setPurchasePrice(new BigDecimal("2.50"));
        inv1.setSellingPrice(new BigDecimal("4.99"));
        inv1.setExpiryDate(LocalDate.of(2027, 12, 31));
        inventoryRepository.save(inv1);

        Inventory inv2 = new Inventory();
        inv2.setPharmacy(pharma1);
        inv2.setMedicine(med2);
        inv2.setBatchNumber("BATCH-A500-01");
        inv2.setQuantity(120);
        inv2.setPurchasePrice(new BigDecimal("8.00"));
        inv2.setSellingPrice(new BigDecimal("14.50"));
        inv2.setExpiryDate(LocalDate.of(2027, 8, 31));
        inventoryRepository.save(inv2);

        logger.info("MediLink initial demo dataset successfully seeded!");
    }
}
