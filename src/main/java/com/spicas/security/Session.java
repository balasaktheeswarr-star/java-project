package com.spicas.security;

import java.time.LocalDateTime;

public class Session {
    private String token;
    private int userId;
    private String username;
    private Role role;
    private String fullName;
    private LocalDateTime expiresAt;
    private String ipAddress;

    public Session(String token, int userId, String username, Role role, String fullName, LocalDateTime expiresAt, String ipAddress) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.fullName = fullName;
        this.expiresAt = expiresAt;
        this.ipAddress = ipAddress;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public String getToken() { return token; }
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getIpAddress() { return ipAddress; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}
