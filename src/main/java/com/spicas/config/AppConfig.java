package com.spicas.config;

import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static AppConfig instance;
    private String dbUrl;
    private String dbUser;
    private String dbPass;
    private int serverPort;
    private int sessionTimeoutHours;

    private AppConfig() {
        loadConfig();
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    private void loadConfig() {
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            if (input == null) {
                System.out.println("Sorry, unable to find config.properties");
                return;
            }
            prop.load(input);
            this.dbUrl = prop.getProperty("db.url", "jdbc:mysql://localhost:3306/spicas_db");
            this.dbUser = prop.getProperty("db.username", "root");
            this.dbPass = prop.getProperty("db.password", "root");
            this.serverPort = Integer.parseInt(prop.getProperty("server.port", "8080"));
            this.sessionTimeoutHours = Integer.parseInt(prop.getProperty("session.timeout.hours", "8"));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public String getDbUrl() { return dbUrl; }
    public String getDbUser() { return dbUser; }
    public String getDbPass() { return dbPass; }
    public int getServerPort() { return serverPort; }
    public int getSessionTimeoutHours() { return sessionTimeoutHours; }
}
