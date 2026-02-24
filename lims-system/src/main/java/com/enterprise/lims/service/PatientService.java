package com.enterprise.lims.service;

import com.enterprise.lims.dto.request.PatientRequest;
import com.enterprise.lims.dto.response.PatientResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for Patient operations
 * Handles all business logic related to patient management
 */
public interface PatientService {

    /**
     * Create a new patient
     *
     * @param request the patient creation request
     * @return the created patient response
     */
    PatientResponse createPatient(PatientRequest request);

    /**
     * Update an existing patient
     *
     * @param uuid the patient UUID
     * @param request the patient update request
     * @return the updated patient response
     */
    PatientResponse updatePatient(String uuid, PatientRequest request);

    /**
     * Get patient by UUID
     *
     * @param uuid the patient UUID
     * @return the patient response
     */
    PatientResponse getPatientByUuid(String uuid);

    /**
     * Get patient by medical record number
     *
     * @param mrn the medical record number
     * @return the patient response
     */
    PatientResponse getPatientByMrn(String mrn);

    /**
     * Get all active patients with pagination
     *
     * @param pageable pagination information
     * @return page of patient responses
     */
    Page<PatientResponse> getAllPatients(Pageable pageable);

    /**
     * Search patients by keyword
     *
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return page of matching patient responses
     */
    Page<PatientResponse> searchPatients(String keyword, Pageable pageable);

    /**
     * Soft delete a patient
     *
     * @param uuid the patient UUID
     */
    void deletePatient(String uuid);

    /**
     * Activate a patient
     *
     * @param uuid the patient UUID
     * @return the updated patient response
     */
    PatientResponse activatePatient(String uuid);

    /**
     * Deactivate a patient
     *
     * @param uuid the patient UUID
     * @return the updated patient response
     */
    PatientResponse deactivatePatient(String uuid);

    /**
     * Check if medical record number exists
     *
     * @param mrn the medical record number
     * @return true if exists, false otherwise
     */
    boolean existsByMrn(String mrn);

    /**
     * Get patients by date of birth range
     *
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return page of patient responses
     */
    Page<PatientResponse> getPatientsByDateOfBirthRange(LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * Get patients by gender
     *
     * @param gender the gender
     * @param pageable pagination information
     * @return page of patient responses
     */
    Page<PatientResponse> getPatientsByGender(String gender, Pageable pageable);

    /**
     * Get patient statistics
     *
     * @return map of statistics
     */
    java.util.Map<String, Object> getPatientStatistics();

    /**
     * Generate medical record number
     *
     * @return the generated MRN
     */
    String generateMedicalRecordNumber();

    /**
     * Validate patient data
     *
     * @param request the patient request
     * @throws IllegalArgumentException if validation fails
     */
    void validatePatientData(PatientRequest request);
}
