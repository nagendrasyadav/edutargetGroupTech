package com.edutarget.util;

import com.edutarget.repository.SeqGeneratorRepository;
import com.edutarget.service.contract.SequenceGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Year;

@Component
@RequiredArgsConstructor
public class IdGeneratorUtil {

    private final SequenceGeneratorService seqGenerator;

    public String generateStudentCode(String courseCode, String academicYear) {
        long seq = seqGenerator.nextVal("student_seq");
        String year = extractYearPart(academicYear);
        return String.format("ET-STUD-%s-%s-%05d", year, courseCode.toUpperCase(), seq);
    }

    private String extractYearPart(String academicYear) {
        String digits = academicYear.replaceAll("[^0-9]", "");
        if (digits.length() >= 4) {
            return digits.substring(0, 4);
        }
        return String.valueOf(Year.now().getValue());
    }

    public String generateCourseCode(String name, String academicYear) {
        long seq = seqGenerator.nextVal("course_seq");
        String year = extractYearPart(academicYear);
        String shortName = name.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (shortName.length() > 10) shortName = shortName.substring(0,10);
        return String.format("COURSE-%s-%s-%04d", year, shortName, seq);
    }

    public String generateSubjectCode(String name) {
        long seq = seqGenerator.nextVal("subject_seq");
        String shortName = name.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (shortName.length() > 10) shortName = shortName.substring(0,10);
        return String.format("SUB-%s-%04d", shortName, seq);
    }

    public String generateFacultyCode(String name) {
        long seq = seqGenerator.nextVal("faculty_seq");
        String shortName = name.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (shortName.length() > 8) shortName = shortName.substring(0,8);
        return String.format("FAC-%s-%04d", shortName, seq);
    }

    public String generateBatchCode(String courseCode, String academicYear) {
        long seq = seqGenerator.nextVal("batch_seq");
        String year = extractYearPart(academicYear);
        return String.format("BATCH-%s-%s-%04d", courseCode.toUpperCase(), year, seq);
    }

}
