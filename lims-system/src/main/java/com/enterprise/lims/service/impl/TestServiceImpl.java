package com.enterprise.lims.service.impl;

import com.enterprise.lims.dto.request.TestRequest;
import com.enterprise.lims.dto.response.TestResponse;
import com.enterprise.lims.entity.Sample;
import com.enterprise.lims.entity.Test;
import com.enterprise.lims.entity.TestType;
import com.enterprise.lims.entity.User;
import com.enterprise.lims.exception.ResourceNotFoundException;
import com.enterprise.lims.exception.DuplicateResourceException;
import com.enterprise.lims.exception.ValidationException;
import com.enterprise.lims.mapper.TestMapper;
import com.enterprise.lims.repository.SampleRepository;
import com.enterprise.lims.repository.TestRepository;
import com.enterprise.lims.repository.TestTypeRepository;
import com.enterprise.lims.repository.UserRepository;
import com.enterprise.lims.service.AuditService;
import com.enterprise.lims.service.TestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Implementation of TestService
 * Provides comprehensive laboratory test management functionality
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TestServiceImpl implements TestService {

    private final TestRepository testRepository;
    private final SampleRepository sampleRepository;
    private final TestTypeRepository testTypeRepository;
    private final UserRepository userRepository;
    private final TestMapper testMapper;
    private final AuditService auditService;

    @Override
    public TestResponse createTest(TestRequest request) {
        log.info("Creating new test with data: {}", request);

        // Validate test data
        validateTestData(request);

        // Check for duplicate test code if provided
        if (StringUtils.hasText(request.getTestCode()) &&
            testRepository.existsByTestCode(request.getTestCode())) {
            log.error("Test code already exists: {}", request.getTestCode());
            throw new DuplicateResourceException("Test code already exists: " + request.getTestCode());
        }

        // Generate test code if not provided
        String testCode = StringUtils.hasText(request.getTestCode()) ?
            request.getTestCode() : generateTestCode();

        // Find related entities
        Sample sample = findSampleByUuid(request.getSampleUuid());
        TestType testType = findTestTypeByUuid(request.getTestTypeUuid());

        // Map and create test
        Test test = testMapper.toEntity(request);
        test.setUuid(UUID.randomUUID().toString());
        test.setTestCode(testCode);
        test.setSample(sample);
        test.setTestType(testType);
        test.setStatus(Test.TestStatus.ORDERED);
        test.setOrderedDate(LocalDateTime.now());

        // Set ordered by user if provided
        if (StringUtils.hasText(request.getOrderedByUuid())) {
            User orderedBy = findUserByUuid(request.getOrderedByUuid());
            test.setOrderedBy(orderedBy);
        }

        Test savedTest = testRepository.save(test);
        log.info("Test created successfully with UUID: {} and code: {}", savedTest.getUuid(), savedTest.getTestCode());

        // Audit logging
        auditService.logCreate("TEST", savedTest.getUuid(), getCurrentUsername());

        return testMapper.toResponse(savedTest);
    }

    @Override
    public TestResponse updateTest(String uuid, TestRequest request) {
        log.info("Updating test with UUID: {}", uuid);

        Test test = findTestByUuid(uuid);

        // Validate test data
        validateTestData(request);

        // Track changes for audit
        String changes = buildChangeLog(test, request);

        // Update test fields
        testMapper.updateEntityFromRequest(request, test);
        Test updatedTest = testRepository.save(test);

        log.info("Test updated successfully: {}", uuid);
        auditService.logUpdate("TEST", uuid, getCurrentUsername(), changes);

        return testMapper.toResponse(updatedTest);
    }

    @Override
    @Transactional(readOnly = true)
    public TestResponse getTestByUuid(String uuid) {
        log.debug("Fetching test by UUID: {}", uuid);

        Test test = findTestByUuid(uuid);
        auditService.logAccess("TEST", uuid, getCurrentUsername());

        return testMapper.toResponse(test);
    }

    @Override
    @Transactional(readOnly = true)
    public TestResponse getTestByCode(String testCode) {
        log.debug("Fetching test by code: {}", testCode);

        Test test = testRepository.findByTestCodeAndDeletedFalse(testCode)
            .orElseThrow(() -> {
                log.error("Test not found with code: {}", testCode);
                return new ResourceNotFoundException("Test not found with code: " + testCode);
            });

        auditService.logAccess("TEST", test.getUuid(), getCurrentUsername());
        return testMapper.toResponse(test);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getAllTests(Pageable pageable) {
        log.debug("Fetching all active tests, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Test> tests = testRepository.findAllActive(pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> searchTests(String keyword, Pageable pageable) {
        log.debug("Searching tests with keyword: {}", keyword);

        if (!StringUtils.hasText(keyword)) {
            return getAllTests(pageable);
        }

        Page<Test> tests = testRepository.searchActiveTests(keyword.trim(), pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getTestsBySample(String sampleUuid, Pageable pageable) {
        log.debug("Fetching tests by sample UUID: {}", sampleUuid);

        Sample sample = findSampleByUuid(sampleUuid);
        Page<Test> tests = testRepository.findBySampleAndDeletedFalse(sample, pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getTestsByPatient(String patientUuid, Pageable pageable) {
        log.debug("Fetching tests by patient UUID: {}", patientUuid);

        // This requires joining through sample to patient
        Page<Test> tests = testRepository.findByPatientUuidAndDeletedFalse(patientUuid, pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getTestsByStatus(Test.TestStatus status, Pageable pageable) {
        log.debug("Fetching tests by status: {}", status);

        Page<Test> tests = testRepository.findByStatusAndDeletedFalse(status, pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getTestsByType(String testTypeUuid, Pageable pageable) {
        log.debug("Fetching tests by test type UUID: {}", testTypeUuid);

        TestType testType = findTestTypeByUuid(testTypeUuid);
        Page<Test> tests = testRepository.findByTestTypeAndDeletedFalse(testType, pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getTestsByOrderedDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.debug("Fetching tests by ordered date range: {} to {}", startDate, endDate);

        Page<Test> tests = testRepository.findByOrderedDateBetweenAndDeletedFalse(startDate, endDate, pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getCriticalTests(Pageable pageable) {
        log.debug("Fetching critical tests");

        Page<Test> tests = testRepository.findByCriticalFlagTrueAndDeletedFalse(pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getAbnormalTests(Pageable pageable) {
        log.debug("Fetching abnormal tests");

        Page<Test> tests = testRepository.findByAbnormalFlagTrueAndDeletedFalse(pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    public TestResponse updateTestStatus(String uuid, Test.TestStatus status) {
        log.info("Updating test status to {} for UUID: {}", status, uuid);

        Test test = findTestByUuid(uuid);
        Test.TestStatus oldStatus = test.getStatus();

        test.setStatus(status);
        Test updatedTest = testRepository.save(test);

        log.info("Test status updated successfully: {}", uuid);
        auditService.logTestStatusChange(uuid, oldStatus.name(), status.name(), getCurrentUsername());

        return testMapper.toResponse(updatedTest);
    }

    @Override
    public TestResponse startTest(String uuid, String performedBy) {
        log.info("Starting test with UUID: {}", uuid);

        Test test = findTestByUuid(uuid);

        // Validate test can be started
        if (test.getStatus() != Test.TestStatus.ORDERED &&
            test.getStatus() != Test.TestStatus.SPECIMEN_COLLECTED) {
            throw new ValidationException("Test cannot be started in current status: " + test.getStatus());
        }

        User performer = findUserByUuid(performedBy);

        test.setStatus(Test.TestStatus.IN_PROGRESS);
        test.setPerformedBy(performer);
        test.setPerformedDate(LocalDateTime.now());

        Test updatedTest = testRepository.save(test);

        log.info("Test started successfully: {}", uuid);
        auditService.logTestStatusChange(uuid, "ORDERED", "IN_PROGRESS", getCurrentUsername());

        return testMapper.toResponse(updatedTest);
    }

    @Override
    public TestResponse completeTest(String uuid) {
        log.info("Completing test with UUID: {}", uuid);

        Test test = findTestByUuid(uuid);

        // Validate test can be completed
        if (test.getStatus() != Test.TestStatus.IN_PROGRESS) {
            throw new ValidationException("Test cannot be completed in current status: " + test.getStatus());
        }

        test.setStatus(Test.TestStatus.COMPLETED);
        Test updatedTest = testRepository.save(test);

        log.info("Test completed successfully: {}", uuid);
        auditService.logTestStatusChange(uuid, "IN_PROGRESS", "COMPLETED", getCurrentUsername());

        return testMapper.toResponse(updatedTest);
    }

    @Override
    public TestResponse verifyTest(String uuid, String verifiedBy) {
        log.info("Verifying test with UUID: {}", uuid);

        Test test = findTestByUuid(uuid);

        // Validate test can be verified
        if (test.getStatus() != Test.TestStatus.COMPLETED) {
            throw new ValidationException("Test must be completed before verification");
        }

        User verifier = findUserByUuid(verifiedBy);

        test.setStatus(Test.TestStatus.VERIFIED);
        test.setVerifiedBy(verifier);
        test.setVerifiedDate(LocalDateTime.now());

        Test updatedTest = testRepository.save(test);

        log.info("Test verified successfully: {}", uuid);
        auditService.logTestStatusChange(uuid, "COMPLETED", "VERIFIED", getCurrentUsername());

        return testMapper.toResponse(updatedTest);
    }

    @Override
    public TestResponse cancelTest(String uuid, String reason) {
        log.info("Cancelling test with UUID: {}", uuid);

        Test test = findTestByUuid(uuid);

        if (!StringUtils.hasText(reason)) {
            throw new ValidationException("Cancellation reason is required");
        }

        Test.TestStatus oldStatus = test.getStatus();
        test.setStatus(Test.TestStatus.CANCELLED);
        test.setComments(test.getComments() + "\nCancelled: " + reason);

        Test updatedTest = testRepository.save(test);

        log.info("Test cancelled successfully: {}", uuid);
        auditService.logTestStatusChange(uuid, oldStatus.name(), "CANCELLED", getCurrentUsername());
        auditService.logUpdate("TEST", uuid, getCurrentUsername(), "Test cancelled: " + reason);

        return testMapper.toResponse(updatedTest);
    }

    @Override
    public TestResponse addTestResult(String uuid, String resultValue, String resultUnit, Test.ResultInterpretation interpretation) {
        log.info("Adding test result for UUID: {}", uuid);

        Test test = findTestByUuid(uuid);

        test.setResultValue(resultValue);
        test.setResultUnit(resultUnit);
        test.setResultInterpretation(interpretation);

        // Set flags based on interpretation
        if (interpretation == Test.ResultInterpretation.CRITICAL) {
            test.setCriticalFlag(true);
        }
        if (interpretation == Test.ResultInterpretation.ABNORMAL) {
            test.setAbnormalFlag(true);
        }

        Test updatedTest = testRepository.save(test);

        log.info("Test result added successfully: {}", uuid);
        auditService.logUpdate("TEST", uuid, getCurrentUsername(),
            String.format("Result added: %s %s (%s)", resultValue, resultUnit, interpretation));

        return testMapper.toResponse(updatedTest);
    }

    @Override
    public void deleteTest(String uuid) {
        log.info("Soft deleting test with UUID: {}", uuid);

        Test test = findTestByUuid(uuid);
        test.setDeleted(true);
        testRepository.save(test);

        log.info("Test soft deleted successfully: {}", uuid);
        auditService.logDelete("TEST", uuid, getCurrentUsername());
    }

    @Override
    public String generateTestCode() {
        String testCode;
        do {
            // Format: TST-YYYYMMDD-XXXXX (where XXXXX is random)
            String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String randomPart = String.format("%05d", new Random().nextInt(100000));
            testCode = "TST-" + datePart + "-" + randomPart;
        } while (testRepository.existsByTestCode(testCode));

        log.debug("Generated test code: {}", testCode);
        return testCode;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByTestCode(String testCode) {
        return testRepository.existsByTestCode(testCode);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTestStatistics() {
        log.debug("Calculating test statistics");

        Map<String, Object> stats = new HashMap<>();
        long totalTests = testRepository.count();

        stats.put("totalTests", totalTests);
        stats.put("orderedTests", testRepository.countByStatusAndDeletedFalse(Test.TestStatus.ORDERED));
        stats.put("inProgressTests", testRepository.countByStatusAndDeletedFalse(Test.TestStatus.IN_PROGRESS));
        stats.put("completedTests", testRepository.countByStatusAndDeletedFalse(Test.TestStatus.COMPLETED));
        stats.put("verifiedTests", testRepository.countByStatusAndDeletedFalse(Test.TestStatus.VERIFIED));
        stats.put("criticalTests", testRepository.countByCriticalFlagTrueAndDeletedFalse());
        stats.put("abnormalTests", testRepository.countByAbnormalFlagTrueAndDeletedFalse());
        stats.put("timestamp", LocalDateTime.now());

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getPendingTests(Pageable pageable) {
        log.debug("Fetching pending tests");

        // Tests that need attention - ordered or in progress
        Page<Test> tests = testRepository.findByStatusInAndDeletedFalse(
            java.util.Arrays.asList(Test.TestStatus.ORDERED, Test.TestStatus.IN_PROGRESS),
            pageable
        );
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TestResponse> getOverdueTests(Pageable pageable) {
        log.debug("Fetching overdue tests");

        // This would require custom logic based on turnaround time
        // For now, returning pending tests - implement custom query
        return getPendingTests(pageable);
    }

    @Override
    public void validateTestData(TestRequest request) {
        log.debug("Validating test data");

        if (!StringUtils.hasText(request.getSampleUuid())) {
            throw new ValidationException("Sample UUID is required");
        }

        if (!StringUtils.hasText(request.getTestTypeUuid())) {
            throw new ValidationException("Test type UUID is required");
        }

        log.debug("Test data validation successful");
    }

    // Helper methods

    private Test findTestByUuid(String uuid) {
        return testRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Test not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Test not found with UUID: " + uuid);
            });
    }

    private Sample findSampleByUuid(String uuid) {
        return sampleRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Sample not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Sample not found with UUID: " + uuid);
            });
    }

    private TestType findTestTypeByUuid(String uuid) {
        return testTypeRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Test type not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Test type not found with UUID: " + uuid);
            });
    }

    private User findUserByUuid(String uuid) {
        return userRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("User not found with UUID: {}", uuid);
                return new ResourceNotFoundException("User not found with UUID: " + uuid);
            });
    }

    private String buildChangeLog(Test test, TestRequest request) {
        StringBuilder changes = new StringBuilder();

        if (test.getStatus() != request.getStatus()) {
            changes.append("Status changed from '").append(test.getStatus())
                .append("' to '").append(request.getStatus()).append("'; ");
        }

        return changes.toString();
    }

    private String getCurrentUsername() {
        // In a real application, get from SecurityContext
        return "system";
    }
}
