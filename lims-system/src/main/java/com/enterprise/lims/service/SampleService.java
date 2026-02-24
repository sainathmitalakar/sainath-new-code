package com.enterprise.lims.service;

import com.enterprise.lims.dto.request.SampleRequest;
import com.enterprise.lims.dto.response.SampleResponse;
import com.enterprise.lims.entity.Sample;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface for Sample operations
 * Handles all business logic related to sample management
 */
public interface SampleService {

    /**
     * Create a new sample
     *
     * @param request the sample creation request
     * @return the created sample response
     */
    SampleResponse createSample(SampleRequest request);

    /**
     * Update an existing sample
     *
     * @param uuid the sample UUID
     * @param request the sample update request
     * @return the updated sample response
     */
    SampleResponse updateSample(String uuid, SampleRequest request);

    /**
     * Get sample by UUID
     *
     * @param uuid the sample UUID
     * @return the sample response
     */
    SampleResponse getSampleByUuid(String uuid);

    /**
     * Get sample by barcode number
     *
     * @param barcodeNumber the barcode number
     * @return the sample response
     */
    SampleResponse getSampleByBarcode(String barcodeNumber);

    /**
     * Get all active samples with pagination
     *
     * @param pageable pagination information
     * @return page of sample responses
     */
    Page<SampleResponse> getAllSamples(Pageable pageable);

    /**
     * Search samples by keyword
     *
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return page of matching sample responses
     */
    Page<SampleResponse> searchSamples(String keyword, Pageable pageable);

    /**
     * Get samples by patient UUID
     *
     * @param patientUuid the patient UUID
     * @param pageable pagination information
     * @return page of sample responses
     */
    Page<SampleResponse> getSamplesByPatient(String patientUuid, Pageable pageable);

    /**
     * Get samples by status
     *
     * @param status the sample status
     * @param pageable pagination information
     * @return page of sample responses
     */
    Page<SampleResponse> getSamplesByStatus(Sample.SampleStatus status, Pageable pageable);

    /**
     * Get samples by sample type
     *
     * @param sampleType the sample type
     * @param pageable pagination information
     * @return page of sample responses
     */
    Page<SampleResponse> getSamplesByType(Sample.SampleType sampleType, Pageable pageable);

    /**
     * Get samples by collection date range
     *
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return page of sample responses
     */
    Page<SampleResponse> getSamplesByCollectionDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Update sample status
     *
     * @param uuid the sample UUID
     * @param status the new status
     * @return the updated sample response
     */
    SampleResponse updateSampleStatus(String uuid, Sample.SampleStatus status);

    /**
     * Receive sample
     *
     * @param uuid the sample UUID
     * @param receivedBy the user UUID who received the sample
     * @return the updated sample response
     */
    SampleResponse receiveSample(String uuid, String receivedBy);

    /**
     * Reject sample
     *
     * @param uuid the sample UUID
     * @param rejectionReason the reason for rejection
     * @return the updated sample response
     */
    SampleResponse rejectSample(String uuid, String rejectionReason);

    /**
     * Soft delete a sample
     *
     * @param uuid the sample UUID
     */
    void deleteSample(String uuid);

    /**
     * Generate barcode number
     *
     * @return the generated barcode
     */
    String generateBarcodeNumber();

    /**
     * Check if barcode exists
     *
     * @param barcodeNumber the barcode number
     * @return true if exists, false otherwise
     */
    boolean existsByBarcode(String barcodeNumber);

    /**
     * Get sample statistics
     *
     * @return map of statistics
     */
    java.util.Map<String, Object> getSampleStatistics();

    /**
     * Get samples expiring soon (based on storage duration)
     *
     * @param days number of days to check
     * @param pageable pagination information
     * @return page of sample responses
     */
    Page<SampleResponse> getSamplesExpiringSoon(int days, Pageable pageable);

    /**
     * Validate sample data
     *
     * @param request the sample request
     * @throws IllegalArgumentException if validation fails
     */
    void validateSampleData(SampleRequest request);
}
