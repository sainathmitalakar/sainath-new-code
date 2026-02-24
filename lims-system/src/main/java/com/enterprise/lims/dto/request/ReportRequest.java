package com.enterprise.lims.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for report generation requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportRequest {

    @NotBlank(message = "Test UUID is required")
    private String testUuid;

    @NotBlank(message = "Patient UUID is required")
    private String patientUuid;

    @Size(max = 500, message = "Report title must not exceed 500 characters")
    private String reportTitle;

    private String status;

    private String comments;

    private Boolean sendEmail;
}
