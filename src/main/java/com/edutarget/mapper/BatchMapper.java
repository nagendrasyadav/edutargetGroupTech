package com.edutarget.mapper;

import com.edutarget.dto.BatchDto;
import com.edutarget.dto.CreateBatchRequest;
import com.edutarget.entity.Batch;
import com.edutarget.entity.Course;
import com.edutarget.entity.Faculty;

public class BatchMapper {
    public static BatchDto toDto(Batch b) {
        if (b == null) return null;
        BatchDto d = new BatchDto();
        d.setId(b.getId());
        d.setBatchCode(b.getBatchCode());
        d.setName(b.getName());
        if (b.getCourse() != null) {
            d.setCourseId(b.getCourse().getId());
            d.setCourseCode(b.getCourse().getCourseCode());
        }
        if (b.getFaculty() != null) {
            d.setFacultyId(b.getFaculty().getId());
            d.setFacultyCode(b.getFaculty().getFacultyCode());
        }
        d.setStartDate(b.getStartDate());
        d.setEndDate(b.getEndDate());
        d.setDaysOfWeek(b.getDaysOfWeek());
        d.setTimeSlot(b.getTimeSlot());
        d.setCapacity(b.getCapacity());
        d.setCreatedAt(b.getCreatedAt());
        d.setUpdatedAt(b.getUpdatedAt());
        return d;
    }

    public static Batch fromCreate(CreateBatchRequest r, Course course, Faculty faculty) {
        return Batch.builder()
                .name(r.getName().trim())
                .course(course)
                .faculty(faculty)
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .daysOfWeek(r.getDaysOfWeek())
                .timeSlot(r.getTimeSlot())
                .capacity(r.getCapacity())
                .build();
    }
}
