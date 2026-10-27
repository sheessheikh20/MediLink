package com.medilink.service;

import com.medilink.dto.EmployeeRequest;
import com.medilink.dto.HolidayRequest;
import com.medilink.dto.OperatingHoursRequest;
import com.medilink.dto.PharmacyRequest;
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

@Service
public class PharmacyService {

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private PharmacyOperatingHoursRepository hoursRepository;

    @Autowired
    private PharmacyHolidayRepository holidayRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public Pharmacy registerPharmacy(PharmacyRequest request, User owner) {
        if (owner.getRole() != Role.OWNER && owner.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Only store owners or admins can register a pharmacy");
        }

        Pharmacy pharmacy = new Pharmacy(
                owner,
                request.getName(),
                request.getLicenseNumber(),
                request.getAddress(),
                request.getLatitude(),
                request.getLongitude(),
                request.getPhoneNumber(),
                request.getOpenTime(),
                request.getCloseTime()
        );

        Pharmacy saved = pharmacyRepository.save(pharmacy);
        auditLogService.logEvent(owner, "PHARMACY_REGISTER", null, null,
                "Registered pharmacy: " + saved.getName() + " (ID: " + saved.getId() + ")");
        return saved;
    }

    @Transactional
    public Pharmacy updatePharmacy(Long id, PharmacyRequest request, User user) {
        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        if (!pharmacy.getOwner().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("You are not authorized to update this pharmacy");
        }

        pharmacy.setName(request.getName());
        pharmacy.setAddress(request.getAddress());
        pharmacy.setLicenseNumber(request.getLicenseNumber());
        pharmacy.setLatitude(request.getLatitude());
        pharmacy.setLongitude(request.getLongitude());
        pharmacy.setPhoneNumber(request.getPhoneNumber());
        pharmacy.setOpenTime(request.getOpenTime());
        pharmacy.setCloseTime(request.getCloseTime());

        Pharmacy updated = pharmacyRepository.save(pharmacy);
        auditLogService.logEvent(user, "PHARMACY_UPDATE", null, null,
                "Updated details for pharmacy: " + updated.getName() + " (ID: " + updated.getId() + ")");
        return updated;
    }

    @Transactional
    public Pharmacy verifyPharmacy(Long id, User admin) {
        if (admin.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Only system administrators can verify pharmacies");
        }

        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        pharmacy.setIsVerified(true);
        Pharmacy verified = pharmacyRepository.save(pharmacy);

        auditLogService.logEvent(admin, "PHARMACY_VERIFY", null, null,
                "Verified pharmacy: " + verified.getName() + " (ID: " + verified.getId() + ")");
        return verified;
    }

    public Pharmacy getPharmacyById(Long id) {
        return pharmacyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));
    }

    public List<Pharmacy> getNearbyPharmacies(Double lat, Double lng, Double radius) {
        return pharmacyRepository.findNearbyPharmacies(lat, lng, radius);
    }

    public Page<Pharmacy> searchPharmaciesByName(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return pharmacyRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public List<Pharmacy> getOwnerPharmacies(Long ownerId) {
        return pharmacyRepository.findByOwnerId(ownerId);
    }

    public List<Pharmacy> getUnverifiedPharmacies() {
        return pharmacyRepository.findByIsVerifiedFalse();
    }

    @Transactional
    public void setOperatingHours(Long pharmacyId, List<OperatingHoursRequest> hoursRequests, User user) {
        Pharmacy pharmacy = getPharmacyById(pharmacyId);
        if (!pharmacy.getOwner().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized access to modify operating hours");
        }

        hoursRepository.deleteByPharmacyId(pharmacyId);

        for (OperatingHoursRequest req : hoursRequests) {
            PharmacyOperatingHours hours = new PharmacyOperatingHours(
                    pharmacy,
                    req.getDayOfWeek(),
                    req.getOpenTime(),
                    req.getCloseTime(),
                    req.getIsClosed()
            );
            hoursRepository.save(hours);
        }

        auditLogService.logEvent(user, "PHARMACY_OPERATING_HOURS_SET", null, null,
                "Configured operating hours for pharmacy ID: " + pharmacyId);
    }

    @Transactional
    public PharmacyHoliday addHoliday(Long pharmacyId, HolidayRequest req, User user) {
        Pharmacy pharmacy = getPharmacyById(pharmacyId);
        if (!pharmacy.getOwner().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized access to modify holiday calendar");
        }

        PharmacyHoliday holiday = new PharmacyHoliday(pharmacy, req.getHolidayDate(), req.getDescription());
        PharmacyHoliday saved = holidayRepository.save(holiday);

        auditLogService.logEvent(user, "PHARMACY_HOLIDAY_ADD", null, null,
                "Added holiday for pharmacy ID: " + pharmacyId + " on " + req.getHolidayDate());
        return saved;
    }

    @Transactional
    public Employee addEmployee(Long pharmacyId, EmployeeRequest request, User user) {
        Pharmacy pharmacy = getPharmacyById(pharmacyId);
        if (!pharmacy.getOwner().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Unauthorized access to add pharmacy employees");
        }

        User employeeUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (employeeUser.getRole() != Role.PHARMACIST && employeeUser.getRole() != Role.PATIENT) {
            // Demote/Promote or check compatibility. Let's make sure they can be pharmacists/staff
            throw new BadRequestException("This user cannot be assigned as an employee.");
        }

        Employee employee = new Employee(pharmacy, employeeUser, request.getRole(), LocalDate.now());
        Employee saved = employeeRepository.save(employee);

        auditLogService.logEvent(user, "PHARMACY_EMPLOYEE_ADD", null, null,
                "Added employee: " + employeeUser.getEmail() + " as " + request.getRole() + " to pharmacy: " + pharmacy.getName());
        return saved;
    }
}
