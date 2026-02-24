package com.enterprise.lims.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for test creation and update requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestRequest {

    @Size(max = 50, message = "Test code must not exceed 50 characters")
    private String testCode;

    @NotBlank(message = "Sample UUID is required")
    private String sampleUuid;

    @NotBlank(message = "Test type UUID is required")
    private String testTypeUuid;

    private String orderedByUuid;

    @NotNull(message = "Ordered date is required")
    private LocalDateTime orderedDate;

    private String performedByUuid;

    private LocalDateTime performedDate;

    private String verifiedByUuid;

    private LocalDateTime verifiedDate;

    @NotBlank(message = "Status is required")
    private String status;

    @Size(max = 500, message = "Result value must not exceed 500 characters")
    private String resultValue;

    @Size(max = 50, message = "Result unit must not exceed 50 characters")
    private String resultUnit;

    @Size(max = 200, message = "Reference range must not exceed 200 characters")
    private String referenceRange;

    private String resultInterpretation;

    @Size(max = 500, message = "Methodology must not exceed 500 characters")
    private String methodology;

    @Size(max = 200, message = "Instrument used must not exceed 200 characters")
    private String instrumentUsed;

    @Size(max = 100, message = "Reagent lot number must not exceed 100 characters")
    private String reagentLotNumber;

    private Boolean qualityControlPassed;

    private String comments;

    private Boolean criticalFlag;

    private Boolean abnormalFlag;
}
