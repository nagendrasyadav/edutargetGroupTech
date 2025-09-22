package com.edutarget.service.contract;

import com.edutarget.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BatchService {
    BatchDto create(CreateBatchRequest req);
    BatchDto getById(Long id);
    BatchDto getByCode(String batchCode);
    BatchDto update(String batchCode, CreateBatchRequest req);
    void delete(String batchCode);
    Page<BatchDto> listByCourse(Long courseId, Pageable pageable);
    Page<BatchDto> list(Pageable pageable);
}
