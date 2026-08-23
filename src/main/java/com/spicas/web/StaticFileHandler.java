package com.spicas.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.nio.file.*;

public class StaticFileHandler implements HttpHandler {

    // Resolve static folder relative to JAR/class location
    private final Path staticDir;

    public StaticFileHandler() {
        // Try: beside the running jar, then bin/static, then classpath
        Path dir = Paths.get("bin", "static");
        if (!dir.toFile().exists()) dir = Paths.get("static");
        if (!dir.toFile().exists()) dir = Paths.get(".");
        this.staticDir = dir.toAbsolutePath();
        System.out.println("[Static] Serving from: " + staticDir);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        // Route / and /login → login.html
        if (path.equals("/") || path.equals("/login")) {
            redirect(exchange, "/login.html");
            return;
        }
        // Route /app → app.html
        if (path.equals("/app")) {
            redirect(exchange, "/app.html");
            return;
        }

        // Strip leading slash
        String filePath = path.startsWith("/") ? path.substring(1) : path;
        Path file = staticDir.resolve(filePath).normalize();

        // Security: prevent path traversal
        if (!file.startsWith(staticDir)) {
            sendError(exchange, 403, "Forbidden");
            return;
        }

        if (!file.toFile().exists() || file.toFile().isDirectory()) {
            sendError(exchange, 404, "404 Not Found: " + path);
            return;
        }

        // Determine content type
        String ct = "text/plain";
        if (filePath.endsWith(".html")) ct = "text/html; charset=UTF-8";
        else if (filePath.endsWith(".css"))  ct = "text/css";
        else if (filePath.endsWith(".js"))   ct = "application/javascript";
        else if (filePath.endsWith(".png"))  ct = "image/png";
        else if (filePath.endsWith(".ico"))  ct = "image/x-icon";

        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", ct);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(302, -1);
        ex.getResponseBody().close();
    }

    private void sendError(HttpExchange ex, int code, String msg) throws IOException {
        byte[] b = msg.getBytes();
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }
}
