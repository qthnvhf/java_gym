package com.gympro.dao;

import com.gympro.database.DBConnection;
import java.sql.*;

public class UserDAO {
    /**
     * Đăng nhập: kiểm tra username/phone + password trong bảng users.
     * @return mảng [id, full_name, role] nếu hợp lệ, hoặc null nếu sai.
     */
    public String[] loginAndGetUser(String usernameOrPhone, String password) {
        String sql = """
                SELECT TOP 1 id, full_name, role FROM users
                WHERE (username = ? OR phone = ?)
                  AND password = ?
                  AND status = 'active'
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usernameOrPhone);
            ps.setString(2, usernameOrPhone);
            ps.setString(3, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("full_name"),
                            rs.getString("role")
                    };
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đăng nhập: " + e.getMessage(), e);
        }
    }

    /** Đăng nhập đơn giản (giữ tương thích cũ). */
    public boolean login(String usernameOrPhone, String password) {
        return loginAndGetUser(usernameOrPhone, password) != null;
    }

    /** Kiểm tra username (email) đã tồn tại chưa. */
    public boolean existsByUsername(String username) {
        String sql = "SELECT TOP 1 id FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kiểm tra tài khoản: " + e.getMessage(), e);
        }
    }

    /**
     * Đăng ký tài khoản mới, ghi vào bảng users.
     * @return null nếu thành công, hoặc thông báo lỗi.
     */
    public String register(String fullName, String username, String phone, String password) {
        if (existsByUsername(username)) {
            return "Email/tên đăng nhập đã được sử dụng!";
        }
        String sql = """
                INSERT INTO users(username, phone, password, full_name, role, status)
                VALUES (?, ?, ?, ?, 'staff', 'active')
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            if (phone == null || phone.isBlank()) ps.setNull(2, Types.NVARCHAR);
            else ps.setString(2, phone);
            ps.setString(3, password);
            ps.setString(4, fullName);
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                return "Email/tên đăng nhập đã được sử dụng!";
            }
            throw new RuntimeException("Lỗi đăng ký: " + e.getMessage(), e);
        }
    }
}
