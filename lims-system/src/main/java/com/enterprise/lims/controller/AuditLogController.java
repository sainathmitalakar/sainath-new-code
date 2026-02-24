package com.enterprise.lims.controller;

import com.enterprise.lims.dto.response.AuditLogResponse;
import com.enterprise.lims.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * REST Controller for audit log viewing operations
 * Provides read-only access to system audit logs for compliance and monitoring
 */
@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Audit Log Management", description = "Audit Log Viewing and Monitoring APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class AuditLogController {

    private final AuditService auditService;

    @GetMapping("/{uuid}")
    @Operation(
            summary = "Get audit log by UUID",
            description = "Retrieve audit log details by UUID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit log found",
                    content = @Content(schema = @Schema(implementation = AuditLogResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Audit log not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<AuditLogResponse> getAuditLogByUuid(
            @Parameter(description = "Audit log UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Fetching audit log by UUID: {}", uuid);
        AuditLogResponse response = auditService.getAuditLogByUuid(uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all audit logs",
            description = "Retrieve all audit logs with pagination and sorting"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getAllAuditLogs(
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching all audit logs with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<AuditLogResponse> auditLogs = auditService.getAllAuditLogs(pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search audit logs",
            description = "Search audit logs by keyword with pagination"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> searchAuditLogs(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam String keyword,
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Searching audit logs with keyword: {}", keyword);
        Page<AuditLogResponse> auditLogs = auditService.searchAuditLogs(keyword, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/user/{username}")
    @Operation(
            summary = "Get audit logs by username",
            description = "Retrieve all audit logs for a specific user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByUsername(
            @Parameter(description = "Username", required = true)
            @PathVariable String username,
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching audit logs for user: {}", username);
        Page<AuditLogResponse> auditLogs = auditService.getAuditLogsByUsername(username, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/action/{action}")
    @Operation(
            summary = "Get audit logs by action",
            description = "Retrieve all audit logs for a specific action type"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByAction(
            @Parameter(description = "Action (LOGIN, LOGOUT, CREATE, UPDATE, DELETE, VIEW, EXPORT, APPROVE, REJECT, SUBMIT)", required = true)
            @PathVariable String action,
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching audit logs by action: {}", action);
        Page<AuditLogResponse> auditLogs = auditService.getAuditLogsByAction(action, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/entity-type/{entityType}")
    @Operation(
            summary = "Get audit logs by entity type",
            description = "Retrieve all audit logs for a specific entity type"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByEntityType(
            @Parameter(description = "Entity type (User, Patient, Sample, Test, Report, etc.)", required = true)
            @PathVariable String entityType,
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching audit logs by entity type: {}", entityType);
        Page<AuditLogResponse> auditLogs = auditService.getAuditLogsByEntityType(entityType, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/entity/{entityType}/{entityUuid}")
    @Operation(
            summary = "Get audit logs by entity",
            description = "Retrieve all audit logs for a specific entity"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByEntity(
            @Parameter(description = "Entity type", required = true)
            @PathVariable String entityType,
            @Parameter(description = "Entity UUID", required = true)
            @PathVariable String entityUuid,
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching audit logs for entity: {} with UUID: {}", entityType, entityUuid);
        Page<AuditLogResponse> auditLogs = auditService.getAuditLogsByEntity(entityType, entityUuid, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/filter/timestamp")
    @Operation(
            summary = "Get audit logs by timestamp range",
            description = "Retrieve audit logs within a specific time range"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByTimestampRange(
            @Parameter(description = "Start date-time (ISO format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date-time (ISO format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching audit logs by timestamp range: {} to {}", startDate, endDate);
        Page<AuditLogResponse> auditLogs = auditService.getAuditLogsByTimestampRange(startDate, endDate, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/filter/success/{success}")
    @Operation(
            summary = "Get audit logs by success status",
            description = "Retrieve audit logs filtered by success/failure status"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsBySuccess(
            @Parameter(description = "Success status (true/false)", required = true)
            @PathVariable Boolean success,
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching audit logs by success status: {}", success);
        Page<AuditLogResponse> auditLogs = auditService.getAuditLogsBySuccess(success, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/failed")
    @Operation(
            summary = "Get failed audit logs",
            description = "Retrieve all failed audit log entries"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Failed audit logs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getFailedAuditLogs(
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching failed audit logs");
        Page<AuditLogResponse> auditLogs = auditService.getFailedAuditLogs(pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/login-attempts")
    @Operation(
            summary = "Get login attempt logs",
            description = "Retrieve all login attempt audit logs"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Login attempts retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<AuditLogResponse>> getLoginAttempts(
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching login attempt logs");
        Page<AuditLogResponse> auditLogs = auditService.getLoginAttempts(pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/failed-login-attempts")
    @Operation(
            summary = "Get failed login attempts",
            description = "Retrieve all failed login attempt audit logs"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Failed login attempts retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<AuditLogResponse>> getFailedLoginAttempts(
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching failed login attempt logs");
        Page<AuditLogResponse> auditLogs = auditService.getFailedLoginAttempts(pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/user/{username}/recent")
    @Operation(
            summary = "Get recent user activity",
            description = "Retrieve recent audit logs for a specific user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Recent activity retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<AuditLogResponse>> getRecentUserActivity(
            @Parameter(description = "Username", required = true)
            @PathVariable String username,
            @Parameter(description = "Number of hours to look back (default: 24)", required = false)
            @RequestParam(defaultValue = "24") Integer hours,
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching recent activity for user: {} (last {} hours)", username, hours);
        Page<AuditLogResponse> auditLogs = auditService.getRecentUserActivity(username, hours, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/suspicious-activity")
    @Operation(
            summary = "Get suspicious activity",
            description = "Retrieve audit logs flagged as suspicious (multiple failed attempts, unusual patterns)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Suspicious activity retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<AuditLogResponse>> getSuspiciousActivity(
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching suspicious activity logs");
        Page<AuditLogResponse> auditLogs = auditService.getSuspiciousActivity(pageable);
        return ResponseEntity.ok(auditLogs);
    }

    @GetMapping("/statistics")
    @Operation(
            summary = "Get audit log statistics",
            description = "Retrieve comprehensive audit log statistics"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> getAuditLogStatistics() {
        log.info("Fetching audit log statistics");
        Map<String, Object> statistics = auditService.getAuditLogStatistics();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/statistics/by-action")
    @Operation(
            summary = "Get audit statistics by action",
            description = "Retrieve audit log count grouped by action type"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Map<String, Long>> getAuditStatisticsByAction() {
        log.info("Fetching audit statistics by action");
        Map<String, Long> statistics = auditService.getAuditStatisticsByAction();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/statistics/by-entity-type")
    @Operation(
            summary = "Get audit statistics by entity type",
            description = "Retrieve audit log count grouped by entity type"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Map<String, Long>> getAuditStatisticsByEntityType() {
        log.info("Fetching audit statistics by entity type");
        Map<String, Long> statistics = auditService.getAuditStatisticsByEntityType();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/statistics/by-user")
    @Operation(
            summary = "Get audit statistics by user",
            description = "Retrieve audit log count grouped by user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Long>> getAuditStatisticsByUser(
            @Parameter(description = "Limit results to top N users (default: 10)")
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        log.info("Fetching audit statistics by user (top {})", limit);
        Map<String, Long> statistics = auditService.getAuditStatisticsByUser(limit);
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/export")
    @Operation(
            summary = "Export audit logs",
            description = "Export audit logs to CSV format"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs exported successfully",
                    content = @Content(mediaType = "text/csv")
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<String> exportAuditLogs(
            @Parameter(description = "Start date-time (ISO format)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date-time (ISO format)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @Parameter(description = "Username filter")
            @RequestParam(required = false) String username,
            @Parameter(description = "Action filter")
            @RequestParam(required = false) String action,
            @Parameter(description = "Entity type filter")
            @RequestParam(required = false) String entityType
    ) {
        log.info("Exporting audit logs with filters - startDate: {}, endDate: {}, username: {}, action: {}, entityType: {}",
                startDate, endDate, username, action, entityType);
        String csv = auditService.exportAuditLogs(startDate, endDate, username, action, entityType);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"audit_logs_" +
                        LocalDateTime.now().toString().replace(":", "-") + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
