package com.enterprise.lims.controller;

import com.enterprise.lims.dto.request.LoginRequest;
import com.enterprise.lims.dto.request.RegisterRequest;
import com.enterprise.lims.dto.response.AuthResponse;
import com.enterprise.lims.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for authentication and authorization operations
 * Handles login, registration, token management, and password operations
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication and Authorization Management APIs")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(
            summary = "User login",
            description = "Authenticate user credentials and generate JWT access token"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully authenticated",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid credentials or account locked",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request format",
                    content = @Content
            )
    })
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        log.info("Login attempt for user: {}", request.getUsername());
        AuthResponse response = authService.login(request);
        log.info("User {} logged in successfully", request.getUsername());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    @Operation(
            summary = "User registration",
            description = "Register a new user account with specified roles"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "User registered successfully",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or user already exists",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions to register user",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        log.info("Registration attempt for username: {}", request.getUsername());
        AuthResponse response = authService.register(request);
        log.info("User {} registered successfully", request.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh JWT token",
            description = "Generate a new JWT token using the current valid token"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Token refreshed successfully",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid or expired token",
                    content = @Content
            )
    })
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<AuthResponse> refreshToken(
            @Parameter(description = "Current JWT token", required = true)
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        String token = extractToken(authorizationHeader);
        log.info("Token refresh request");
        AuthResponse response = authService.refreshToken(token);
        log.info("Token refreshed successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @Operation(
            summary = "User logout",
            description = "Invalidate the current JWT token and log out the user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Logged out successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid token",
                    content = @Content
            )
    })
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<Map<String, String>> logout(
            @Parameter(description = "JWT token to invalidate", required = true)
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        String token = extractToken(authorizationHeader);
        String username = authService.getUsernameFromToken(token);
        log.info("Logout request for user: {}", username);
        authService.logout(token);
        log.info("User {} logged out successfully", username);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/validate")
    @Operation(
            summary = "Validate JWT token",
            description = "Check if the provided JWT token is valid"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Token validation result",
                    content = @Content
            )
    })
    public ResponseEntity<Map<String, Object>> validateToken(
            @Parameter(description = "JWT token to validate", required = true)
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        String token = extractToken(authorizationHeader);
        boolean isValid = authService.validateToken(token);

        Map<String, Object> response = new HashMap<>();
        response.put("valid", isValid);
        if (isValid) {
            response.put("username", authService.getUsernameFromToken(token));
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-password")
    @Operation(
            summary = "Change password",
            description = "Change the password for the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Password changed successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid old password or password requirements not met",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized",
                    content = @Content
            )
    })
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<Map<String, String>> changePassword(
            @Parameter(description = "JWT token", required = true)
            @RequestHeader("Authorization") String authorizationHeader,
            @Parameter(description = "Change password request", required = true)
            @RequestBody @Valid ChangePasswordRequest request
    ) {
        String token = extractToken(authorizationHeader);
        String username = authService.getUsernameFromToken(token);

        log.info("Password change request for user: {}", username);
        authService.changePassword(username, request.getOldPassword(), request.getNewPassword());
        log.info("Password changed successfully for user: {}", username);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password changed successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    @Operation(
            summary = "Request password reset",
            description = "Send password reset link to user's email"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Password reset email sent",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Parameter(description = "User's email address", required = true)
            @RequestParam @Valid @Email String email
    ) {
        log.info("Password reset request for email: {}", email);
        authService.requestPasswordReset(email);
        log.info("Password reset email sent to: {}", email);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password reset link sent to your email");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    @Operation(
            summary = "Reset password",
            description = "Reset password using the reset token sent to email"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Password reset successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid or expired reset token",
                    content = @Content
            )
    })
    public ResponseEntity<Map<String, String>> resetPassword(
            @Parameter(description = "Reset password request", required = true)
            @RequestBody @Valid ResetPasswordRequest request
    ) {
        log.info("Password reset with token");
        authService.resetPassword(request.getToken(), request.getNewPassword());
        log.info("Password reset successfully");

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password reset successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/unlock-account/{username}")
    @Operation(
            summary = "Unlock user account",
            description = "Unlock a locked user account (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Account unlocked successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<Map<String, String>> unlockAccount(
            @Parameter(description = "Username to unlock", required = true)
            @PathVariable String username
    ) {
        log.info("Account unlock request for user: {}", username);
        authService.unlockAccount(username);
        log.info("Account unlocked for user: {}", username);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Account unlocked successfully");
        return ResponseEntity.ok(response);
    }

    /**
     * Extract JWT token from Authorization header
     */
    private String extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        throw new IllegalArgumentException("Invalid Authorization header format");
    }

    /**
     * Inner class for change password request
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class ChangePasswordRequest {
        @NotBlank(message = "Old password is required")
        private String oldPassword;

        @NotBlank(message = "New password is required")
        @jakarta.validation.constraints.Size(min = 8, message = "Password must be at least 8 characters")
        private String newPassword;
    }

    /**
     * Inner class for reset password request
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class ResetPasswordRequest {
        @NotBlank(message = "Reset token is required")
        private String token;

        @NotBlank(message = "New password is required")
        @jakarta.validation.constraints.Size(min = 8, message = "Password must be at least 8 characters")
        private String newPassword;
    }
}
