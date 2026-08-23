package com.spicas.model;

import java.time.LocalDate;

public class Activity {
    private int id;
    private int studentId;
    private String type;
    private String name;
    private String organization;
    private LocalDate activityDate;
    private String role;
    private String result;
    private String description;
    private int points;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }
    public LocalDate getActivityDate() { return activityDate; }
    public void setActivityDate(LocalDate activityDate) { this.activityDate = activityDate; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}
