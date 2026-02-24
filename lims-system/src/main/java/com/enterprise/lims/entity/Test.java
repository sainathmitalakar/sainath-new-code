package com.enterprise.lims.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Test entity representing laboratory tests
 */
@Entity
@Table(name = "tests", indexes = {
    @Index(name = "idx_test_code", columnList = "test_code"),
    @Index(name = "idx_test_status", columnList = "status"),
    @Index(name = "idx_test_ordered_date", columnList = "ordered_date"),
    @Index(name = "idx_test_uuid", columnList = "uuid")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Test extends BaseEntity {

    @Column(name = "test_code", nullable = false, length = 50)
    private String testCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_id", nullable = false)
    private Sample sample;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", nullable = false)
    private TestType testType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordered_by")
    private User orderedBy;

    @Column(name = "ordered_date", nullable = false)
    private LocalDateTime orderedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;

    @Column(name = "performed_date")
    private LocalDateTime performedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    @Column(name = "verified_date")
    private LocalDateTime verifiedDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private TestStatus status;

    @Column(name = "result_value", length = 500)
    private String resultValue;

    @Column(name = "result_unit", length = 50)
    private String resultUnit;

    @Column(name = "reference_range", length = 200)
    private String referenceRange;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_interpretation", length = 50)
    private ResultInterpretation resultInterpretation;

    @Column(name = "methodology", length = 500)
    private String methodology;

    @Column(name = "instrument_used", length = 200)
    private String instrumentUsed;

    @Column(name = "reagent_lot_number", length = 100)
    private String reagentLotNumber;

    @Column(name = "quality_control_passed", nullable = false)
    private Boolean qualityControlPassed = false;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "critical_flag", nullable = false)
    private Boolean criticalFlag = false;

    @Column(name = "abnormal_flag", nullable = false)
    private Boolean abnormalFlag = false;

    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<TestResult> testResults = new HashSet<>();

    public enum TestStatus {
        ORDERED,
        SPECIMEN_COLLECTED,
        IN_PROGRESS,
        COMPLETED,
        VERIFIED,
        REPORTED,
        CANCELLED,
        ON_HOLD
    }

    public enum ResultInterpretation {
        NORMAL,
        ABNORMAL,
        CRITICAL,
        BORDERLINE,
        NOT_APPLICABLE
    }
}
