package com.edutarget.mapper;

import com.edutarget.dto.CourseDto;
import com.edutarget.dto.CreateCourseRequest;
import com.edutarget.entity.Course;

public class CourseMapper {
    public static CourseDto toDto(Course c) {
        if (c == null) return null;
        CourseDto d = new CourseDto();
        d.setId(c.getId());
        d.setCourseCode(c.getCourseCode());
        d.setName(c.getName());
        d.setDescription(c.getDescription());
        d.setAcademicYear(c.getAcademicYear());
        d.setCreatedAt(c.getCreatedAt());
        d.setUpdatedAt(c.getUpdatedAt());
        return d;
    }

    public static Course fromCreate(CreateCourseRequest r) {
        return Course.builder()
                .name(r.getName().trim())
                .description(r.getDescription())
                .academicYear(r.getAcademicYear().trim())
                .build();
    }
}
