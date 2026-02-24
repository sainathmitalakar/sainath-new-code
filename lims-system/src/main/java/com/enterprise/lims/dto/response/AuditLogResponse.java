package com.enterprise.lims.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for audit log responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {

    private Long id;
    private String uuid;
    private String username;
    private String action;
    private String entityType;
    private Long entityId;
    private String entityUuid;
    private String description;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime timestamp;
    private String oldValue;
    private String newValue;
    private Boolean success;
    private String errorMessage;
}
