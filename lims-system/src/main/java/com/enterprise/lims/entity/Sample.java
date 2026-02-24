package com.enterprise.lims.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Sample entity representing laboratory samples
 */
@Entity
@Table(name = "samples", indexes = {
    @Index(name = "idx_sample_barcode", columnList = "barcode_number"),
    @Index(name = "idx_sample_status", columnList = "status"),
    @Index(name = "idx_sample_collection_date", columnList = "collection_date"),
    @Index(name = "idx_sample_uuid", columnList = "uuid")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sample extends BaseEntity {

    @Column(name = "barcode_number", unique = true, nullable = false, length = 100)
    private String barcodeNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Enumerated(EnumType.STRING)
    @Column(name = "sample_type", nullable = false, length = 50)
    private SampleType sampleType;

    @Column(name = "collection_date", nullable = false)
    private LocalDateTime collectionDate;

    @Column(name = "received_date")
    private LocalDateTime receivedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collected_by")
    private User collectedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_by")
    private User receivedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private SampleStatus status;

    @Column(name = "priority", nullable = false, length = 20)
    private String priority;

    @Column(name = "volume", length = 50)
    private String volume;

    @Column(name = "container_type", length = 100)
    private String containerType;

    @Column(name = "storage_location", length = 200)
    private String storageLocation;

    @Column(name = "storage_temperature", length = 50)
    private String storageTemperature;

    @Column(name = "collection_method", length = 200)
    private String collectionMethod;

    @Column(name = "collection_site", length = 200)
    private String collectionSite;

    @Column(name = "clinical_information", columnDefinition = "TEXT")
    private String clinicalInformation;

    @Column(name = "special_handling", length = 500)
    private String specialHandling;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @OneToMany(mappedBy = "sample", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Test> tests = new HashSet<>();

    public enum SampleType {
        BLOOD,
        URINE,
        SERUM,
        PLASMA,
        TISSUE,
        SWAB,
        STOOL,
        SPUTUM,
        CEREBROSPINAL_FLUID,
        OTHER
    }

    public enum SampleStatus {
        COLLECTED,
        IN_TRANSIT,
        RECEIVED,
        PROCESSING,
        STORED,
        REJECTED,
        DISPOSED
    }

    public enum Priority {
        ROUTINE("Routine", 72),
        URGENT("Urgent", 24),
        STAT("STAT", 2);

        private final String displayName;
        private final int turnAroundTimeHours;

        Priority(String displayName, int turnAroundTimeHours) {
            this.displayName = displayName;
            this.turnAroundTimeHours = turnAroundTimeHours;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getTurnAroundTimeHours() {
            return turnAroundTimeHours;
        }
    }
}
