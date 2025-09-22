package com.edutarget.mapper;

import com.edutarget.dto.*;
import com.edutarget.entity.Student;
import com.edutarget.enums.StudentStatus;

public class StudentMapper {

    public static StudentDto toDto(Student s) {
        return new StudentDto(
                s.getId(),
                s.getStudentCode(),
                s.getFirstName(),
                s.getLastName(),
                s.getDob(),
                s.getGender(),
                s.getEmail(),
                s.getPhone(),
                s.getAddress(),
                s.getCourseCode(),
                s.getAcademicYear(),
                s.getStatus(),
                s.getDiscountGiven(),
                s.getCreatedBy(),
                s.getCreatedByCode(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }

    public static Student fromCreate(CreateStudentRequest req) {
        return Student.builder()
                .firstName(req.getFirstName().trim())
                .lastName(req.getLastName())
                .dob(req.getDob())
                .gender(req.getGender())
                .email(req.getEmail() != null ? req.getEmail().trim().toLowerCase() : null)
                .phone(req.getPhone())
                .address(req.getAddress())
                .courseCode(req.getCourseCode().trim().toUpperCase())
                .academicYear(req.getAcademicYear().trim())
                .discountGiven(req.getDiscountGiven())
                .status(StudentStatus.ACTIVE)
                .build();
    }

    public static void updateFromDto(UpdateStudentRequest req, Student s) {
        s.setFirstName(req.getFirstName());
        s.setLastName(req.getLastName());
        s.setDob(req.getDob());
        s.setGender(req.getGender());
        s.setEmail(req.getEmail());
        s.setPhone(req.getPhone());
        s.setAddress(req.getAddress());
        s.setCourseCode(req.getCourseCode().trim().toUpperCase());
        s.setAcademicYear(req.getAcademicYear().trim());
        s.setStatus(req.getStatus());
        s.setDiscountGiven(req.getDiscountGiven());
    }
}
