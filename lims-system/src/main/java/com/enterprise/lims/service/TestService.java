package com.enterprise.lims.service;

import com.enterprise.lims.dto.request.TestRequest;
import com.enterprise.lims.dto.response.TestResponse;
import com.enterprise.lims.entity.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface for Test operations
 * Handles all business logic related to laboratory test management
 */
public interface TestService {

    /**
     * Create a new test
     *
     * @param request the test creation request
     * @return the created test response
     */
    TestResponse createTest(TestRequest request);

    /**
     * Update an existing test
     *
     * @param uuid the test UUID
     * @param request the test update request
     * @return the updated test response
     */
    TestResponse updateTest(String uuid, TestRequest request);

    /**
     * Get test by UUID
     *
     * @param uuid the test UUID
     * @return the test response
     */
    TestResponse getTestByUuid(String uuid);

    /**
     * Get test by test code
     *
     * @param testCode the test code
     * @return the test response
     */
    TestResponse getTestByCode(String testCode);

    /**
     * Get all active tests with pagination
     *
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getAllTests(Pageable pageable);

    /**
     * Search tests by keyword
     *
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return page of matching test responses
     */
    Page<TestResponse> searchTests(String keyword, Pageable pageable);

    /**
     * Get tests by sample UUID
     *
     * @param sampleUuid the sample UUID
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getTestsBySample(String sampleUuid, Pageable pageable);

    /**
     * Get tests by patient UUID
     *
     * @param patientUuid the patient UUID
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getTestsByPatient(String patientUuid, Pageable pageable);

    /**
     * Get tests by status
     *
     * @param status the test status
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getTestsByStatus(Test.TestStatus status, Pageable pageable);

    /**
     * Get tests by test type
     *
     * @param testTypeUuid the test type UUID
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getTestsByType(String testTypeUuid, Pageable pageable);

    /**
     * Get tests by ordered date range
     *
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getTestsByOrderedDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Get critical tests
     *
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getCriticalTests(Pageable pageable);

    /**
     * Get abnormal tests
     *
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getAbnormalTests(Pageable pageable);

    /**
     * Update test status
     *
     * @param uuid the test UUID
     * @param status the new status
     * @return the updated test response
     */
    TestResponse updateTestStatus(String uuid, Test.TestStatus status);

    /**
     * Start test
     *
     * @param uuid the test UUID
     * @param performedBy the user UUID who is performing the test
     * @return the updated test response
     */
    TestResponse startTest(String uuid, String performedBy);

    /**
     * Complete test
     *
     * @param uuid the test UUID
     * @return the updated test response
     */
    TestResponse completeTest(String uuid);

    /**
     * Verify test results
     *
     * @param uuid the test UUID
     * @param verifiedBy the user UUID who is verifying
     * @return the updated test response
     */
    TestResponse verifyTest(String uuid, String verifiedBy);

    /**
     * Cancel test
     *
     * @param uuid the test UUID
     * @param reason the cancellation reason
     * @return the updated test response
     */
    TestResponse cancelTest(String uuid, String reason);

    /**
     * Add test result
     *
     * @param uuid the test UUID
     * @param resultValue the result value
     * @param resultUnit the result unit
     * @param interpretation the result interpretation
     * @return the updated test response
     */
    TestResponse addTestResult(String uuid, String resultValue, String resultUnit, Test.ResultInterpretation interpretation);

    /**
     * Soft delete a test
     *
     * @param uuid the test UUID
     */
    void deleteTest(String uuid);

    /**
     * Generate test code
     *
     * @return the generated test code
     */
    String generateTestCode();

    /**
     * Check if test code exists
     *
     * @param testCode the test code
     * @return true if exists, false otherwise
     */
    boolean existsByTestCode(String testCode);

    /**
     * Get test statistics
     *
     * @return map of statistics
     */
    java.util.Map<String, Object> getTestStatistics();

    /**
     * Get pending tests (requiring attention)
     *
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getPendingTests(Pageable pageable);

    /**
     * Get overdue tests (past expected completion time)
     *
     * @param pageable pagination information
     * @return page of test responses
     */
    Page<TestResponse> getOverdueTests(Pageable pageable);

    /**
     * Validate test data
     *
     * @param request the test request
     * @throws IllegalArgumentException if validation fails
     */
    void validateTestData(TestRequest request);
}
