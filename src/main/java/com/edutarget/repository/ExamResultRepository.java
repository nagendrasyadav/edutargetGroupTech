package com.edutarget.repository;

import com.edutarget.entity.ExamResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {
    List<ExamResult> findByAttemptId(Long attemptId);
    void deleteByAttemptId(Long attemptId);
}
