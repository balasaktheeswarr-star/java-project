package com.spicas.web;

import com.spicas.model.DashboardStats;
import com.spicas.model.PerformanceScore;
import com.spicas.model.Ranking;
import com.spicas.model.Student;

public class JsonBuilder {
    public static String obj() { return "{}"; }
    
    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    public static String buildStudentJson(Student s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(s.getId()).append(",");
        sb.append("\"regNumber\":\"").append(escape(s.getRegNumber())).append("\",");
        sb.append("\"fullName\":\"").append(escape(s.getFullName())).append("\",");
        sb.append("\"email\":\"").append(escape(s.getEmail())).append("\",");
        sb.append("\"cgpa\":").append(s.getCgpa());
        sb.append("}");
        return sb.toString();
    }

    public static String buildPerformanceJson(PerformanceScore ps) {
        if (ps == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"overallScore\":").append(ps.getOverallScore()).append(",");
        sb.append("\"riskLevel\":\"").append(escape(ps.getRiskLevel())).append("\",");
        sb.append("\"trend\":\"").append(escape(ps.getTrend())).append("\"");
        sb.append("}");
        return sb.toString();
    }

    public static String buildDashboardJson(DashboardStats stats) {
        if (stats == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"totalStudents\":").append(stats.getTotalStudents()).append(",");
        sb.append("\"avgCgpa\":").append(stats.getAvgCgpa()).append(",");
        sb.append("\"atRiskCount\":").append(stats.getAtRiskCount());
        sb.append("}");
        return sb.toString();
    }

    public static String buildRankingJson(Ranking r) {
        if (r == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"studentId\":").append(r.getStudentId()).append(",");
        sb.append("\"fullName\":\"").append(escape(r.getFullName())).append("\",");
        sb.append("\"rankInClass\":").append(r.getRankInClass()).append(",");
        sb.append("\"performanceScore\":").append(r.getPerformanceScore());
        sb.append("}");
        return sb.toString();
    }
}
