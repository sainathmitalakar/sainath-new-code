package com.enterprise.lims.service.impl;

import com.enterprise.lims.dto.request.ReportRequest;
import com.enterprise.lims.dto.response.ReportResponse;
import com.enterprise.lims.entity.Patient;
import com.enterprise.lims.entity.Report;
import com.enterprise.lims.entity.Test;
import com.enterprise.lims.entity.User;
import com.enterprise.lims.exception.ResourceNotFoundException;
import com.enterprise.lims.exception.DuplicateResourceException;
import com.enterprise.lims.exception.ValidationException;
import com.enterprise.lims.mapper.ReportMapper;
import com.enterprise.lims.repository.PatientRepository;
import com.enterprise.lims.repository.ReportRepository;
import com.enterprise.lims.repository.TestRepository;
import com.enterprise.lims.repository.UserRepository;
import com.enterprise.lims.service.AuditService;
import com.enterprise.lims.service.EmailService;
import com.enterprise.lims.service.PdfReportService;
import com.enterprise.lims.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Implementation of ReportService
 * Provides comprehensive laboratory report management functionality
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final TestRepository testRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final ReportMapper reportMapper;
    private final AuditService auditService;
    private final EmailService emailService;
    private final PdfReportService pdfReportService;

    @Value("${lims.reports.storage-path:/var/lims/reports}")
    private String reportsStoragePath;

    @Override
    public ReportResponse createReport(ReportRequest request) {
        log.info("Creating new report with data: {}", request);

        // Validate report data
        validateReportData(request);

        // Check for duplicate report number if provided
        if (StringUtils.hasText(request.getReportNumber()) &&
            reportRepository.existsByReportNumber(request.getReportNumber())) {
            log.error("Report number already exists: {}", request.getReportNumber());
            throw new DuplicateResourceException("Report number already exists: " + request.getReportNumber());
        }

        // Generate report number if not provided
        String reportNumber = StringUtils.hasText(request.getReportNumber()) ?
            request.getReportNumber() : generateReportNumber();

        // Find related entities
        Test test = findTestByUuid(request.getTestUuid());
        Patient patient = test.getSample().getPatient();

        // Map and create report
        Report report = reportMapper.toEntity(request);
        report.setUuid(UUID.randomUUID().toString());
        report.setReportNumber(reportNumber);
        report.setTest(test);
        report.setPatient(patient);
        report.setStatus(Report.ReportStatus.DRAFT);

        Report savedReport = reportRepository.save(report);
        log.info("Report created successfully with UUID: {} and number: {}", savedReport.getUuid(), savedReport.getReportNumber());

        // Audit logging
        auditService.logCreate("REPORT", savedReport.getUuid(), getCurrentUsername());

        return reportMapper.toResponse(savedReport);
    }

    @Override
    public ReportResponse updateReport(String uuid, ReportRequest request) {
        log.info("Updating report with UUID: {}", uuid);

        Report report = findReportByUuid(uuid);

        // Validate report can be updated
        if (report.getStatus() == Report.ReportStatus.FINALIZED) {
            throw new ValidationException("Cannot update finalized report");
        }

        // Validate report data
        validateReportData(request);

        // Track changes for audit
        String changes = buildChangeLog(report, request);

        // Update report fields
        reportMapper.updateEntityFromRequest(request, report);
        Report updatedReport = reportRepository.save(report);

        log.info("Report updated successfully: {}", uuid);
        auditService.logUpdate("REPORT", uuid, getCurrentUsername(), changes);

        return reportMapper.toResponse(updatedReport);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResponse getReportByUuid(String uuid) {
        log.debug("Fetching report by UUID: {}", uuid);

        Report report = findReportByUuid(uuid);
        auditService.logAccess("REPORT", uuid, getCurrentUsername());

        return reportMapper.toResponse(report);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResponse getReportByNumber(String reportNumber) {
        log.debug("Fetching report by number: {}", reportNumber);

        Report report = reportRepository.findByReportNumberAndDeletedFalse(reportNumber)
            .orElseThrow(() -> {
                log.error("Report not found with number: {}", reportNumber);
                return new ResourceNotFoundException("Report not found with number: " + reportNumber);
            });

        auditService.logAccess("REPORT", report.getUuid(), getCurrentUsername());
        return reportMapper.toResponse(report);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getAllReports(Pageable pageable) {
        log.debug("Fetching all active reports, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Report> reports = reportRepository.findAllActive(pageable);
        return reports.map(reportMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> searchReports(String keyword, Pageable pageable) {
        log.debug("Searching reports with keyword: {}", keyword);

        if (!StringUtils.hasText(keyword)) {
            return getAllReports(pageable);
        }

        Page<Report> reports = reportRepository.searchActiveReports(keyword.trim(), pageable);
        return reports.map(reportMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getReportsByTest(String testUuid, Pageable pageable) {
        log.debug("Fetching reports by test UUID: {}", testUuid);

        Test test = findTestByUuid(testUuid);
        Page<Report> reports = reportRepository.findByTestAndDeletedFalse(test, pageable);
        return reports.map(reportMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getReportsByPatient(String patientUuid, Pageable pageable) {
        log.debug("Fetching reports by patient UUID: {}", patientUuid);

        Patient patient = findPatientByUuid(patientUuid);
        Page<Report> reports = reportRepository.findByPatientAndDeletedFalse(patient, pageable);
        return reports.map(reportMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getReportsByStatus(Report.ReportStatus status, Pageable pageable) {
        log.debug("Fetching reports by status: {}", status);

        Page<Report> reports = reportRepository.findByStatusAndDeletedFalse(status, pageable);
        return reports.map(reportMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getReportsByGeneratedDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.debug("Fetching reports by generated date range: {} to {}", startDate, endDate);

        Page<Report> reports = reportRepository.findByGeneratedDateBetweenAndDeletedFalse(startDate, endDate, pageable);
        return reports.map(reportMapper::toResponse);
    }

    @Override
    public ReportResponse updateReportStatus(String uuid, Report.ReportStatus status) {
        log.info("Updating report status to {} for UUID: {}", status, uuid);

        Report report = findReportByUuid(uuid);
        Report.ReportStatus oldStatus = report.getStatus();

        report.setStatus(status);
        Report updatedReport = reportRepository.save(report);

        log.info("Report status updated successfully: {}", uuid);
        auditService.logUpdate("REPORT", uuid, getCurrentUsername(),
            "Status changed from " + oldStatus + " to " + status);

        return reportMapper.toResponse(updatedReport);
    }

    @Override
    public ReportResponse generateReport(String testUuid, String generatedBy) {
        log.info("Generating report for test UUID: {}", testUuid);

        Test test = findTestByUuid(testUuid);

        // Validate test is ready for report generation
        if (test.getStatus() != Test.TestStatus.VERIFIED && test.getStatus() != Test.TestStatus.COMPLETED) {
            throw new ValidationException("Test must be completed or verified before generating report");
        }

        User generator = findUserByUuid(generatedBy);

        // Create report
        Report report = Report.builder()
            .uuid(UUID.randomUUID().toString())
            .reportNumber(generateReportNumber())
            .test(test)
            .patient(test.getSample().getPatient())
            .reportTitle("Laboratory Test Report - " + test.getTestType().getName())
            .status(Report.ReportStatus.DRAFT)
            .generatedBy(generator)
            .generatedDate(LocalDateTime.now())
            .emailSent(false)
            .printed(false)
            .printCount(0)
            .build();

        // Generate PDF
        try {
            byte[] pdfContent = pdfReportService.generateTestReport(testUuid);
            String fileName = report.getReportNumber() + ".pdf";
            String filePath = saveReportFile(pdfContent, fileName);

            report.setFilePath(filePath);
            report.setFileName(fileName);
            report.setFileSize((long) pdfContent.length);
            report.setMimeType("application/pdf");
        } catch (Exception e) {
            log.error("Error generating PDF report: {}", e.getMessage(), e);
            throw new ValidationException("Failed to generate PDF report: " + e.getMessage());
        }

        Report savedReport = reportRepository.save(report);

        log.info("Report generated successfully: {}", savedReport.getUuid());
        auditService.logReportGeneration(savedReport.getUuid(), getCurrentUsername());

        return reportMapper.toResponse(savedReport);
    }

    @Override
    public ReportResponse approveReport(String uuid, String approvedBy) {
        log.info("Approving report with UUID: {}", uuid);

        Report report = findReportByUuid(uuid);

        // Validate report can be approved
        if (report.getStatus() != Report.ReportStatus.PENDING_APPROVAL) {
            throw new ValidationException("Report must be in PENDING_APPROVAL status");
        }

        User approver = findUserByUuid(approvedBy);

        report.setStatus(Report.ReportStatus.APPROVED);
        report.setApprovedBy(approver);
        report.setApprovedDate(LocalDateTime.now());

        Report updatedReport = reportRepository.save(report);

        log.info("Report approved successfully: {}", uuid);
        auditService.logReportApproval(uuid, getCurrentUsername());

        return reportMapper.toResponse(updatedReport);
    }

    @Override
    public ReportResponse rejectReport(String uuid, String comments) {
        log.info("Rejecting report with UUID: {}", uuid);

        Report report = findReportByUuid(uuid);

        if (!StringUtils.hasText(comments)) {
            throw new ValidationException("Rejection comments are required");
        }

        report.setStatus(Report.ReportStatus.REJECTED);
        report.setComments(comments);

        Report updatedReport = reportRepository.save(report);

        log.info("Report rejected successfully: {}", uuid);
        auditService.logReportRejection(uuid, getCurrentUsername(), comments);

        return reportMapper.toResponse(updatedReport);
    }

    @Override
    public ReportResponse finalizeReport(String uuid) {
        log.info("Finalizing report with UUID: {}", uuid);

        Report report = findReportByUuid(uuid);

        // Validate report can be finalized
        if (report.getStatus() != Report.ReportStatus.APPROVED) {
            throw new ValidationException("Report must be approved before finalization");
        }

        report.setStatus(Report.ReportStatus.FINALIZED);
        Report updatedReport = reportRepository.save(report);

        log.info("Report finalized successfully: {}", uuid);
        auditService.logUpdate("REPORT", uuid, getCurrentUsername(), "Report finalized");

        return reportMapper.toResponse(updatedReport);
    }

    @Override
    public ReportResponse amendReport(String uuid, String amendments) {
        log.info("Amending report with UUID: {}", uuid);

        Report report = findReportByUuid(uuid);

        if (!StringUtils.hasText(amendments)) {
            throw new ValidationException("Amendment details are required");
        }

        report.setStatus(Report.ReportStatus.AMENDED);
        report.setComments(report.getComments() + "\nAmendment: " + amendments);

        Report updatedReport = reportRepository.save(report);

        log.info("Report amended successfully: {}", uuid);
        auditService.logUpdate("REPORT", uuid, getCurrentUsername(), "Report amended: " + amendments);

        return reportMapper.toResponse(updatedReport);
    }

    @Override
    public ReportResponse sendReportEmail(String uuid, String recipientEmail) {
        log.info("Sending report via email to: {}", recipientEmail);

        Report report = findReportByUuid(uuid);

        // Validate report is ready to send
        if (report.getStatus() != Report.ReportStatus.FINALIZED &&
            report.getStatus() != Report.ReportStatus.APPROVED) {
            throw new ValidationException("Report must be approved or finalized before sending");
        }

        // Validate email
        if (!emailService.isValidEmail(recipientEmail)) {
            throw new ValidationException("Invalid email address");
        }

        // Send email with report attachment
        try {
            String patientName = report.getPatient().getFullName();
            emailService.sendReportNotification(recipientEmail, patientName, report.getReportNumber(), report.getFilePath());

            report.setEmailSent(true);
            report.setEmailSentDate(LocalDateTime.now());
            Report updatedReport = reportRepository.save(report);

            log.info("Report sent successfully to: {}", recipientEmail);
            auditService.logEmailSent(recipientEmail, "Laboratory Report - " + report.getReportNumber(), getCurrentUsername());

            return reportMapper.toResponse(updatedReport);
        } catch (Exception e) {
            log.error("Error sending report email: {}", e.getMessage(), e);
            throw new ValidationException("Failed to send report email: " + e.getMessage());
        }
    }

    @Override
    public ReportResponse recordPrint(String uuid) {
        log.info("Recording print for report UUID: {}", uuid);

        Report report = findReportByUuid(uuid);

        report.setPrinted(true);
        report.setPrintCount(report.getPrintCount() + 1);

        Report updatedReport = reportRepository.save(report);

        log.info("Print recorded successfully for report: {}", uuid);
        auditService.logReportPrint(uuid, getCurrentUsername());

        return reportMapper.toResponse(updatedReport);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadReport(String uuid) {
        log.info("Downloading report with UUID: {}", uuid);

        Report report = findReportByUuid(uuid);

        if (!StringUtils.hasText(report.getFilePath())) {
            throw new ValidationException("Report file not found");
        }

        try {
            Path filePath = Paths.get(report.getFilePath());
            byte[] content = Files.readAllBytes(filePath);

            log.info("Report downloaded successfully: {}", uuid);
            auditService.logReportDownload(uuid, getCurrentUsername());

            return content;
        } catch (IOException e) {
            log.error("Error reading report file: {}", e.getMessage(), e);
            throw new ValidationException("Failed to read report file: " + e.getMessage());
        }
    }

    @Override
    public void deleteReport(String uuid) {
        log.info("Soft deleting report with UUID: {}", uuid);

        Report report = findReportByUuid(uuid);

        // Validate report can be deleted
        if (report.getStatus() == Report.ReportStatus.FINALIZED) {
            throw new ValidationException("Cannot delete finalized report");
        }

        report.setDeleted(true);
        reportRepository.save(report);

        log.info("Report soft deleted successfully: {}", uuid);
        auditService.logDelete("REPORT", uuid, getCurrentUsername());
    }

    @Override
    public String generateReportNumber() {
        String reportNumber;
        do {
            // Format: RPT-YYYYMMDD-XXXXX (where XXXXX is random)
            String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String randomPart = String.format("%05d", new Random().nextInt(100000));
            reportNumber = "RPT-" + datePart + "-" + randomPart;
        } while (reportRepository.existsByReportNumber(reportNumber));

        log.debug("Generated report number: {}", reportNumber);
        return reportNumber;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByReportNumber(String reportNumber) {
        return reportRepository.existsByReportNumber(reportNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getReportStatistics() {
        log.debug("Calculating report statistics");

        Map<String, Object> stats = new HashMap<>();
        long totalReports = reportRepository.count();

        stats.put("totalReports", totalReports);
        stats.put("draftReports", reportRepository.countByStatusAndDeletedFalse(Report.ReportStatus.DRAFT));
        stats.put("pendingApprovalReports", reportRepository.countByStatusAndDeletedFalse(Report.ReportStatus.PENDING_APPROVAL));
        stats.put("approvedReports", reportRepository.countByStatusAndDeletedFalse(Report.ReportStatus.APPROVED));
        stats.put("finalizedReports", reportRepository.countByStatusAndDeletedFalse(Report.ReportStatus.FINALIZED));
        stats.put("emailSentReports", reportRepository.countByEmailSentTrueAndDeletedFalse());
        stats.put("timestamp", LocalDateTime.now());

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getPendingApprovalReports(Pageable pageable) {
        log.debug("Fetching pending approval reports");

        Page<Report> reports = reportRepository.findByStatusAndDeletedFalse(Report.ReportStatus.PENDING_APPROVAL, pageable);
        return reports.map(reportMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getReportsByGeneratedBy(String userUuid, Pageable pageable) {
        log.debug("Fetching reports by generated by user UUID: {}", userUuid);

        User user = findUserByUuid(userUuid);
        Page<Report> reports = reportRepository.findByGeneratedByAndDeletedFalse(user, pageable);
        return reports.map(reportMapper::toResponse);
    }

    @Override
    public void validateReportData(ReportRequest request) {
        log.debug("Validating report data");

        if (!StringUtils.hasText(request.getTestUuid())) {
            throw new ValidationException("Test UUID is required");
        }

        if (!StringUtils.hasText(request.getReportTitle())) {
            throw new ValidationException("Report title is required");
        }

        log.debug("Report data validation successful");
    }

    // Helper methods

    private Report findReportByUuid(String uuid) {
        return reportRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Report not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Report not found with UUID: " + uuid);
            });
    }

    private Test findTestByUuid(String uuid) {
        return testRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Test not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Test not found with UUID: " + uuid);
            });
    }

    private Patient findPatientByUuid(String uuid) {
        return patientRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Patient not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Patient not found with UUID: " + uuid);
            });
    }

    private User findUserByUuid(String uuid) {
        return userRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("User not found with UUID: {}", uuid);
                return new ResourceNotFoundException("User not found with UUID: " + uuid);
            });
    }

    private String saveReportFile(byte[] content, String fileName) throws IOException {
        Path directory = Paths.get(reportsStoragePath);
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }

        Path filePath = directory.resolve(fileName);
        Files.write(filePath, content);

        return filePath.toString();
    }

    private String buildChangeLog(Report report, ReportRequest request) {
        StringBuilder changes = new StringBuilder();

        if (!report.getReportTitle().equals(request.getReportTitle())) {
            changes.append("Title changed; ");
        }

        return changes.toString();
    }

    private String getCurrentUsername() {
        // In a real application, get from SecurityContext
        return "system";
    }
}
