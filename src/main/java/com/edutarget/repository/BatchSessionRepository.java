package com.edutarget.repository;

import com.edutarget.entity.BatchSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BatchSessionRepository extends JpaRepository<BatchSession, Long> {
    Optional<BatchSession> findBySessionCode(String sessionCode);
    List<BatchSession> findByBatchIdAndDateBetween(Long batchId, LocalDate from, LocalDate to);
}
