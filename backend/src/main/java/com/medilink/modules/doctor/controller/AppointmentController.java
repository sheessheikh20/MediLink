package com.medilink.modules.doctor.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.model.User;
import com.medilink.modules.doctor.dto.AppointmentRequest;
import com.medilink.modules.doctor.dto.AppointmentResponse;
import com.medilink.modules.doctor.dto.CompleteAppointmentRequest;
import com.medilink.modules.doctor.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /** Patient — list all doctors available to book */
    @GetMapping("/doctors")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> listDoctors() {
        return ResponseEntity.ok(new ApiResponse<>(200, "Doctors loaded", appointmentService.listDoctors()));
    }

    /** Patient — book an appointment */
    @PostMapping
    public ResponseEntity<ApiResponse<AppointmentResponse>> book(
            @Valid @RequestBody AppointmentRequest req) {
        User patient = getCurrentUser();
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointment booked successfully",
                appointmentService.book(req, patient)));
    }

    /** Patient — view their booking history */
    @GetMapping("/patient")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> patientHistory() {
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointment history loaded",
                appointmentService.getPatientHistory(getCurrentUser())));
    }

    /** Doctor — calendar view (last 7 days → next 30 days) */
    @GetMapping("/doctor/calendar")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> doctorCalendar() {
        return ResponseEntity.ok(new ApiResponse<>(200, "Calendar loaded",
                appointmentService.getDoctorCalendar(getCurrentUser())));
    }

    /** Doctor — confirm appointment */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<AppointmentResponse>> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointment confirmed",
                appointmentService.confirm(id, getCurrentUser())));
    }

    /** Doctor — complete appointment with consultation notes */
    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<AppointmentResponse>> complete(
            @PathVariable Long id,
            @Valid @RequestBody CompleteAppointmentRequest req) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Consultation marked complete",
                appointmentService.complete(id, req, getCurrentUser())));
    }

    /** Patient or Doctor — cancel appointment */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointment cancelled",
                appointmentService.cancel(id, getCurrentUser())));
    }
}
