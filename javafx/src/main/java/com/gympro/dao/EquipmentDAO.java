package com.gympro.dao;

import com.gympro.database.DBConnection;
import com.gympro.model.Equipment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {
    public List<Equipment> getAll() {
        String sql = "SELECT * FROM equipment ORDER BY id";
        List<Equipment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Equipment(
                        rs.getInt("id"), rs.getString("name"), rs.getString("brand"),
                        rs.getInt("quantity"), rs.getString("status"),
                        rs.getDate("last_maintenance") == null ? "" : String.valueOf(rs.getDate("last_maintenance"))
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy thiết bị: " + e.getMessage(), e);
        }
        return list;
    }

    public int insert(Equipment e) {
        String sql = "INSERT INTO equipment(name, brand, quantity, status, last_maintenance) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getBrand());
            ps.setInt(3, e.getQuantity());
            ps.setString(4, e.getStatus());
            if (e.getLastMaintenance() == null || e.getLastMaintenance().isBlank()) ps.setNull(5, Types.DATE);
            else ps.setDate(5, Date.valueOf(e.getLastMaintenance()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Lỗi thêm thiết bị: " + ex.getMessage(), ex);
        }
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE equipment SET status=?, last_maintenance = CASE WHEN ?='good' THEN CAST(GETDATE() AS DATE) ELSE last_maintenance END WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, status);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật thiết bị: " + e.getMessage(), e);
        }
    }

    /** Xóa thiết bị (lịch sử bảo trì tự xóa theo FK ON DELETE CASCADE). */
    public void delete(int id) {
        String sql = "DELETE FROM equipment WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa thiết bị: " + e.getMessage(), e);
        }
    }
}
