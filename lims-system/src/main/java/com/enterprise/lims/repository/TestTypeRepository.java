package com.enterprise.lims.repository;

import com.enterprise.lims.entity.TestType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for TestType entity
 */
@Repository
public interface TestTypeRepository extends JpaRepository<TestType, Long> {

    Optional<TestType> findByTestCode(String testCode);

    Optional<TestType> findByUuid(String uuid);

    Optional<TestType> findByUuidAndDeletedFalse(String uuid);

    @Query("SELECT t FROM TestType t WHERE t.deleted = false AND t.isActive = true")
    Page<TestType> findAllActive(Pageable pageable);

    @Query("SELECT t FROM TestType t WHERE t.category = :category AND t.deleted = false AND t.isActive = true")
    Page<TestType> findByCategory(@Param("category") String category, Pageable pageable);
}
