package com.edutarget.repository;

import com.edutarget.entity.StudentFee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

import java.util.Optional;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    Optional<StudentFee> findByFeeCode(String feeCode);
    Optional<StudentFee> findByStudentCode(String studentCode);
    boolean existsByStudentIdAndCourseIdAndStatus(Long studentId, Long courseId, String status);
    Page<StudentFee> findByCourseCodeAndStatus(String courseCode, String status, Pageable pageable);

    @Query(value = "SELECT SUM(sf.pending_amount) FROM student_fee sf WHERE sf.course_code = :courseCode AND (:from IS NULL OR sf.created_at >= :from) AND (:to IS NULL OR sf.created_at <= :to)", nativeQuery = true)
    BigDecimal sumPendingByCourseBetween(@Param("courseCode") String courseCode,
                                         @Param("from") java.sql.Timestamp from,
                                         @Param("to") java.sql.Timestamp to);

    @Query(value = "SELECT COUNT(*) FROM student_fee sf WHERE sf.course_code = :courseCode AND sf.pending_amount > 0", nativeQuery = true)
    Long countStudentsWithPendingByCourse(@Param("courseCode") String courseCode);

    // Generic list of outstanding per course (useful)
    @Query(value = "SELECT sf.course_code, SUM(sf.pending_amount) AS total_outstanding, COUNT(*) AS students_with_pending " +
            "FROM student_fee sf WHERE sf.pending_amount > 0 GROUP BY sf.course_code", nativeQuery = true)
    List<Object[]> findOutstandingGroupedByCourse();
}
