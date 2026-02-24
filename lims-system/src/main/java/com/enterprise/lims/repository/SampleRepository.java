package com.enterprise.lims.repository;

import com.enterprise.lims.entity.Sample;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository interface for Sample entity
 */
@Repository
public interface SampleRepository extends JpaRepository<Sample, Long> {

    Optional<Sample> findByBarcodeNumber(String barcodeNumber);

    Optional<Sample> findByUuid(String uuid);

    Optional<Sample> findByUuidAndDeletedFalse(String uuid);

    Optional<Sample> findByBarcodeNumberAndDeletedFalse(String barcodeNumber);

    boolean existsByBarcodeNumber(String barcodeNumber);

    @Query("SELECT s FROM Sample s WHERE s.deleted = false")
    Page<Sample> findAllActive(Pageable pageable);

    @Query("SELECT s FROM Sample s WHERE s.patient.id = :patientId AND s.deleted = false")
    Page<Sample> findByPatientId(@Param("patientId") Long patientId, Pageable pageable);

    @Query("SELECT s FROM Sample s WHERE s.status = :status AND s.deleted = false")
    Page<Sample> findByStatus(@Param("status") Sample.SampleStatus status, Pageable pageable);

    @Query("SELECT s FROM Sample s WHERE s.collectionDate BETWEEN :startDate AND :endDate AND s.deleted = false")
    Page<Sample> findByCollectionDateBetween(@Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate,
                                              Pageable pageable);
}
