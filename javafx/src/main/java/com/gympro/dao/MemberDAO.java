package com.gympro.dao;

import com.gympro.database.DBConnection;
import com.gympro.model.Member;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {
    public List<Member> getAll() {
        String sql = """
                SELECT m.id, m.name, m.email, m.phone, m.status, m.join_date, m.expiry, m.avatar,
                       COALESCE(p.name, '') AS plan_name
                FROM members m
                LEFT JOIN plans p ON m.plan_id = p.id
                ORDER BY m.id
                """;
        List<Member> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Member(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("plan_name"),
                        rs.getString("status"),
                        String.valueOf(rs.getDate("join_date")),
                        rs.getDate("expiry") == null ? "" : String.valueOf(rs.getDate("expiry")),
                        rs.getString("avatar")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách hội viên: " + e.getMessage(), e);
        }
        return list;
    }

    public int insert(Member m) {
        String sql = """
                INSERT INTO members(name, email, phone, plan_id, status, join_date, expiry, avatar, created_by)
                VALUES (?, ?, ?, (SELECT TOP 1 id FROM plans WHERE name=?), ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setString(4, m.getPlan());
            ps.setString(5, m.getStatus());
            ps.setDate(6, Date.valueOf(m.getJoinDate()));
            if (m.getExpiry() == null || m.getExpiry().isBlank()) ps.setNull(7, Types.DATE);
            else ps.setDate(7, Date.valueOf(m.getExpiry()));
            ps.setString(8, m.getAvatar());
            Integer uid = com.gympro.store.Session.getUserId();
            if (uid == null) ps.setNull(9, Types.INTEGER); else ps.setInt(9, uid);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm hội viên: " + e.getMessage(), e);
        }
    }

    public void update(int id, String name, String email, String phone, String plan, String expiry) {
        String sql = """
                UPDATE members
                SET name=?, email=?, phone=?, plan_id=(SELECT TOP 1 id FROM plans WHERE name=?), expiry=?
                WHERE id=?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, plan);
            if (expiry == null || expiry.isBlank()) ps.setNull(5, Types.DATE);
            else ps.setDate(5, Date.valueOf(expiry));
            ps.setInt(6, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật hội viên: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM members WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa hội viên: " + e.getMessage(), e);
        }
    }

    public Integer findIdByPhone(String phone) {
        String sql = "SELECT TOP 1 id FROM members WHERE phone=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm hội viên: " + e.getMessage(), e);
        }
    }
}
