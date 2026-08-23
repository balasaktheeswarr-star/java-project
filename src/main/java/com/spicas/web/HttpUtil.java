package com.spicas.web;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class HttpUtil {
    public static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        // CORS
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Credentials", "true");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, "{\"success\":false,\"message\":\"" + message + "\"}");
    }

    public static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static String getQueryParam(HttpExchange exchange, String key) {
        String query = exchange.getRequestURI().getQuery();
        if (query != null) {
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length > 1 && pair[0].equals(key)) {
                    return pair[1];
                }
            }
        }
        return null;
    }

    public static String getPathParam(String path, int index) {
        String[] parts = path.split("/");
        if (parts.length > index) {
            return parts[index];
        }
        return null;
    }

    public static void setCookie(HttpExchange exchange, String name, String value, int maxAge) {
        String cookie = name + "=" + value + "; Path=/; HttpOnly; Max-Age=" + maxAge;
        exchange.getResponseHeaders().add("Set-Cookie", cookie);
    }

    public static void deleteCookie(HttpExchange exchange, String name) {
        String cookie = name + "=; Path=/; HttpOnly; Max-Age=0";
        exchange.getResponseHeaders().add("Set-Cookie", cookie);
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
