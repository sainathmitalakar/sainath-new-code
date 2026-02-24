package com.enterprise.lims.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * TestResult entity for storing individual test result values
 */
@Entity
@Table(name = "test_results", indexes = {
    @Index(name = "idx_test_result_test", columnList = "test_id"),
    @Index(name = "idx_test_result_parameter", columnList = "parameter_name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResult extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", nullable = false)
    private Test test;

    @Column(name = "parameter_name", nullable = false, length = 200)
    private String parameterName;

    @Column(name = "parameter_code", length = 50)
    private String parameterCode;

    @Column(name = "result_value", length = 500)
    private String resultValue;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "reference_range", length = 200)
    private String referenceRange;

    @Column(name = "is_abnormal", nullable = false)
    private Boolean isAbnormal = false;

    @Column(name = "is_critical", nullable = false)
    private Boolean isCritical = false;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;
}
