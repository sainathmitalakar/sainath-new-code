package com.enterprise.lims.controller;

import com.enterprise.lims.dto.request.UserRequest;
import com.enterprise.lims.dto.response.UserResponse;
import com.enterprise.lims.service.UserService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for user management operations
 * Handles CRUD operations, role management, and user status changes
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "User CRUD and Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(
            summary = "Create new user",
            description = "Create a new user with specified roles and permissions (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "User created successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or user already exists",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserRequest request
    ) {
        log.info("Creating new user: {}", request.getUsername());
        UserResponse response = userService.createUser(request);
        log.info("User created successfully with UUID: {}", response.getUuid());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{uuid}")
    @Operation(
            summary = "Update user",
            description = "Update existing user information (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User updated successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid,
            @Valid @RequestBody UserRequest request
    ) {
        log.info("Updating user: {}", uuid);
        UserResponse response = userService.updateUser(uuid, request);
        log.info("User updated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{uuid}")
    @Operation(
            summary = "Get user by UUID",
            description = "Retrieve user details by UUID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User found",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<UserResponse> getUserByUuid(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Fetching user by UUID: {}", uuid);
        UserResponse response = userService.getUserByUuid(uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/username/{username}")
    @Operation(
            summary = "Get user by username",
            description = "Retrieve user details by username"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User found",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<UserResponse> getUserByUsername(
            @Parameter(description = "Username", required = true)
            @PathVariable String username
    ) {
        log.info("Fetching user by username: {}", username);
        UserResponse response = userService.getUserByUsername(username);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/email/{email}")
    @Operation(
            summary = "Get user by email",
            description = "Retrieve user details by email address"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User found",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<UserResponse> getUserByEmail(
            @Parameter(description = "Email address", required = true)
            @PathVariable String email
    ) {
        log.info("Fetching user by email: {}", email);
        UserResponse response = userService.getUserByEmail(email);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all users",
            description = "Retrieve all users with pagination and sorting"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching all users with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<UserResponse> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search users",
            description = "Search users by keyword (username, email, name) with pagination"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam String keyword,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Searching users with keyword: {}", keyword);
        Page<UserResponse> users = userService.searchUsers(keyword, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/role/{roleName}")
    @Operation(
            summary = "Get users by role",
            description = "Retrieve all users with a specific role"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<UserResponse>> getUsersByRole(
            @Parameter(description = "Role name", required = true)
            @PathVariable String roleName,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching users by role: {}", roleName);
        Page<UserResponse> users = userService.getUsersByRole(roleName, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/department/{department}")
    @Operation(
            summary = "Get users by department",
            description = "Retrieve all users in a specific department"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<UserResponse>> getUsersByDepartment(
            @Parameter(description = "Department name", required = true)
            @PathVariable String department,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching users by department: {}", department);
        Page<UserResponse> users = userService.getUsersByDepartment(department, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/locked")
    @Operation(
            summary = "Get locked users",
            description = "Retrieve all locked user accounts"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Locked users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<UserResponse>> getLockedUsers(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching locked users");
        Page<UserResponse> users = userService.getLockedUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/{uuid}")
    @Operation(
            summary = "Delete user",
            description = "Soft delete a user (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "User deleted successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Deleting user: {}", uuid);
        userService.deleteUser(uuid);
        log.info("User deleted successfully: {}", uuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}/activate")
    @Operation(
            summary = "Activate user",
            description = "Activate a deactivated user account (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User activated successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> activateUser(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Activating user: {}", uuid);
        UserResponse response = userService.activateUser(uuid);
        log.info("User activated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/deactivate")
    @Operation(
            summary = "Deactivate user",
            description = "Deactivate an active user account (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User deactivated successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> deactivateUser(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Deactivating user: {}", uuid);
        UserResponse response = userService.deactivateUser(uuid);
        log.info("User deactivated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/lock")
    @Operation(
            summary = "Lock user account",
            description = "Lock a user account (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User locked successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> lockUser(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Locking user: {}", uuid);
        UserResponse response = userService.lockUser(uuid);
        log.info("User locked successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/unlock")
    @Operation(
            summary = "Unlock user account",
            description = "Unlock a locked user account (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User unlocked successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> unlockUser(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Unlocking user: {}", uuid);
        UserResponse response = userService.unlockUser(uuid);
        log.info("User unlocked successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{uuid}/roles/{roleName}")
    @Operation(
            summary = "Add role to user",
            description = "Assign a role to a user (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Role added successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User or role not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> addRoleToUser(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "Role name", required = true)
            @PathVariable String roleName
    ) {
        log.info("Adding role {} to user: {}", roleName, uuid);
        UserResponse response = userService.addRoleToUser(uuid, roleName);
        log.info("Role added successfully to user: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{uuid}/roles/{roleName}")
    @Operation(
            summary = "Remove role from user",
            description = "Remove a role from a user (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Role removed successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User or role not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> removeRoleFromUser(
            @Parameter(description = "User UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "Role name", required = true)
            @PathVariable String roleName
    ) {
        log.info("Removing role {} from user: {}", roleName, uuid);
        UserResponse response = userService.removeRoleFromUser(uuid, roleName);
        log.info("Role removed successfully from user: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/username/{username}")
    @Operation(
            summary = "Check username availability",
            description = "Check if a username already exists"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Availability check completed",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Boolean>> checkUsernameExists(
            @Parameter(description = "Username to check", required = true)
            @PathVariable String username
    ) {
        boolean exists = userService.existsByUsername(username);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        response.put("available", !exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/email/{email}")
    @Operation(
            summary = "Check email availability",
            description = "Check if an email already exists"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Availability check completed",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Boolean>> checkEmailExists(
            @Parameter(description = "Email to check", required = true)
            @PathVariable String email
    ) {
        boolean exists = userService.existsByEmail(email);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        response.put("available", !exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @Operation(
            summary = "Get user statistics",
            description = "Retrieve comprehensive user statistics (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserStatistics() {
        log.info("Fetching user statistics");
        Map<String, Object> statistics = userService.getUserStatistics();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/count/active")
    @Operation(
            summary = "Get active users count",
            description = "Get the count of active users"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Count retrieved successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Map<String, Long>> getActiveUsersCount() {
        Long count = userService.getActiveUsersCount();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
}
