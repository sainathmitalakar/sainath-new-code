package com.enterprise.lims.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for sample creation and update requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SampleRequest {

    @Size(max = 100, message = "Barcode number must not exceed 100 characters")
    private String barcodeNumber;

    @NotBlank(message = "Patient UUID is required")
    private String patientUuid;

    @NotBlank(message = "Sample type is required")
    private String sampleType;

    @NotNull(message = "Collection date is required")
    @PastOrPresent(message = "Collection date cannot be in the future")
    private LocalDateTime collectionDate;

    private LocalDateTime receivedDate;

    private String collectedByUuid;

    private String receivedByUuid;

    @NotBlank(message = "Status is required")
    private String status;

    @NotBlank(message = "Priority is required")
    private String priority;

    @Size(max = 50, message = "Volume must not exceed 50 characters")
    private String volume;

    @Size(max = 100, message = "Container type must not exceed 100 characters")
    private String containerType;

    @Size(max = 200, message = "Storage location must not exceed 200 characters")
    private String storageLocation;

    @Size(max = 50, message = "Storage temperature must not exceed 50 characters")
    private String storageTemperature;

    @Size(max = 200, message = "Collection method must not exceed 200 characters")
    private String collectionMethod;

    @Size(max = 200, message = "Collection site must not exceed 200 characters")
    private String collectionSite;

    private String clinicalInformation;

    @Size(max = 500, message = "Special handling must not exceed 500 characters")
    private String specialHandling;

    @Size(max = 500, message = "Rejection reason must not exceed 500 characters")
    private String rejectionReason;

    private String comments;
}
