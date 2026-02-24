package com.enterprise.lims.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * TestType entity representing types of laboratory tests available
 */
@Entity
@Table(name = "test_types", indexes = {
    @Index(name = "idx_test_type_code", columnList = "test_code"),
    @Index(name = "idx_test_type_name", columnList = "test_name"),
    @Index(name = "idx_test_type_category", columnList = "category")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestType extends BaseEntity {

    @Column(name = "test_code", unique = true, nullable = false, length = 50)
    private String testCode;

    @Column(name = "test_name", nullable = false, length = 200)
    private String testName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "specimen_type", length = 100)
    private String specimenType;

    @Column(name = "methodology", length = 500)
    private String methodology;

    @Column(name = "turnaround_time_hours", nullable = false)
    private Integer turnaroundTimeHours;

    @Column(name = "reference_range", length = 500)
    private String referenceRange;

    @Column(name = "critical_low_value", length = 100)
    private String criticalLowValue;

    @Column(name = "critical_high_value", length = 100)
    private String criticalHighValue;

    @Column(name = "cost", precision = 10, scale = 2)
    private BigDecimal cost;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "cpt_code", length = 50)
    private String cptCode;

    @Column(name = "loinc_code", length = 50)
    private String loincCode;

    @Column(name = "preparation_instructions", columnDefinition = "TEXT")
    private String preparationInstructions;

    @Column(name = "special_requirements", length = 500)
    private String specialRequirements;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "requires_approval", nullable = false)
    private Boolean requiresApproval = false;

    @OneToMany(mappedBy = "testType", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<Test> tests = new HashSet<>();

    @OneToMany(mappedBy = "testType", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<TestTypeParameter> parameters = new HashSet<>();
}
