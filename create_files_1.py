import os
import sys

base_dir = r"c:\Users\256 NEW\Downloads\finalised\spicas"
java_base = os.path.join(base_dir, "src", "main", "java", "com", "spicas")
resources_base = os.path.join(base_dir, "src", "main", "resources")

def ensure_dir(path):
    if not os.path.exists(path):
        os.makedirs(path)

files = {}

# ---------- SECURITY -----------
files[os.path.join(java_base, "security", "PasswordHasher.java")] = """package com.spicas.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordHasher {
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    public static String hashPassword(String plain) {
        try {
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);
            byte[] hash = generateHash(plain, salt);
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public static boolean verifyPassword(String plain, String stored) {
        try {
            String[] parts = stored.split(":");
            if (parts.length != 2) return false;
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
            byte[] actualHash = generateHash(plain, salt);
            
            if (expectedHash.length != actualHash.length) return false;
            for (int i = 0; i < expectedHash.length; i++) {
                if (expectedHash[i] != actualHash[i]) return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] generateHash(String plain, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(plain.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
        return skf.generateSecret(spec).getEncoded();
    }
}
"""

files[os.path.join(java_base, "security", "SessionManager.java")] = """package com.spicas.security;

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
"""

files[os.path.join(java_base, "security", "AuthorizationService.java")] = """package com.spicas.security;

import com.sun.net.httpserver.HttpExchange;
import com.spicas.util.AppException;

public class AuthorizationService {
    public static Session checkAuth(HttpExchange exchange) {
        String token = getTokenFromRequest(exchange);
        if (token == null) {
            throw new AppException(401, "No session token found");
        }
        Session session = SessionManager.getInstance().getSession(token);
        if (session == null) {
            throw new AppException(401, "Session expired or invalid");
        }
        return session;
    }

    public static void checkRole(Session session, Role... allowed) {
        if (session == null) {
            throw new AppException(401, "Not authenticated");
        }
        for (Role role : allowed) {
            if (session.getRole() == role) {
                return;
            }
        }
        throw new AppException(403, "Insufficient permissions");
    }

    public static String getTokenFromRequest(HttpExchange exchange) {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies != null) {
            for (String cookie : cookies.split(";")) {
                String[] parts = cookie.trim().split("=");
                if (parts.length == 2 && "SPICAS_SESSION".equals(parts[0])) {
                    return parts[1];
                }
            }
        }
        return null;
    }
}
"""

# ---------- UTIL -----------
files[os.path.join(java_base, "util", "AppException.java")] = """package com.spicas.util;

public class AppException extends RuntimeException {
    private int statusCode;

    public AppException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
"""

files[os.path.join(java_base, "util", "Validator.java")] = """package com.spicas.util;

public class Validator {
    public static void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new AppException(400, fieldName + " is required");
        }
    }

    public static boolean validateEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean validateCgpa(double cgpa) {
        return cgpa >= 0.0 && cgpa <= 10.0;
    }

    public static boolean validateGender(String gender) {
        return gender != null && (gender.equalsIgnoreCase("Male") || gender.equalsIgnoreCase("Female") || gender.equalsIgnoreCase("Other"));
    }

    public static String sanitize(String value) {
        return value == null ? null : value.trim();
    }
}
"""

# ---------- RESOURCES -----------
files[os.path.join(resources_base, "config.properties")] = """db.url=jdbc:mysql://localhost:3306/spicas_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=root
server.port=8080
session.timeout.hours=8
app.name=SPICAS
"""

# Write all the collected files
for file_path, content in files.items():
    ensure_dir(os.path.dirname(file_path))
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

print(f"Written {len(files)} files successfully.")
