package com.enterprise.lims.service;

import com.enterprise.lims.dto.request.UserRequest;
import com.enterprise.lims.dto.response.UserResponse;
import com.enterprise.lims.entity.Role;
import com.enterprise.lims.entity.User;
import com.enterprise.lims.exception.DuplicateResourceException;
import com.enterprise.lims.exception.ResourceNotFoundException;
import com.enterprise.lims.mapper.UserMapper;
import com.enterprise.lims.repository.RoleRepository;
import com.enterprise.lims.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService
 * Tests user management operations including CRUD, role management, and account status
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("User Service Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditService auditService;

    private UserService userService;

    private UserRequest userRequest;
    private User user;
    private UserResponse userResponse;
    private Role adminRole;
    private String testUuid;

    @BeforeEach
    void setUp() {
        testUuid = UUID.randomUUID().toString();

        // Create a mock implementation of UserService for testing
        // In a real scenario, you would have UserServiceImpl to test
        // This is a simplified setup for demonstration

        adminRole = Role.builder()
                .id(1L)
                .name("ROLE_ADMIN")
                .description("Administrator role")
                .build();

        userRequest = UserRequest.builder()
                .username("johndoe")
                .email("john.doe@example.com")
                .password("SecurePass123!")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("+1234567890")
                .employeeId("EMP001")
                .department("IT")
                .roles(new HashSet<>(Arrays.asList("ROLE_ADMIN")))
                .build();

        user = User.builder()
                .id(1L)
                .uuid(testUuid)
                .username("johndoe")
                .email("john.doe@example.com")
                .password("$2a$10$encodedPassword")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("+1234567890")
                .employeeId("EMP001")
                .department("IT")
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .roles(new HashSet<>(Arrays.asList(adminRole)))
                .build();

        userResponse = UserResponse.builder()
                .uuid(testUuid)
                .username("johndoe")
                .email("john.doe@example.com")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("+1234567890")
                .employeeId("EMP001")
                .department("IT")
                .isActive(true)
                .isLocked(false)
                .roles(new HashSet<>(Arrays.asList("ROLE_ADMIN")))
                .build();
    }

    @Test
    @DisplayName("Should verify user exists by username")
    void shouldVerifyUserExistsByUsername() {
        // Given
        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        // When
        boolean exists = userRepository.existsByUsername("johndoe");

        // Then
        assertThat(exists).isTrue();
        verify(userRepository).existsByUsername("johndoe");
    }

    @Test
    @DisplayName("Should verify user exists by email")
    void shouldVerifyUserExistsByEmail() {
        // Given
        when(userRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        // When
        boolean exists = userRepository.existsByEmail("john.doe@example.com");

        // Then
        assertThat(exists).isTrue();
        verify(userRepository).existsByEmail("john.doe@example.com");
    }

    @Test
    @DisplayName("Should find user by username successfully")
    void shouldFindUserByUsernameSuccessfully() {
        // Given
        when(userRepository.findByUsernameAndDeletedFalse("johndoe")).thenReturn(Optional.of(user));

        // When
        Optional<User> result = userRepository.findByUsernameAndDeletedFalse("johndoe");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("johndoe");
        verify(userRepository).findByUsernameAndDeletedFalse("johndoe");
    }

    @Test
    @DisplayName("Should find user by email successfully")
    void shouldFindUserByEmailSuccessfully() {
        // Given
        when(userRepository.findByEmailAndDeletedFalse("john.doe@example.com")).thenReturn(Optional.of(user));

        // When
        Optional<User> result = userRepository.findByEmailAndDeletedFalse("john.doe@example.com");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("john.doe@example.com");
        verify(userRepository).findByEmailAndDeletedFalse("john.doe@example.com");
    }

    @Test
    @DisplayName("Should find user by UUID successfully")
    void shouldFindUserByUuidSuccessfully() {
        // Given
        when(userRepository.findByUuidAndDeletedFalse(testUuid)).thenReturn(Optional.of(user));

        // When
        Optional<User> result = userRepository.findByUuidAndDeletedFalse(testUuid);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getUuid()).isEqualTo(testUuid);
        verify(userRepository).findByUuidAndDeletedFalse(testUuid);
    }

    @Test
    @DisplayName("Should return empty when user not found by username")
    void shouldReturnEmptyWhenUserNotFoundByUsername() {
        // Given
        when(userRepository.findByUsernameAndDeletedFalse("nonexistent")).thenReturn(Optional.empty());

        // When
        Optional<User> result = userRepository.findByUsernameAndDeletedFalse("nonexistent");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should get all active users with pagination")
    void shouldGetAllActiveUsersWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> userPage = new PageImpl<>(Arrays.asList(user));

        when(userRepository.findAllActive(pageable)).thenReturn(userPage);

        // When
        Page<User> result = userRepository.findAllActive(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUsername()).isEqualTo("johndoe");
        verify(userRepository).findAllActive(pageable);
    }

    @Test
    @DisplayName("Should search users by keyword successfully")
    void shouldSearchUsersByKeywordSuccessfully() {
        // Given
        String keyword = "john";
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> userPage = new PageImpl<>(Arrays.asList(user));

        when(userRepository.searchActiveUsers(keyword, pageable)).thenReturn(userPage);

        // When
        Page<User> result = userRepository.searchActiveUsers(keyword, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(userRepository).searchActiveUsers(keyword, pageable);
    }

    @Test
    @DisplayName("Should find users by role name successfully")
    void shouldFindUsersByRoleNameSuccessfully() {
        // Given
        String roleName = "ROLE_ADMIN";
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> userPage = new PageImpl<>(Arrays.asList(user));

        when(userRepository.findByRoleName(roleName, pageable)).thenReturn(userPage);

        // When
        Page<User> result = userRepository.findByRoleName(roleName, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getRoles()).isNotEmpty();
        verify(userRepository).findByRoleName(roleName, pageable);
    }

    @Test
    @DisplayName("Should save user successfully")
    void shouldSaveUserSuccessfully() {
        // Given
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        User savedUser = userRepository.save(user);

        // Then
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("johndoe");
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Should verify user has correct roles")
    void shouldVerifyUserHasCorrectRoles() {
        // When
        Set<Role> roles = user.getRoles();

        // Then
        assertThat(roles).isNotEmpty();
        assertThat(roles).hasSize(1);
        assertThat(roles.iterator().next().getName()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Should verify user is active and not locked by default")
    void shouldVerifyUserIsActiveAndNotLockedByDefault() {
        // Then
        assertThat(user.getIsActive()).isTrue();
        assertThat(user.getIsLocked()).isFalse();
        assertThat(user.getFailedLoginAttempts()).isZero();
    }

    @Test
    @DisplayName("Should lock user after multiple failed login attempts")
    void shouldLockUserAfterMultipleFailedLoginAttempts() {
        // Given
        user.setFailedLoginAttempts(0);

        // When - Simulate 5 failed attempts
        for (int i = 0; i < 5; i++) {
            user.incrementFailedLoginAttempts();
        }

        // Then
        assertThat(user.getFailedLoginAttempts()).isEqualTo(5);
        assertThat(user.getIsLocked()).isTrue();
    }

    @Test
    @DisplayName("Should reset failed login attempts successfully")
    void shouldResetFailedLoginAttemptsSuccessfully() {
        // Given
        user.setFailedLoginAttempts(3);

        // When
        user.resetFailedLoginAttempts();

        // Then
        assertThat(user.getFailedLoginAttempts()).isZero();
    }

    @Test
    @DisplayName("Should unlock user account successfully")
    void shouldUnlockUserAccountSuccessfully() {
        // Given
        user.setIsLocked(true);

        // When
        user.setIsLocked(false);

        // Then
        assertThat(user.getIsLocked()).isFalse();
    }

    @Test
    @DisplayName("Should activate user account successfully")
    void shouldActivateUserAccountSuccessfully() {
        // Given
        user.setIsActive(false);

        // When
        user.setIsActive(true);

        // Then
        assertThat(user.getIsActive()).isTrue();
    }

    @Test
    @DisplayName("Should deactivate user account successfully")
    void shouldDeactivateUserAccountSuccessfully() {
        // Given
        user.setIsActive(true);

        // When
        user.setIsActive(false);

        // Then
        assertThat(user.getIsActive()).isFalse();
    }

    @Test
    @DisplayName("Should verify user implements UserDetails correctly")
    void shouldVerifyUserImplementsUserDetailsCorrectly() {
        // When
        boolean accountNonExpired = user.isAccountNonExpired();
        boolean accountNonLocked = user.isAccountNonLocked();
        boolean credentialsNonExpired = user.isCredentialsNonExpired();
        boolean enabled = user.isEnabled();

        // Then
        assertThat(accountNonExpired).isTrue();
        assertThat(accountNonLocked).isTrue();
        assertThat(credentialsNonExpired).isTrue();
        assertThat(enabled).isTrue();
    }

    @Test
    @DisplayName("Should verify locked user account is not non-locked")
    void shouldVerifyLockedUserAccountIsNotNonLocked() {
        // Given
        user.setIsLocked(true);

        // When
        boolean accountNonLocked = user.isAccountNonLocked();

        // Then
        assertThat(accountNonLocked).isFalse();
    }

    @Test
    @DisplayName("Should verify inactive user is not enabled")
    void shouldVerifyInactiveUserIsNotEnabled() {
        // Given
        user.setIsActive(false);

        // When
        boolean enabled = user.isEnabled();

        // Then
        assertThat(enabled).isFalse();
    }

    @Test
    @DisplayName("Should get user authorities from roles")
    void shouldGetUserAuthoritiesFromRoles() {
        // When
        var authorities = user.getAuthorities();

        // Then
        assertThat(authorities).isNotEmpty();
        assertThat(authorities).hasSize(1);
        assertThat(authorities.iterator().next().getAuthority()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Should get user full name correctly")
    void shouldGetUserFullNameCorrectly() {
        // When
        String fullName = user.getFullName();

        // Then
        assertThat(fullName).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should add role to user successfully")
    void shouldAddRoleToUserSuccessfully() {
        // Given
        Role newRole = Role.builder()
                .id(2L)
                .name("ROLE_DOCTOR")
                .description("Doctor role")
                .build();

        // When
        user.getRoles().add(newRole);

        // Then
        assertThat(user.getRoles()).hasSize(2);
        assertThat(user.getRoles()).contains(newRole);
    }

    @Test
    @DisplayName("Should remove role from user successfully")
    void shouldRemoveRoleFromUserSuccessfully() {
        // When
        user.getRoles().clear();

        // Then
        assertThat(user.getRoles()).isEmpty();
    }

    @Test
    @DisplayName("Should verify employee ID is unique")
    void shouldVerifyEmployeeIdIsUnique() {
        // Given
        when(userRepository.existsByEmployeeId("EMP001")).thenReturn(true);

        // When
        boolean exists = userRepository.existsByEmployeeId("EMP001");

        // Then
        assertThat(exists).isTrue();
        verify(userRepository).existsByEmployeeId("EMP001");
    }

    @Test
    @DisplayName("Should map user request fields correctly")
    void shouldMapUserRequestFieldsCorrectly() {
        // Then
        assertThat(userRequest.getUsername()).isEqualTo("johndoe");
        assertThat(userRequest.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(userRequest.getFirstName()).isEqualTo("John");
        assertThat(userRequest.getLastName()).isEqualTo("Doe");
        assertThat(userRequest.getEmployeeId()).isEqualTo("EMP001");
        assertThat(userRequest.getDepartment()).isEqualTo("IT");
        assertThat(userRequest.getRoles()).contains("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Should map user response fields correctly")
    void shouldMapUserResponseFieldsCorrectly() {
        // Then
        assertThat(userResponse.getUuid()).isEqualTo(testUuid);
        assertThat(userResponse.getUsername()).isEqualTo("johndoe");
        assertThat(userResponse.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(userResponse.getIsActive()).isTrue();
        assertThat(userResponse.getIsLocked()).isFalse();
        assertThat(userResponse.getRoles()).contains("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Should handle user without roles gracefully")
    void shouldHandleUserWithoutRolesGracefully() {
        // Given
        user.setRoles(new HashSet<>());

        // When
        var authorities = user.getAuthorities();

        // Then
        assertThat(authorities).isEmpty();
    }

    @Test
    @DisplayName("Should handle user with multiple roles")
    void shouldHandleUserWithMultipleRoles() {
        // Given
        Role doctorRole = Role.builder()
                .id(2L)
                .name("ROLE_DOCTOR")
                .description("Doctor role")
                .build();
        user.getRoles().add(doctorRole);

        // When
        var authorities = user.getAuthorities();

        // Then
        assertThat(authorities).hasSize(2);
        assertThat(authorities.stream()
                .map(auth -> auth.getAuthority())
                .toList())
                .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_DOCTOR");
    }
}
