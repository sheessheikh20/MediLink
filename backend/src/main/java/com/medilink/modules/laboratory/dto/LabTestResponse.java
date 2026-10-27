package com.medilink.modules.laboratory.dto;

import com.medilink.modules.laboratory.model.LabTest;
import java.math.BigDecimal;

public class LabTestResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String preparationInstructions;
    private Integer turnaroundDays;
    private String category;
    private Long labId;

    public LabTestResponse() {}

    public LabTestResponse(LabTest test) {
        this.id = test.getId();
        this.name = test.getName();
        this.description = test.getDescription();
        this.price = test.getPrice();
        this.preparationInstructions = test.getPreparationInstructions();
        this.turnaroundDays = test.getTurnaroundDays();
        this.category = test.getCategory();
        if (test.getLab() != null) {
            this.labId = test.getLab().getId();
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal p) { this.price = p; }

    public String getPreparationInstructions() { return preparationInstructions; }
    public void setPreparationInstructions(String p) { this.preparationInstructions = p; }

    public Integer getTurnaroundDays() { return turnaroundDays; }
    public void setTurnaroundDays(Integer t) { this.turnaroundDays = t; }

    public String getCategory() { return category; }
    public void setCategory(String c) { this.category = c; }

    public Long getLabId() { return labId; }
    public void setLabId(Long id) { this.labId = id; }
}
