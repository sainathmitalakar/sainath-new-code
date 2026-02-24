package com.enterprise.lims.service;

import com.enterprise.lims.dto.request.PatientRequest;
import com.enterprise.lims.dto.response.PatientResponse;
import com.enterprise.lims.entity.Patient;
import com.enterprise.lims.exception.DuplicateResourceException;
import com.enterprise.lims.exception.ResourceNotFoundException;
import com.enterprise.lims.exception.ValidationException;
import com.enterprise.lims.mapper.PatientMapper;
import com.enterprise.lims.repository.PatientRepository;
import com.enterprise.lims.service.impl.PatientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PatientService
 * Tests CRUD operations and business logic for patient management
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Patient Service Tests")
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientMapper patientMapper;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private PatientServiceImpl patientService;

    private PatientRequest patientRequest;
    private Patient patient;
    private PatientResponse patientResponse;
    private String testUuid;

    @BeforeEach
    void setUp() {
        testUuid = UUID.randomUUID().toString();

        // Setup test data
        patientRequest = PatientRequest.builder()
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
                .build();

        patient = Patient.builder()
                .id(1L)
                .uuid(testUuid)
                .medicalRecordNumber("MRN-20240224-0001")
                .firstName("John")
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Patient.Gender.MALE)
                .email("john.doe@example.com")
                .phoneNumber("+1234567890")
                .isActive(true)
                .build();

        patientResponse = PatientResponse.builder()
                .uuid(testUuid)
                .medicalRecordNumber("MRN-20240224-0001")
                .firstName("John")
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Patient.Gender.MALE)
                .email("john.doe@example.com")
                .phoneNumber("+1234567890")
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Should create patient successfully when valid request provided")
    void shouldCreatePatientSuccessfullyWhenValidRequest() {
        // Given
        when(patientRepository.existsByMedicalRecordNumber(anyString())).thenReturn(false);
        when(patientRepository.existsByEmail(anyString())).thenReturn(false);
        when(patientMapper.toEntity(any(PatientRequest.class))).thenReturn(patient);
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);
        when(patientMapper.toResponse(any(Patient.class))).thenReturn(patientResponse);
        doNothing().when(auditService).logCreate(anyString(), anyString(), anyString());

        // When
        PatientResponse result = patientService.createPatient(patientRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");

        verify(patientRepository).save(any(Patient.class));
        verify(auditService).logCreate(eq("PATIENT"), anyString(), eq("system"));
        verify(patientMapper).toEntity(patientRequest);
        verify(patientMapper).toResponse(patient);
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when MRN already exists")
    void shouldThrowDuplicateResourceExceptionWhenMrnExists() {
        // Given
        patientRequest.setMedicalRecordNumber("MRN-20240224-0001");
        when(patientRepository.existsByMedicalRecordNumber("MRN-20240224-0001")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> patientService.createPatient(patientRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Medical Record Number already exists");

        verify(patientRepository, never()).save(any(Patient.class));
        verify(auditService, never()).logCreate(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when email already exists")
    void shouldThrowDuplicateResourceExceptionWhenEmailExists() {
        // Given
        when(patientRepository.existsByMedicalRecordNumber(anyString())).thenReturn(false);
        when(patientRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> patientService.createPatient(patientRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Email already exists");

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("Should throw ValidationException when required fields are missing")
    void shouldThrowValidationExceptionWhenRequiredFieldsMissing() {
        // Given
        PatientRequest invalidRequest = PatientRequest.builder()
                .firstName("")
                .build();

        // When/Then
        assertThatThrownBy(() -> patientService.validatePatientData(invalidRequest))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("First name is required");
    }

    @Test
    @DisplayName("Should throw ValidationException when date of birth is in future")
    void shouldThrowValidationExceptionWhenDateOfBirthInFuture() {
        // Given
        patientRequest.setDateOfBirth(LocalDate.now().plusDays(1));

        // When/Then
        assertThatThrownBy(() -> patientService.validatePatientData(patientRequest))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Date of birth cannot be in the future");
    }

    @Test
    @DisplayName("Should update patient successfully when valid request provided")
    void shouldUpdatePatientSuccessfullyWhenValidRequest() {
        // Given
        PatientRequest updateRequest = PatientRequest.builder()
                .firstName("Jane")
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Patient.Gender.FEMALE)
                .email("jane.doe@example.com")
                .phoneNumber("+1234567890")
                .build();

        when(patientRepository.findByUuidAndDeletedFalse(testUuid)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);
        when(patientMapper.toResponse(any(Patient.class))).thenReturn(patientResponse);
        doNothing().when(patientMapper).updateEntityFromRequest(any(PatientRequest.class), any(Patient.class));
        doNothing().when(auditService).logUpdate(anyString(), anyString(), anyString(), anyString());

        // When
        PatientResponse result = patientService.updatePatient(testUuid, updateRequest);

        // Then
        assertThat(result).isNotNull();
        verify(patientRepository).findByUuidAndDeletedFalse(testUuid);
        verify(patientRepository).save(patient);
        verify(auditService).logUpdate(eq("PATIENT"), eq(testUuid), eq("system"), anyString());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when patient not found during update")
    void shouldThrowResourceNotFoundExceptionWhenPatientNotFoundDuringUpdate() {
        // Given
        when(patientRepository.findByUuidAndDeletedFalse(testUuid)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> patientService.updatePatient(testUuid, patientRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Patient not found with UUID");

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("Should get patient by UUID successfully")
    void shouldGetPatientByUuidSuccessfully() {
        // Given
        when(patientRepository.findByUuidAndDeletedFalse(testUuid)).thenReturn(Optional.of(patient));
        when(patientMapper.toResponse(patient)).thenReturn(patientResponse);
        doNothing().when(auditService).logAccess(anyString(), anyString(), anyString());

        // When
        PatientResponse result = patientService.getPatientByUuid(testUuid);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUuid()).isEqualTo(testUuid);
        verify(patientRepository).findByUuidAndDeletedFalse(testUuid);
        verify(auditService).logAccess("PATIENT", testUuid, "system");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when patient not found by UUID")
    void shouldThrowResourceNotFoundExceptionWhenPatientNotFoundByUuid() {
        // Given
        when(patientRepository.findByUuidAndDeletedFalse(testUuid)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> patientService.getPatientByUuid(testUuid))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Patient not found with UUID");
    }

    @Test
    @DisplayName("Should get patient by MRN successfully")
    void shouldGetPatientByMrnSuccessfully() {
        // Given
        String mrn = "MRN-20240224-0001";
        when(patientRepository.findByMedicalRecordNumberAndDeletedFalse(mrn)).thenReturn(Optional.of(patient));
        when(patientMapper.toResponse(patient)).thenReturn(patientResponse);
        doNothing().when(auditService).logAccess(anyString(), anyString(), anyString());

        // When
        PatientResponse result = patientService.getPatientByMrn(mrn);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getMedicalRecordNumber()).isEqualTo(mrn);
        verify(patientRepository).findByMedicalRecordNumberAndDeletedFalse(mrn);
    }

    @Test
    @DisplayName("Should get all active patients with pagination")
    void shouldGetAllActivePatientsWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Patient> patientPage = new PageImpl<>(Arrays.asList(patient));

        when(patientRepository.findAllActive(pageable)).thenReturn(patientPage);
        when(patientMapper.toResponse(any(Patient.class))).thenReturn(patientResponse);

        // When
        Page<PatientResponse> result = patientService.getAllPatients(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUuid()).isEqualTo(testUuid);
        verify(patientRepository).findAllActive(pageable);
    }

    @Test
    @DisplayName("Should search patients by keyword successfully")
    void shouldSearchPatientsByKeywordSuccessfully() {
        // Given
        String keyword = "John";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Patient> patientPage = new PageImpl<>(Arrays.asList(patient));

        when(patientRepository.searchActivePatients(keyword.trim(), pageable)).thenReturn(patientPage);
        when(patientMapper.toResponse(any(Patient.class))).thenReturn(patientResponse);

        // When
        Page<PatientResponse> result = patientService.searchPatients(keyword, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(patientRepository).searchActivePatients(keyword.trim(), pageable);
    }

    @Test
    @DisplayName("Should return all patients when search keyword is empty")
    void shouldReturnAllPatientsWhenSearchKeywordIsEmpty() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Patient> patientPage = new PageImpl<>(Arrays.asList(patient));

        when(patientRepository.findAllActive(pageable)).thenReturn(patientPage);
        when(patientMapper.toResponse(any(Patient.class))).thenReturn(patientResponse);

        // When
        Page<PatientResponse> result = patientService.searchPatients("", pageable);

        // Then
        assertThat(result).isNotNull();
        verify(patientRepository).findAllActive(pageable);
        verify(patientRepository, never()).searchActivePatients(anyString(), any(Pageable.class));
    }

    @Test
    @DisplayName("Should soft delete patient successfully")
    void shouldSoftDeletePatientSuccessfully() {
        // Given
        when(patientRepository.findByUuidAndDeletedFalse(testUuid)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);
        doNothing().when(auditService).logDelete(anyString(), anyString(), anyString());

        // When
        patientService.deletePatient(testUuid);

        // Then
        verify(patientRepository).findByUuidAndDeletedFalse(testUuid);
        verify(patientRepository).save(patient);
        verify(auditService).logDelete("PATIENT", testUuid, "system");
    }

    @Test
    @DisplayName("Should activate patient successfully")
    void shouldActivatePatientSuccessfully() {
        // Given
        patient.setIsActive(false);
        when(patientRepository.findByUuidAndDeletedFalse(testUuid)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);
        when(patientMapper.toResponse(patient)).thenReturn(patientResponse);
        doNothing().when(auditService).logUpdate(anyString(), anyString(), anyString(), anyString());

        // When
        PatientResponse result = patientService.activatePatient(testUuid);

        // Then
        assertThat(result).isNotNull();
        verify(patientRepository).save(patient);
        verify(auditService).logUpdate("PATIENT", testUuid, "system", "Status changed to ACTIVE");
    }

    @Test
    @DisplayName("Should deactivate patient successfully")
    void shouldDeactivatePatientSuccessfully() {
        // Given
        when(patientRepository.findByUuidAndDeletedFalse(testUuid)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);
        when(patientMapper.toResponse(patient)).thenReturn(patientResponse);
        doNothing().when(auditService).logUpdate(anyString(), anyString(), anyString(), anyString());

        // When
        PatientResponse result = patientService.deactivatePatient(testUuid);

        // Then
        assertThat(result).isNotNull();
        verify(patientRepository).save(patient);
        verify(auditService).logUpdate("PATIENT", testUuid, "system", "Status changed to INACTIVE");
    }

    @Test
    @DisplayName("Should check if patient exists by MRN")
    void shouldCheckIfPatientExistsByMrn() {
        // Given
        String mrn = "MRN-20240224-0001";
        when(patientRepository.existsByMedicalRecordNumber(mrn)).thenReturn(true);

        // When
        boolean exists = patientService.existsByMrn(mrn);

        // Then
        assertThat(exists).isTrue();
        verify(patientRepository).existsByMedicalRecordNumber(mrn);
    }

    @Test
    @DisplayName("Should generate unique medical record number")
    void shouldGenerateUniqueMedicalRecordNumber() {
        // Given
        when(patientRepository.existsByMedicalRecordNumber(anyString())).thenReturn(false);

        // When
        String mrn = patientService.generateMedicalRecordNumber();

        // Then
        assertThat(mrn).isNotNull();
        assertThat(mrn).startsWith("MRN-");
        assertThat(mrn).matches("MRN-\\d{8}-\\d{4}");
    }

    @Test
    @DisplayName("Should get patient statistics successfully")
    void shouldGetPatientStatisticsSuccessfully() {
        // Given
        when(patientRepository.count()).thenReturn(100L);
        when(patientRepository.findAllActive(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(patient)));

        // When
        Map<String, Object> stats = patientService.getPatientStatistics();

        // Then
        assertThat(stats).isNotNull();
        assertThat(stats).containsKey("totalPatients");
        assertThat(stats).containsKey("activePatients");
        assertThat(stats).containsKey("inactivePatients");
        assertThat(stats).containsKey("timestamp");
    }

    @Test
    @DisplayName("Should validate patient data successfully when all fields are valid")
    void shouldValidatePatientDataSuccessfullyWhenAllFieldsValid() {
        // When/Then
        assertThatCode(() -> patientService.validatePatientData(patientRequest))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should throw ValidationException when email format is invalid")
    void shouldThrowValidationExceptionWhenEmailFormatInvalid() {
        // Given
        patientRequest.setEmail("invalid-email");

        // When/Then
        assertThatThrownBy(() -> patientService.validatePatientData(patientRequest))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Invalid email format");
    }

    @Test
    @DisplayName("Should validate patient data when email is not provided")
    void shouldValidatePatientDataWhenEmailNotProvided() {
        // Given
        patientRequest.setEmail(null);

        // When/Then
        assertThatCode(() -> patientService.validatePatientData(patientRequest))
                .doesNotThrowAnyException();
    }
}
