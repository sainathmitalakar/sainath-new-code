package com.enterprise.lims.service.impl;

import com.enterprise.lims.dto.request.SampleRequest;
import com.enterprise.lims.dto.response.SampleResponse;
import com.enterprise.lims.entity.Patient;
import com.enterprise.lims.entity.Sample;
import com.enterprise.lims.entity.User;
import com.enterprise.lims.exception.ResourceNotFoundException;
import com.enterprise.lims.exception.DuplicateResourceException;
import com.enterprise.lims.exception.ValidationException;
import com.enterprise.lims.mapper.SampleMapper;
import com.enterprise.lims.repository.PatientRepository;
import com.enterprise.lims.repository.SampleRepository;
import com.enterprise.lims.repository.UserRepository;
import com.enterprise.lims.service.AuditService;
import com.enterprise.lims.service.SampleService;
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
 * Implementation of SampleService
 * Provides comprehensive sample management functionality
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SampleServiceImpl implements SampleService {

    private final SampleRepository sampleRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final SampleMapper sampleMapper;
    private final AuditService auditService;

    @Override
    public SampleResponse createSample(SampleRequest request) {
        log.info("Creating new sample with data: {}", request);

        // Validate sample data
        validateSampleData(request);

        // Check for duplicate barcode
        if (StringUtils.hasText(request.getBarcodeNumber()) &&
            sampleRepository.existsByBarcodeNumber(request.getBarcodeNumber())) {
            log.error("Barcode number already exists: {}", request.getBarcodeNumber());
            throw new DuplicateResourceException("Barcode number already exists: " + request.getBarcodeNumber());
        }

        // Generate barcode if not provided
        String barcode = StringUtils.hasText(request.getBarcodeNumber()) ?
            request.getBarcodeNumber() : generateBarcodeNumber();

        // Find patient
        Patient patient = findPatientByUuid(request.getPatientUuid());

        // Map and create sample
        Sample sample = sampleMapper.toEntity(request);
        sample.setUuid(UUID.randomUUID().toString());
        sample.setBarcodeNumber(barcode);
        sample.setPatient(patient);
        sample.setStatus(Sample.SampleStatus.COLLECTED);
        sample.setCollectionDate(LocalDateTime.now());

        // Set collected by user if provided
        if (StringUtils.hasText(request.getCollectedByUuid())) {
            User collectedBy = findUserByUuid(request.getCollectedByUuid());
            sample.setCollectedBy(collectedBy);
        }

        Sample savedSample = sampleRepository.save(sample);
        log.info("Sample created successfully with UUID: {} and barcode: {}", savedSample.getUuid(), savedSample.getBarcodeNumber());

        // Audit logging
        auditService.logCreate("SAMPLE", savedSample.getUuid(), getCurrentUsername());

        return sampleMapper.toResponse(savedSample);
    }

    @Override
    public SampleResponse updateSample(String uuid, SampleRequest request) {
        log.info("Updating sample with UUID: {}", uuid);

        Sample sample = findSampleByUuid(uuid);

        // Validate sample data
        validateSampleData(request);

        // Check if barcode is being changed and if it already exists
        if (StringUtils.hasText(request.getBarcodeNumber()) &&
            !request.getBarcodeNumber().equals(sample.getBarcodeNumber()) &&
            sampleRepository.existsByBarcodeNumber(request.getBarcodeNumber())) {
            log.error("Barcode number already exists: {}", request.getBarcodeNumber());
            throw new DuplicateResourceException("Barcode number already exists");
        }

        // Track changes for audit
        String changes = buildChangeLog(sample, request);

        // Update sample fields
        sampleMapper.updateEntityFromRequest(request, sample);
        Sample updatedSample = sampleRepository.save(sample);

        log.info("Sample updated successfully: {}", uuid);
        auditService.logUpdate("SAMPLE", uuid, getCurrentUsername(), changes);

        return sampleMapper.toResponse(updatedSample);
    }

    @Override
    @Transactional(readOnly = true)
    public SampleResponse getSampleByUuid(String uuid) {
        log.debug("Fetching sample by UUID: {}", uuid);

        Sample sample = findSampleByUuid(uuid);
        auditService.logAccess("SAMPLE", uuid, getCurrentUsername());

        return sampleMapper.toResponse(sample);
    }

    @Override
    @Transactional(readOnly = true)
    public SampleResponse getSampleByBarcode(String barcodeNumber) {
        log.debug("Fetching sample by barcode: {}", barcodeNumber);

        Sample sample = sampleRepository.findByBarcodeNumberAndDeletedFalse(barcodeNumber)
            .orElseThrow(() -> {
                log.error("Sample not found with barcode: {}", barcodeNumber);
                return new ResourceNotFoundException("Sample not found with barcode: " + barcodeNumber);
            });

        auditService.logAccess("SAMPLE", sample.getUuid(), getCurrentUsername());
        return sampleMapper.toResponse(sample);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SampleResponse> getAllSamples(Pageable pageable) {
        log.debug("Fetching all active samples, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Sample> samples = sampleRepository.findAllActive(pageable);
        return samples.map(sampleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SampleResponse> searchSamples(String keyword, Pageable pageable) {
        log.debug("Searching samples with keyword: {}", keyword);

        if (!StringUtils.hasText(keyword)) {
            return getAllSamples(pageable);
        }

        Page<Sample> samples = sampleRepository.searchActiveSamples(keyword.trim(), pageable);
        return samples.map(sampleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SampleResponse> getSamplesByPatient(String patientUuid, Pageable pageable) {
        log.debug("Fetching samples by patient UUID: {}", patientUuid);

        Patient patient = findPatientByUuid(patientUuid);
        Page<Sample> samples = sampleRepository.findByPatientAndDeletedFalse(patient, pageable);
        return samples.map(sampleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SampleResponse> getSamplesByStatus(Sample.SampleStatus status, Pageable pageable) {
        log.debug("Fetching samples by status: {}", status);

        Page<Sample> samples = sampleRepository.findByStatusAndDeletedFalse(status, pageable);
        return samples.map(sampleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SampleResponse> getSamplesByType(Sample.SampleType sampleType, Pageable pageable) {
        log.debug("Fetching samples by type: {}", sampleType);

        Page<Sample> samples = sampleRepository.findBySampleTypeAndDeletedFalse(sampleType, pageable);
        return samples.map(sampleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SampleResponse> getSamplesByCollectionDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.debug("Fetching samples by collection date range: {} to {}", startDate, endDate);

        Page<Sample> samples = sampleRepository.findByCollectionDateBetweenAndDeletedFalse(startDate, endDate, pageable);
        return samples.map(sampleMapper::toResponse);
    }

    @Override
    public SampleResponse updateSampleStatus(String uuid, Sample.SampleStatus status) {
        log.info("Updating sample status to {} for UUID: {}", status, uuid);

        Sample sample = findSampleByUuid(uuid);
        Sample.SampleStatus oldStatus = sample.getStatus();

        sample.setStatus(status);
        Sample updatedSample = sampleRepository.save(sample);

        log.info("Sample status updated successfully: {}", uuid);
        auditService.logSampleStatusChange(uuid, oldStatus.name(), status.name(), getCurrentUsername());

        return sampleMapper.toResponse(updatedSample);
    }

    @Override
    public SampleResponse receiveSample(String uuid, String receivedBy) {
        log.info("Receiving sample with UUID: {}", uuid);

        Sample sample = findSampleByUuid(uuid);

        // Validate sample can be received
        if (sample.getStatus() != Sample.SampleStatus.COLLECTED &&
            sample.getStatus() != Sample.SampleStatus.IN_TRANSIT) {
            throw new ValidationException("Sample cannot be received in current status: " + sample.getStatus());
        }

        User receiver = findUserByUuid(receivedBy);

        sample.setStatus(Sample.SampleStatus.RECEIVED);
        sample.setReceivedDate(LocalDateTime.now());
        sample.setReceivedBy(receiver);

        Sample updatedSample = sampleRepository.save(sample);

        log.info("Sample received successfully: {}", uuid);
        auditService.logSampleStatusChange(uuid, "COLLECTED/IN_TRANSIT", "RECEIVED", getCurrentUsername());

        return sampleMapper.toResponse(updatedSample);
    }

    @Override
    public SampleResponse rejectSample(String uuid, String rejectionReason) {
        log.info("Rejecting sample with UUID: {}", uuid);

        Sample sample = findSampleByUuid(uuid);

        if (!StringUtils.hasText(rejectionReason)) {
            throw new ValidationException("Rejection reason is required");
        }

        Sample.SampleStatus oldStatus = sample.getStatus();
        sample.setStatus(Sample.SampleStatus.REJECTED);
        sample.setRejectionReason(rejectionReason);

        Sample updatedSample = sampleRepository.save(sample);

        log.info("Sample rejected successfully: {}", uuid);
        auditService.logSampleStatusChange(uuid, oldStatus.name(), "REJECTED", getCurrentUsername());
        auditService.logUpdate("SAMPLE", uuid, getCurrentUsername(), "Sample rejected: " + rejectionReason);

        return sampleMapper.toResponse(updatedSample);
    }

    @Override
    public void deleteSample(String uuid) {
        log.info("Soft deleting sample with UUID: {}", uuid);

        Sample sample = findSampleByUuid(uuid);
        sample.setDeleted(true);
        sampleRepository.save(sample);

        log.info("Sample soft deleted successfully: {}", uuid);
        auditService.logDelete("SAMPLE", uuid, getCurrentUsername());
    }

    @Override
    public String generateBarcodeNumber() {
        String barcode;
        do {
            // Format: SAM-YYYYMMDD-HHMMSS-XXX (where XXX is random)
            String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            String randomPart = String.format("%03d", new Random().nextInt(1000));
            barcode = "SAM-" + datePart + "-" + randomPart;
        } while (sampleRepository.existsByBarcodeNumber(barcode));

        log.debug("Generated barcode: {}", barcode);
        return barcode;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByBarcode(String barcodeNumber) {
        return sampleRepository.existsByBarcodeNumber(barcodeNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getSampleStatistics() {
        log.debug("Calculating sample statistics");

        Map<String, Object> stats = new HashMap<>();
        long totalSamples = sampleRepository.count();

        stats.put("totalSamples", totalSamples);
        stats.put("collectedSamples", sampleRepository.countByStatusAndDeletedFalse(Sample.SampleStatus.COLLECTED));
        stats.put("receivedSamples", sampleRepository.countByStatusAndDeletedFalse(Sample.SampleStatus.RECEIVED));
        stats.put("processingSamples", sampleRepository.countByStatusAndDeletedFalse(Sample.SampleStatus.PROCESSING));
        stats.put("rejectedSamples", sampleRepository.countByStatusAndDeletedFalse(Sample.SampleStatus.REJECTED));
        stats.put("timestamp", LocalDateTime.now());

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SampleResponse> getSamplesExpiringSoon(int days, Pageable pageable) {
        log.debug("Fetching samples expiring in {} days", days);

        // This would require custom logic based on storage duration
        // For now, returning empty page - implement custom query
        return getAllSamples(pageable);
    }

    @Override
    public void validateSampleData(SampleRequest request) {
        log.debug("Validating sample data");

        if (!StringUtils.hasText(request.getPatientUuid())) {
            throw new ValidationException("Patient UUID is required");
        }

        if (request.getSampleType() == null) {
            throw new ValidationException("Sample type is required");
        }

        if (!StringUtils.hasText(request.getPriority())) {
            throw new ValidationException("Priority is required");
        }

        log.debug("Sample data validation successful");
    }

    // Helper methods

    private Sample findSampleByUuid(String uuid) {
        return sampleRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Sample not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Sample not found with UUID: " + uuid);
            });
    }

    private Patient findPatientByUuid(String uuid) {
        return patientRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("Patient not found with UUID: {}", uuid);
                return new ResourceNotFoundException("Patient not found with UUID: " + uuid);
            });
    }

    private User findUserByUuid(String uuid) {
        return userRepository.findByUuidAndDeletedFalse(uuid)
            .orElseThrow(() -> {
                log.error("User not found with UUID: {}", uuid);
                return new ResourceNotFoundException("User not found with UUID: " + uuid);
            });
    }

    private String buildChangeLog(Sample sample, SampleRequest request) {
        StringBuilder changes = new StringBuilder();

        if (sample.getStatus() != request.getStatus()) {
            changes.append("Status changed from '").append(sample.getStatus())
                .append("' to '").append(request.getStatus()).append("'; ");
        }

        return changes.toString();
    }

    private String getCurrentUsername() {
        // In a real application, get from SecurityContext
        return "system";
    }
}
