package com.enterprise.lims.service;

import com.enterprise.lims.dto.request.ReportRequest;
import com.enterprise.lims.dto.response.ReportResponse;
import com.enterprise.lims.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

/**
 * Service interface for Report operations
 * Handles all business logic related to laboratory report management
 */
public interface ReportService {

    /**
     * Create a new report
     *
     * @param request the report creation request
     * @return the created report response
     */
    ReportResponse createReport(ReportRequest request);

    /**
     * Update an existing report
     *
     * @param uuid the report UUID
     * @param request the report update request
     * @return the updated report response
     */
    ReportResponse updateReport(String uuid, ReportRequest request);

    /**
     * Get report by UUID
     *
     * @param uuid the report UUID
     * @return the report response
     */
    ReportResponse getReportByUuid(String uuid);

    /**
     * Get report by report number
     *
     * @param reportNumber the report number
     * @return the report response
     */
    ReportResponse getReportByNumber(String reportNumber);

    /**
     * Get all active reports with pagination
     *
     * @param pageable pagination information
     * @return page of report responses
     */
    Page<ReportResponse> getAllReports(Pageable pageable);

    /**
     * Search reports by keyword
     *
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return page of matching report responses
     */
    Page<ReportResponse> searchReports(String keyword, Pageable pageable);

    /**
     * Get reports by test UUID
     *
     * @param testUuid the test UUID
     * @param pageable pagination information
     * @return page of report responses
     */
    Page<ReportResponse> getReportsByTest(String testUuid, Pageable pageable);

    /**
     * Get reports by patient UUID
     *
     * @param patientUuid the patient UUID
     * @param pageable pagination information
     * @return page of report responses
     */
    Page<ReportResponse> getReportsByPatient(String patientUuid, Pageable pageable);

    /**
     * Get reports by status
     *
     * @param status the report status
     * @param pageable pagination information
     * @return page of report responses
     */
    Page<ReportResponse> getReportsByStatus(Report.ReportStatus status, Pageable pageable);

    /**
     * Get reports by generated date range
     *
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return page of report responses
     */
    Page<ReportResponse> getReportsByGeneratedDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Update report status
     *
     * @param uuid the report UUID
     * @param status the new status
     * @return the updated report response
     */
    ReportResponse updateReportStatus(String uuid, Report.ReportStatus status);

    /**
     * Generate report for test
     *
     * @param testUuid the test UUID
     * @param generatedBy the user UUID who is generating the report
     * @return the generated report response
     */
    ReportResponse generateReport(String testUuid, String generatedBy);

    /**
     * Approve report
     *
     * @param uuid the report UUID
     * @param approvedBy the user UUID who is approving
     * @return the updated report response
     */
    ReportResponse approveReport(String uuid, String approvedBy);

    /**
     * Reject report
     *
     * @param uuid the report UUID
     * @param comments the rejection comments
     * @return the updated report response
     */
    ReportResponse rejectReport(String uuid, String comments);

    /**
     * Finalize report
     *
     * @param uuid the report UUID
     * @return the updated report response
     */
    ReportResponse finalizeReport(String uuid);

    /**
     * Amend report
     *
     * @param uuid the report UUID
     * @param amendments the amendments made
     * @return the updated report response
     */
    ReportResponse amendReport(String uuid, String amendments);

    /**
     * Send report via email
     *
     * @param uuid the report UUID
     * @param recipientEmail the recipient email address
     * @return the updated report response
     */
    ReportResponse sendReportEmail(String uuid, String recipientEmail);

    /**
     * Record report print
     *
     * @param uuid the report UUID
     * @return the updated report response
     */
    ReportResponse recordPrint(String uuid);

    /**
     * Download report
     *
     * @param uuid the report UUID
     * @return byte array of report file
     */
    byte[] downloadReport(String uuid);

    /**
     * Soft delete a report
     *
     * @param uuid the report UUID
     */
    void deleteReport(String uuid);

    /**
     * Generate report number
     *
     * @return the generated report number
     */
    String generateReportNumber();

    /**
     * Check if report number exists
     *
     * @param reportNumber the report number
     * @return true if exists, false otherwise
     */
    boolean existsByReportNumber(String reportNumber);

    /**
     * Get report statistics
     *
     * @return map of statistics
     */
    java.util.Map<String, Object> getReportStatistics();

    /**
     * Get pending approval reports
     *
     * @param pageable pagination information
     * @return page of report responses
     */
    Page<ReportResponse> getPendingApprovalReports(Pageable pageable);

    /**
     * Get reports by generated by user
     *
     * @param userUuid the user UUID
     * @param pageable pagination information
     * @return page of report responses
     */
    Page<ReportResponse> getReportsByGeneratedBy(String userUuid, Pageable pageable);

    /**
     * Validate report data
     *
     * @param request the report request
     * @throws IllegalArgumentException if validation fails
     */
    void validateReportData(ReportRequest request);
}
