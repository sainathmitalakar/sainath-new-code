package com.enterprise.lims.repository;

import com.enterprise.lims.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Report entity
 */
@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    Optional<Report> findByReportNumber(String reportNumber);

    Optional<Report> findByUuid(String uuid);

    Optional<Report> findByUuidAndDeletedFalse(String uuid);

    @Query("SELECT r FROM Report r WHERE r.deleted = false")
    Page<Report> findAllActive(Pageable pageable);

    @Query("SELECT r FROM Report r WHERE r.test.id = :testId AND r.deleted = false")
    Page<Report> findByTestId(@Param("testId") Long testId, Pageable pageable);

    @Query("SELECT r FROM Report r WHERE r.patient.id = :patientId AND r.deleted = false")
    Page<Report> findByPatientId(@Param("patientId") Long patientId, Pageable pageable);

    @Query("SELECT r FROM Report r WHERE r.status = :status AND r.deleted = false")
    Page<Report> findByStatus(@Param("status") Report.ReportStatus status, Pageable pageable);
}
