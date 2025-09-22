package com.edutarget.service.impl;


import com.edutarget.exception.ConflictException;
import com.edutarget.exception.NotFoundException;
import com.edutarget.dto.CreateFacultyRequest;
import com.edutarget.dto.FacultyDto;
import com.edutarget.entity.Faculty;
import com.edutarget.entity.User;
import com.edutarget.mapper.FacultyMapper;
import com.edutarget.repository.FacultyRepository;
import com.edutarget.service.contract.AuditService;
import com.edutarget.service.contract.FacultyService;
import com.edutarget.service.contract.UserContextService;
import com.edutarget.util.IdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FacultyServiceImpl implements FacultyService {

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
    public FacultyDto create(CreateFacultyRequest req) {
        // normalize email
        if (req.getEmail() != null) req.setEmail(req.getEmail().trim().toLowerCase());
        if (req.getPhone() != null) req.setPhone(req.getPhone().trim());

        if (req.getEmail() != null && facultyRepository.existsByEmail(req.getEmail())) {
            throw new ConflictException("Email already exists");
        }
        if (req.getPhone() != null && facultyRepository.existsByPhone(req.getPhone())) {
            throw new ConflictException("Phone already exists");
        }

        Faculty f = FacultyMapper.fromCreate(req);
        f.setFacultyCode(idGeneratorUtil.generateFacultyCode(req.getName()));

        Faculty saved = facultyRepository.save(f);

//        auditService.log("Faculty", saved.getFacultyCode(), "CREATE", getActorCode(), getActorId(),
//                "Created faculty: " + saved.getName());

        return FacultyMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FacultyDto getById(Long id) {
        Faculty f = facultyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));
//        auditService.log("Faculty", String.valueOf(id), "READ", getActorCode(), getActorId(),
//                "Fetched faculty by id");
        return FacultyMapper.toDto(f);
    }

    @Override
    @Transactional(readOnly = true)
    public FacultyDto getByCode(String facultyCode) {
        Faculty f = facultyRepository.findByFacultyCode(facultyCode)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));
//        auditService.log("Faculty", facultyCode, "READ", getActorCode(), getActorId(),
//                "Fetched faculty by code");
        return FacultyMapper.toDto(f);
    }

    @Override
    @Transactional
    public FacultyDto update(String facultyCode, CreateFacultyRequest req) {
        Faculty f = facultyRepository.findByFacultyCode(facultyCode)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        // normalize email/phone
        if (req.getEmail() != null) req.setEmail(req.getEmail().trim().toLowerCase());
        if (req.getPhone() != null) req.setPhone(req.getPhone().trim());

        if (req.getEmail() != null && !req.getEmail().equalsIgnoreCase(f.getEmail())
                && facultyRepository.existsByEmail(req.getEmail())) {
            throw new ConflictException("Email already exists");
        }
        if (req.getPhone() != null && !req.getPhone().equals(f.getPhone())
                && facultyRepository.existsByPhone(req.getPhone())) {
            throw new ConflictException("Phone already exists");
        }

        f.setName(req.getName().trim());
        f.setEmail(req.getEmail());
        f.setPhone(req.getPhone());
        f.setSubjectSpecialization(req.getSubjectSpecialization());

        Faculty saved = facultyRepository.save(f);

//        auditService.log("Faculty", facultyCode, "UPDATE", getActorCode(), getActorId(),
//                "Updated faculty: " + saved.getName());

        return FacultyMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(String facultyCode) {
        Faculty f = facultyRepository.findByFacultyCode(facultyCode)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));
        facultyRepository.delete(f);

//        auditService.log("Faculty", facultyCode, "DELETE", getActorCode(), getActorId(),
//                "Deleted faculty: " + f.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FacultyDto> list(Pageable pageable) {
        Page<Faculty> p = facultyRepository.findAll(pageable);
        return p.map(FacultyMapper::toDto);
    }
}
