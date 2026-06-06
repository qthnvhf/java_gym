package com.gympro.dao;

import com.gympro.database.DBConnection;
import com.gympro.model.Coach;
import java.sql.*;
import java.util.*;

public class CoachDAO {
    public List<Coach> getAll() {
        String sql = "SELECT * FROM coaches ORDER BY id";
        List<Coach> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Coach(
                        rs.getInt("id"), rs.getString("name"), rs.getString("phone"), rs.getString("email"),
                        rs.getString("specialty"), rs.getString("experience"), rs.getString("certifications"),
                        rs.getString("bio"), rs.getString("status"), rs.getString("avatar")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy HLV: " + e.getMessage(), e);
        }
        return list;
    }

    public int insert(Coach c) {
        String sql = """
                INSERT INTO coaches(name, phone, email, specialty, experience, certifications, bio, status, avatar)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName()); ps.setString(2, c.getPhone()); ps.setString(3, c.getEmail());
            ps.setString(4, c.getSpecialty()); ps.setString(5, c.getExperience()); ps.setString(6, c.getCertifications());
            ps.setString(7, c.getBio()); ps.setString(8, c.getStatus()); ps.setString(9, c.getAvatar());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm HLV: " + e.getMessage(), e);
        }
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE coaches SET status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật HLV: " + e.getMessage(), e);
        }
    }

    /** Xóa HLV (phân công của HLV tự xóa theo FK ON DELETE CASCADE). */
    public void delete(int id) {
        String sql = "DELETE FROM coaches WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa HLV: " + e.getMessage(), e);
        }
    }
}
