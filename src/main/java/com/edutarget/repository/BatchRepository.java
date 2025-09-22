package com.edutarget.repository;

import com.edutarget.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    Page<Batch> findByCourseId(Long courseId, Pageable pageable);
    Page<Batch> findByFacultyId(Long facultyId, Pageable pageable);
    Optional<Batch> findByBatchCode(String batchCode);
    Optional<Batch> findById(Long id);
}
