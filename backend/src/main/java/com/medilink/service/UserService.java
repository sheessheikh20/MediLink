package com.medilink.service;

import com.medilink.dto.RegisterRequest;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private DeliveryPartnerRepository deliveryPartnerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OtpService otpService;

    @Autowired
    private com.medilink.core.events.EventPublisher eventPublisher;

    @Transactional
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getPhoneNumber(),
                request.getRole()
        );

        // Administrators are pre-verified. Other users might require verification, but let's pre-verify for local demo.
        if (request.getRole() == Role.ADMIN) {
            user.setIsVerified(true);
        }

        User savedUser = userRepository.save(user);

        // Generate email verification OTP (only if not pre-verified admin)
        if (!savedUser.getIsVerified()) {
            otpService.generateOtp(savedUser, "EMAIL_VERIFICATION");
        }

        // Publish event
        eventPublisher.publish(new com.medilink.core.events.UserRegisteredEvent(
                savedUser.getId(),
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        ));

        // Map role-specific extension
        switch (request.getRole()) {
            case PATIENT:
                Patient patient = new Patient(
                        savedUser,
                        request.getDateOfBirth(),
                        request.getGender(),
                        request.getBloodGroup(),
                        request.getMedicalHistory(),
                        request.getAddress()
                );
                patientRepository.save(patient);
                break;
            case DOCTOR:
                Doctor doctor = new Doctor(
                        savedUser,
                        request.getSpecialization(),
                        request.getLicenseNumber(),
                        request.getHospitalName(),
                        request.getConsultationFee(),
                        request.getBio()
                );
                doctorRepository.save(doctor);
                break;
            case SUPPLIER:
                Supplier supplier = new Supplier(
                        savedUser,
                        request.getCompanyName(),
                        request.getSupplierLicenseNumber(),
                        request.getSupplierAddress(),
                        request.getContactPerson()
                );
                supplierRepository.save(supplier);
                break;
            case DELIVERY_PARTNER:
                DeliveryPartner partner = new DeliveryPartner(
                        savedUser,
                        request.getVehicleNumber(),
                        request.getDeliveryLicenseNumber()
                );
                deliveryPartnerRepository.save(partner);
                break;
            case OWNER:
            case PHARMACIST:
            case ADMIN:
                // No detailed tables for basic roles
                break;
        }

        return savedUser;
    }
}
