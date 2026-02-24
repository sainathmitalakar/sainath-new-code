package com.enterprise.lims.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for sample responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SampleResponse {

    private Long id;
    private String uuid;
    private String barcodeNumber;
    private String patientUuid;
    private String patientName;
    private String patientMrn;
    private String sampleType;
    private LocalDateTime collectionDate;
    private LocalDateTime receivedDate;
    private String collectedByName;
    private String receivedByName;
    private String status;
    private String priority;
    private String volume;
    private String containerType;
    private String storageLocation;
    private String storageTemperature;
    private String collectionMethod;
    private String collectionSite;
    private String clinicalInformation;
    private String specialHandling;
    private String rejectionReason;
    private String comments;
    private Integer testCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
