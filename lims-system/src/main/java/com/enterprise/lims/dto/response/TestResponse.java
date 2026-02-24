package com.enterprise.lims.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for test responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestResponse {

    private Long id;
    private String uuid;
    private String testCode;
    private String sampleUuid;
    private String sampleBarcodeNumber;
    private String patientUuid;
    private String patientName;
    private String patientMrn;
    private String testTypeUuid;
    private String testTypeName;
    private String testTypeCode;
    private String orderedByName;
    private LocalDateTime orderedDate;
    private String performedByName;
    private LocalDateTime performedDate;
    private String verifiedByName;
    private LocalDateTime verifiedDate;
    private String status;
    private String resultValue;
    private String resultUnit;
    private String referenceRange;
    private String resultInterpretation;
    private String methodology;
    private String instrumentUsed;
    private String reagentLotNumber;
    private Boolean qualityControlPassed;
    private String comments;
    private Boolean criticalFlag;
    private Boolean abnormalFlag;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
