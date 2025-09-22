package com.edutarget.service.impl;

import com.edutarget.entity.User;
import com.edutarget.enums.StudentStatus;
import com.edutarget.exception.*;
import com.edutarget.dto.*;
import com.edutarget.entity.Student;
import com.edutarget.mapper.StudentMapper;
import com.edutarget.repository.StudentRepository;
import com.edutarget.service.contract.AuditService;
import com.edutarget.service.contract.StudentService;
import com.edutarget.util.IdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;
    private final IdGeneratorUtil idGeneratorUtil;
    private final AuditService auditService;

    @Override
    @Transactional
    public StudentDto create(CreateStudentRequest req,String actorUserCode, Long actorUserId) {
        if (req.getEmail() != null && studentRepository.existsByEmail(req.getEmail())) {
            throw new ConflictException("Email already exists");
        }
        if (req.getPhone() != null && studentRepository.existsByPhone(req.getPhone())) {
            throw new ConflictException("Phone already exists");
        }

        Student student = StudentMapper.fromCreate(req);
        String studentCode = idGeneratorUtil.generateStudentCode(req.getCourseCode(), req.getAcademicYear());
        student.setStudentCode(studentCode);

        Student saved = studentRepository.save(student);
        log.info("User created: studentCode={}, firstname={}", saved.getStudentCode(), saved.getFirstName());
        auditService.logCreate(actorUserId, actorUserCode, "STAFF", saved.getId(),saved.getStudentCode(), null, saved);

        return StudentMapper.toDto(saved);
    }

    @Override
    public StudentDto getById(Long id) {
        return studentRepository.findById(id)
                .map(StudentMapper::toDto)
                .orElseThrow(() -> new NotFoundException("Student not found"));
    }

    @Override
    public StudentDto getByCode(String studentCode) {
        return studentRepository.findByStudentCode(studentCode)
                .map(StudentMapper::toDto)
                .orElseThrow(() -> new NotFoundException("Student not found"));
    }

    @Override
    @Transactional
    public StudentDto update(String studentCode, UpdateStudentRequest req,String actorUserCode, Long actorUserId) {
        Student student = studentRepository.findByStudentCode(studentCode)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        Student before = Student.builder()
                .id(student.getId())
                .studentCode(student.getStudentCode())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .dob(student.getDob())
                .gender(student.getGender())
                .email(student.getEmail())
                .phone(student.getPhone())
                .courseCode(student.getCourseCode())
                .academicYear(student.getAcademicYear())
                .status(student.getStatus())
                .discountGiven(student.getDiscountGiven())
                .build();


        StudentMapper.updateFromDto(req, student);
        Student saved = studentRepository.save(student);
        log.info("User updated: studentCode={}, firstname={}", saved.getStudentCode(), saved.getFirstName());
        auditService.logCreate(actorUserId, actorUserCode, "STAFF", saved.getId(),saved.getStudentCode(), null, saved);
        auditService.logUpdate(actorUserId, actorUserCode, "STAFF", saved.getId(), saved.getStudentCode(), before, saved);

        return StudentMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(String studentCode,String actorUserCode, Long actorUserId) {
        Student student = studentRepository.findByStudentCode(studentCode)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        studentRepository.delete(student);

        auditService.logDelete(actorUserId, actorUserCode,"STAFF", student.getId(), student.getStudentCode(),null, null);
    }

    /**
     * Change student status (ACTIVE / INACTIVE)
     */
    @Override
    @Transactional
    public void changeStatus(String studentCode, Boolean status, String actorCode, Long actorId) {
        if (status == null) {
            throw new BadRequestException("Status parameter is required (true or false)");
        }

        Student student = studentRepository.findByStudentCode(studentCode)
                .orElseThrow(() -> new NotFoundException("Student not found"));

        StudentStatus newStatus = status ? StudentStatus.ACTIVE : StudentStatus.INACTIVE;
        StudentStatus oldStatus = student.getStatus();

        student.setStatus(newStatus);
        student.setUpdatedAt(Instant.now());

        Student saved = studentRepository.save(student);

        String details = String.format("Changed status from %s to %s",
                oldStatus == null ? "UNKNOWN" : oldStatus.name(), newStatus.name());

        auditService.logUpdate(actorId, actorCode,"STAFF", saved.getId(), saved.getStudentCode(),oldStatus, newStatus);

        log.info("User status changed: userCode={} {} -> {}",saved.getStudentCode(), oldStatus, newStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDto> search(String query, Pageable pageable) {
        // Basic implementation: search by first OR last name containing query (case-insensitive)
        // If you have more advanced repo methods, replace this with repository calls.
        return studentRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(query, query, pageable)
                .map(StudentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDto> listByCourseAndYear(String courseCode, String academicYear, Pageable pageable) {
        return studentRepository.findByCourseCodeAndAcademicYear(courseCode, academicYear, pageable)
                .map(StudentMapper::toDto);
    }
}
