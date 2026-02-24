package com.enterprise.lims.controller;

import com.enterprise.lims.dto.request.SampleRequest;
import com.enterprise.lims.dto.response.SampleResponse;
import com.enterprise.lims.service.SampleService;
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
 * REST Controller for sample management operations
 * Handles CRUD operations, sample tracking, and sample status management
 */
@RestController
@RequestMapping("/api/samples")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Sample Management", description = "Sample CRUD and Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class SampleController {

    private final SampleService sampleService;

    @PostMapping
    @Operation(
            summary = "Create new sample",
            description = "Register a new sample in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Sample created successfully",
                    content = @Content(schema = @Schema(implementation = SampleResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or sample already exists",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_PHLEBOTOMIST')")
    public ResponseEntity<SampleResponse> createSample(
            @Valid @RequestBody SampleRequest request
    ) {
        log.info("Creating new sample for patient: {}", request.getPatientUuid());
        SampleResponse response = sampleService.createSample(request);
        log.info("Sample created successfully with UUID: {} and barcode: {}", response.getUuid(), response.getBarcodeNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{uuid}")
    @Operation(
            summary = "Update sample",
            description = "Update existing sample information"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Sample updated successfully",
                    content = @Content(schema = @Schema(implementation = SampleResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sample not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<SampleResponse> updateSample(
            @Parameter(description = "Sample UUID", required = true)
            @PathVariable String uuid,
            @Valid @RequestBody SampleRequest request
    ) {
        log.info("Updating sample: {}", uuid);
        SampleResponse response = sampleService.updateSample(uuid, request);
        log.info("Sample updated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{uuid}")
    @Operation(
            summary = "Get sample by UUID",
            description = "Retrieve sample details by UUID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Sample found",
                    content = @Content(schema = @Schema(implementation = SampleResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sample not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<SampleResponse> getSampleByUuid(
            @Parameter(description = "Sample UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Fetching sample by UUID: {}", uuid);
        SampleResponse response = sampleService.getSampleByUuid(uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/barcode/{barcode}")
    @Operation(
            summary = "Get sample by barcode",
            description = "Retrieve sample details by barcode number"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Sample found",
                    content = @Content(schema = @Schema(implementation = SampleResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sample not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<SampleResponse> getSampleByBarcode(
            @Parameter(description = "Barcode number", required = true)
            @PathVariable String barcode
    ) {
        log.info("Fetching sample by barcode: {}", barcode);
        SampleResponse response = sampleService.getSampleByBarcode(barcode);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all samples",
            description = "Retrieve all samples with pagination and sorting"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Samples retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<SampleResponse>> getAllSamples(
            @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching all samples with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<SampleResponse> samples = sampleService.getAllSamples(pageable);
        return ResponseEntity.ok(samples);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search samples",
            description = "Search samples by keyword (barcode, patient name, MRN) with pagination"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<SampleResponse>> searchSamples(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam String keyword,
            @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Searching samples with keyword: {}", keyword);
        Page<SampleResponse> samples = sampleService.searchSamples(keyword, pageable);
        return ResponseEntity.ok(samples);
    }

    @GetMapping("/patient/{patientUuid}")
    @Operation(
            summary = "Get samples by patient",
            description = "Retrieve all samples for a specific patient"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Samples retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<SampleResponse>> getSamplesByPatient(
            @Parameter(description = "Patient UUID", required = true)
            @PathVariable String patientUuid,
            @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching samples for patient: {}", patientUuid);
        Page<SampleResponse> samples = sampleService.getSamplesByPatient(patientUuid, pageable);
        return ResponseEntity.ok(samples);
    }

    @GetMapping("/status/{status}")
    @Operation(
            summary = "Get samples by status",
            description = "Retrieve all samples with a specific status"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Samples retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<SampleResponse>> getSamplesByStatus(
            @Parameter(description = "Sample status (COLLECTED, IN_TRANSIT, RECEIVED, PROCESSING, STORED, REJECTED, DISPOSED)", required = true)
            @PathVariable String status,
            @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching samples by status: {}", status);
        Page<SampleResponse> samples = sampleService.getSamplesByStatus(status, pageable);
        return ResponseEntity.ok(samples);
    }

    @GetMapping("/type/{sampleType}")
    @Operation(
            summary = "Get samples by type",
            description = "Retrieve all samples of a specific type"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Samples retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<SampleResponse>> getSamplesByType(
            @Parameter(description = "Sample type (BLOOD, URINE, SERUM, PLASMA, TISSUE, SWAB, STOOL, SPUTUM, CEREBROSPINAL_FLUID, OTHER)", required = true)
            @PathVariable String sampleType,
            @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching samples by type: {}", sampleType);
        Page<SampleResponse> samples = sampleService.getSamplesByType(sampleType, pageable);
        return ResponseEntity.ok(samples);
    }

    @GetMapping("/filter/collection-date")
    @Operation(
            summary = "Get samples by collection date range",
            description = "Retrieve samples collected within a specific date range"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Samples retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<SampleResponse>> getSamplesByCollectionDateRange(
            @Parameter(description = "Start date-time (ISO format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date-time (ISO format)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching samples by collection date range: {} to {}", startDate, endDate);
        Page<SampleResponse> samples = sampleService.getSamplesByCollectionDateRange(startDate, endDate, pageable);
        return ResponseEntity.ok(samples);
    }

    @GetMapping("/priority/{priority}")
    @Operation(
            summary = "Get samples by priority",
            description = "Retrieve all samples with a specific priority level"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Samples retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<Page<SampleResponse>> getSamplesByPriority(
            @Parameter(description = "Priority (ROUTINE, URGENT, STAT)", required = true)
            @PathVariable String priority,
            @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        log.info("Fetching samples by priority: {}", priority);
        Page<SampleResponse> samples = sampleService.getSamplesByPriority(priority, pageable);
        return ResponseEntity.ok(samples);
    }

    @DeleteMapping("/{uuid}")
    @Operation(
            summary = "Delete sample",
            description = "Soft delete a sample (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Sample deleted successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sample not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteSample(
            @Parameter(description = "Sample UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Deleting sample: {}", uuid);
        sampleService.deleteSample(uuid);
        log.info("Sample deleted successfully: {}", uuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}/status")
    @Operation(
            summary = "Update sample status",
            description = "Update the status of a sample"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Sample status updated successfully",
                    content = @Content(schema = @Schema(implementation = SampleResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sample not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<SampleResponse> updateSampleStatus(
            @Parameter(description = "Sample UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "New status", required = true)
            @RequestParam String status
    ) {
        log.info("Updating sample status: {} to {}", uuid, status);
        SampleResponse response = sampleService.updateSampleStatus(uuid, status);
        log.info("Sample status updated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/receive")
    @Operation(
            summary = "Receive sample",
            description = "Mark sample as received in the laboratory"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Sample received successfully",
                    content = @Content(schema = @Schema(implementation = SampleResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sample not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<SampleResponse> receiveSample(
            @Parameter(description = "Sample UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "User UUID who received the sample", required = true)
            @RequestParam String receivedByUuid
    ) {
        log.info("Receiving sample: {} by user: {}", uuid, receivedByUuid);
        SampleResponse response = sampleService.receiveSample(uuid, receivedByUuid);
        log.info("Sample received successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/reject")
    @Operation(
            summary = "Reject sample",
            description = "Reject a sample with a reason"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Sample rejected successfully",
                    content = @Content(schema = @Schema(implementation = SampleResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sample not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN')")
    public ResponseEntity<SampleResponse> rejectSample(
            @Parameter(description = "Sample UUID", required = true)
            @PathVariable String uuid,
            @Parameter(description = "Rejection reason", required = true)
            @RequestParam String reason
    ) {
        log.info("Rejecting sample: {} with reason: {}", uuid, reason);
        SampleResponse response = sampleService.rejectSample(uuid, reason);
        log.info("Sample rejected successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/barcode/{barcode}")
    @Operation(
            summary = "Check barcode availability",
            description = "Check if a barcode number already exists"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Availability check completed",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_PHLEBOTOMIST')")
    public ResponseEntity<Map<String, Boolean>> checkBarcodeExists(
            @Parameter(description = "Barcode number to check", required = true)
            @PathVariable String barcode
    ) {
        boolean exists = sampleService.existsByBarcode(barcode);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        response.put("available", !exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/generate-barcode")
    @Operation(
            summary = "Generate barcode",
            description = "Generate a unique barcode number for a new sample"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Barcode generated successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_PHLEBOTOMIST')")
    public ResponseEntity<Map<String, String>> generateBarcodeNumber() {
        log.info("Generating new barcode");
        String barcode = sampleService.generateBarcodeNumber();
        Map<String, String> response = new HashMap<>();
        response.put("barcode", barcode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @Operation(
            summary = "Get sample statistics",
            description = "Retrieve comprehensive sample statistics"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<Map<String, Object>> getSampleStatistics() {
        log.info("Fetching sample statistics");
        Map<String, Object> statistics = sampleService.getSampleStatistics();
        return ResponseEntity.ok(statistics);
    }
}
