package com.spicas.web;

import com.sun.net.httpserver.HttpServer;
import com.spicas.config.AppConfig;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class WebServer {
    private HttpServer server;

    public void start() throws Exception {
        int port = AppConfig.getInstance().getServerPort();
        server = HttpServer.create(new InetSocketAddress(port), 0);
        
        server.createContext("/api", new Router());
        server.createContext("/", new StaticFileHandler());
        
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("WebServer started on port " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("WebServer stopped");
        }
    }
}
