package com.gympro.dao;

import com.gympro.database.DBConnection;
import com.gympro.model.Payment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    public List<Payment> getAll() {
        String sql = """
                SELECT pay.id, COALESCE(m.name, N'Không rõ') AS member_name,
                       COALESCE(p.name, N'Không rõ') AS plan_name,
                       pay.amount, pay.method, pay.payment_date
                FROM payments pay
                LEFT JOIN members m ON pay.member_id = m.id
                LEFT JOIN plans p ON pay.plan_id = p.id
                ORDER BY pay.payment_date DESC, pay.id DESC
                """;
        List<Payment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Payment(
                        rs.getInt("id"),
                        rs.getString("member_name"),
                        rs.getString("plan_name"),
                        rs.getLong("amount"),
                        rs.getString("method"),
                        String.valueOf(rs.getDate("payment_date"))
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy thanh toán: " + e.getMessage(), e);
        }
        return list;
    }

    public int insertByPhoneAndPlanName(String memberPhone, String planName, long amount, String method, String paymentDate) {
        String sql = """
                INSERT INTO payments(member_id, plan_id, amount, method, payment_date, note, created_by)
                VALUES (
                    (SELECT TOP 1 id FROM members WHERE phone=?),
                    (SELECT TOP 1 id FROM plans WHERE name=?),
                    ?, ?, ?, ?, ?
                )
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, memberPhone);
            ps.setString(2, planName);
            ps.setLong(3, amount);
            ps.setString(4, method);
            ps.setDate(5, Date.valueOf(paymentDate));
            ps.setString(6, "Thanh toán gói " + planName);
            Integer uid = com.gympro.store.Session.getUserId();
            if (uid == null) ps.setNull(7, Types.INTEGER); else ps.setInt(7, uid);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm thanh toán: " + e.getMessage(), e);
        }
    }
}
