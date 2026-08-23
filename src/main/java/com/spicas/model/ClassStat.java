package com.spicas.model;

public class ClassStat {
    private int classId;
    private String className;
    private String deptName;
    private int totalStudents;
    private double avgCgpa;
    private double avgAttendance;
    private double avgCodeSolved;
    private int atRiskCount;

    public int getClassId() { return classId; }
    public void setClassId(int classId) { this.classId = classId; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }
    public double getAvgCgpa() { return avgCgpa; }
    public void setAvgCgpa(double avgCgpa) { this.avgCgpa = avgCgpa; }
    public double getAvgAttendance() { return avgAttendance; }
    public void setAvgAttendance(double avgAttendance) { this.avgAttendance = avgAttendance; }
    public double getAvgCodeSolved() { return avgCodeSolved; }
    public void setAvgCodeSolved(double avgCodeSolved) { this.avgCodeSolved = avgCodeSolved; }
    public int getAtRiskCount() { return atRiskCount; }
    public void setAtRiskCount(int atRiskCount) { this.atRiskCount = atRiskCount; }
}
