package com.edutarget.service.contract;

import com.edutarget.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {
    StudentDto create(CreateStudentRequest req,String actorUserCode, Long actorUserId);
    StudentDto getById(Long id);
    StudentDto getByCode(String studentCode);
    StudentDto update(String studentCode, UpdateStudentRequest req,String actorUserCode, Long actorUserId);
    void delete(String studentCode,String actorUserCode, Long actorUserId);
    //Change student status (active/inactive).
    void changeStatus(String studentCode, Boolean status, String actorCode, Long actorId);
    // Search/list helpers
    Page<StudentDto> search(String query, Pageable pageable);
    Page<StudentDto> listByCourseAndYear(String courseCode, String academicYear, Pageable pageable);

}
