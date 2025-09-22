package com.edutarget.service.impl;

import com.edutarget.exception.BadRequestException;
import com.edutarget.exception.NotFoundException;
import com.edutarget.dto.BatchDto;
import com.edutarget.dto.CreateBatchRequest;
import com.edutarget.entity.Batch;
import com.edutarget.entity.Course;
import com.edutarget.entity.Faculty;
import com.edutarget.entity.User;
import com.edutarget.mapper.BatchMapper;
import com.edutarget.repository.BatchRepository;
import com.edutarget.repository.CourseRepository;
import com.edutarget.repository.FacultyRepository;
import com.edutarget.service.contract.AuditService;
import com.edutarget.service.contract.BatchService;
import com.edutarget.service.contract.UserContextService;
import com.edutarget.util.IdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BatchServiceImpl implements BatchService {

    private final BatchRepository batchRepository;
    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final IdGeneratorUtil idGeneratorUtil;
    private final AuditService auditService;
    private final UserContextService userContextService;

    private String getActorCode() {
        return userContextService.getCurrentUser().map(User::getUserCode).orElse("SYSTEM");
    }

    private Long getActorId() {
        return userContextService.getCurrentUser().map(User::getId).orElse(null);
    }

    @Override
    @Transactional
    public BatchDto create(CreateBatchRequest req) {
        // validate course exists
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new NotFoundException("Course not found"));

        Faculty faculty = null;
        if (req.getFacultyId() != null) {
            faculty = facultyRepository.findById(req.getFacultyId())
                    .orElseThrow(() -> new NotFoundException("Faculty not found"));
        }

        if (req.getCapacity() != null && req.getCapacity() < 0) {
            throw new BadRequestException("Capacity cannot be negative");
        }

        Batch batch = BatchMapper.fromCreate(req, course, faculty);
        String code = idGeneratorUtil.generateBatchCode(course.getCourseCode(), course.getAcademicYear());
        batch.setBatchCode(code);

        Batch saved = batchRepository.save(batch);

//        auditService.log("Batch", saved.getBatchCode(), "CREATE", getActorCode(), getActorId(),
//                "Created batch: " + saved.getName());

        return BatchMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BatchDto getById(Long id) {
        Batch b = batchRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Batch not found"));
//        auditService.log("Batch", String.valueOf(id), "READ", getActorCode(), getActorId(),
//                "Fetched batch by id");
        return BatchMapper.toDto(b);
    }

    @Override
    @Transactional(readOnly = true)
    public BatchDto getByCode(String batchCode) {
        Batch b = batchRepository.findByBatchCode(batchCode)
                .orElseThrow(() -> new NotFoundException("Batch not found"));
//        auditService.log("Batch", batchCode, "READ", getActorCode(), getActorId(),
//                "Fetched batch by code");
        return BatchMapper.toDto(b);
    }

    @Override
    @Transactional
    public BatchDto update(String batchCode, CreateBatchRequest req) {
        Batch b = batchRepository.findByBatchCode(batchCode)
                .orElseThrow(() -> new NotFoundException("Batch not found"));

        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new NotFoundException("Course not found"));

        Faculty faculty = null;
        if (req.getFacultyId() != null) {
            faculty = facultyRepository.findById(req.getFacultyId())
                    .orElseThrow(() -> new NotFoundException("Faculty not found"));
        }

        if (req.getCapacity() != null && req.getCapacity() < 0) {
            throw new BadRequestException("Capacity cannot be negative");
        }

        b.setName(req.getName().trim());
        b.setCourse(course);
        b.setFaculty(faculty);
        b.setStartDate(req.getStartDate());
        b.setEndDate(req.getEndDate());
        b.setDaysOfWeek(req.getDaysOfWeek());
        b.setTimeSlot(req.getTimeSlot());
        b.setCapacity(req.getCapacity());

        Batch saved = batchRepository.save(b);

//        auditService.log("Batch", batchCode, "UPDATE", getActorCode(), getActorId(),
//                "Updated batch: " + saved.getName());

        return BatchMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(String batchCode) {
        Batch b = batchRepository.findByBatchCode(batchCode)
                .orElseThrow(() -> new NotFoundException("Batch not found"));
        batchRepository.delete(b);

//        auditService.log("Batch", batchCode, "DELETE", getActorCode(), getActorId(),
//                "Deleted batch: " + b.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BatchDto> list(Pageable pageable) {
        Page<Batch> p = batchRepository.findAll(pageable);
        return p.map(BatchMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BatchDto> listByCourse(Long courseId, Pageable pageable) {
        Page<Batch> p = batchRepository.findByCourseId(courseId, pageable);
        return p.map(BatchMapper::toDto);
    }
}
