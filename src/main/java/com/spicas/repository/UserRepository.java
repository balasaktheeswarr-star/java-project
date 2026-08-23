package com.spicas.repository;

import com.spicas.config.DatabaseConfig;
import com.spicas.model.User;
import com.spicas.security.Role;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return null;
    }

    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return null;
    }

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(mapUser(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return users;
    }

    public int save(User u) {
        String sql = "INSERT INTO users (username, email, password_hash, role, full_name, is_active, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getRole().name());
            ps.setString(5, u.getFullName());
            ps.setBoolean(6, u.isActive());
            ps.setTimestamp(7, u.getCreatedAt() != null ? Timestamp.valueOf(u.getCreatedAt()) : new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return -1;
    }

    public void update(User u) {
        String sql = "UPDATE users SET email = ?, full_name = ?, is_active = ?, role = ? WHERE id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getEmail());
            ps.setString(2, u.getFullName());
            ps.setBoolean(3, u.isActive());
            ps.setString(4, u.getRole().name());
            ps.setInt(5, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public void updateLastLogin(int userId) {
        String sql = "UPDATE users SET last_login = NOW() WHERE id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setFullName(rs.getString("full_name"));
        u.setActive(rs.getBoolean("is_active"));
        if (rs.getTimestamp("last_login") != null) u.setLastLogin(rs.getTimestamp("last_login").toLocalDateTime());
        if (rs.getTimestamp("created_at") != null) u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return u;
    }
}
