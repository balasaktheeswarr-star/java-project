package com.spicas.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.spicas.service.AuthService;
import com.spicas.security.Session;
import com.spicas.security.AuthorizationService;
import java.io.IOException;

public class AuthHandler implements HttpHandler {
    private AuthService authService = new AuthService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        if (method.equals("POST") && path.equals("/api/auth/login")) {
            String body = HttpUtil.readBody(exchange);
            // Quick JSON parse simulation
            String username = extractJsonField(body, "username");
            String password = extractJsonField(body, "password");
            
            Session session = authService.login(username, password, exchange.getRemoteAddress().toString());
            HttpUtil.setCookie(exchange, "SPICAS_SESSION", session.getToken(), 3600 * 8);
            HttpUtil.sendJson(exchange, 200, "{\"success\":true, \"data\":{\"username\":\"" + session.getUsername() + "\",\"role\":\"" + session.getRole() + "\"}}");
            return;
        }

        if (method.equals("POST") && path.equals("/api/auth/logout")) {
            String token = HttpUtil.getTokenFromRequest(exchange);
            authService.logout(token);
            HttpUtil.deleteCookie(exchange, "SPICAS_SESSION");
            HttpUtil.sendJson(exchange, 200, "{\"success\":true}");
            return;
        }

        if (method.equals("GET") && path.equals("/api/auth/me")) {
            Session session = AuthorizationService.checkAuth(exchange);
            HttpUtil.sendJson(exchange, 200, "{\"success\":true, \"data\":{\"username\":\"" + session.getUsername() + "\",\"role\":\"" + session.getRole() + "\"}}");
            return;
        }

        HttpUtil.sendError(exchange, 404, "Endpoint not found");
    }

    private String extractJsonField(String json, String field) {
        String key = "\"" + field + "\"";
        int idx = json.indexOf(key);
        if (idx == -1) return "";
        int colon = json.indexOf(":", idx);
        int startQuote = json.indexOf("\"", colon);
        int endQuote = json.indexOf("\"", startQuote + 1);
        if (startQuote != -1 && endQuote != -1) {
            return json.substring(startQuote + 1, endQuote);
        }
        return "";
    }
}
