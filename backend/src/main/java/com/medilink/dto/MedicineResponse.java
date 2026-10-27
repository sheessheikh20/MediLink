package com.medilink.dto;

import com.medilink.model.Medicine;

public class MedicineResponse {
    private Long id;
    private String name;
    private String genericName;
    private String brandName;
    private String composition;
    private String description;
    private String manufacturer;
    private Boolean isPrescriptionRequired;
    private String barcode;
    private String category;

    public MedicineResponse() {}

    public MedicineResponse(Medicine medicine) {
        this.id = medicine.getId();
        this.name = medicine.getName();
        this.genericName = medicine.getGenericName();
        this.brandName = medicine.getBrandName();
        this.composition = medicine.getComposition();
        this.description = medicine.getDescription();
        this.manufacturer = medicine.getManufacturer();
        this.isPrescriptionRequired = medicine.getIsPrescriptionRequired();
        this.barcode = medicine.getBarcode();
        this.category = medicine.getCategory();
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
}
