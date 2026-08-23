package com.spicas.repository;

import com.spicas.config.DatabaseConfig;
import com.spicas.model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {
    public Student findById(int id) {
        String sql = "SELECT s.*, c.name as class_name, d.name as dept_name FROM students s LEFT JOIN classes c ON s.class_id = c.id LEFT JOIN departments d ON c.dept_id = d.id WHERE s.id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return null;
    }

    public Student findByRegNumber(String reg) {
        String sql = "SELECT s.*, c.name as class_name, d.name as dept_name FROM students s LEFT JOIN classes c ON s.class_id = c.id LEFT JOIN departments d ON c.dept_id = d.id WHERE s.reg_number = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reg);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return null;
    }

    public List<Student> findAll() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.*, c.name as class_name, d.name as dept_name FROM students s LEFT JOIN classes c ON s.class_id = c.id LEFT JOIN departments d ON c.dept_id = d.id";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapStudent(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public List<Student> findByClass(int classId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.*, c.name as class_name, d.name as dept_name FROM students s LEFT JOIN classes c ON s.class_id = c.id LEFT JOIN departments d ON c.dept_id = d.id WHERE s.class_id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public int save(Student s) {
        String sql = "INSERT INTO students (reg_number, user_id, class_id, first_name, last_name, email, phone, gender, current_sem, cgpa, sgpa, total_credits, backlogs, status, join_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getRegNumber());
            ps.setInt(2, s.getUserId());
            ps.setInt(3, s.getClassId());
            ps.setString(4, s.getFirstName());
            ps.setString(5, s.getLastName());
            ps.setString(6, s.getEmail());
            ps.setString(7, s.getPhone());
            ps.setString(8, s.getGender());
            ps.setInt(9, s.getCurrentSem());
            ps.setDouble(10, s.getCgpa());
            ps.setDouble(11, s.getSgpa());
            ps.setInt(12, s.getTotalCredits());
            ps.setInt(13, s.getBacklogs());
            ps.setString(14, s.getStatus());
            ps.setDate(15, s.getJoinDate() != null ? Date.valueOf(s.getJoinDate()) : null);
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

    public void update(Student s) {
        String sql = "UPDATE students SET first_name=?, last_name=?, email=?, phone=?, current_sem=?, cgpa=?, sgpa=?, total_credits=?, backlogs=?, status=?, class_id=? WHERE id=?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            ps.setInt(5, s.getCurrentSem());
            ps.setDouble(6, s.getCgpa());
            ps.setDouble(7, s.getSgpa());
            ps.setInt(8, s.getTotalCredits());
            ps.setInt(9, s.getBacklogs());
            ps.setString(10, s.getStatus());
            ps.setInt(11, s.getClassId());
            ps.setInt(12, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public List<Student> search(String query) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.*, c.name as class_name, d.name as dept_name FROM students s LEFT JOIN classes c ON s.class_id = c.id LEFT JOIN departments d ON c.dept_id = d.id WHERE s.reg_number LIKE ? OR s.first_name LIKE ? OR s.last_name LIKE ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String q = "%" + query + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            ps.setString(3, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setRegNumber(rs.getString("reg_number"));
        s.setUserId(rs.getInt("user_id"));
        s.setClassId(rs.getInt("class_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setGender(rs.getString("gender"));
        s.setCurrentSem(rs.getInt("current_sem"));
        s.setCgpa(rs.getDouble("cgpa"));
        s.setSgpa(rs.getDouble("sgpa"));
        s.setTotalCredits(rs.getInt("total_credits"));
        s.setBacklogs(rs.getInt("backlogs"));
        s.setStatus(rs.getString("status"));
        if (rs.getDate("join_date") != null) s.setJoinDate(rs.getDate("join_date").toLocalDate());
        try { s.setClassName(rs.getString("class_name")); } catch(Exception e) {}
        try { s.setDeptName(rs.getString("dept_name")); } catch(Exception e) {}
        return s;
    }
}
