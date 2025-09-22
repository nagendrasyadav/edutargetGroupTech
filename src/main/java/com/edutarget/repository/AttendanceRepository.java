package com.edutarget.repository;

import com.edutarget.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.edutarget.entity.Attendance;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.sql.Timestamp;
import java.util.List;


import java.time.Instant;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findBySessionId(Long sessionId);
    Page<Attendance> findByStudentIdAndCreatedAtBetween(Long studentId, Instant from, Instant to, Pageable pageable);
    long countByStudentIdAndStatusAndCreatedAtBetween(Long studentId, String status, Instant from, Instant to);
    // Count grouped by date and status for a batch between dates
    @Query(value = "SELECT DATE(a.created_at) AS d, a.status, COUNT(*) AS cnt " +
            "FROM attendance a " +
            "WHERE a.batch_id = :batchId AND DATE(a.created_at) BETWEEN :from AND :to " +
            "GROUP BY DATE(a.created_at), a.status " +
            "ORDER BY DATE(a.created_at) ASC", nativeQuery = true)
    List<Object[]> countStatusByBatchAndDateBetween(@Param("batchId") Long batchId,
                                                    @Param("from") LocalDate from,
                                                    @Param("to") LocalDate to);
}
