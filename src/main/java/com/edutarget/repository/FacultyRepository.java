package com.edutarget.repository;

import com.edutarget.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    Optional<Faculty> findByFacultyCode(String facultyCode);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
}
