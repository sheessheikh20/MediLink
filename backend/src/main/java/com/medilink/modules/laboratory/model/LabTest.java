package com.medilink.modules.laboratory.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "lab_tests")
public class LabTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "preparation_instructions", columnDefinition = "TEXT")
    private String preparationInstructions;

    @Column(name = "turnaround_days", nullable = false)
    private Integer turnaroundDays = 1;

    @Column(length = 100)
    private String category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id", nullable = false)
    private Lab lab;

    public LabTest() {}

    public LabTest(String name, String description, BigDecimal price, String preparationInstructions, Integer turnaroundDays, String category, Lab lab) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.preparationInstructions = preparationInstructions;
        this.turnaroundDays = turnaroundDays != null ? turnaroundDays : 1;
        this.category = category;
        this.lab = lab;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getPreparationInstructions() { return preparationInstructions; }
    public void setPreparationInstructions(String preparationInstructions) { this.preparationInstructions = preparationInstructions; }

    public Integer getTurnaroundDays() { return turnaroundDays; }
    public void setTurnaroundDays(Integer turnaroundDays) { this.turnaroundDays = turnaroundDays; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Lab getLab() { return lab; }
    public void setLab(Lab lab) { this.lab = lab; }
}
