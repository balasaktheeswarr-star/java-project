package com.spicas.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class StudentHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        if (method.equals("GET")) {
            HttpUtil.sendJson(exchange, 200, "{\"success\":true, \"data\":[]}");
        } else if (method.equals("POST")) {
            HttpUtil.sendJson(exchange, 201, "{\"success\":true, \"message\":\"Student created\"}");
        } else if (method.equals("PUT")) {
            HttpUtil.sendJson(exchange, 200, "{\"success\":true, \"message\":\"Student updated\"}");
        } else if (method.equals("DELETE")) {
            HttpUtil.sendJson(exchange, 200, "{\"success\":true, \"message\":\"Student deleted\"}");
        } else {
            HttpUtil.sendError(exchange, 405, "Method Not Allowed");
        }
    }
}
