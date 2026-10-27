package com.medilink.dto;

import com.medilink.model.PrescriptionItem;

public class PrescriptionItemResponse {
    private Long id;
    private String medicineName;
    private String strength;
    private String dosage;
    private String duration;

    public PrescriptionItemResponse() {}

    public PrescriptionItemResponse(PrescriptionItem item) {
        this.id = item.getId();
        this.medicineName = item.getMedicineName();
        this.strength = item.getStrength();
        this.dosage = item.getDosage();
        this.duration = item.getDuration();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getStrength() { return strength; }
    public void setStrength(String strength) { this.strength = strength; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
}
