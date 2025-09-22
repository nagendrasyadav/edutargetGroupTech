package com.edutarget.service.contract;

import com.edutarget.dto.CreateFacultyRequest;
import com.edutarget.dto.FacultyDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FacultyService {
    FacultyDto create(CreateFacultyRequest req);
    FacultyDto getById(Long id);
    FacultyDto getByCode(String facultyCode);
    FacultyDto update(String facultyCode, CreateFacultyRequest req);
    void delete(String facultyCode);

    Page<FacultyDto> list(Pageable pageable);
}
