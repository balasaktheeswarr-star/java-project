package com.spicas.model;

public class Ranking {
    private int studentId;
    private String regNumber;
    private String fullName;
    private String className;
    private int rankInClass;
    private int prevRank;
    private int rankChange;
    private double performanceScore;
    private double cgpa;
    private int totalSolved;

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getRegNumber() { return regNumber; }
    public void setRegNumber(String regNumber) { this.regNumber = regNumber; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public int getRankInClass() { return rankInClass; }
    public void setRankInClass(int rankInClass) { this.rankInClass = rankInClass; }
    public int getPrevRank() { return prevRank; }
    public void setPrevRank(int prevRank) { this.prevRank = prevRank; }
    public int getRankChange() { return rankChange; }
    public void setRankChange(int rankChange) { this.rankChange = rankChange; }
    public double getPerformanceScore() { return performanceScore; }
    public void setPerformanceScore(double performanceScore) { this.performanceScore = performanceScore; }
    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }
    public int getTotalSolved() { return totalSolved; }
    public void setTotalSolved(int totalSolved) { this.totalSolved = totalSolved; }
}
