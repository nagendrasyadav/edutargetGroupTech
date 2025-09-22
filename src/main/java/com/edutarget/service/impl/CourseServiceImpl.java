package com.edutarget.service.impl;

import com.edutarget.service.contract.AuditService;
import com.edutarget.exception.ConflictException;
import com.edutarget.exception.NotFoundException;
import com.edutarget.dto.CourseDto;
import com.edutarget.dto.CreateCourseRequest;
import com.edutarget.entity.Course;
import com.edutarget.mapper.CourseMapper;
import com.edutarget.repository.CourseRepository;
import com.edutarget.service.contract.CourseService;
import com.edutarget.util.IdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {
    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;
    private final IdGeneratorUtil idGeneratorUtil;
    private final AuditService auditService;

    @Override
    @Transactional
    public CourseDto create(CreateCourseRequest req) {
        Course c = CourseMapper.fromCreate(req);
        // generate unique code
        String code = idGeneratorUtil.generateCourseCode(req.getName(), req.getAcademicYear());
        if (courseRepository.existsByCourseCode(code)) {
            throw new ConflictException("Course code collision, try again");
        }
        c.setCourseCode(code);
        Course saved = courseRepository.save(c);
//        log.info("User created: userCode={}, username={}", saved.getUserCode(), saved.getUsername());
//
//        auditService.logCreate(actorUserId, actorUserCode, "STAFF", saved.getId(), saved.getUserCode(), null, saved);
//        auditService.log("Course", code, "CREATE", "SYSTEM", null, "Created course " + req.getName());
        return CourseMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDto getById(Long id) {
        Course c = courseRepository.findById(id).orElseThrow(() -> new NotFoundException("Course not found"));
        //auditService.log("Course", String.valueOf(id), "READ", "SYSTEM", null, "Fetched course");
        return CourseMapper.toDto(c);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDto getByCode(String courseCode) {
        Course c = courseRepository.findByCourseCode(courseCode).orElseThrow(() -> new NotFoundException("Course not found"));
        //auditService.log("Course", courseCode, "READ", "SYSTEM", null, "Fetched course");
        return CourseMapper.toDto(c);
    }

    @Override
    @Transactional
    public CourseDto update(String courseCode, CreateCourseRequest req) {
        Course c = courseRepository.findByCourseCode(courseCode).orElseThrow(() -> new NotFoundException("Course not found"));
        c.setName(req.getName().trim());
        c.setDescription(req.getDescription());
        c.setAcademicYear(req.getAcademicYear().trim());
        Course saved = courseRepository.save(c);
       // auditService.log("Course", courseCode, "UPDATE", "SYSTEM", null, "Updated course");
        return CourseMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(String courseCode) {
        Course c = courseRepository.findByCourseCode(courseCode).orElseThrow(() -> new NotFoundException("Course not found"));
        courseRepository.delete(c);
        //auditService.log("Course", courseCode, "DELETE", "SYSTEM", null, "Deleted course");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseDto> list(Pageable pageable) {
        Page<Course> p = courseRepository.findAll(pageable);
        return p.map(CourseMapper::toDto);
    }
}
