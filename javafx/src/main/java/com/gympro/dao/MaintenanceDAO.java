package com.gympro.dao;

import com.gympro.database.DBConnection;
import com.gympro.model.Maintenance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng equipment_maintenance - lịch sử bảo trì thiết bị (1:N với equipment).
 */
public class MaintenanceDAO {

    private static final String BASE_SELECT = """
            SELECT em.id, em.equipment_id, e.name AS equipment_name,
                   em.maintenance_date, em.type, em.technician, em.cost,
                   em.description, em.next_due_date, em.status_after
            FROM equipment_maintenance em
            JOIN equipment e ON em.equipment_id = e.id
            """;

    public List<Maintenance> getAll() {
        return query(BASE_SELECT + " ORDER BY em.maintenance_date DESC, em.id DESC", null);
    }

    /** Lịch sử bảo trì của một thiết bị. */
    public List<Maintenance> getByEquipment(int equipmentId) {
        return query(BASE_SELECT + " WHERE em.equipment_id = ? ORDER BY em.maintenance_date DESC, em.id DESC", equipmentId);
    }

    private List<Maintenance> query(String sql, Integer equipmentId) {
        List<Maintenance> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (equipmentId != null) ps.setInt(1, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Maintenance(
                            rs.getInt("id"),
                            rs.getInt("equipment_id"),
                            rs.getString("equipment_name"),
                            String.valueOf(rs.getDate("maintenance_date")),
                            rs.getString("type"),
                            rs.getString("technician"),
                            rs.getLong("cost"),
                            rs.getString("description"),
                            rs.getDate("next_due_date") == null ? "" : String.valueOf(rs.getDate("next_due_date")),
                            rs.getString("status_after")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy lịch sử bảo trì: " + e.getMessage(), e);
        }
        return list;
    }

    /** Đếm số lần bảo trì của một thiết bị. */
    public int countByEquipment(int equipmentId) {
        String sql = "SELECT COUNT(*) FROM equipment_maintenance WHERE equipment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm bảo trì: " + e.getMessage(), e);
        }
    }

    /**
     * Thêm một lần bảo trì. Đồng thời cập nhật trạng thái + ngày bảo trì gần nhất
     * của thiết bị tương ứng (giữ đồng bộ giữa equipment và lịch sử).
     * @return id của bản ghi vừa tạo.
     */
    public int insert(int equipmentId, String date, String type, String technician,
                      long cost, String description, String nextDueDate, String statusAfter) {
        String insert = """
                INSERT INTO equipment_maintenance(equipment_id, maintenance_date, type, technician, cost, description, next_due_date, status_after, created_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String updateEquip = """
                UPDATE equipment
                SET last_maintenance = ?,
                    status = COALESCE(?, status)
                WHERE id = ?
                """;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int newId;
            try (PreparedStatement ps = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, equipmentId);
                ps.setDate(2, Date.valueOf(date));
                ps.setString(3, type);
                ps.setString(4, technician);
                ps.setLong(5, cost);
                ps.setString(6, description);
                if (nextDueDate == null || nextDueDate.isBlank()) ps.setNull(7, Types.DATE);
                else ps.setDate(7, Date.valueOf(nextDueDate));
                if (statusAfter == null || statusAfter.isBlank()) ps.setNull(8, Types.NVARCHAR);
                else ps.setString(8, statusAfter);
                Integer uid = com.gympro.store.Session.getUserId();
                if (uid == null) ps.setNull(9, Types.INTEGER); else ps.setInt(9, uid);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    newId = keys.next() ? keys.getInt(1) : -1;
                }
            }
            try (PreparedStatement up = conn.prepareStatement(updateEquip)) {
                up.setDate(1, Date.valueOf(date));
                if (statusAfter == null || statusAfter.isBlank()) up.setNull(2, Types.NVARCHAR);
                else up.setString(2, statusAfter);
                up.setInt(3, equipmentId);
                up.executeUpdate();
            }
            conn.commit();
            return newId;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm bảo trì: " + e.getMessage(), e);
        }
    }
}
