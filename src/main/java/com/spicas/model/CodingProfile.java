package com.spicas.model;

import java.time.LocalDateTime;

public class CodingProfile {
    private int id;
    private int studentId;
    private String platform;
    private String username;
    private String profileUrl;
    private int rating;
    private int maxRating;
    private int problemsSolved;
    private int easySolved;
    private int mediumSolved;
    private int hardSolved;
    private int globalRank;
    private int stars;
    private int badges;
    private int contestsAttended;
    private LocalDateTime lastSynced;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getProfileUrl() { return profileUrl; }
    public void setProfileUrl(String profileUrl) { this.profileUrl = profileUrl; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public int getMaxRating() { return maxRating; }
    public void setMaxRating(int maxRating) { this.maxRating = maxRating; }
    public int getProblemsSolved() { return problemsSolved; }
    public void setProblemsSolved(int problemsSolved) { this.problemsSolved = problemsSolved; }
    public int getEasySolved() { return easySolved; }
    public void setEasySolved(int easySolved) { this.easySolved = easySolved; }
    public int getMediumSolved() { return mediumSolved; }
    public void setMediumSolved(int mediumSolved) { this.mediumSolved = mediumSolved; }
    public int getHardSolved() { return hardSolved; }
    public void setHardSolved(int hardSolved) { this.hardSolved = hardSolved; }
    public int getGlobalRank() { return globalRank; }
    public void setGlobalRank(int globalRank) { this.globalRank = globalRank; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
    public int getBadges() { return badges; }
    public void setBadges(int badges) { this.badges = badges; }
    public int getContestsAttended() { return contestsAttended; }
    public void setContestsAttended(int contestsAttended) { this.contestsAttended = contestsAttended; }
    public LocalDateTime getLastSynced() { return lastSynced; }
    public void setLastSynced(LocalDateTime lastSynced) { this.lastSynced = lastSynced; }
}
