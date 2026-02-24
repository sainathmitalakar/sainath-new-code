package com.enterprise.lims.service;

import com.enterprise.lims.dto.request.LoginRequest;
import com.enterprise.lims.dto.request.RegisterRequest;
import com.enterprise.lims.dto.response.AuthResponse;

/**
 * Service interface for Authentication operations
 * Handles all business logic related to user authentication and authorization
 */
public interface AuthService {

    /**
     * Authenticate user and generate JWT token
     *
     * @param request the login request
     * @return authentication response with JWT token
     */
    AuthResponse login(LoginRequest request);

    /**
     * Register a new user
     *
     * @param request the registration request
     * @return authentication response with JWT token
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Refresh JWT token
     *
     * @param token the current JWT token
     * @return new authentication response with refreshed JWT token
     */
    AuthResponse refreshToken(String token);

    /**
     * Logout user (invalidate token)
     *
     * @param token the JWT token to invalidate
     */
    void logout(String token);

    /**
     * Validate JWT token
     *
     * @param token the JWT token to validate
     * @return true if valid, false otherwise
     */
    boolean validateToken(String token);

    /**
     * Get username from JWT token
     *
     * @param token the JWT token
     * @return the username
     */
    String getUsernameFromToken(String token);

    /**
     * Change user password
     *
     * @param username the username
     * @param oldPassword the old password
     * @param newPassword the new password
     */
    void changePassword(String username, String oldPassword, String newPassword);

    /**
     * Request password reset
     *
     * @param email the user's email
     */
    void requestPasswordReset(String email);

    /**
     * Reset password with token
     *
     * @param token the reset token
     * @param newPassword the new password
     */
    void resetPassword(String token, String newPassword);

    /**
     * Unlock user account
     *
     * @param username the username
     */
    void unlockAccount(String username);
}
