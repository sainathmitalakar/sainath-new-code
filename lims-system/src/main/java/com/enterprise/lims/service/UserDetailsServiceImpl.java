package com.enterprise.lims.service;

import com.enterprise.lims.entity.User;
import com.enterprise.lims.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of Spring Security UserDetailsService for user authentication
 * Loads user details from the database for authentication and authorization
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private final AuditService auditService;

    /**
     * Loads user by username for authentication
     *
     * @param username the username to search for
     * @return UserDetails object containing user information and authorities
     * @throws UsernameNotFoundException if user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Attempting to load user by username: {}", username);

        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> {
                log.warn("User not found with username: {}", username);
                auditService.logFailedLogin(username, "User not found");
                return new UsernameNotFoundException("User not found with username: " + username);
            });

        // Check if account is active
        if (!user.getIsActive()) {
            log.warn("Attempt to login with inactive account: {}", username);
            auditService.logFailedLogin(username, "Account is inactive");
            throw new UsernameNotFoundException("Account is inactive: " + username);
        }

        // Check if account is locked
        if (user.getIsLocked()) {
            log.warn("Attempt to login with locked account: {}", username);
            auditService.logFailedLogin(username, "Account is locked");
            throw new UsernameNotFoundException("Account is locked: " + username);
        }

        log.info("Successfully loaded user: {}", username);
        return user;
    }

    /**
     * Loads user by email for authentication
     *
     * @param email the email to search for
     * @return UserDetails object containing user information and authorities
     * @throws UsernameNotFoundException if user is not found
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        log.debug("Attempting to load user by email: {}", email);

        User user = userRepository.findByEmailAndDeletedFalse(email)
            .orElseThrow(() -> {
                log.warn("User not found with email: {}", email);
                auditService.logFailedLogin(email, "User not found");
                return new UsernameNotFoundException("User not found with email: " + email);
            });

        // Check if account is active
        if (!user.getIsActive()) {
            log.warn("Attempt to login with inactive account: {}", email);
            auditService.logFailedLogin(email, "Account is inactive");
            throw new UsernameNotFoundException("Account is inactive: " + email);
        }

        // Check if account is locked
        if (user.getIsLocked()) {
            log.warn("Attempt to login with locked account: {}", email);
            auditService.logFailedLogin(email, "Account is locked");
            throw new UsernameNotFoundException("Account is locked: " + email);
        }

        log.info("Successfully loaded user by email: {}", email);
        return user;
    }

    /**
     * Records successful login attempt
     *
     * @param username the username that successfully logged in
     */
    @Transactional
    public void recordSuccessfulLogin(String username) {
        log.debug("Recording successful login for: {}", username);

        userRepository.findByUsernameAndDeletedFalse(username)
            .ifPresent(user -> {
                user.resetFailedLoginAttempts();
                userRepository.save(user);
                auditService.logSuccessfulLogin(username);
                log.info("Successful login recorded for: {}", username);
            });
    }

    /**
     * Records failed login attempt and locks account if threshold is exceeded
     *
     * @param username the username that failed to login
     */
    @Transactional
    public void recordFailedLogin(String username) {
        log.debug("Recording failed login for: {}", username);

        userRepository.findByUsernameAndDeletedFalse(username)
            .ifPresent(user -> {
                user.incrementFailedLoginAttempts();
                userRepository.save(user);
                auditService.logFailedLogin(username, "Invalid credentials");

                if (user.getIsLocked()) {
                    log.warn("Account locked due to multiple failed login attempts: {}", username);
                    auditService.logAccountLocked(username);
                }
            });
    }

    /**
     * Unlocks a user account
     *
     * @param username the username to unlock
     */
    @Transactional
    public void unlockAccount(String username) {
        log.debug("Unlocking account: {}", username);

        userRepository.findByUsernameAndDeletedFalse(username)
            .ifPresent(user -> {
                user.setIsLocked(false);
                user.resetFailedLoginAttempts();
                userRepository.save(user);
                auditService.logAccountUnlocked(username);
                log.info("Account unlocked: {}", username);
            });
    }
}
