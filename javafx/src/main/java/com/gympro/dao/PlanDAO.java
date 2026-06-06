package com.gympro.dao;

import com.gympro.database.DBConnection;
import com.gympro.model.Plan;
import java.sql.*;
import java.util.*;

public class PlanDAO {
    public List<Plan> getAll() {
        String sql = "SELECT * FROM plans WHERE status='active' ORDER BY id";
        List<Plan> plans = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                plans.add(new Plan(
                        id,
                        rs.getString("name"),
                        rs.getLong("price"),
                        rs.getInt("duration"),
                        rs.getString("color"),
                        rs.getString("category"),
                        rs.getString("unit"),
                        rs.getBoolean("popular"),
                        getFeatures(id)
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách gói tập: " + e.getMessage(), e);
        }
        return plans;
    }

    public List<String> getFeatures(int planId) {
        String sql = "SELECT feature FROM plan_features WHERE plan_id=? ORDER BY id";
        List<String> features = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) features.add(rs.getString("feature"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy tiện ích gói tập: " + e.getMessage(), e);
        }
        return features;
    }

    public Integer findIdByName(String planName) {
        String sql = "SELECT TOP 1 id FROM plans WHERE name=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, planName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm gói tập: " + e.getMessage(), e);
        }
    }

    /** Thêm gói tập mới + danh sách tiện ích. Trả về id gói vừa tạo. */
    public int insert(Plan p) {
        String sql = """
                INSERT INTO plans(name, price, duration, category, unit, color, popular, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, 'active')
                """;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int newId;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, p.getName());
                ps.setLong(2, p.getPrice());
                ps.setInt(3, p.getDuration());
                ps.setString(4, p.getCategory());
                ps.setString(5, p.getUnit());
                ps.setString(6, p.getColor());
                ps.setBoolean(7, p.isPopular());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    newId = keys.next() ? keys.getInt(1) : -1;
                }
            }
            // Thêm tiện ích (nếu có)
            if (newId > 0 && p.getFeatures() != null && !p.getFeatures().isEmpty()) {
                String fSql = "INSERT INTO plan_features(plan_id, feature) VALUES (?, ?)";
                try (PreparedStatement fps = conn.prepareStatement(fSql)) {
                    for (String f : p.getFeatures()) {
                        if (f == null || f.isBlank()) continue;
                        fps.setInt(1, newId);
                        fps.setString(2, f.trim());
                        fps.addBatch();
                    }
                    fps.executeBatch();
                }
            }
            conn.commit();
            return newId;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm gói tập: " + e.getMessage(), e);
        }
    }

    /**
     * Xóa gói tập. Nếu còn hội viên/thanh toán tham chiếu, không xóa cứng mà
     * chuyển trạng thái sang 'inactive' (ẩn khỏi danh sách) để giữ toàn vẹn dữ liệu.
     * @return true nếu xóa cứng được, false nếu chỉ ẩn (vẫn còn ràng buộc).
     */
    public boolean delete(int id) {
        // Kiểm tra ràng buộc từ members / payments / memberships
        String checkSql = """
                SELECT
                    (SELECT COUNT(*) FROM members WHERE plan_id=?) +
                    (SELECT COUNT(*) FROM payments WHERE plan_id=?) +
                    (SELECT COUNT(*) FROM memberships WHERE plan_id=?) AS refs
                """;
        try (Connection conn = DBConnection.getConnection()) {
            int refs;
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, id); ps.setInt(2, id); ps.setInt(3, id);
                try (ResultSet rs = ps.executeQuery()) {
                    refs = rs.next() ? rs.getInt("refs") : 0;
                }
            }
            if (refs > 0) {
                // Còn dữ liệu liên quan -> chỉ ẩn gói
                try (PreparedStatement ps = conn.prepareStatement("UPDATE plans SET status='inactive' WHERE id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                return false;
            }
            // Không còn ràng buộc -> xóa cứng (plan_features cascade)
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM plans WHERE id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa gói tập: " + e.getMessage(), e);
        }
    }
}
