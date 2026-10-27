package com.medilink.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "medicines")
public class Medicine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "generic_name", nullable = false, length = 150)
    private String genericName;

    @Column(name = "brand_name", length = 150)
    private String brandName;

    @Column(columnDefinition = "TEXT")
    private String composition;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 150)
    private String manufacturer;

    @Column(name = "is_prescription_required", nullable = false)
    private Boolean isPrescriptionRequired = false;

    @Column(unique = true, length = 50)
    private String barcode;

    @Column(length = 100)
    private String category;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Medicine() {}

    public Medicine(String name, String genericName, String brandName, String composition, String description, String manufacturer, Boolean isPrescriptionRequired, String barcode, String category) {
        this.name = name;
        this.genericName = genericName;
        this.brandName = brandName;
        this.composition = composition;
        this.description = description;
        this.manufacturer = manufacturer;
        this.isPrescriptionRequired = isPrescriptionRequired;
        this.barcode = barcode;
        this.category = category;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGenericName() { return genericName; }
    public void setGenericName(String genericName) { this.genericName = genericName; }

    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }

    public String getComposition() { return composition; }
    public void setComposition(String composition) { this.composition = composition; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public Boolean getIsPrescriptionRequired() { return isPrescriptionRequired; }
    public void setIsPrescriptionRequired(Boolean prescriptionRequired) { isPrescriptionRequired = prescriptionRequired; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
