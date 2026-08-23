package com.spicas.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class DatabaseConfig {
    private static DatabaseConfig instance;
    private BlockingQueue<Connection> pool;
    private final int POOL_SIZE = 10;

    private DatabaseConfig() {
        AppConfig config = AppConfig.getInstance();
        pool = new ArrayBlockingQueue<>(POOL_SIZE);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            for (int i = 0; i < POOL_SIZE; i++) {
                Connection conn = DriverManager.getConnection(config.getDbUrl(), config.getDbUser(), config.getDbPass());
                pool.offer(conn);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            return pool.take(); // blocks until a connection is available
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Error getting DB connection", e);
        }
    }
    
    public void releaseConnection(Connection conn) {
        if (conn != null) {
            pool.offer(conn);
        }
    }

    public void closePool() {
        for (Connection conn : pool) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
