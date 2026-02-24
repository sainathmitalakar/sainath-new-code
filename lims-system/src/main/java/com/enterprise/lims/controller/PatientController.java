package com.enterprise.lims.controller;

import com.enterprise.lims.dto.request.PatientRequest;
import com.enterprise.lims.dto.response.PatientResponse;
import com.enterprise.lims.service.PatientService;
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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for patient management operations
 * Handles CRUD operations, patient search, and patient statistics
 */
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Patient Management", description = "Patient CRUD and Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    @Operation(
            summary = "Create new patient",
            description = "Register a new patient in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Patient created successfully",
                    content = @Content(schema = @Schema(implementation = PatientResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or patient already exists",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_RECEPTIONIST')")
    public ResponseEntity<PatientResponse> createPatient(
            @Valid @RequestBody PatientRequest request
    ) {
        log.info("Creating new patient with MRN: {}", request.getMedicalRecordNumber());
        PatientResponse response = patientService.createPatient(request);
        log.info("Patient created successfully with UUID: {}", response.getUuid());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{uuid}")
    @Operation(
            summary = "Update patient",
            description = "Update existing patient information"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Patient updated successfully",
                    content = @Content(schema = @Schema(implementation = PatientResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Patient not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_RECEPTIONIST')")
    public ResponseEntity<PatientResponse> updatePatient(
            @Parameter(description = "Patient UUID", required = true)
            @PathVariable String uuid,
            @Valid @RequestBody PatientRequest request
    ) {
        log.info("Updating patient: {}", uuid);
        PatientResponse response = patientService.updatePatient(uuid, request);
        log.info("Patient updated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{uuid}")
    @Operation(
            summary = "Get patient by UUID",
            description = "Retrieve patient details by UUID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Patient found",
                    content = @Content(schema = @Schema(implementation = PatientResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Patient not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR')")
    public ResponseEntity<PatientResponse> getPatientByUuid(
            @Parameter(description = "Patient UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Fetching patient by UUID: {}", uuid);
        PatientResponse response = patientService.getPatientByUuid(uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/mrn/{mrn}")
    @Operation(
            summary = "Get patient by MRN",
            description = "Retrieve patient details by Medical Record Number"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Patient found",
                    content = @Content(schema = @Schema(implementation = PatientResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Patient not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR')")
    public ResponseEntity<PatientResponse> getPatientByMrn(
            @Parameter(description = "Medical Record Number", required = true)
            @PathVariable String mrn
    ) {
        log.info("Fetching patient by MRN: {}", mrn);
        PatientResponse response = patientService.getPatientByMrn(mrn);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all patients",
            description = "Retrieve all patients with pagination and sorting"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Patients retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<PatientResponse>> getAllPatients(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching all patients with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<PatientResponse> patients = patientService.getAllPatients(pageable);
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search patients",
            description = "Search patients by keyword (name, MRN, email, phone) with pagination"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_LAB_TECHNICIAN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<PatientResponse>> searchPatients(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam String keyword,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Searching patients with keyword: {}", keyword);
        Page<PatientResponse> patients = patientService.searchPatients(keyword, pageable);
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/filter/dob")
    @Operation(
            summary = "Get patients by date of birth range",
            description = "Retrieve patients born within a specific date range"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Patients retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<PatientResponse>> getPatientsByDateOfBirthRange(
            @Parameter(description = "Start date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 20, sort = "dateOfBirth", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        log.info("Fetching patients by DOB range: {} to {}", startDate, endDate);
        Page<PatientResponse> patients = patientService.getPatientsByDateOfBirthRange(startDate, endDate, pageable);
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/filter/gender/{gender}")
    @Operation(
            summary = "Get patients by gender",
            description = "Retrieve all patients of a specific gender"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Patients retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_DOCTOR')")
    public ResponseEntity<Page<PatientResponse>> getPatientsByGender(
            @Parameter(description = "Gender (MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY)", required = true)
            @PathVariable String gender,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.info("Fetching patients by gender: {}", gender);
        Page<PatientResponse> patients = patientService.getPatientsByGender(gender, pageable);
        return ResponseEntity.ok(patients);
    }

    @DeleteMapping("/{uuid}")
    @Operation(
            summary = "Delete patient",
            description = "Soft delete a patient (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Patient deleted successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Patient not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Insufficient permissions",
                    content = @Content
            )
    })
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deletePatient(
            @Parameter(description = "Patient UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Deleting patient: {}", uuid);
        patientService.deletePatient(uuid);
        log.info("Patient deleted successfully: {}", uuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}/activate")
    @Operation(
            summary = "Activate patient",
            description = "Activate a deactivated patient record"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Patient activated successfully",
                    content = @Content(schema = @Schema(implementation = PatientResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Patient not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<PatientResponse> activatePatient(
            @Parameter(description = "Patient UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Activating patient: {}", uuid);
        PatientResponse response = patientService.activatePatient(uuid);
        log.info("Patient activated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{uuid}/deactivate")
    @Operation(
            summary = "Deactivate patient",
            description = "Deactivate an active patient record"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Patient deactivated successfully",
                    content = @Content(schema = @Schema(implementation = PatientResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Patient not found",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER')")
    public ResponseEntity<PatientResponse> deactivatePatient(
            @Parameter(description = "Patient UUID", required = true)
            @PathVariable String uuid
    ) {
        log.info("Deactivating patient: {}", uuid);
        PatientResponse response = patientService.deactivatePatient(uuid);
        log.info("Patient deactivated successfully: {}", uuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/mrn/{mrn}")
    @Operation(
            summary = "Check MRN availability",
            description = "Check if a Medical Record Number already exists"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Availability check completed",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_RECEPTIONIST')")
    public ResponseEntity<Map<String, Boolean>> checkMrnExists(
            @Parameter(description = "Medical Record Number to check", required = true)
            @PathVariable String mrn
    ) {
        boolean exists = patientService.existsByMrn(mrn);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        response.put("available", !exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/generate-mrn")
    @Operation(
            summary = "Generate MRN",
            description = "Generate a unique Medical Record Number"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "MRN generated successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_RECEPTIONIST')")
    public ResponseEntity<Map<String, String>> generateMedicalRecordNumber() {
        log.info("Generating new MRN");
        String mrn = patientService.generateMedicalRecordNumber();
        Map<String, String> response = new HashMap<>();
        response.put("mrn", mrn);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @Operation(
            summary = "Get patient statistics",
            description = "Retrieve comprehensive patient statistics"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content
            )
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LAB_MANAGER', 'ROLE_DOCTOR')")
    public ResponseEntity<Map<String, Object>> getPatientStatistics() {
        log.info("Fetching patient statistics");
        Map<String, Object> statistics = patientService.getPatientStatistics();
        return ResponseEntity.ok(statistics);
    }
}
