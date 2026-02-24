package com.enterprise.lims.repository;

import com.enterprise.lims.entity.Role;
import com.enterprise.lims.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for UserRepository
 * Tests repository queries and database interactions for user management
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("User Repository Tests")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private User user1;
    private User user2;
    private Role adminRole;
    private Role doctorRole;

    @BeforeEach
    void setUp() {
        // Create roles
        adminRole = Role.builder()
                .uuid(UUID.randomUUID().toString())
                .name("ROLE_ADMIN")
                .description("Administrator role")
                .deleted(false)
                .build();

        doctorRole = Role.builder()
                .uuid(UUID.randomUUID().toString())
                .name("ROLE_DOCTOR")
                .description("Doctor role")
                .deleted(false)
                .build();

        entityManager.persist(adminRole);
        entityManager.persist(doctorRole);

        // Create users
        user1 = User.builder()
                .uuid(UUID.randomUUID().toString())
                .username("johndoe")
                .email("john.doe@example.com")
                .password("$2a$10$encodedPassword1")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("+1234567890")
                .employeeId("EMP001")
                .department("IT")
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .deleted(false)
                .roles(new HashSet<>())
                .build();
        user1.getRoles().add(adminRole);

        user2 = User.builder()
                .uuid(UUID.randomUUID().toString())
                .username("janedoe")
                .email("jane.doe@example.com")
                .password("$2a$10$encodedPassword2")
                .firstName("Jane")
                .lastName("Doe")
                .phoneNumber("+1987654321")
                .employeeId("EMP002")
                .department("Laboratory")
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .deleted(false)
                .roles(new HashSet<>())
                .build();
        user2.getRoles().add(doctorRole);
    }

    @Test
    @DisplayName("Should save user successfully")
    void shouldSaveUserSuccessfully() {
        // When
        User savedUser = userRepository.save(user1);

        // Then
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("johndoe");
        assertThat(savedUser.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    @DisplayName("Should find user by username")
    void shouldFindUserByUsername() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByUsername("johndoe");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("johndoe");
        assertThat(found.get().getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    @DisplayName("Should find user by email")
    void shouldFindUserByEmail() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByEmail("john.doe@example.com");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("john.doe@example.com");
        assertThat(found.get().getUsername()).isEqualTo("johndoe");
    }

    @Test
    @DisplayName("Should find user by UUID")
    void shouldFindUserByUuid() {
        // Given
        User savedUser = entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByUuid(savedUser.getUuid());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getUuid()).isEqualTo(savedUser.getUuid());
    }

    @Test
    @DisplayName("Should find user by username and not deleted")
    void shouldFindUserByUsernameAndNotDeleted() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByUsernameAndDeletedFalse("johndoe");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getDeleted()).isFalse();
    }

    @Test
    @DisplayName("Should not find deleted user by username")
    void shouldNotFindDeletedUserByUsername() {
        // Given
        user1.setDeleted(true);
        entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByUsernameAndDeletedFalse("johndoe");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should find user by email and not deleted")
    void shouldFindUserByEmailAndNotDeleted() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByEmailAndDeletedFalse("john.doe@example.com");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getDeleted()).isFalse();
    }

    @Test
    @DisplayName("Should find user by UUID and not deleted")
    void shouldFindUserByUuidAndNotDeleted() {
        // Given
        User savedUser = entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByUuidAndDeletedFalse(savedUser.getUuid());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getDeleted()).isFalse();
    }

    @Test
    @DisplayName("Should check if user exists by username")
    void shouldCheckIfUserExistsByUsername() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        boolean exists = userRepository.existsByUsername("johndoe");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when user does not exist by username")
    void shouldReturnFalseWhenUserDoesNotExistByUsername() {
        // When
        boolean exists = userRepository.existsByUsername("nonexistent");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should check if user exists by email")
    void shouldCheckIfUserExistsByEmail() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        boolean exists = userRepository.existsByEmail("john.doe@example.com");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should check if user exists by employee ID")
    void shouldCheckIfUserExistsByEmployeeId() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        boolean exists = userRepository.existsByEmployeeId("EMP001");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should find all active users with pagination")
    void shouldFindAllActiveUsersWithPagination() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> usersPage = userRepository.findAllActive(pageable);

        // Then
        assertThat(usersPage).isNotNull();
        assertThat(usersPage.getContent()).hasSize(2);
        assertThat(usersPage.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should not include deleted users in active users list")
    void shouldNotIncludeDeletedUsersInActiveUsersList() {
        // Given
        user1.setDeleted(true);
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> usersPage = userRepository.findAllActive(pageable);

        // Then
        assertThat(usersPage.getContent()).hasSize(1);
        assertThat(usersPage.getContent().get(0).getUsername()).isEqualTo("janedoe");
    }

    @Test
    @DisplayName("Should search users by username")
    void shouldSearchUsersByUsername() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.searchActiveUsers("john", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUsername()).isEqualToIgnoringCase("johndoe");
    }

    @Test
    @DisplayName("Should search users by email")
    void shouldSearchUsersByEmail() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.searchActiveUsers("jane.doe", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getEmail()).contains("jane.doe");
    }

    @Test
    @DisplayName("Should search users by first name")
    void shouldSearchUsersByFirstName() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.searchActiveUsers("Jane", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualToIgnoringCase("Jane");
    }

    @Test
    @DisplayName("Should search users by last name")
    void shouldSearchUsersByLastName() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.searchActiveUsers("Doe", pageable);

        // Then
        assertThat(result.getContent()).hasSize(2); // Both users have last name "Doe"
    }

    @Test
    @DisplayName("Should perform case-insensitive search")
    void shouldPerformCaseInsensitiveSearch() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.searchActiveUsers("JOHN", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualToIgnoringCase("John");
    }

    @Test
    @DisplayName("Should not include deleted users in search results")
    void shouldNotIncludeDeletedUsersInSearchResults() {
        // Given
        user1.setDeleted(true);
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.searchActiveUsers("john", pageable);

        // Then
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Should find users by role name")
    void shouldFindUsersByRoleName() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.findByRoleName("ROLE_ADMIN", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUsername()).isEqualTo("johndoe");
        assertThat(result.getContent().get(0).getRoles())
                .extracting(Role::getName)
                .contains("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Should not include deleted users when finding by role")
    void shouldNotIncludeDeletedUsersWhenFindingByRole() {
        // Given
        user1.setDeleted(true);
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.findByRoleName("ROLE_ADMIN", pageable);

        // Then
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Should return empty result when no users have specified role")
    void shouldReturnEmptyResultWhenNoUsersHaveSpecifiedRole() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<User> result = userRepository.findByRoleName("ROLE_NONEXISTENT", pageable);

        // Then
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Should handle pagination correctly")
    void shouldHandlePaginationCorrectly() {
        // Given
        for (int i = 1; i <= 15; i++) {
            User user = User.builder()
                    .uuid(UUID.randomUUID().toString())
                    .username("user" + i)
                    .email("user" + i + "@example.com")
                    .password("$2a$10$encodedPassword" + i)
                    .firstName("User" + i)
                    .lastName("Test")
                    .employeeId("EMP" + String.format("%03d", i))
                    .department("IT")
                    .isActive(true)
                    .isLocked(false)
                    .failedLoginAttempts(0)
                    .deleted(false)
                    .roles(new HashSet<>())
                    .build();
            entityManager.persist(user);
        }
        entityManager.flush();

        Pageable pageable = PageRequest.of(1, 10); // Second page, 10 items per page

        // When
        Page<User> result = userRepository.findAllActive(pageable);

        // Then
        assertThat(result.getContent()).hasSize(5); // 15 total, 10 on first page, 5 on second
        assertThat(result.getTotalElements()).isEqualTo(15);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getNumber()).isEqualTo(1); // Current page number
    }

    @Test
    @DisplayName("Should update user successfully")
    void shouldUpdateUserSuccessfully() {
        // Given
        User savedUser = entityManager.persist(user1);
        entityManager.flush();

        // When
        savedUser.setFirstName("UpdatedJohn");
        savedUser.setEmail("updated.john@example.com");
        User updatedUser = userRepository.save(savedUser);

        // Then
        assertThat(updatedUser.getFirstName()).isEqualTo("UpdatedJohn");
        assertThat(updatedUser.getEmail()).isEqualTo("updated.john@example.com");
    }

    @Test
    @DisplayName("Should verify user has roles after save")
    void shouldVerifyUserHasRolesAfterSave() {
        // Given
        User savedUser = entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findById(savedUser.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getRoles()).isNotEmpty();
        assertThat(found.get().getRoles()).hasSize(1);
    }

    @Test
    @DisplayName("Should add multiple roles to user")
    void shouldAddMultipleRolesToUser() {
        // Given
        user1.getRoles().add(doctorRole);
        User savedUser = entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findById(savedUser.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getRoles()).hasSize(2);
        assertThat(found.get().getRoles())
                .extracting(Role::getName)
                .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_DOCTOR");
    }

    @Test
    @DisplayName("Should delete user successfully")
    void shouldDeleteUserSuccessfully() {
        // Given
        User savedUser = entityManager.persist(user1);
        entityManager.flush();
        Long userId = savedUser.getId();

        // When
        userRepository.delete(savedUser);
        entityManager.flush();

        // Then
        assertThat(userRepository.findById(userId)).isEmpty();
    }

    @Test
    @DisplayName("Should count all users")
    void shouldCountAllUsers() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        // When
        long count = userRepository.count();

        // Then
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("Should handle user with locked status")
    void shouldHandleUserWithLockedStatus() {
        // Given
        user1.setIsLocked(true);
        User savedUser = entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findById(savedUser.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getIsLocked()).isTrue();
    }

    @Test
    @DisplayName("Should handle user with failed login attempts")
    void shouldHandleUserWithFailedLoginAttempts() {
        // Given
        user1.setFailedLoginAttempts(3);
        User savedUser = entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findById(savedUser.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getFailedLoginAttempts()).isEqualTo(3);
    }
}
