package com.spicas.repository;

import com.spicas.config.DatabaseConfig;
import com.spicas.model.AcademicRecord;
import com.spicas.model.AttendanceRecord;
import com.spicas.model.SubjectGrade;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AcademicRepository {
    public List<AcademicRecord> findByStudent(int studentId) {
        List<AcademicRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM academic_records WHERE student_id = ? ORDER BY semester";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapAcademicRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public AcademicRecord findBySemester(int studentId, int semester) {
        String sql = "SELECT * FROM academic_records WHERE student_id = ? AND semester = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapAcademicRecord(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return null;
    }

    public void saveOrUpdate(AcademicRecord r) {
        String sql = "INSERT INTO academic_records (student_id, semester, academic_year, sgpa, cgpa, credits_earned, backlogs, rank_in_class) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE sgpa=VALUES(sgpa), cgpa=VALUES(cgpa), credits_earned=VALUES(credits_earned), backlogs=VALUES(backlogs), rank_in_class=VALUES(rank_in_class)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getStudentId());
            ps.setInt(2, r.getSemester());
            ps.setString(3, r.getAcademicYear());
            ps.setDouble(4, r.getSgpa());
            ps.setDouble(5, r.getCgpa());
            ps.setInt(6, r.getCreditsEarned());
            ps.setInt(7, r.getBacklogs());
            ps.setInt(8, r.getRankInClass());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public List<SubjectGrade> findGrades(int studentId, int semester) {
        List<SubjectGrade> list = new ArrayList<>();
        String sql = "SELECT * FROM subject_grades WHERE student_id = ? AND semester = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapSubjectGrade(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public void saveGrade(SubjectGrade g) {
        String sql = "INSERT INTO subject_grades (student_id, subject_id, subject_code, subject_name, credits, semester, internal_marks, external_marks, total_marks, grade, grade_point, result) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, g.getStudentId());
            ps.setInt(2, g.getSubjectId());
            ps.setString(3, g.getSubjectCode());
            ps.setString(4, g.getSubjectName());
            ps.setInt(5, g.getCredits());
            ps.setInt(6, g.getSemester());
            ps.setInt(7, g.getInternalMarks());
            ps.setInt(8, g.getExternalMarks());
            ps.setInt(9, g.getTotalMarks());
            ps.setString(10, g.getGrade());
            ps.setInt(11, g.getGradePoint());
            ps.setString(12, g.getResult());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public List<AttendanceRecord> findAttendance(int studentId, int semester) {
        List<AttendanceRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance_records WHERE student_id = ? AND semester = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapAttendanceRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public void saveAttendance(AttendanceRecord a) {
        String sql = "INSERT INTO attendance_records (student_id, subject_id, subject_code, subject_name, semester, classes_held, classes_attended, percentage, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getStudentId());
            ps.setInt(2, a.getSubjectId());
            ps.setString(3, a.getSubjectCode());
            ps.setString(4, a.getSubjectName());
            ps.setInt(5, a.getSemester());
            ps.setInt(6, a.getClassesHeld());
            ps.setInt(7, a.getClassesAttended());
            ps.setDouble(8, a.getPercentage());
            ps.setString(9, a.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    private AcademicRecord mapAcademicRecord(ResultSet rs) throws SQLException {
        AcademicRecord r = new AcademicRecord();
        r.setId(rs.getInt("id"));
        r.setStudentId(rs.getInt("student_id"));
        r.setSemester(rs.getInt("semester"));
        r.setAcademicYear(rs.getString("academic_year"));
        r.setSgpa(rs.getDouble("sgpa"));
        r.setCgpa(rs.getDouble("cgpa"));
        r.setCreditsEarned(rs.getInt("credits_earned"));
        r.setBacklogs(rs.getInt("backlogs"));
        r.setRankInClass(rs.getInt("rank_in_class"));
        return r;
    }

    private SubjectGrade mapSubjectGrade(ResultSet rs) throws SQLException {
        SubjectGrade g = new SubjectGrade();
        g.setId(rs.getInt("id"));
        g.setStudentId(rs.getInt("student_id"));
        g.setSubjectId(rs.getInt("subject_id"));
        g.setSubjectCode(rs.getString("subject_code"));
        g.setSubjectName(rs.getString("subject_name"));
        g.setCredits(rs.getInt("credits"));
        g.setSemester(rs.getInt("semester"));
        g.setInternalMarks(rs.getInt("internal_marks"));
        g.setExternalMarks(rs.getInt("external_marks"));
        g.setTotalMarks(rs.getInt("total_marks"));
        g.setGrade(rs.getString("grade"));
        g.setGradePoint(rs.getInt("grade_point"));
        g.setResult(rs.getString("result"));
        return g;
    }

    private AttendanceRecord mapAttendanceRecord(ResultSet rs) throws SQLException {
        AttendanceRecord a = new AttendanceRecord();
        a.setId(rs.getInt("id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setSubjectId(rs.getInt("subject_id"));
        a.setSubjectCode(rs.getString("subject_code"));
        a.setSubjectName(rs.getString("subject_name"));
        a.setSemester(rs.getInt("semester"));
        a.setClassesHeld(rs.getInt("classes_held"));
        a.setClassesAttended(rs.getInt("classes_attended"));
        a.setPercentage(rs.getDouble("percentage"));
        a.setStatus(rs.getString("status"));
        return a;
    }
}
