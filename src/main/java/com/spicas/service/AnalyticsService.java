package com.spicas.service;

import com.spicas.model.ClassStat;
import com.spicas.model.DashboardStats;
import com.spicas.model.PerformanceScore;
import com.spicas.model.Ranking;
import com.spicas.model.Student;
import com.spicas.repository.AnalyticsRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsService {
    private AnalyticsRepository analyticsRepository = new AnalyticsRepository();

    public DashboardStats getDashboardStats() {
        return analyticsRepository.getDashboardStats();
    }

    public Map<String, Object> getStudentInsights(int studentId) {
        Map<String, Object> map = new HashMap<>();
        PerformanceScore score = analyticsRepository.findPerformanceScore(studentId);
        if (score != null) {
            map.put("score", score);
        }
        return map;
    }

    public PerformanceScore recalculateScore(int studentId) {
        return null;
    }

    public void recalculateAllScores() {
    }

    public Map<String, Object> getClassAnalytics(int classId) {
        return new HashMap<>();
    }

    public List<Ranking> getRankings(int classId) {
        return analyticsRepository.findClassRankings(classId);
    }

    public List<Student> getAtRiskStudents() {
        return analyticsRepository.findAtRiskStudents(50);
    }

    public List<Map<String, Object>> getMostImproved() {
        return analyticsRepository.findMostImproved(50);
    }

    public String getTrend(int studentId) {
        return "Stable";
    }

    public List<ClassStat> getClassComparison() {
        return analyticsRepository.getClassComparison();
    }
}
