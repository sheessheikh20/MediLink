package com.medilink.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pharmacy_holidays", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"pharmacy_id", "holiday_date"})
})
public class PharmacyHoliday {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pharmacy_id", nullable = false)
    private Pharmacy pharmacy;

    @Column(name = "holiday_date", nullable = false)
    private LocalDate holidayDate;

    private String description;

    public PharmacyHoliday() {}

    public PharmacyHoliday(Pharmacy pharmacy, LocalDate holidayDate, String description) {
        this.pharmacy = pharmacy;
        this.holidayDate = holidayDate;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Pharmacy getPharmacy() { return pharmacy; }
    public void setPharmacy(Pharmacy pharmacy) { this.pharmacy = pharmacy; }

    public LocalDate getHolidayDate() { return holidayDate; }
    public void setHolidayDate(LocalDate holidayDate) { this.holidayDate = holidayDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
