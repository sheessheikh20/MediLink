package com.medilink.dto;

import java.time.LocalDate;

public class HolidayRequest {
    private LocalDate holidayDate;
    private String description;

    public HolidayRequest() {}

    public LocalDate getHolidayDate() { return holidayDate; }
    public void setHolidayDate(LocalDate holidayDate) { this.holidayDate = holidayDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
