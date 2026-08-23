package com.spicas.model;

import java.time.LocalDateTime;

public class PerformanceScore {
    private int id;
    private int studentId;
    private double academicScore;
    private double codingScore;
    private double attendanceScore;
    private double activityScore;
    private double courseScore;
    private double overallScore;
    private String riskLevel;
    private String trend;
    private LocalDateTime calculatedAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public double getAcademicScore() { return academicScore; }
    public void setAcademicScore(double academicScore) { this.academicScore = academicScore; }
    public double getCodingScore() { return codingScore; }
    public void setCodingScore(double codingScore) { this.codingScore = codingScore; }
    public double getAttendanceScore() { return attendanceScore; }
    public void setAttendanceScore(double attendanceScore) { this.attendanceScore = attendanceScore; }
    public double getActivityScore() { return activityScore; }
    public void setActivityScore(double activityScore) { this.activityScore = activityScore; }
    public double getCourseScore() { return courseScore; }
    public void setCourseScore(double courseScore) { this.courseScore = courseScore; }
    public double getOverallScore() { return overallScore; }
    public void setOverallScore(double overallScore) { this.overallScore = overallScore; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
}
