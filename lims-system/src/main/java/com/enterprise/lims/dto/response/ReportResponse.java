package com.enterprise.lims.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for report responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {

    private Long id;
    private String uuid;
    private String reportNumber;
    private String testUuid;
    private String testCode;
    private String patientUuid;
    private String patientName;
    private String patientMrn;
    private String reportTitle;
    private String status;
    private String generatedByName;
    private LocalDateTime generatedDate;
    private String approvedByName;
    private LocalDateTime approvedDate;
    private String filePath;
    private String fileName;
    private Long fileSize;
    private String mimeType;
    private Boolean emailSent;
    private LocalDateTime emailSentDate;
    private Boolean printed;
    private Integer printCount;
    private String comments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
