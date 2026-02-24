package com.enterprise.lims.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Report entity for generated test reports
 */
@Entity
@Table(name = "reports", indexes = {
    @Index(name = "idx_report_number", columnList = "report_number"),
    @Index(name = "idx_report_status", columnList = "status"),
    @Index(name = "idx_report_generated_date", columnList = "generated_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report extends BaseEntity {

    @Column(name = "report_number", unique = true, nullable = false, length = 100)
    private String reportNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", nullable = false)
    private Test test;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "report_title", nullable = false, length = 500)
    private String reportTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ReportStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_by")
    private User generatedBy;

    @Column(name = "generated_date")
    private LocalDateTime generatedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_date")
    private LocalDateTime approvedDate;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "email_sent", nullable = false)
    private Boolean emailSent = false;

    @Column(name = "email_sent_date")
    private LocalDateTime emailSentDate;

    @Column(name = "printed", nullable = false)
    private Boolean printed = false;

    @Column(name = "print_count")
    private Integer printCount = 0;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    public enum ReportStatus {
        DRAFT,
        PENDING_APPROVAL,
        APPROVED,
        REJECTED,
        FINALIZED,
        AMENDED
    }
}
