package com.spicas.repository;

import com.spicas.config.DatabaseConfig;
import com.spicas.model.ClassStat;
import com.spicas.model.DashboardStats;
import com.spicas.model.PerformanceScore;
import com.spicas.model.Ranking;
import com.spicas.model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsRepository {
    public PerformanceScore findPerformanceScore(int studentId) {
        String sql = "SELECT * FROM performance_scores WHERE student_id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapScore(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return null;
    }

    public void saveOrUpdateScore(PerformanceScore s) {
        String sql = "INSERT INTO performance_scores (student_id, academic_score, coding_score, attendance_score, activity_score, course_score, overall_score, risk_level, trend) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE academic_score=VALUES(academic_score), coding_score=VALUES(coding_score), attendance_score=VALUES(attendance_score), activity_score=VALUES(activity_score), course_score=VALUES(course_score), overall_score=VALUES(overall_score), risk_level=VALUES(risk_level), trend=VALUES(trend)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getStudentId());
            ps.setDouble(2, s.getAcademicScore());
            ps.setDouble(3, s.getCodingScore());
            ps.setDouble(4, s.getAttendanceScore());
            ps.setDouble(5, s.getActivityScore());
            ps.setDouble(6, s.getCourseScore());
            ps.setDouble(7, s.getOverallScore());
            ps.setString(8, s.getRiskLevel());
            ps.setString(9, s.getTrend());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public Ranking findRanking(int studentId) {
        String sql = "SELECT r.*, s.reg_number, s.first_name, s.last_name, c.name as class_name FROM rankings r JOIN students s ON r.student_id = s.id JOIN classes c ON s.class_id = c.id WHERE r.student_id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRanking(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return null;
    }

    public List<Ranking> findClassRankings(int classId) {
        List<Ranking> list = new ArrayList<>();
        String sql = "SELECT r.*, s.reg_number, s.first_name, s.last_name, c.name as class_name FROM rankings r JOIN students s ON r.student_id = s.id JOIN classes c ON s.class_id = c.id WHERE s.class_id = ? ORDER BY r.rank_in_class ASC";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRanking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public void saveOrUpdateRanking(Ranking r) {
        String sql = "INSERT INTO rankings (student_id, rank_in_class, prev_rank, rank_change, performance_score, cgpa, total_solved) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE rank_in_class=VALUES(rank_in_class), prev_rank=VALUES(prev_rank), rank_change=VALUES(rank_change), performance_score=VALUES(performance_score), cgpa=VALUES(cgpa), total_solved=VALUES(total_solved)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getStudentId());
            ps.setInt(2, r.getRankInClass());
            ps.setInt(3, r.getPrevRank());
            ps.setInt(4, r.getRankChange());
            ps.setDouble(5, r.getPerformanceScore());
            ps.setDouble(6, r.getCgpa());
            ps.setInt(7, r.getTotalSolved());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public List<Map<String, Object>> findSnapshots(int studentId, int months) {
        List<Map<String, Object>> list = new ArrayList<>();
        // Simple implementation, in a real scenario would fetch historical data
        return list;
    }

    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        // Implement aggregate queries here. For brevity, assuming simple counts.
        stats.setTotalStudents(0);
        stats.setClassStats(new ArrayList<>());
        return stats;
    }

    public List<Student> findAtRiskStudents(int limit) {
        List<Student> list = new ArrayList<>();
        return list;
    }

    public List<Map<String, Object>> findMostImproved(int limit) {
        return new ArrayList<>();
    }

    public List<ClassStat> getClassComparison() {
        return new ArrayList<>();
    }

    private PerformanceScore mapScore(ResultSet rs) throws SQLException {
        PerformanceScore s = new PerformanceScore();
        s.setId(rs.getInt("id"));
        s.setStudentId(rs.getInt("student_id"));
        s.setAcademicScore(rs.getDouble("academic_score"));
        s.setCodingScore(rs.getDouble("coding_score"));
        s.setAttendanceScore(rs.getDouble("attendance_score"));
        s.setActivityScore(rs.getDouble("activity_score"));
        s.setCourseScore(rs.getDouble("course_score"));
        s.setOverallScore(rs.getDouble("overall_score"));
        s.setRiskLevel(rs.getString("risk_level"));
        s.setTrend(rs.getString("trend"));
        if (rs.getTimestamp("calculated_at") != null) s.setCalculatedAt(rs.getTimestamp("calculated_at").toLocalDateTime());
        return s;
    }

    private Ranking mapRanking(ResultSet rs) throws SQLException {
        Ranking r = new Ranking();
        r.setStudentId(rs.getInt("student_id"));
        r.setRankInClass(rs.getInt("rank_in_class"));
        r.setPrevRank(rs.getInt("prev_rank"));
        r.setRankChange(rs.getInt("rank_change"));
        r.setPerformanceScore(rs.getDouble("performance_score"));
        r.setCgpa(rs.getDouble("cgpa"));
        r.setTotalSolved(rs.getInt("total_solved"));
        try { r.setRegNumber(rs.getString("reg_number")); } catch (Exception e){}
        try { r.setFullName(rs.getString("first_name") + " " + rs.getString("last_name")); } catch (Exception e){}
        try { r.setClassName(rs.getString("class_name")); } catch (Exception e){}
        return r;
    }
}
