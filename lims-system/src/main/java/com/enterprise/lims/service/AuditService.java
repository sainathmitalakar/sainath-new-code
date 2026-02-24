package com.enterprise.lims.service;

import com.enterprise.lims.dto.response.AuditLogResponse;
import com.enterprise.lims.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

/**
 * Service interface for Audit operations
 * Handles all business logic related to audit logging and tracking
 */
public interface AuditService {

    /**
     * Log an audit event
     *
     * @param action the action performed
     * @param entityType the entity type affected
     * @param entityId the entity ID
     * @param username the username who performed the action
     * @param ipAddress the IP address
     * @param details additional details
     */
    void logAudit(String action, String entityType, String entityId, String username, String ipAddress, String details);

    /**
     * Log successful login
     *
     * @param username the username
     */
    void logSuccessfulLogin(String username);

    /**
     * Log failed login
     *
     * @param username the username
     * @param reason the failure reason
     */
    void logFailedLogin(String username, String reason);

    /**
     * Log account locked
     *
     * @param username the username
     */
    void logAccountLocked(String username);

    /**
     * Log account unlocked
     *
     * @param username the username
     */
    void logAccountUnlocked(String username);

    /**
     * Log logout
     *
     * @param username the username
     */
    void logLogout(String username);

    /**
     * Log entity creation
     *
     * @param entityType the entity type
     * @param entityId the entity ID
     * @param username the username
     */
    void logCreate(String entityType, String entityId, String username);

    /**
     * Log entity update
     *
     * @param entityType the entity type
     * @param entityId the entity ID
     * @param username the username
     * @param changes the changes made
     */
    void logUpdate(String entityType, String entityId, String username, String changes);

    /**
     * Log entity deletion
     *
     * @param entityType the entity type
     * @param entityId the entity ID
     * @param username the username
     */
    void logDelete(String entityType, String entityId, String username);

    /**
     * Log entity access/view
     *
     * @param entityType the entity type
     * @param entityId the entity ID
     * @param username the username
     */
    void logAccess(String entityType, String entityId, String username);

    /**
     * Log sample status change
     *
     * @param sampleId the sample ID
     * @param oldStatus the old status
     * @param newStatus the new status
     * @param username the username
     */
    void logSampleStatusChange(String sampleId, String oldStatus, String newStatus, String username);

    /**
     * Log test status change
     *
     * @param testId the test ID
     * @param oldStatus the old status
     * @param newStatus the new status
     * @param username the username
     */
    void logTestStatusChange(String testId, String oldStatus, String newStatus, String username);

    /**
     * Log report generation
     *
     * @param reportId the report ID
     * @param username the username
     */
    void logReportGeneration(String reportId, String username);

    /**
     * Log report approval
     *
     * @param reportId the report ID
     * @param username the username
     */
    void logReportApproval(String reportId, String username);

    /**
     * Log report rejection
     *
     * @param reportId the report ID
     * @param username the username
     * @param reason the rejection reason
     */
    void logReportRejection(String reportId, String username, String reason);

    /**
     * Log email sent
     *
     * @param recipientEmail the recipient email
     * @param subject the email subject
     * @param username the username
     */
    void logEmailSent(String recipientEmail, String subject, String username);

    /**
     * Log report download
     *
     * @param reportId the report ID
     * @param username the username
     */
    void logReportDownload(String reportId, String username);

    /**
     * Log report print
     *
     * @param reportId the report ID
     * @param username the username
     */
    void logReportPrint(String reportId, String username);

    /**
     * Log security event
     *
     * @param eventType the event type
     * @param username the username
     * @param details the event details
     */
    void logSecurityEvent(String eventType, String username, String details);

    /**
     * Log system configuration change
     *
     * @param configKey the configuration key
     * @param oldValue the old value
     * @param newValue the new value
     * @param username the username
     */
    void logConfigChange(String configKey, String oldValue, String newValue, String username);

    /**
     * Get audit log by UUID
     *
     * @param uuid the audit log UUID
     * @return the audit log response
     */
    AuditLogResponse getAuditLogByUuid(String uuid);

    /**
     * Get all audit logs with pagination
     *
     * @param pageable pagination information
     * @return page of audit log responses
     */
    Page<AuditLogResponse> getAllAuditLogs(Pageable pageable);

    /**
     * Get audit logs by action
     *
     * @param action the action
     * @param pageable pagination information
     * @return page of audit log responses
     */
    Page<AuditLogResponse> getAuditLogsByAction(String action, Pageable pageable);

    /**
     * Get audit logs by entity type
     *
     * @param entityType the entity type
     * @param pageable pagination information
     * @return page of audit log responses
     */
    Page<AuditLogResponse> getAuditLogsByEntityType(String entityType, Pageable pageable);

    /**
     * Get audit logs by entity ID
     *
     * @param entityId the entity ID
     * @param pageable pagination information
     * @return page of audit log responses
     */
    Page<AuditLogResponse> getAuditLogsByEntityId(String entityId, Pageable pageable);

    /**
     * Get audit logs by username
     *
     * @param username the username
     * @param pageable pagination information
     * @return page of audit log responses
     */
    Page<AuditLogResponse> getAuditLogsByUsername(String username, Pageable pageable);

    /**
     * Get audit logs by date range
     *
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return page of audit log responses
     */
    Page<AuditLogResponse> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Get audit logs by IP address
     *
     * @param ipAddress the IP address
     * @param pageable pagination information
     * @return page of audit log responses
     */
    Page<AuditLogResponse> getAuditLogsByIpAddress(String ipAddress, Pageable pageable);

    /**
     * Search audit logs
     *
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return page of audit log responses
     */
    Page<AuditLogResponse> searchAuditLogs(String keyword, Pageable pageable);

    /**
     * Get audit statistics
     *
     * @return map of statistics
     */
    java.util.Map<String, Object> getAuditStatistics();

    /**
     * Get recent audit logs
     *
     * @param limit the maximum number of logs to return
     * @return list of recent audit log responses
     */
    java.util.List<AuditLogResponse> getRecentAuditLogs(int limit);

    /**
     * Clean old audit logs (older than retention period)
     *
     * @param retentionDays the retention period in days
     * @return number of logs cleaned
     */
    int cleanOldAuditLogs(int retentionDays);
}
