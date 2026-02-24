package com.enterprise.lims.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * TestTypeParameter entity for individual parameters within a test type
 */
@Entity
@Table(name = "test_type_parameters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestTypeParameter extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", nullable = false)
    private TestType testType;

    @Column(name = "parameter_name", nullable = false, length = 200)
    private String parameterName;

    @Column(name = "parameter_code", length = 50)
    private String parameterCode;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "reference_range", length = 200)
    private String referenceRange;

    @Column(name = "critical_low", length = 50)
    private String criticalLow;

    @Column(name = "critical_high", length = 50)
    private String criticalHigh;

    @Column(name = "display_order")
    private Integer displayOrder;
}
