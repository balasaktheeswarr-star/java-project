package com.spicas.security;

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
