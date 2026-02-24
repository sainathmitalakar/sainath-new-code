package com.enterprise.lims.repository;

import com.enterprise.lims.entity.Patient;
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

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for PatientRepository
 * Tests repository queries and database interactions
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Patient Repository Tests")
class PatientRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PatientRepository patientRepository;

    private Patient patient1;
    private Patient patient2;

    @BeforeEach
    void setUp() {
        patient1 = Patient.builder()
                .uuid(UUID.randomUUID().toString())
                .medicalRecordNumber("MRN-20240224-0001")
                .firstName("John")
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Patient.Gender.MALE)
                .email("john.doe@example.com")
                .phoneNumber("+1234567890")
                .address("123 Main St")
                .city("Boston")
                .state("MA")
                .postalCode("02101")
                .country("USA")
                .bloodGroup("O+")
                .isActive(true)
                .deleted(false)
                .build();

        patient2 = Patient.builder()
                .uuid(UUID.randomUUID().toString())
                .medicalRecordNumber("MRN-20240224-0002")
                .firstName("Jane")
                .lastName("Smith")
                .dateOfBirth(LocalDate.of(1985, 5, 15))
                .gender(Patient.Gender.FEMALE)
                .email("jane.smith@example.com")
                .phoneNumber("+1987654321")
                .address("456 Oak Ave")
                .city("Cambridge")
                .state("MA")
                .postalCode("02138")
                .country("USA")
                .bloodGroup("A+")
                .isActive(true)
                .deleted(false)
                .build();
    }

    @Test
    @DisplayName("Should save patient successfully")
    void shouldSavePatientSuccessfully() {
        // When
        Patient savedPatient = patientRepository.save(patient1);

        // Then
        assertThat(savedPatient).isNotNull();
        assertThat(savedPatient.getId()).isNotNull();
        assertThat(savedPatient.getMedicalRecordNumber()).isEqualTo("MRN-20240224-0001");
        assertThat(savedPatient.getFirstName()).isEqualTo("John");
        assertThat(savedPatient.getLastName()).isEqualTo("Doe");
    }

    @Test
    @DisplayName("Should find patient by medical record number")
    void shouldFindPatientByMedicalRecordNumber() {
        // Given
        entityManager.persist(patient1);
        entityManager.flush();

        // When
        Optional<Patient> found = patientRepository.findByMedicalRecordNumber("MRN-20240224-0001");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getMedicalRecordNumber()).isEqualTo("MRN-20240224-0001");
        assertThat(found.get().getFirstName()).isEqualTo("John");
    }

    @Test
    @DisplayName("Should find patient by UUID")
    void shouldFindPatientByUuid() {
        // Given
        Patient savedPatient = entityManager.persist(patient1);
        entityManager.flush();

        // When
        Optional<Patient> found = patientRepository.findByUuid(savedPatient.getUuid());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getUuid()).isEqualTo(savedPatient.getUuid());
    }

    @Test
    @DisplayName("Should find patient by UUID and not deleted")
    void shouldFindPatientByUuidAndNotDeleted() {
        // Given
        entityManager.persist(patient1);
        entityManager.flush();

        // When
        Optional<Patient> found = patientRepository.findByUuidAndDeletedFalse(patient1.getUuid());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getDeleted()).isFalse();
    }

    @Test
    @DisplayName("Should not find deleted patient by UUID")
    void shouldNotFindDeletedPatientByUuid() {
        // Given
        patient1.setDeleted(true);
        entityManager.persist(patient1);
        entityManager.flush();

        // When
        Optional<Patient> found = patientRepository.findByUuidAndDeletedFalse(patient1.getUuid());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should find patient by MRN and not deleted")
    void shouldFindPatientByMrnAndNotDeleted() {
        // Given
        entityManager.persist(patient1);
        entityManager.flush();

        // When
        Optional<Patient> found = patientRepository.findByMedicalRecordNumberAndDeletedFalse("MRN-20240224-0001");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getMedicalRecordNumber()).isEqualTo("MRN-20240224-0001");
    }

    @Test
    @DisplayName("Should check if patient exists by medical record number")
    void shouldCheckIfPatientExistsByMedicalRecordNumber() {
        // Given
        entityManager.persist(patient1);
        entityManager.flush();

        // When
        boolean exists = patientRepository.existsByMedicalRecordNumber("MRN-20240224-0001");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when patient does not exist by MRN")
    void shouldReturnFalseWhenPatientDoesNotExistByMrn() {
        // When
        boolean exists = patientRepository.existsByMedicalRecordNumber("MRN-99999999-9999");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should check if patient exists by email")
    void shouldCheckIfPatientExistsByEmail() {
        // Given
        entityManager.persist(patient1);
        entityManager.flush();

        // When
        boolean exists = patientRepository.existsByEmail("john.doe@example.com");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should find all active patients with pagination")
    void shouldFindAllActivePatientsWithPagination() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> patientsPage = patientRepository.findAllActive(pageable);

        // Then
        assertThat(patientsPage).isNotNull();
        assertThat(patientsPage.getContent()).hasSize(2);
        assertThat(patientsPage.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should not include deleted patients in active patients list")
    void shouldNotIncludeDeletedPatientsInActivePatientsList() {
        // Given
        patient1.setDeleted(true);
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> patientsPage = patientRepository.findAllActive(pageable);

        // Then
        assertThat(patientsPage.getContent()).hasSize(1);
        assertThat(patientsPage.getContent().get(0).getMedicalRecordNumber()).isEqualTo("MRN-20240224-0002");
    }

    @Test
    @DisplayName("Should not include inactive patients in active patients list")
    void shouldNotIncludeInactivePatientsInActivePatientsList() {
        // Given
        patient1.setIsActive(false);
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> patientsPage = patientRepository.findAllActive(pageable);

        // Then
        assertThat(patientsPage.getContent()).hasSize(1);
        assertThat(patientsPage.getContent().get(0).getMedicalRecordNumber()).isEqualTo("MRN-20240224-0002");
    }

    @Test
    @DisplayName("Should search patients by first name")
    void shouldSearchPatientsByFirstName() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> result = patientRepository.searchActivePatients("john", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualToIgnoringCase("John");
    }

    @Test
    @DisplayName("Should search patients by last name")
    void shouldSearchPatientsByLastName() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> result = patientRepository.searchActivePatients("smith", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getLastName()).isEqualToIgnoringCase("Smith");
    }

    @Test
    @DisplayName("Should search patients by medical record number")
    void shouldSearchPatientsByMedicalRecordNumber() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> result = patientRepository.searchActivePatients("0001", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getMedicalRecordNumber()).contains("0001");
    }

    @Test
    @DisplayName("Should search patients by email")
    void shouldSearchPatientsByEmail() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> result = patientRepository.searchActivePatients("jane.smith", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getEmail()).contains("jane.smith");
    }

    @Test
    @DisplayName("Should search patients by phone number")
    void shouldSearchPatientsByPhoneNumber() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> result = patientRepository.searchActivePatients("1234567890", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getPhoneNumber()).contains("1234567890");
    }

    @Test
    @DisplayName("Should perform case-insensitive search")
    void shouldPerformCaseInsensitiveSearch() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> result = patientRepository.searchActivePatients("JOHN", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualToIgnoringCase("John");
    }

    @Test
    @DisplayName("Should not include deleted patients in search results")
    void shouldNotIncludeDeletedPatientsInSearchResults() {
        // Given
        patient1.setDeleted(true);
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> result = patientRepository.searchActivePatients("john", pageable);

        // Then
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Should return empty result when no patients match search")
    void shouldReturnEmptyResultWhenNoPatientsMatchSearch() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Patient> result = patientRepository.searchActivePatients("NonExistent", pageable);

        // Then
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Should handle pagination correctly")
    void shouldHandlePaginationCorrectly() {
        // Given
        for (int i = 1; i <= 15; i++) {
            Patient patient = Patient.builder()
                    .uuid(UUID.randomUUID().toString())
                    .medicalRecordNumber("MRN-20240224-" + String.format("%04d", i))
                    .firstName("Patient" + i)
                    .lastName("Test")
                    .dateOfBirth(LocalDate.of(1990, 1, 1))
                    .gender(Patient.Gender.MALE)
                    .email("patient" + i + "@example.com")
                    .phoneNumber("+123456789" + i)
                    .isActive(true)
                    .deleted(false)
                    .build();
            entityManager.persist(patient);
        }
        entityManager.flush();

        Pageable pageable = PageRequest.of(1, 10); // Second page, 10 items per page

        // When
        Page<Patient> result = patientRepository.findAllActive(pageable);

        // Then
        assertThat(result.getContent()).hasSize(5); // 15 total, 10 on first page, 5 on second
        assertThat(result.getTotalElements()).isEqualTo(15);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getNumber()).isEqualTo(1); // Current page number
    }

    @Test
    @DisplayName("Should update patient successfully")
    void shouldUpdatePatientSuccessfully() {
        // Given
        Patient savedPatient = entityManager.persist(patient1);
        entityManager.flush();

        // When
        savedPatient.setFirstName("UpdatedJohn");
        savedPatient.setEmail("updated.john@example.com");
        Patient updatedPatient = patientRepository.save(savedPatient);

        // Then
        assertThat(updatedPatient.getFirstName()).isEqualTo("UpdatedJohn");
        assertThat(updatedPatient.getEmail()).isEqualTo("updated.john@example.com");
    }

    @Test
    @DisplayName("Should delete patient successfully")
    void shouldDeletePatientSuccessfully() {
        // Given
        Patient savedPatient = entityManager.persist(patient1);
        entityManager.flush();
        Long patientId = savedPatient.getId();

        // When
        patientRepository.delete(savedPatient);
        entityManager.flush();

        // Then
        assertThat(patientRepository.findById(patientId)).isEmpty();
    }

    @Test
    @DisplayName("Should count all patients")
    void shouldCountAllPatients() {
        // Given
        entityManager.persist(patient1);
        entityManager.persist(patient2);
        entityManager.flush();

        // When
        long count = patientRepository.count();

        // Then
        assertThat(count).isEqualTo(2);
    }
}
