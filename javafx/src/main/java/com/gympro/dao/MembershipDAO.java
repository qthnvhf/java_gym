package com.gympro.dao;

import com.gympro.database.DBConnection;
import com.gympro.model.Membership;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng trung gian memberships - lịch sử đăng ký gói tập của hội viên.
 */
public class MembershipDAO {

    /** Lấy toàn bộ lịch sử đăng ký (kèm tên hội viên, tên gói). */
    public List<Membership> getAll() {
        String sql = """
                SELECT ms.id, ms.member_id, m.name AS member_name,
                       ms.plan_id, p.name AS plan_name,
                       ms.start_date, ms.end_date, ms.price, ms.status, ms.note
                FROM memberships ms
                JOIN members m ON ms.member_id = m.id
                JOIN plans p   ON ms.plan_id = p.id
                ORDER BY ms.start_date DESC, ms.id DESC
                """;
        return query(sql, null);
    }

    /** Lấy lịch sử đăng ký của 1 hội viên cụ thể. */
    public List<Membership> getByMember(int memberId) {
        String sql = """
                SELECT ms.id, ms.member_id, m.name AS member_name,
                       ms.plan_id, p.name AS plan_name,
                       ms.start_date, ms.end_date, ms.price, ms.status, ms.note
                FROM memberships ms
                JOIN members m ON ms.member_id = m.id
                JOIN plans p   ON ms.plan_id = p.id
                WHERE ms.member_id = ?
                ORDER BY ms.start_date DESC, ms.id DESC
                """;
        return query(sql, memberId);
    }

    private List<Membership> query(String sql, Integer memberId) {
        List<Membership> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (memberId != null) ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Membership(
                            rs.getInt("id"),
                            rs.getInt("member_id"),
                            rs.getString("member_name"),
                            rs.getInt("plan_id"),
                            rs.getString("plan_name"),
                            String.valueOf(rs.getDate("start_date")),
                            rs.getDate("end_date") == null ? "" : String.valueOf(rs.getDate("end_date")),
                            rs.getLong("price"),
                            rs.getString("status"),
                            rs.getString("note")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy lịch sử gói tập: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Tạo một lần đăng ký mới. Đồng thời đánh dấu các gói active cũ của hội viên
     * thành 'expired' (vì đã đăng ký/gia hạn gói mới).
     * @return id của membership vừa tạo, hoặc -1 nếu thất bại.
     */
    public int insertByPhoneAndPlanName(String memberPhone, String planName,
                                        String startDate, String endDate,
                                        long price, String note, Integer paymentId) {
        String expireOld = """
                UPDATE memberships SET status='expired'
                WHERE status='active'
                  AND member_id = (SELECT TOP 1 id FROM members WHERE phone = ?)
                """;
        String insert = """
                INSERT INTO memberships(member_id, plan_id, start_date, end_date, price, status, payment_id, note)
                VALUES (
                    (SELECT TOP 1 id FROM members WHERE phone = ?),
                    (SELECT TOP 1 id FROM plans WHERE name = ?),
                    ?, ?, ?, 'active', ?, ?
                )
                """;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement up = conn.prepareStatement(expireOld)) {
                up.setString(1, memberPhone);
                up.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, memberPhone);
                ps.setString(2, planName);
                ps.setDate(3, Date.valueOf(startDate));
                if (endDate == null || endDate.isBlank()) ps.setNull(4, Types.DATE);
                else ps.setDate(4, Date.valueOf(endDate));
                ps.setLong(5, price);
                if (paymentId == null) ps.setNull(6, Types.INTEGER);
                else ps.setInt(6, paymentId);
                ps.setString(7, note);
                ps.executeUpdate();
                int newId = -1;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) newId = keys.getInt(1);
                }
                conn.commit();
                return newId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm lịch sử gói tập: " + e.getMessage(), e);
        }
    }
}
