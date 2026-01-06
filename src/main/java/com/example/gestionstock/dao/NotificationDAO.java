package com.example.gestionstock.dao;

import com.example.gestionstock.model.Notification;
import com.example.gestionstock.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public void createNotification(Notification n) {
        String sql = "INSERT INTO notifications (recipient_id, message, type, is_read) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, n.getRecipientId());
            pstmt.setString(2, n.getMessage());
            pstmt.setString(3, n.getType());
            pstmt.setBoolean(4, n.isRead());
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Notification> getAllByRecipient(int userId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT id, recipient_id, message, type, is_read, created_at FROM notifications WHERE recipient_id = ? ORDER BY created_at DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification();
                    n.setId(rs.getInt("id"));
                    n.setRecipientId(rs.getInt("recipient_id"));
                    n.setMessage(rs.getString("message"));
                    n.setType(rs.getString("type"));
                    n.setRead(rs.getBoolean("is_read"));

                    // Handling the timestamp conversion to LocalDateTime
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) {
                        n.setCreatedAt(ts.toLocalDateTime());
                    }

                    list.add(n);
                }
            }
            // Debugging line to see what is happening in the background
            System.out.println("DAO: Found " + list.size() + " notifications for user ID " + userId);

        } catch (Exception e) {
            System.err.println("DAO Error in getAllByRecipient: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}