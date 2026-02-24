package com.enterprise.lims.controller;

import com.enterprise.lims.dto.request.TestRequest;
import com.enterprise.lims.dto.response.TestResponse;
import com.enterprise.lims.service.TestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for laboratory test management operations
 * Handles CRUD operations, test execution workflow, and result management
 */
@RestController
@RequestMapping("/api/tests")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Test Management", description = "Laboratory Test CRUD and Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class TestController {

    private final TestService testService;

    @PostMapping
    @Operation(
            summary = "Create new test",
            description = "Order a new laboratory test for a sample"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Test created successfully",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<TestResponse> createTest(
            @Valid @RequestBody TestRequest request
    ) {
        log.info("Creating new test for sample: {}", request.getSampleUuid());
        TestResponse response = testService.createTest(request);
        log.info("Test created successfully with UUID: {} and code: {}", response.getUuid(), response.getTestCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{uuid}")
    @Operation(
            summary = "Update test",
            description = "Update existing test information"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test updated successfully",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<TestResponse> updateTest(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid,
            @Valid @RequestBody TestRequest request
    ) {
        log.info("Updating test: {}", uuid);
        TestResponse response = testService.updateTest(uuid, request);
        log.info("Test updated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{uuid}")
    @Operation(
            summary = "Get test by UUID",
            description = "Retrieve test details by UUID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test found",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<TestResponse> getTestByUuid(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Fetching test by UUID: {}", uuid);
        TestResponse response = testService.getTestByUuid(uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{testCode}")
    @Operation(
            summary = "Get test by code",
            description = "Retrieve test details by test code"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test found",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<TestResponse> getTestByCode(
            @Parameter(description = "Test code", required = true)
            @PathVariable String testCode
    ) {
        log.info("Fetching test by code: {}", testCode);
        TestResponse response = testService.getTestByCode(testCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all tests",
            description = "Retrieve all tests with pagination and sorting"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<TestResponse>> getAllTests(
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching all tests with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<TestResponse> tests = testService.getAllTests(pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search tests",
            description = "Search tests by keyword (test code, patient name, sample barcode) with pagination"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<TestResponse>> searchTests(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam String keyword,
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Searching tests with keyword: {}", keyword);
        Page<TestResponse> tests = testService.searchTests(keyword, pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/sample/{sampleUuid}")
    @Operation(
            summary = "Get tests by sample",
            description = "Retrieve all tests for a specific sample"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<TestResponse>> getTestsBySample(
            @Parameter(description = "Sample UUID", required = true)
            @PathVariable String sampleUuid,
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching tests for sample: {}", sampleUuid);
        Page<TestResponse> tests = testService.getTestsBySample(sampleUuid, pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/patient/{patientUuid}")
    @Operation(
            summary = "Get tests by patient",
            description = "Retrieve all tests for a specific patient"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<TestResponse>> getTestsByPatient(
            @Parameter(description = "Patient UUID", required = true)
            @PathVariable String patientUuid,
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching tests for patient: {}", patientUuid);
        Page<TestResponse> tests = testService.getTestsByPatient(patientUuid, pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/status/{status}")
    @Operation(
            summary = "Get tests by status",
            description = "Retrieve all tests with a specific status"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<TestResponse>> getTestsByStatus(
            @Parameter(description = "Test status (ORDERED, SPECIMEN_COLLECTED, IN_PROGRESS, COMPLETED, VERIFIED, REPORTED, CANCELLED, ON_HOLD)", required = true)
            @PathVariable String status,
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching tests by status: {}", status);
        Page<TestResponse> tests = testService.getTestsByStatus(status, pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/type/{testTypeUuid}")
    @Operation(
            summary = "Get tests by type",
            description = "Retrieve all tests of a specific type"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<TestResponse>> getTestsByType(
            @Parameter(description = "Test type UUID", required = true)
            @PathVariable String testTypeUuid,
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching tests by type: {}", testTypeUuid);
        Page<TestResponse> tests = testService.getTestsByType(testTypeUuid, pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/filter/ordered-date")
    @Operation(
            summary = "Get tests by ordered date range",
            description = "Retrieve tests ordered within a specific date range"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<TestResponse>> getTestsByOrderedDateRange(
            @Parameter(description = "Start date-time (ISO format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date-time (ISO format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching tests by ordered date range: {} to {}", startDate, endDate);
        Page<TestResponse> tests = testService.getTestsByOrderedDateRange(startDate, endDate, pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/critical")
    @Operation(
            summary = "Get critical tests",
            description = "Retrieve all tests with critical results"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Critical tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<TestResponse>> getCriticalTests(
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching critical tests");
        Page<TestResponse> tests = testService.getCriticalTests(pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/abnormal")
    @Operation(
            summary = "Get abnormal tests",
            description = "Retrieve all tests with abnormal results"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Abnormal tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<TestResponse>> getAbnormalTests(
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching abnormal tests");
        Page<TestResponse> tests = testService.getAbnormalTests(pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/pending")
    @Operation(
            summary = "Get pending tests",
            description = "Retrieve all tests requiring attention (in-progress or pending completion)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pending tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<TestResponse>> getPendingTests(
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        log.info("Fetching pending tests");
        Page<TestResponse> tests = testService.getPendingTests(pageable);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/overdue")
    @Operation(
            summary = "Get overdue tests",
            description = "Retrieve all tests that are past their expected completion time"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Overdue tests retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Page<TestResponse>> getOverdueTests(
            @PageableDefault(size = 20, sort = "orderedDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        log.info("Fetching overdue tests");
        Page<TestResponse> tests = testService.getOverdueTests(pageable);
        return ResponseEntity.ok(tests);
    }

    @DeleteMapping("/{uuid}")
    @Operation(
            summary = "Delete test",
            description = "Soft delete a test (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Test deleted successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteTest(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Deleting test: {}", uuid);
        testService.deleteTest(uuid);
        log.info("Test deleted successfully: {}", uuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}/status")
    @Operation(
            summary = "Update test status",
            description = "Update the status of a test"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test status updated successfully",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<TestResponse> updateTestStatus(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "New status", required = true)
            @RequestParam String status
    ) {
        log.info("Updating test status: {} to {}", uuid, status);
        TestResponse response = testService.updateTestStatus(uuid, status);
        log.info("Test status updated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/start")
    @Operation(
            summary = "Start test",
            description = "Begin performing a test"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test started successfully",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<TestResponse> startTest(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "User UUID who is performing the test", required = true)
            @RequestParam String performedBy
    ) {
        log.info("Starting test: {} by user: {}", uuid, performedBy);
        TestResponse response = testService.startTest(uuid, performedBy);
        log.info("Test started successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/complete")
    @Operation(
            summary = "Complete test",
            description = "Mark test as completed"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test completed successfully",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<TestResponse> completeTest(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Completing test: {}", uuid);
        TestResponse response = testService.completeTest(uuid);
        log.info("Test completed successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/verify")
    @Operation(
            summary = "Verify test results",
            description = "Verify and approve test results"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test verified successfully",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<TestResponse> verifyTest(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "User UUID who is verifying", required = true)
            @RequestParam String verifiedBy
    ) {
        log.info("Verifying test: {} by user: {}", uuid, verifiedBy);
        TestResponse response = testService.verifyTest(uuid, verifiedBy);
        log.info("Test verified successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/cancel")
    @Operation(
            summary = "Cancel test",
            description = "Cancel a test with a reason"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test cancelled successfully",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<TestResponse> cancelTest(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "Cancellation reason", required = true)
            @RequestParam String reason
    ) {
        log.info("Cancelling test: {} with reason: {}", uuid, reason);
        TestResponse response = testService.cancelTest(uuid, reason);
        log.info("Test cancelled successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/result")
    @Operation(
            summary = "Add test result",
            description = "Add or update test result values"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test result added successfully",
                    content = @Content(schema = @Schema(implementation = TestResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<TestResponse> addTestResult(
            @Parameter(description = "Test UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "Result value", required = true)
            @RequestParam String resultValue,
            @Parameter(description = "Result unit")
            @RequestParam(required = false) String resultUnit,
            @Parameter(description = "Result interpretation (NORMAL, ABNORMAL, CRITICAL, BORDERLINE, NOT_APPLICABLE)")
            @RequestParam(required = false) String interpretation
    ) {
        log.info("Adding result to test: {}", uuid);
        TestResponse response = testService.addTestResult(uuid, resultValue, resultUnit, interpretation);
        log.info("Test result added successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/code/{testCode}")
    @Operation(
            summary = "Check test code availability",
            description = "Check if a test code already exists"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Availability check completed",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Map<String, Boolean>> checkTestCodeExists(
            @Parameter(description = "Test code to check", required = true)
            @PathVariable String testCode
    ) {
        boolean exists = testService.existsByTestCode(testCode);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        response.put("available", !exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/generate-code")
    @Operation(
            summary = "Generate test code",
            description = "Generate a unique test code"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Test code generated successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Map<String, String>> generateTestCode() {
        log.info("Generating new test code");
        String testCode = testService.generateTestCode();
        Map<String, String> response = new HashMap<>();
        response.put("testCode", testCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @Operation(
            summary = "Get test statistics",
            description = "Retrieve comprehensive test statistics"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Map<String, Object>> getTestStatistics() {
        log.info("Fetching test statistics");
        Map<String, Object> statistics = testService.getTestStatistics();
        return ResponseEntity.ok(statistics);
    }
}
