package com.spicas.service;

import com.spicas.model.AcademicRecord;
import com.spicas.model.AttendanceRecord;
import com.spicas.model.SubjectGrade;
import com.spicas.repository.AcademicRepository;
import java.util.List;

public class AcademicService {
    private AcademicRepository academicRepository = new AcademicRepository();

    public List<AcademicRecord> getRecords(int studentId) {
        return academicRepository.findByStudent(studentId);
    }

    public List<SubjectGrade> getGrades(int studentId, int semester) {
        return academicRepository.findGrades(studentId, semester);
    }

    public List<AttendanceRecord> getAttendance(int studentId, int semester) {
        return academicRepository.findAttendance(studentId, semester);
    }

    public double getOverallAttendance(int studentId) {
        List<AcademicRecord> records = getRecords(studentId);
        double totalPct = 0;
        int count = 0;
        for (AcademicRecord r : records) {
            List<AttendanceRecord> att = getAttendance(studentId, r.getSemester());
            for (AttendanceRecord a : att) {
                totalPct += a.getPercentage();
                count++;
            }
        }
        return count == 0 ? 0.0 : totalPct / count;
    }

    public void saveRecord(AcademicRecord r) {
        academicRepository.saveOrUpdate(r);
    }

    public void saveGrade(SubjectGrade g) {
        academicRepository.saveGrade(g);
    }

    public void saveAttendance(AttendanceRecord a) {
        academicRepository.saveAttendance(a);
    }
}
