package com.edutarget.mapper;

import com.edutarget.dto.SubjectDto;
import com.edutarget.dto.CreateSubjectRequest;
import com.edutarget.entity.Subject;
import com.edutarget.entity.Course;

public class SubjectMapper {
    public static SubjectDto toDto(Subject s) {
        if (s == null) return null;
        SubjectDto d = new SubjectDto();
        d.setId(s.getId());
        d.setSubjectCode(s.getSubjectCode());
        d.setName(s.getName());
        if (s.getCourse() != null) {
            d.setCourseId(s.getCourse().getId());
            d.setCourseCode(s.getCourse().getCourseCode());
        }
        d.setCreatedAt(s.getCreatedAt());
        d.setUpdatedAt(s.getUpdatedAt());
        return d;
    }

    public static Subject fromCreate(CreateSubjectRequest r, Course course) {
        return Subject.builder()
                .name(r.getName().trim())
                .course(course)
                .build();
    }
}
