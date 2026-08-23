package com.spicas.repository;

import com.spicas.config.DatabaseConfig;
import com.spicas.model.CodingProfile;
import com.spicas.model.CodingSnapshot;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CodingRepository {
    public List<CodingProfile> findProfiles(int studentId) {
        List<CodingProfile> list = new ArrayList<>();
        String sql = "SELECT * FROM coding_profiles WHERE student_id = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapProfile(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public CodingProfile findProfile(int studentId, String platform) {
        String sql = "SELECT * FROM coding_profiles WHERE student_id = ? AND platform = ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, platform);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapProfile(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return null;
    }

    public void saveOrUpdateProfile(CodingProfile p) {
        String sql = "INSERT INTO coding_profiles (student_id, platform, username, profile_url, rating, max_rating, problems_solved, easy_solved, medium_solved, hard_solved, global_rank, stars, badges, contests_attended, last_synced) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE rating=VALUES(rating), max_rating=VALUES(max_rating), problems_solved=VALUES(problems_solved), easy_solved=VALUES(easy_solved), medium_solved=VALUES(medium_solved), hard_solved=VALUES(hard_solved), global_rank=VALUES(global_rank), stars=VALUES(stars), badges=VALUES(badges), contests_attended=VALUES(contests_attended), last_synced=VALUES(last_synced)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getStudentId());
            ps.setString(2, p.getPlatform());
            ps.setString(3, p.getUsername());
            ps.setString(4, p.getProfileUrl());
            ps.setInt(5, p.getRating());
            ps.setInt(6, p.getMaxRating());
            ps.setInt(7, p.getProblemsSolved());
            ps.setInt(8, p.getEasySolved());
            ps.setInt(9, p.getMediumSolved());
            ps.setInt(10, p.getHardSolved());
            ps.setInt(11, p.getGlobalRank());
            ps.setInt(12, p.getStars());
            ps.setInt(13, p.getBadges());
            ps.setInt(14, p.getContestsAttended());
            ps.setTimestamp(15, p.getLastSynced() != null ? Timestamp.valueOf(p.getLastSynced()) : new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public void updateProfile(CodingProfile p) {
        saveOrUpdateProfile(p);
    }

    public void saveSnapshot(CodingSnapshot s) {
        String sql = "INSERT INTO coding_snapshots (profile_id, snapshot_date, problems_solved, easy_solved, medium_solved, hard_solved, rating, global_rank) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getProfileId());
            ps.setDate(2, Date.valueOf(s.getSnapshotDate()));
            ps.setInt(3, s.getProblemsSolved());
            ps.setInt(4, s.getEasySolved());
            ps.setInt(5, s.getMediumSolved());
            ps.setInt(6, s.getHardSolved());
            ps.setInt(7, s.getRating());
            ps.setInt(8, s.getGlobalRank());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
    }

    public List<CodingSnapshot> findSnapshots(int profileId, int limit) {
        List<CodingSnapshot> list = new ArrayList<>();
        String sql = "SELECT * FROM coding_snapshots WHERE profile_id = ? ORDER BY snapshot_date DESC LIMIT ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, profileId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapSnapshot(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    public List<Map<String, Object>> findLeaderboard(String platform, int classId, int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT p.*, s.first_name, s.last_name, s.reg_number FROM coding_profiles p JOIN students s ON p.student_id = s.id WHERE p.platform = ? AND s.class_id = ? ORDER BY p.problems_solved DESC LIMIT ?";
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, platform);
            ps.setInt(2, classId);
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("studentId", rs.getInt("student_id"));
                    map.put("fullName", rs.getString("first_name") + " " + rs.getString("last_name"));
                    map.put("regNumber", rs.getString("reg_number"));
                    map.put("rating", rs.getInt("rating"));
                    map.put("problemsSolved", rs.getInt("problems_solved"));
                    list.add(map);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.getInstance().releaseConnection(conn);
        }
        return list;
    }

    private CodingProfile mapProfile(ResultSet rs) throws SQLException {
        CodingProfile p = new CodingProfile();
        p.setId(rs.getInt("id"));
        p.setStudentId(rs.getInt("student_id"));
        p.setPlatform(rs.getString("platform"));
        p.setUsername(rs.getString("username"));
        p.setProfileUrl(rs.getString("profile_url"));
        p.setRating(rs.getInt("rating"));
        p.setMaxRating(rs.getInt("max_rating"));
        p.setProblemsSolved(rs.getInt("problems_solved"));
        p.setEasySolved(rs.getInt("easy_solved"));
        p.setMediumSolved(rs.getInt("medium_solved"));
        p.setHardSolved(rs.getInt("hard_solved"));
        p.setGlobalRank(rs.getInt("global_rank"));
        p.setStars(rs.getInt("stars"));
        p.setBadges(rs.getInt("badges"));
        p.setContestsAttended(rs.getInt("contests_attended"));
        if (rs.getTimestamp("last_synced") != null) p.setLastSynced(rs.getTimestamp("last_synced").toLocalDateTime());
        return p;
    }

    private CodingSnapshot mapSnapshot(ResultSet rs) throws SQLException {
        CodingSnapshot s = new CodingSnapshot();
        s.setId(rs.getInt("id"));
        s.setProfileId(rs.getInt("profile_id"));
        if (rs.getDate("snapshot_date") != null) s.setSnapshotDate(rs.getDate("snapshot_date").toLocalDate());
        s.setProblemsSolved(rs.getInt("problems_solved"));
        s.setEasySolved(rs.getInt("easy_solved"));
        s.setMediumSolved(rs.getInt("medium_solved"));
        s.setHardSolved(rs.getInt("hard_solved"));
        s.setRating(rs.getInt("rating"));
        s.setGlobalRank(rs.getInt("global_rank"));
        return s;
    }
}
