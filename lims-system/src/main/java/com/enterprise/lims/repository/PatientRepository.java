package com.enterprise.lims.repository;

import com.enterprise.lims.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Patient entity
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByMedicalRecordNumber(String medicalRecordNumber);

    Optional<Patient> findByUuid(String uuid);

    Optional<Patient> findByUuidAndDeletedFalse(String uuid);

    Optional<Patient> findByMedicalRecordNumberAndDeletedFalse(String medicalRecordNumber);

    boolean existsByMedicalRecordNumber(String medicalRecordNumber);

    boolean existsByEmail(String email);

    @Query("SELECT p FROM Patient p WHERE p.deleted = false AND p.isActive = true")
    Page<Patient> findAllActive(Pageable pageable);

    @Query("SELECT p FROM Patient p WHERE p.deleted = false AND " +
           "(LOWER(p.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.medicalRecordNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.phoneNumber) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Patient> searchActivePatients(@Param("keyword") String keyword, Pageable pageable);
}
