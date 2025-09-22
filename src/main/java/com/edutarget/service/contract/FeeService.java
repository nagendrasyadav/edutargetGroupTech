package com.edutarget.service.contract;

import com.edutarget.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FeeService {
    StudentFeeDto createFee(CreateFeeRequest req);
    StudentFeeDto getByFeeCode(String feeCode);
    StudentFeeDto getByStudentCode(String studentCode);
    Page<StudentFeeDto> list(String courseCode, String status, Pageable pageable);
    void cancelFee(String feeCode);
}
