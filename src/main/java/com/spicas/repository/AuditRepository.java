package com.spicas.repository;

import com.spicas.config.DatabaseConfig;
import com.spicas.model.AuditLog;
import com.spicas.security.Role;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditRepository {
    public void log(AuditLog entry) {
        String sql = "INSERT INTO audit_logs (user_id, username, role, action, entity_type, entity_id, details, ip_address, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, entry.getUserId());
            ps.setString(2, entry.getUsername());
            ps.setString(3, entry.getRole().name());
            ps.setString(4, entry.getAction());
            ps.setString(5, entry.getEntityType());
            ps.setInt(6, entry.getEntityId());
            ps.setString(7, entry.getDetails());
            ps.setString(8, entry.getIpAddress());
            ps.setString(9, entry.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public List<AuditLog> findAll(int page, int size) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs ORDER BY created_at DESC LIMIT ? OFFSET ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, size);
            ps.setInt(2, page * size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public List<AuditLog> findByUser(int userId) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs WHERE user_id = ? ORDER BY created_at DESC";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    private AuditLog mapLog(ResultSet rs) throws SQLException {
        AuditLog l = new AuditLog();
        l.setId(rs.getInt("id"));
        l.setUserId(rs.getInt("user_id"));
        l.setUsername(rs.getString("username"));
        l.setRole(Role.valueOf(rs.getString("role")));
        l.setAction(rs.getString("action"));
        l.setEntityType(rs.getString("entity_type"));
        l.setEntityId(rs.getInt("entity_id"));
        l.setDetails(rs.getString("details"));
        l.setIpAddress(rs.getString("ip_address"));
        l.setStatus(rs.getString("status"));
        if (rs.getTimestamp("created_at") != null) l.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return l;
    }
}
