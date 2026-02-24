package com.enterprise.lims.repository;

import com.enterprise.lims.entity.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Test entity
 */
@Repository
public interface TestRepository extends JpaRepository<Test, Long> {

    Optional<Test> findByTestCode(String testCode);

    Optional<Test> findByUuid(String uuid);

    Optional<Test> findByUuidAndDeletedFalse(String uuid);

    @Query("SELECT t FROM Test t WHERE t.deleted = false")
    Page<Test> findAllActive(Pageable pageable);

    @Query("SELECT t FROM Test t WHERE t.sample.id = :sampleId AND t.deleted = false")
    Page<Test> findBySampleId(@Param("sampleId") Long sampleId, Pageable pageable);

    @Query("SELECT t FROM Test t WHERE t.status = :status AND t.deleted = false")
    Page<Test> findByStatus(@Param("status") Test.TestStatus status, Pageable pageable);

    @Query("SELECT t FROM Test t WHERE t.sample.patient.id = :patientId AND t.deleted = false")
    Page<Test> findByPatientId(@Param("patientId") Long patientId, Pageable pageable);
}
