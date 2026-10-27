package com.medilink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class EmployeeRequest {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Employee role is required")
    private String role; // PHARMACIST, STAFF

    public EmployeeRequest() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
