package com.edutarget.service.contract;

import com.edutarget.dto.CourseDto;
import com.edutarget.dto.CreateCourseRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CourseService {
    CourseDto create(CreateCourseRequest req);
    CourseDto getById(Long id);
    CourseDto getByCode(String courseCode);
    CourseDto update(String courseCode, CreateCourseRequest req);
    void delete(String courseCode);
    Page<CourseDto> list(Pageable pageable);
}
