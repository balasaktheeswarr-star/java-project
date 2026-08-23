package com.spicas.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class AdminHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        if (method.equals("GET")) {
            HttpUtil.sendJson(exchange, 200, "{\"success\":true, \"data\":[]}");
        } else if (method.equals("POST")) {
            HttpUtil.sendJson(exchange, 200, "{\"success\":true, \"message\":\"User handled\"}");
        } else if (method.equals("PUT")) {
            HttpUtil.sendJson(exchange, 200, "{\"success\":true, \"message\":\"User updated\"}");
        } else {
            HttpUtil.sendError(exchange, 405, "Method Not Allowed");
        }
    }
}
