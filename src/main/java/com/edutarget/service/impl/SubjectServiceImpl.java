package com.edutarget.service.impl;

import com.edutarget.exception.NotFoundException;
import com.edutarget.dto.CreateSubjectRequest;
import com.edutarget.dto.SubjectDto;
import com.edutarget.entity.Course;
import com.edutarget.entity.Subject;
import com.edutarget.entity.User;
import com.edutarget.mapper.SubjectMapper;
import com.edutarget.repository.CourseRepository;
import com.edutarget.repository.SubjectRepository;
import com.edutarget.service.contract.AuditService;
import com.edutarget.service.contract.SubjectService;
import com.edutarget.service.contract.UserContextService;
import com.edutarget.util.IdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final IdGeneratorUtil idGeneratorUtil;
    private final AuditService auditService;
    private final UserContextService userContextService;

    private String actorCode() {
        return userContextService.getCurrentUser().map(User::getUserCode).orElse("SYSTEM");
    }

    private Long actorId() {
        return userContextService.getCurrentUser().map(User::getId).orElse(null);
    }

    @Override
    @Transactional
    public SubjectDto create(CreateSubjectRequest req) {
        // validate course exists
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new NotFoundException("Course not found"));

        // normalize name
        String name = req.getName() == null ? null : req.getName().trim();

        Subject subject = SubjectMapper.fromCreate(req, course);
        subject.setName(name);
        subject.setSubjectCode(idGeneratorUtil.generateSubjectCode(name));

        Subject saved = subjectRepository.save(subject);

//        auditService.log(
//                "Subject",
//                saved.getSubjectCode(),
//                "CREATE",
//                actorCode(),
//                actorId(),
//                "Created subject: " + saved.getName() + " (course: " + course.getCourseCode() + ")"
//        );

        return SubjectMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SubjectDto getById(Long id) {
        Subject s = subjectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Subject not found"));
       // auditService.log("Subject", String.valueOf(id), "READ", actorCode(), actorId(), "Fetched subject by id");
        return SubjectMapper.toDto(s);
    }

    @Override
    @Transactional(readOnly = true)
    public SubjectDto getByCode(String subjectCode) {
        Subject s = subjectRepository.findBySubjectCode(subjectCode)
                .orElseThrow(() -> new NotFoundException("Subject not found"));
       // auditService.log("Subject", subjectCode, "READ", actorCode(), actorId(), "Fetched subject by code");
        return SubjectMapper.toDto(s);
    }

    @Override
    @Transactional
    public SubjectDto update(String subjectCode, CreateSubjectRequest req) {
        Subject s = subjectRepository.findBySubjectCode(subjectCode)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        // validate course exists
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new NotFoundException("Course not found"));

        String name = req.getName() == null ? null : req.getName().trim();
        s.setName(name);
        s.setCourse(course);
        s.setUpdatedAt(java.time.Instant.now());

        Subject saved = subjectRepository.save(s);

       // auditService.log("Subject", subjectCode, "UPDATE", actorCode(), actorId(), "Updated subject: " + name);
        return SubjectMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(String subjectCode) {
        Subject s = subjectRepository.findBySubjectCode(subjectCode)
                .orElseThrow(() -> new NotFoundException("Subject not found"));
        subjectRepository.delete(s);
       // auditService.log("Subject", subjectCode, "DELETE", actorCode(), actorId(), "Deleted subject: " + s.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SubjectDto> listByCourse(Long courseId, Pageable pageable) {
        // if course doesn't exist we could either return empty page or throw not found.
        // Here we check existence for clarity:
        if (!courseRepository.existsById(courseId)) {
            throw new NotFoundException("Course not found");
        }

        Page<Subject> p = subjectRepository.findByCourseId(courseId, pageable);
        return p.map(SubjectMapper::toDto);
    }
}
