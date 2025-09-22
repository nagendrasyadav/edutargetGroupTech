package com.edutarget.repository;

import com.edutarget.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Page<Subject> findByCourseId(Long courseId, Pageable pageable);
    Optional<Subject> findBySubjectCode(String subjectCode);
    boolean existsByNameAndCourseId(String name, Long courseId);

}
