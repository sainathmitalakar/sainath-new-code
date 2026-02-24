package com.enterprise.lims.controller;

import com.enterprise.lims.dto.request.ReportRequest;
import com.enterprise.lims.dto.response.ReportResponse;
import com.enterprise.lims.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for report management operations
 * Handles report generation, retrieval, approval, and distribution
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Report Management", description = "Laboratory Report Generation and Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate")
    @Operation(
            summary = "Generate report",
            description = "Generate a new laboratory report for a test"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Report generated successfully",
                    content = @Content(schema = @Schema(implementation = ReportResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or test not ready for reporting",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<ReportResponse> generateReport(
            @Valid @RequestBody ReportRequest request
    ) {
        log.info("Generating report for test: {}", request.getTestUuid());
        ReportResponse response = reportService.generateReport(request);
        log.info("Report generated successfully with UUID: {} and number: {}", response.getUuid(), response.getReportNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{uuid}")
    @Operation(
            summary = "Get report by UUID",
            description = "Retrieve report details by UUID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report found",
                    content = @Content(schema = @Schema(implementation = ReportResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<ReportResponse> getReportByUuid(
            @Parameter(description = "Report UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Fetching report by UUID: {}", uuid);
        ReportResponse response = reportService.getReportByUuid(uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/number/{reportNumber}")
    @Operation(
            summary = "Get report by number",
            description = "Retrieve report details by report number"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report found",
                    content = @Content(schema = @Schema(implementation = ReportResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<ReportResponse> getReportByNumber(
            @Parameter(description = "Report number", required = true)
            @PathVariable String reportNumber
    ) {
        log.info("Fetching report by number: {}", reportNumber);
        ReportResponse response = reportService.getReportByNumber(reportNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all reports",
            description = "Retrieve all reports with pagination and sorting"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reports retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<ReportResponse>> getAllReports(
            @PageableDefault(size = 20, sort = "generatedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching all reports with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<ReportResponse> reports = reportService.getAllReports(pageable);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search reports",
            description = "Search reports by keyword (report number, patient name, test code) with pagination"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<ReportResponse>> searchReports(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam String keyword,
            @PageableDefault(size = 20, sort = "generatedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Searching reports with keyword: {}", keyword);
        Page<ReportResponse> reports = reportService.searchReports(keyword, pageable);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/test/{testUuid}")
    @Operation(
            summary = "Get reports by test",
            description = "Retrieve all reports for a specific test"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reports retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<ReportResponse>> getReportsByTest(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String testUuid,
            @PageableDefault(size = 20, sort = "generatedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching reports for test: {}", testUuid);
        Page<ReportResponse> reports = reportService.getReportsByTest(testUuid, pageable);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/patient/{patientUuid}")
    @Operation(
            summary = "Get reports by patient",
            description = "Retrieve all reports for a specific patient"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reports retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<ReportResponse>> getReportsByPatient(
            @Parameter(description = "Patient UUID", required = true)
            @PathVariable String patientUuid,
            @PageableDefault(size = 20, sort = "generatedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching reports for patient: {}", patientUuid);
        Page<ReportResponse> reports = reportService.getReportsByPatient(patientUuid, pageable);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/status/{status}")
    @Operation(
            summary = "Get reports by status",
            description = "Retrieve all reports with a specific status"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reports retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<ReportResponse>> getReportsByStatus(
            @Parameter(description = "Report status (DRAFT, PENDING_APPROVAL, APPROVED, REJECTED, FINALIZED, AMENDED)", required = true)
            @PathVariable String status,
            @PageableDefault(size = 20, sort = "generatedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching reports by status: {}", status);
        Page<ReportResponse> reports = reportService.getReportsByStatus(status, pageable);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/filter/generated-date")
    @Operation(
            summary = "Get reports by generated date range",
            description = "Retrieve reports generated within a specific date range"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reports retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<ReportResponse>> getReportsByGeneratedDateRange(
            @Parameter(description = "Start date-time (ISO format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date-time (ISO format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 20, sort = "generatedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching reports by generated date range: {} to {}", startDate, endDate);
        Page<ReportResponse> reports = reportService.getReportsByGeneratedDateRange(startDate, endDate, pageable);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/{uuid}/download")
    @Operation(
            summary = "Download report",
            description = "Download report file (PDF)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report file downloaded successfully",
                    content = @Content(mediaType = "application/pdf")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report or file not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Resource> downloadReport(
            @Parameter(description = "Report UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Downloading report: {}", uuid);
        Resource resource = reportService.downloadReport(uuid);
        ReportResponse report = reportService.getReportByUuid(uuid);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + report.getFileName() + "\"")
                .body(resource);
    }

    @PatchMapping("/{uuid}/approve")
    @Operation(
            summary = "Approve report",
            description = "Approve a report for distribution (Lab Manager only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report approved successfully",
                    content = @Content(schema = @Schema(implementation = ReportResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<ReportResponse> approveReport(
            @Parameter(description = "Report UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "User UUID who is approving", required = true)
            @RequestParam String approvedBy
    ) {
        log.info("Approving report: {} by user: {}", uuid, approvedBy);
        ReportResponse response = reportService.approveReport(uuid, approvedBy);
        log.info("Report approved successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/reject")
    @Operation(
            summary = "Reject report",
            description = "Reject a report with a reason (Lab Manager only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report rejected successfully",
                    content = @Content(schema = @Schema(implementation = ReportResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<ReportResponse> rejectReport(
            @Parameter(description = "Report UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "Rejection reason", required = true)
            @RequestParam String reason
    ) {
        log.info("Rejecting report: {} with reason: {}", uuid, reason);
        ReportResponse response = reportService.rejectReport(uuid, reason);
        log.info("Report rejected successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/finalize")
    @Operation(
            summary = "Finalize report",
            description = "Finalize a report (makes it immutable)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report finalized successfully",
                    content = @Content(schema = @Schema(implementation = ReportResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<ReportResponse> finalizeReport(
            @Parameter(description = "Report UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Finalizing report: {}", uuid);
        ReportResponse response = reportService.finalizeReport(uuid);
        log.info("Report finalized successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{uuid}/email")
    @Operation(
            summary = "Email report",
            description = "Send report to patient via email"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report emailed successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Report not approved or patient has no email",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Map<String, String>> emailReport(
            @Parameter(description = "Report UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "Recipient email (optional, defaults to patient email)")
            @RequestParam(required = false) String recipientEmail
    ) {
        log.info("Emailing report: {} to: {}", uuid, recipientEmail);
        reportService.emailReport(uuid, recipientEmail);
        log.info("Report emailed successfully: {}", uuid);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Report sent successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{uuid}/print")
    @Operation(
            summary = "Mark report as printed",
            description = "Increment print count for a report"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report marked as printed",
                    content = @Content(schema = @Schema(implementation = ReportResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<ReportResponse> markAsPrinted(
            @Parameter(description = "Report UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Marking report as printed: {}", uuid);
        ReportResponse response = reportService.markAsPrinted(uuid);
        log.info("Report marked as printed: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{uuid}")
    @Operation(
            summary = "Delete report",
            description = "Soft delete a report (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Report deleted successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteReport(
            @Parameter(description = "Report UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Deleting report: {}", uuid);
        reportService.deleteReport(uuid);
        log.info("Report deleted successfully: {}", uuid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pending-approval")
    @Operation(
            summary = "Get pending approval reports",
            description = "Retrieve all reports pending approval"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pending reports retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<ReportResponse>> getPendingApprovalReports(
            @PageableDefault(size = 20, sort = "generatedDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        log.info("Fetching pending approval reports");
        Page<ReportResponse> reports = reportService.getPendingApprovalReports(pageable);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/statistics")
    @Operation(
            summary = "Get report statistics",
            description = "Retrieve comprehensive report statistics"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Map<String, Object>> getReportStatistics() {
        log.info("Fetching report statistics");
        Map<String, Object> statistics = reportService.getReportStatistics();
        return ResponseEntity.ok(statistics);
    }
}
