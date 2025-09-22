package com.edutarget.repository;

import com.edutarget.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;
import java.util.List;
import java.math.BigDecimal;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    Optional<ExamAttempt> findByAttemptCode(String attemptCode);
    Optional<ExamAttempt> findByExamIdAndStudentCode(Long examId, String studentCode);
    List<ExamAttempt> findByExamId(@Param("examId") Long examId);

    @Query(value = "SELECT ea.total_score FROM exam_attempt ea WHERE ea.exam_id = :examId AND ea.total_score IS NOT NULL", nativeQuery = true)
    List<BigDecimal> findScoresByExamId(@Param("examId") Long examId);
}
