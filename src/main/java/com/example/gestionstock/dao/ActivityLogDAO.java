package com.example.gestionstock.dao;

import com.example.gestionstock.model.ActivityLog;
import com.example.gestionstock.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ActivityLogDAO {

    public void log(int userId, String action, String targetType, int targetId, String details) {
        String sql = "INSERT INTO activity_logs (user_id, action, target_type, target_id, details, created_at) VALUES (?, ?, ?, ?, ?, NOW())";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, targetType);
            ps.setInt(4, targetId);
            ps.setString(5, details);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<ActivityLog> findAll() {
        List<ActivityLog> logs = new ArrayList<>();
        String sql = "SELECT id, user_id, action, target_type, target_id, details, created_at FROM activity_logs ORDER BY created_at DESC";

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ActivityLog log = new ActivityLog();
                log.setId(rs.getInt("id"));
                log.setUserId(rs.getInt("user_id"));
                log.setAction(rs.getString("action"));
                log.setTargetType(rs.getString("target_type"));
                log.setTargetId(rs.getInt("target_id"));
                log.setDetails(rs.getString("details"));

                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    log.setCreatedAt(ts.toLocalDateTime());
                }

                logs.add(log);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return logs;
    }
}