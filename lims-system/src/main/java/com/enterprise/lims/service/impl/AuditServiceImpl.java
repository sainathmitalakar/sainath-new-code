package com.enterprise.lims.service.impl;

import com.enterprise.lims.dto.response.AuditLogResponse;
import com.enterprise.lims.entity.AuditLog;
import com.enterprise.lims.entity.User;
import com.enterprise.lims.exception.ResourceNotFoundException;
import com.enterprise.lims.mapper.AuditLogMapper;
import com.enterprise.lims.repository.AuditLogRepository;
import com.enterprise.lims.repository.UserRepository;
import com.enterprise.lims.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of AuditService
 * Provides comprehensive audit logging and tracking functionality
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final AuditLogMapper auditLogMapper;

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAudit(String action, String entityType, String entityId, String username, String ipAddress, String details) {
        try {
            log.debug("Logging audit: action={}, entityType={}, entityId={}, username={}",
                action, entityType, entityId, username);

            User user = userRepository.findByUsername(username).orElse(null);

            AuditLog auditLog = AuditLog.builder()
                .uuid(UUID.randomUUID().toString())
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .user(user)
                .username(username)
                .ipAddress(ipAddress)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log saved successfully");
        } catch (Exception e) {
            log.error("Error saving audit log: {}", e.getMessage(), e);
            // Don't throw exception - audit logging should not break business operations
        }
    }

    @Override
    public void logSuccessfulLogin(String username) {
        logAudit("LOGIN_SUCCESS", "USER", username, username, getClientIpAddress(),
            "User logged in successfully");
    }

    @Override
    public void logFailedLogin(String username, String reason) {
        logAudit("LOGIN_FAILED", "USER", username, username, getClientIpAddress(),
            "Login failed: " + reason);
    }

    @Override
    public void logAccountLocked(String username) {
        logAudit("ACCOUNT_LOCKED", "USER", username, "system", getClientIpAddress(),
            "Account locked due to multiple failed login attempts");
    }

    @Override
    public void logAccountUnlocked(String username) {
        logAudit("ACCOUNT_UNLOCKED", "USER", username, getCurrentUsername(), getClientIpAddress(),
            "Account unlocked by administrator");
    }

    @Override
    public void logLogout(String username) {
        logAudit("LOGOUT", "USER", username, username, getClientIpAddress(),
            "User logged out");
    }

    @Override
    public void logCreate(String entityType, String entityId, String username) {
        logAudit("CREATE", entityType, entityId, username, getClientIpAddress(),
            entityType + " created");
    }

    @Override
    public void logUpdate(String entityType, String entityId, String username, String changes) {
        logAudit("UPDATE", entityType, entityId, username, getClientIpAddress(),
            entityType + " updated: " + changes);
    }

    @Override
    public void logDelete(String entityType, String entityId, String username) {
        logAudit("DELETE", entityType, entityId, username, getClientIpAddress(),
            entityType + " deleted");
    }

    @Override
    public void logAccess(String entityType, String entityId, String username) {
        logAudit("ACCESS", entityType, entityId, username, getClientIpAddress(),
            entityType + " accessed");
    }

    @Override
    public void logSampleStatusChange(String sampleId, String oldStatus, String newStatus, String username) {
        logAudit("STATUS_CHANGE", "SAMPLE", sampleId, username, getClientIpAddress(),
            String.format("Sample status changed from %s to %s", oldStatus, newStatus));
    }

    @Override
    public void logTestStatusChange(String testId, String oldStatus, String newStatus, String username) {
        logAudit("STATUS_CHANGE", "TEST", testId, username, getClientIpAddress(),
            String.format("Test status changed from %s to %s", oldStatus, newStatus));
    }

    @Override
    public void logReportGeneration(String reportId, String username) {
        logAudit("REPORT_GENERATED", "REPORT", reportId, username, getClientIpAddress(),
            "Report generated");
    }

    @Override
    public void logReportApproval(String reportId, String username) {
        logAudit("REPORT_APPROVED", "REPORT", reportId, username, getClientIpAddress(),
            "Report approved");
    }

    @Override
    public void logReportRejection(String reportId, String username, String reason) {
        logAudit("REPORT_REJECTED", "REPORT", reportId, username, getClientIpAddress(),
            "Report rejected: " + reason);
    }

    @Override
    public void logEmailSent(String recipientEmail, String subject, String username) {
        logAudit("EMAIL_SENT", "EMAIL", recipientEmail, username, getClientIpAddress(),
            "Email sent: " + subject);
    }

    @Override
    public void logReportDownload(String reportId, String username) {
        logAudit("REPORT_DOWNLOAD", "REPORT", reportId, username, getClientIpAddress(),
            "Report downloaded");
    }

    @Override
    public void logReportPrint(String reportId, String username) {
        logAudit("REPORT_PRINT", "REPORT", reportId, username, getClientIpAddress(),
            "Report printed");
    }

    @Override
    public void logSecurityEvent(String eventType, String username, String details) {
        logAudit("SECURITY_EVENT", eventType, username, username, getClientIpAddress(),
            details);
    }

    @Override
    public void logConfigChange(String configKey, String oldValue, String newValue, String username) {
        logAudit("CONFIG_CHANGE", "CONFIGURATION", configKey, username, getClientIpAddress(),
            String.format("Configuration changed: %s from '%s' to '%s'", configKey, oldValue, newValue));
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogResponse getAuditLogByUuid(String uuid) {
        log.debug("Fetching audit log by UUID: {}", uuid);

        AuditLog auditLog = auditLogRepository.findByUuid(uuid)
            .orElseThrow(() -> {
                log.error("Audit log not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Audit log not found with UUID: " + uuid);
            });

        return auditLogMapper.toResponse(auditLog);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAllAuditLogs(Pageable pageable) {
        log.debug("Fetching all audit logs, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<AuditLog> auditLogs = auditLogRepository.findAll(pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogsByAction(String action, Pageable pageable) {
        log.debug("Fetching audit logs by action: {}", action);

        Page<AuditLog> auditLogs = auditLogRepository.findByAction(action, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogsByEntityType(String entityType, Pageable pageable) {
        log.debug("Fetching audit logs by entity type: {}", entityType);

        Page<AuditLog> auditLogs = auditLogRepository.findByEntityType(entityType, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogsByEntityId(String entityId, Pageable pageable) {
        log.debug("Fetching audit logs by entity ID: {}", entityId);

        Page<AuditLog> auditLogs = auditLogRepository.findByEntityId(entityId, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogsByUsername(String username, Pageable pageable) {
        log.debug("Fetching audit logs by username: {}", username);

        Page<AuditLog> auditLogs = auditLogRepository.findByUsername(username, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.debug("Fetching audit logs by date range: {} to {}", startDate, endDate);

        Page<AuditLog> auditLogs = auditLogRepository.findByTimestampBetween(startDate, endDate, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogsByIpAddress(String ipAddress, Pageable pageable) {
        log.debug("Fetching audit logs by IP address: {}", ipAddress);

        Page<AuditLog> auditLogs = auditLogRepository.findByIpAddress(ipAddress, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> searchAuditLogs(String keyword, Pageable pageable) {
        log.debug("Searching audit logs with keyword: {}", keyword);

        Page<AuditLog> auditLogs = auditLogRepository.searchAuditLogs(keyword, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getAuditStatistics() {
        log.debug("Calculating audit statistics");

        Map<String, Object> stats = new HashMap<>();
        long totalLogs = auditLogRepository.count();

        stats.put("totalLogs", totalLogs);
        stats.put("loginAttempts", auditLogRepository.countByActionStartingWith("LOGIN"));
        stats.put("createdEntities", auditLogRepository.countByAction("CREATE"));
        stats.put("updatedEntities", auditLogRepository.countByAction("UPDATE"));
        stats.put("deletedEntities", auditLogRepository.countByAction("DELETE"));
        stats.put("accessEvents", auditLogRepository.countByAction("ACCESS"));
        stats.put("securityEvents", auditLogRepository.countByAction("SECURITY_EVENT"));
        stats.put("timestamp", LocalDateTime.now());

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getRecentAuditLogs(int limit) {
        log.debug("Fetching {} most recent audit logs", limit);

        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "timestamp"));
        Page<AuditLog> auditLogs = auditLogRepository.findAll(pageable);

        return auditLogs.getContent().stream()
            .map(auditLogMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public int cleanOldAuditLogs(int retentionDays) {
        log.info("Cleaning audit logs older than {} days", retentionDays);

        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(retentionDays);
        int deletedCount = auditLogRepository.deleteByTimestampBefore(cutoffDate);

        log.info("Cleaned {} old audit logs", deletedCount);
        logAudit("AUDIT_CLEANUP", "AUDIT_LOG", String.valueOf(deletedCount),
            getCurrentUsername(), "system",
            String.format("Cleaned %d audit logs older than %d days", deletedCount, retentionDays));

        return deletedCount;
    }

    // Helper methods

    private String getCurrentUsername() {
        // In a real application, get from SecurityContext
        try {
            // SecurityContextHolder.getContext().getAuthentication().getName();
            return "system";
        } catch (Exception e) {
            return "system";
        }
    }

    private String getClientIpAddress() {
        // In a real application, extract from HttpServletRequest
        try {
            // HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
            // return request.getRemoteAddr();
            return "127.0.0.1";
        } catch (Exception e) {
            return "unknown";
        }
    }
}
