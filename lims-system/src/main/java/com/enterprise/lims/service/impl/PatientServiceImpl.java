package com.enterprise.lims.service.impl;

import com.enterprise.lims.dto.request.PatientRequest;
import com.enterprise.lims.dto.response.PatientResponse;
import com.enterprise.lims.entity.Patient;
import com.enterprise.lims.exception.ResourceNotFoundException;
import com.enterprise.lims.exception.DuplicateResourceException;
import com.enterprise.lims.exception.ValidationException;
import com.enterprise.lims.mapper.PatientMapper;
import com.enterprise.lims.repository.PatientRepository;
import com.enterprise.lims.service.AuditService;
import com.enterprise.lims.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Implementation of PatientService
 * Provides comprehensive patient management functionality
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;
    private final AuditService auditService;

    @Override
    public PatientResponse createPatient(PatientRequest request) {
        log.info("Creating new patient with data: {}", request);

        // Validate patient data
        validatePatientData(request);

        // Check for duplicate MRN
        if (StringUtils.hasText(request.getMedicalRecordNumber()) &&
            patientRepository.existsByMedicalRecordNumber(request.getMedicalRecordNumber())) {
            log.error("Medical Record Number already exists: {}", request.getMedicalRecordNumber());
            throw new DuplicateResourceException("Medical Record Number already exists: " + request.getMedicalRecordNumber());
        }

        // Check for duplicate email if provided
        if (StringUtils.hasText(request.getEmail()) && patientRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        // Generate MRN if not provided
        String mrn = StringUtils.hasText(request.getMedicalRecordNumber()) ?
            request.getMedicalRecordNumber() : generateMedicalRecordNumber();

        // Map and create patient
        Patient patient = patientMapper.toEntity(request);
        patient.setUuid(UUID.randomUUID().toString());
        patient.setMedicalRecordNumber(mrn);
        patient.setIsActive(true);

        Patient savedPatient = patientRepository.save(patient);
        log.info("Patient created successfully with UUID: {} and MRN: {}", savedPatient.getUuid(), savedPatient.getMedicalRecordNumber());

        // Audit logging
        auditService.logCreate("PATIENT", savedPatient.getUuid(), getCurrentUsername());

        return patientMapper.toResponse(savedPatient);
    }

    @Override
    public PatientResponse updatePatient(String uuid, PatientRequest request) {
        log.info("Updating patient with UUID: {}", uuid);

        Patient patient = findPatientByUuid(uuid);

        // Validate patient data
        validatePatientData(request);

        // Check if MRN is being changed and if it already exists
        if (StringUtils.hasText(request.getMedicalRecordNumber()) &&
            !request.getMedicalRecordNumber().equals(patient.getMedicalRecordNumber()) &&
            patientRepository.existsByMedicalRecordNumber(request.getMedicalRecordNumber())) {
            log.error("Medical Record Number already exists: {}", request.getMedicalRecordNumber());
            throw new DuplicateResourceException("Medical Record Number already exists");
        }

        // Track changes for audit
        String changes = buildChangeLog(patient, request);

        // Update patient fields
        patientMapper.updateEntityFromRequest(request, patient);
        Patient updatedPatient = patientRepository.save(patient);

        log.info("Patient updated successfully: {}", uuid);
        auditService.logUpdate("PATIENT", uuid, getCurrentUsername(), changes);

        return patientMapper.toResponse(updatedPatient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientByUuid(String uuid) {
        log.debug("Fetching patient by UUID: {}", uuid);

        Patient patient = findPatientByUuid(uuid);
        auditService.logAccess("PATIENT", uuid, getCurrentUsername());

        return patientMapper.toResponse(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientByMrn(String mrn) {
        log.debug("Fetching patient by MRN: {}", mrn);

        Patient patient = patientRepository.findByMedicalRecordNumberAndDeletedFalse(mrn)
            .orElseThrow(() -> {
                log.error("Patient not found with MRN: {}", mrn);
                return new ResourceNotFoundException("Patient not found with MRN: " + mrn);
            });

        auditService.logAccess("PATIENT", patient.getUuid(), getCurrentUsername());
        return patientMapper.toResponse(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResponse> getAllPatients(Pageable pageable) {
        log.debug("Fetching all active patients, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Patient> patients = patientRepository.findAllActive(pageable);
        return patients.map(patientMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResponse> searchPatients(String keyword, Pageable pageable) {
        log.debug("Searching patients with keyword: {}", keyword);

        if (!StringUtils.hasText(keyword)) {
            return getAllPatients(pageable);
        }

        Page<Patient> patients = patientRepository.searchActivePatients(keyword.trim(), pageable);
        return patients.map(patientMapper::toResponse);
    }

    @Override
    public void deletePatient(String uuid) {
        log.info("Soft deleting patient with UUID: {}", uuid);

        Patient patient = findPatientByUuid(uuid);
        patient.setDeleted(true);
        patient.setIsActive(false);
        patientRepository.save(patient);

        log.info("Patient soft deleted successfully: {}", uuid);
        auditService.logDelete("PATIENT", uuid, getCurrentUsername());
    }

    @Override
    public PatientResponse activatePatient(String uuid) {
        log.info("Activating patient with UUID: {}", uuid);

        Patient patient = findPatientByUuid(uuid);
        patient.setIsActive(true);
        Patient updatedPatient = patientRepository.save(patient);

        log.info("Patient activated successfully: {}", uuid);
        auditService.logUpdate("PATIENT", uuid, getCurrentUsername(), "Status changed to ACTIVE");

        return patientMapper.toResponse(updatedPatient);
    }

    @Override
    public PatientResponse deactivatePatient(String uuid) {
        log.info("Deactivating patient with UUID: {}", uuid);

        Patient patient = findPatientByUuid(uuid);
        patient.setIsActive(false);
        Patient updatedPatient = patientRepository.save(patient);

        log.info("Patient deactivated successfully: {}", uuid);
        auditService.logUpdate("PATIENT", uuid, getCurrentUsername(), "Status changed to INACTIVE");

        return patientMapper.toResponse(updatedPatient);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByMrn(String mrn) {
        return patientRepository.existsByMedicalRecordNumber(mrn);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResponse> getPatientsByDateOfBirthRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        log.debug("Fetching patients by date of birth range: {} to {}", startDate, endDate);

        // This would require a custom repository method
        // For now, returning all patients - implement custom query in repository
        return getAllPatients(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResponse> getPatientsByGender(String gender, Pageable pageable) {
        log.debug("Fetching patients by gender: {}", gender);

        // This would require a custom repository method
        // For now, returning all patients - implement custom query in repository
        return getAllPatients(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPatientStatistics() {
        log.debug("Calculating patient statistics");

        Map<String, Object> stats = new HashMap<>();
        long totalPatients = patientRepository.count();
        long activePatients = patientRepository.findAllActive(Pageable.unpaged()).getTotalElements();

        stats.put("totalPatients", totalPatients);
        stats.put("activePatients", activePatients);
        stats.put("inactivePatients", totalPatients - activePatients);
        stats.put("timestamp", LocalDate.now());

        return stats;
    }

    @Override
    public String generateMedicalRecordNumber() {
        String mrn;
        do {
            // Format: MRN-YYYYMMDD-XXXX (where XXXX is random)
            String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String randomPart = String.format("%04d", new Random().nextInt(10000));
            mrn = "MRN-" + datePart + "-" + randomPart;
        } while (patientRepository.existsByMedicalRecordNumber(mrn));

        log.debug("Generated MRN: {}", mrn);
        return mrn;
    }

    @Override
    public void validatePatientData(PatientRequest request) {
        log.debug("Validating patient data");

        if (!StringUtils.hasText(request.getFirstName())) {
            throw new ValidationException("First name is required");
        }

        if (!StringUtils.hasText(request.getLastName())) {
            throw new ValidationException("Last name is required");
        }

        if (request.getDateOfBirth() == null) {
            throw new ValidationException("Date of birth is required");
        }

        if (request.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new ValidationException("Date of birth cannot be in the future");
        }

        if (request.getGender() == null) {
            throw new ValidationException("Gender is required");
        }

        if (!StringUtils.hasText(request.getPhoneNumber())) {
            throw new ValidationException("Phone number is required");
        }

        // Validate email format if provided
        if (StringUtils.hasText(request.getEmail()) && !isValidEmail(request.getEmail())) {
            throw new ValidationException("Invalid email format");
        }

        log.debug("Patient data validation successful");
    }

    // Helper methods

    private Patient findPatientByUuid(String uuid) {
        return patientRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Patient not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Patient not found with UUID: " + uuid);
            });
    }

    private String buildChangeLog(Patient patient, PatientRequest request) {
        StringBuilder changes = new StringBuilder();

        if (!patient.getFirstName().equals(request.getFirstName())) {
            changes.append("First name changed from '").append(patient.getFirstName())
                .append("' to '").append(request.getFirstName()).append("'; ");
        }

        if (!patient.getLastName().equals(request.getLastName())) {
            changes.append("Last name changed from '").append(patient.getLastName())
                .append("' to '").append(request.getLastName()).append("'; ");
        }

        return changes.toString();
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private String getCurrentUsername() {
        // In a real application, get from SecurityContext
        // For now, return a placeholder
        return "system";
    }
}
