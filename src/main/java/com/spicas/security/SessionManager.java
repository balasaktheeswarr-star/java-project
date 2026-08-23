package com.spicas.security;

import com.spicas.config.AppConfig;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private static SessionManager instance;
    private ConcurrentHashMap<String, Session> store = new ConcurrentHashMap<>();

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public Session createSession(int userId, String username, Role role, String fullName, String ip) {
        String token = UUID.randomUUID().toString();
        int timeout = AppConfig.getInstance().getSessionTimeoutHours();
        Session session = new Session(token, userId, username, role, fullName, LocalDateTime.now().plusHours(timeout), ip);
        store.put(token, session);
        return session;
    }

    public Session getSession(String token) {
        if (token == null || !store.containsKey(token)) {
            return null;
        }
        Session session = store.get(token);
        if (session.isExpired()) {
            store.remove(token);
            return null;
        }
        return session;
    }

    public void invalidateSession(String token) {
        if (token != null) {
            store.remove(token);
        }
    }

    public void cleanExpiredSessions() {
        store.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
}
