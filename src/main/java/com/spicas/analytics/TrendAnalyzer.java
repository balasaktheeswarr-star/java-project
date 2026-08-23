package com.spicas.analytics;

import com.spicas.model.PerformanceScore;
import java.util.ArrayList;
import java.util.List;

public class TrendAnalyzer {
    // Basic placeholder representing history
    public static class PerformanceSnapshot {
        public double overallScore;
        public PerformanceSnapshot(double s) { this.overallScore = s; }
    }

    public static String analyzeTrend(List<PerformanceSnapshot> history) {
        if (history == null || history.size() < 2) return "Stable";
        
        int n = history.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += history.get(i).overallScore;
            sumXY += i * history.get(i).overallScore;
            sumXX += i * i;
        }
        
        double slope = (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
        if (slope > 1.5) return "Improving";
        if (slope < -1.5) return "Declining";
        return "Stable";
    }

    public static List<String> getStrengths(PerformanceScore ps) {
        List<String> s = new ArrayList<>();
        if (ps.getAcademicScore() > 80) s.add("Strong academic consistency");
        if (ps.getCodingScore() > 70) s.add("Excellent coding profile");
        if (ps.getAttendanceScore() > 90) s.add("High attendance rate");
        return s;
    }

    public static List<String> getWeaknesses(PerformanceScore ps) {
        List<String> w = new ArrayList<>();
        if (ps.getAcademicScore() < 50) w.add("Low academic performance");
        if (ps.getCodingScore() < 30) w.add("Needs improvement in coding");
        if (ps.getAttendanceScore() < 75) w.add("Low attendance rate");
        return w;
    }
}
