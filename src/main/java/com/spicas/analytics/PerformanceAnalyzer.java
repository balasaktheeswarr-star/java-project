package com.spicas.analytics;

import com.spicas.model.AcademicRecord;
import com.spicas.model.CodingProfile;
import com.spicas.model.PerformanceScore;
import com.spicas.model.Student;
import java.time.LocalDateTime;

public class PerformanceAnalyzer {
    public static PerformanceScore calculateScore(Student s, AcademicRecord latestAcad, CodingProfile lcProfile, double attendancePct, int activityCount) {
        PerformanceScore score = new PerformanceScore();
        score.setStudentId(s.getId());
        score.setCalculatedAt(LocalDateTime.now());

        double academicScore = 0.0;
        if (latestAcad != null) {
            academicScore = (latestAcad.getCgpa() / 10.0) * 100.0;
        } else if (s.getCgpa() > 0) {
            academicScore = (s.getCgpa() / 10.0) * 100.0;
        }
        score.setAcademicScore(Math.min(100.0, Math.max(0.0, academicScore)));

        double codingScore = 0.0;
        if (lcProfile != null) {
            codingScore = (lcProfile.getProblemsSolved() / 300.0) * 60 + (lcProfile.getRating() / 2000.0) * 40;
        }
        score.setCodingScore(Math.min(100.0, Math.max(0.0, codingScore)));

        score.setAttendanceScore(Math.min(100.0, Math.max(0.0, attendancePct)));

        double actScore = activityCount * 15.0;
        score.setActivityScore(Math.min(100.0, Math.max(0.0, actScore)));

        score.setCourseScore(75.0); // Placeholder

        double overall = (score.getAcademicScore() * 0.35) +
                         (score.getCodingScore() * 0.30) +
                         (score.getAttendanceScore() * 0.20) +
                         (score.getActivityScore() * 0.10) +
                         (score.getCourseScore() * 0.05);
        score.setOverallScore(Math.min(100.0, Math.max(0.0, overall)));

        score.setRiskLevel(classifyRisk(score.getOverallScore()));
        return score;
    }

    public static String classifyRisk(double overallScore) {
        if (overallScore >= 80) return "High Performer";
        if (overallScore >= 50) return "Average";
        return "At Risk";
    }
}
