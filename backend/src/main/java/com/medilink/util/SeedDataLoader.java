package com.medilink.util;

import com.medilink.dto.RegisterRequest;
import com.medilink.model.Role;
import com.medilink.model.User;
import com.medilink.repository.UserRepository;
import com.medilink.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class SeedDataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private com.medilink.repository.PharmacyRepository pharmacyRepository;

    @Autowired
    private com.medilink.repository.MedicineRepository medicineRepository;

    @Autowired
    private com.medilink.repository.InventoryRepository inventoryRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            // Seed Admin
            RegisterRequest admin = new RegisterRequest();
            admin.setName("System Admin");
            admin.setEmail("admin@medilink.com");
            admin.setPassword("admin123");
            admin.setPhoneNumber("1234567890");
            admin.setRole(Role.ADMIN);
            userService.registerUser(admin);

            // Seed Patient
            RegisterRequest patient = new RegisterRequest();
            patient.setName("John Doe");
            patient.setEmail("patient@medilink.com");
            patient.setPassword("patient123");
            patient.setPhoneNumber("9876543210");
            patient.setRole(Role.PATIENT);
            patient.setDateOfBirth(LocalDate.of(1995, 5, 20));
            patient.setGender("Male");
            patient.setBloodGroup("O+");
            patient.setMedicalHistory("No significant illness");
            patient.setAddress("123 Health Ave, Medical City");
            User patientUser = userService.registerUser(patient);
            patientUser.setIsVerified(true);
            userRepository.save(patientUser);

            // Seed Doctor
            RegisterRequest doctor = new RegisterRequest();
            doctor.setName("Dr. Sarah Smith");
            doctor.setEmail("doctor@medilink.com");
            doctor.setPassword("doctor123");
            doctor.setPhoneNumber("5551234567");
            doctor.setRole(Role.DOCTOR);
            doctor.setSpecialization("Cardiology");
            doctor.setLicenseNumber("DOC123456");
            doctor.setHospitalName("City General Hospital");
            doctor.setConsultationFee(BigDecimal.valueOf(150.00));
            doctor.setBio("Experienced cardiologist focusing on preventive health.");
            User doctorUser = userService.registerUser(doctor);
            doctorUser.setIsVerified(true);
            userRepository.save(doctorUser);

            // Seed Owner (Pharmacy Owner)
            RegisterRequest owner = new RegisterRequest();
            owner.setName("Alex Pharmacy Owner");
            owner.setEmail("owner@medilink.com");
            owner.setPassword("owner123");
            owner.setPhoneNumber("5559876543");
            owner.setRole(Role.OWNER);
            User ownerUser = userService.registerUser(owner);
            ownerUser.setIsVerified(true);
            userRepository.save(ownerUser);

            // Seed Supplier
            RegisterRequest supplier = new RegisterRequest();
            supplier.setName("MediCorp Supplier");
            supplier.setEmail("supplier@medilink.com");
            supplier.setPassword("supplier123");
            supplier.setPhoneNumber("4441234567");
            supplier.setRole(Role.SUPPLIER);
            supplier.setCompanyName("MediCorp Pharma Supplies");
            supplier.setSupplierLicenseNumber("SUP78910");
            supplier.setSupplierAddress("88 Logistics Blvd, Supply State");
            supplier.setContactPerson("Robert Lang");
            User supplierUser = userService.registerUser(supplier);
            supplierUser.setIsVerified(true);
            userRepository.save(supplierUser);

            // Seed Delivery Partner
            RegisterRequest delivery = new RegisterRequest();
            delivery.setName("Speedy Deliverer");
            delivery.setEmail("delivery@medilink.com");
            delivery.setPassword("delivery123");
            delivery.setPhoneNumber("3331234567");
            delivery.setRole(Role.DELIVERY_PARTNER);
            delivery.setVehicleNumber("NY-9988-AB");
            delivery.setDeliveryLicenseNumber("DL-456789");
            User deliveryUser = userService.registerUser(delivery);
            deliveryUser.setIsVerified(true);
            userRepository.save(deliveryUser);

            // Seed Pharmacies
            com.medilink.model.Pharmacy pharmacyA = new com.medilink.model.Pharmacy(
                    ownerUser,
                    "City Wellness Pharmacy",
                    "LIC-112098",
                    "123 Main St, New York, NY",
                    40.7128,
                    -74.0060,
                    "555-123-4567",
                    java.time.LocalTime.of(9, 0),
                    java.time.LocalTime.of(21, 0)
            );
            pharmacyA.setIsVerified(true);
            pharmacyRepository.save(pharmacyA);

            com.medilink.model.Pharmacy pharmacyB = new com.medilink.model.Pharmacy(
                    ownerUser,
                    "MediCare Express Store",
                    "LIC-998810",
                    "88 Logistics Blvd, Supply State",
                    40.7180,
                    -74.0120,
                    "555-987-6543",
                    java.time.LocalTime.of(8, 0),
                    java.time.LocalTime.of(22, 0)
            );
            pharmacyB.setIsVerified(true);
            pharmacyRepository.save(pharmacyB);

            // Seed Medicines Catalog
            com.medilink.model.Medicine med1 = new com.medilink.model.Medicine(
                    "Amoxicillin (500mg)",
                    "Amoxicillin",
                    "Amoxil",
                    "Amoxicillin trihydrate 500mg",
                    "Broad spectrum penicillin antibiotic",
                    "GlaxoSmithKline",
                    true,
                    "AMOX-500",
                    "Antibiotics"
            );
            medicineRepository.save(med1);

            com.medilink.model.Medicine med2 = new com.medilink.model.Medicine(
                    "Paracetamol (650mg)",
                    "Paracetamol",
                    "Tylenol / Calpol",
                    "Paracetamol IP 650mg",
                    "Analgesic and antipyretic medicine",
                    "GSK Consumer Healthcare",
                    false,
                    "PARA-650",
                    "Analgesics"
            );
            medicineRepository.save(med2);

            com.medilink.model.Medicine med3 = new com.medilink.model.Medicine(
                    "Ibuprofen (400mg)",
                    "Ibuprofen",
                    "Advil",
                    "Ibuprofen USP 400mg",
                    "Non-steroidal anti-inflammatory drug (NSAID)",
                    "Pfizer",
                    false,
                    "IBU-400",
                    "NSAIDs"
            );
            medicineRepository.save(med3);

            // Seed Inventories (different price tags for comparison testing)
            com.medilink.model.Inventory stockA1 = new com.medilink.model.Inventory(
                    pharmacyA, med1, 100, "B-AMX-01", LocalDate.now().plusMonths(12),
                    BigDecimal.valueOf(5.00), BigDecimal.valueOf(10.00), BigDecimal.valueOf(10.00), 10
            );
            inventoryRepository.save(stockA1);

            com.medilink.model.Inventory stockB1 = new com.medilink.model.Inventory(
                    pharmacyB, med1, 150, "B-AMX-02", LocalDate.now().plusMonths(18),
                    BigDecimal.valueOf(4.50), BigDecimal.valueOf(9.50), BigDecimal.valueOf(5.00), 15
            );
            inventoryRepository.save(stockB1);

            com.medilink.model.Inventory stockA2 = new com.medilink.model.Inventory(
                    pharmacyA, med2, 300, "B-PAR-01", LocalDate.now().plusMonths(24),
                    BigDecimal.valueOf(1.00), BigDecimal.valueOf(3.00), BigDecimal.valueOf(0.00), 20
            );
            inventoryRepository.save(stockA2);

            com.medilink.model.Inventory stockB2 = new com.medilink.model.Inventory(
                    pharmacyB, med2, 400, "B-PAR-02", LocalDate.now().plusMonths(30),
                    BigDecimal.valueOf(0.90), BigDecimal.valueOf(2.80), BigDecimal.valueOf(10.00), 25
            );
            inventoryRepository.save(stockB2);
        }
    }
}
