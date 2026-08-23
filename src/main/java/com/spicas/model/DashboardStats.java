package com.spicas.model;

import java.util.List;

public class DashboardStats {
    private int totalStudents;
    private double avgCgpa;
    private double avgAttendance;
    private double avgCodeSolved;
    private double avgContestRating;
    private int atRiskCount;
    private int improvingCount;
    private int decliningCount;
    private int highPerformerCount;
    private int activeStudents;
    private int hackathonsCount;
    private int certificationCount;
    private List<ClassStat> classStats;

    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }
    public double getAvgCgpa() { return avgCgpa; }
    public void setAvgCgpa(double avgCgpa) { this.avgCgpa = avgCgpa; }
    public double getAvgAttendance() { return avgAttendance; }
    public void setAvgAttendance(double avgAttendance) { this.avgAttendance = avgAttendance; }
    public double getAvgCodeSolved() { return avgCodeSolved; }
    public void setAvgCodeSolved(double avgCodeSolved) { this.avgCodeSolved = avgCodeSolved; }
    public double getAvgContestRating() { return avgContestRating; }
    public void setAvgContestRating(double avgContestRating) { this.avgContestRating = avgContestRating; }
    public int getAtRiskCount() { return atRiskCount; }
    public void setAtRiskCount(int atRiskCount) { this.atRiskCount = atRiskCount; }
    public int getImprovingCount() { return improvingCount; }
    public void setImprovingCount(int improvingCount) { this.improvingCount = improvingCount; }
    public int getDecliningCount() { return decliningCount; }
    public void setDecliningCount(int decliningCount) { this.decliningCount = decliningCount; }
    public int getHighPerformerCount() { return highPerformerCount; }
    public void setHighPerformerCount(int highPerformerCount) { this.highPerformerCount = highPerformerCount; }
    public int getActiveStudents() { return activeStudents; }
    public void setActiveStudents(int activeStudents) { this.activeStudents = activeStudents; }
    public int getHackathonsCount() { return hackathonsCount; }
    public void setHackathonsCount(int hackathonsCount) { this.hackathonsCount = hackathonsCount; }
    public int getCertificationCount() { return certificationCount; }
    public void setCertificationCount(int certificationCount) { this.certificationCount = certificationCount; }
    public List<ClassStat> getClassStats() { return classStats; }
    public void setClassStats(List<ClassStat> classStats) { this.classStats = classStats; }
}
