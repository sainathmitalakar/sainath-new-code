package com.enterprise.lims.service;

import com.enterprise.lims.dto.request.UserRequest;
import com.enterprise.lims.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for User operations
 * Handles all business logic related to user management
 */
public interface UserService {

    /**
     * Create a new user
     *
     * @param request the user creation request
     * @return the created user response
     */
    UserResponse createUser(UserRequest request);

    /**
     * Update an existing user
     *
     * @param uuid the user UUID
     * @param request the user update request
     * @return the updated user response
     */
    UserResponse updateUser(String uuid, UserRequest request);

    /**
     * Get user by UUID
     *
     * @param uuid the user UUID
     * @return the user response
     */
    UserResponse getUserByUuid(String uuid);

    /**
     * Get user by username
     *
     * @param username the username
     * @return the user response
     */
    UserResponse getUserByUsername(String username);

    /**
     * Get user by email
     *
     * @param email the email
     * @return the user response
     */
    UserResponse getUserByEmail(String email);

    /**
     * Get all active users with pagination
     *
     * @param pageable pagination information
     * @return page of user responses
     */
    Page<UserResponse> getAllUsers(Pageable pageable);

    /**
     * Search users by keyword
     *
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return page of matching user responses
     */
    Page<UserResponse> searchUsers(String keyword, Pageable pageable);

    /**
     * Get users by role
     *
     * @param roleName the role name
     * @param pageable pagination information
     * @return page of user responses
     */
    Page<UserResponse> getUsersByRole(String roleName, Pageable pageable);

    /**
     * Get users by department
     *
     * @param department the department
     * @param pageable pagination information
     * @return page of user responses
     */
    Page<UserResponse> getUsersByDepartment(String department, Pageable pageable);

    /**
     * Soft delete a user
     *
     * @param uuid the user UUID
     */
    void deleteUser(String uuid);

    /**
     * Activate a user
     *
     * @param uuid the user UUID
     * @return the updated user response
     */
    UserResponse activateUser(String uuid);

    /**
     * Deactivate a user
     *
     * @param uuid the user UUID
     * @return the updated user response
     */
    UserResponse deactivateUser(String uuid);

    /**
     * Lock user account
     *
     * @param uuid the user UUID
     * @return the updated user response
     */
    UserResponse lockUser(String uuid);

    /**
     * Unlock user account
     *
     * @param uuid the user UUID
     * @return the updated user response
     */
    UserResponse unlockUser(String uuid);

    /**
     * Add role to user
     *
     * @param uuid the user UUID
     * @param roleName the role name
     * @return the updated user response
     */
    UserResponse addRoleToUser(String uuid, String roleName);

    /**
     * Remove role from user
     *
     * @param uuid the user UUID
     * @param roleName the role name
     * @return the updated user response
     */
    UserResponse removeRoleFromUser(String uuid, String roleName);

    /**
     * Check if username exists
     *
     * @param username the username
     * @return true if exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     *
     * @param email the email
     * @return true if exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Get user statistics
     *
     * @return map of statistics
     */
    java.util.Map<String, Object> getUserStatistics();

    /**
     * Get active users count
     *
     * @return count of active users
     */
    Long getActiveUsersCount();

    /**
     * Get locked users
     *
     * @param pageable pagination information
     * @return page of locked user responses
     */
    Page<UserResponse> getLockedUsers(Pageable pageable);
}
