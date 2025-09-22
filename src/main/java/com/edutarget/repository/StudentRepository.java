package com.edutarget.repository;

import com.edutarget.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Range;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentCode(String studentCode);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    // 🔹 For search (by firstName or lastName, case-insensitive, contains query)
    Page<Student> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName, Pageable pageable
    );

    // 🔹 For listing students by courseCode + academicYear
    Page<Student> findByCourseCodeAndAcademicYear(
            String courseCode, String academicYear, Pageable pageable
    );
}
