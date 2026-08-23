package com.spicas;

import com.spicas.config.AppConfig;
import com.spicas.config.DatabaseConfig;
import com.spicas.scheduler.SyncScheduler;
import com.spicas.service.AuthService;
import com.spicas.web.WebServer;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("==========================================");
            System.out.println(" Starting SPICAS Backend...");
            System.out.println("==========================================");

            // Init DB Pool
            DatabaseConfig.getInstance();
            System.out.println("Database connected.");

            // Seed users
            new AuthService().seedDefaultUsers();

            // Start Scheduler
            SyncScheduler scheduler = new SyncScheduler();
            scheduler.start();

            // Start Server
            WebServer webServer = new WebServer();
            webServer.start();

            System.out.println("==========================================");
            System.out.println(" SPICAS Server is running at http://localhost:" + AppConfig.getInstance().getServerPort());
            System.out.println("==========================================");

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down...");
                webServer.stop();
                scheduler.stop();
                DatabaseConfig.getInstance().closePool();
            }));
            
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
