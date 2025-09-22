package com.edutarget.mapper;

import com.edutarget.dto.FacultyDto;
import com.edutarget.dto.CreateFacultyRequest;
import com.edutarget.entity.Faculty;

public class FacultyMapper {
    public static FacultyDto toDto(Faculty f) {
        if (f == null) return null;
        FacultyDto d = new FacultyDto();
        d.setId(f.getId());
        d.setFacultyCode(f.getFacultyCode());
        d.setName(f.getName());
        d.setEmail(f.getEmail());
        d.setPhone(f.getPhone());
        d.setSubjectSpecialization(f.getSubjectSpecialization());
        d.setCreatedAt(f.getCreatedAt());
        d.setUpdatedAt(f.getUpdatedAt());
        return d;
    }

    public static Faculty fromCreate(CreateFacultyRequest r) {
        return Faculty.builder()
                .name(r.getName().trim())
                .email(r.getEmail() != null ? r.getEmail().trim().toLowerCase() : null)
                .phone(r.getPhone())
                .subjectSpecialization(r.getSubjectSpecialization())
                .build();
    }
}
