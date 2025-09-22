package com.edutarget.service.contract;

import com.edutarget.dto.CreateSubjectRequest;
import com.edutarget.dto.SubjectDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SubjectService {
    SubjectDto create(CreateSubjectRequest req);
    SubjectDto getById(Long id);
    SubjectDto getByCode(String subjectCode);
    SubjectDto update(String subjectCode, CreateSubjectRequest req);
    void delete(String subjectCode);

    // paging helpers (optional)
    Page<SubjectDto> listByCourse(Long courseId, Pageable pageable);
}
