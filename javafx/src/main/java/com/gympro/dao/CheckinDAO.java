package com.gympro.dao;

import com.gympro.database.DBConnection;
import java.sql.*;
import java.util.*;

public class CheckinDAO {
    public List<String[]> getTodayCheckins() {
        String sql = """
                SELECT m.name, FORMAT(c.checkin_time, 'HH:mm') AS time_text, m.avatar
                FROM checkins c
                JOIN members m ON c.member_id = m.id
                WHERE CAST(c.checkin_time AS DATE) = CAST(GETDATE() AS DATE)
                ORDER BY c.checkin_time DESC
                """;
        List<String[]> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("name"), rs.getString("time_text"), rs.getString("avatar")});
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy check-in hôm nay: " + e.getMessage(), e);
        }
        return list;
    }

    public String addCheckin(String input) {
        String findMemberSql = """
                SELECT TOP 1 id, name, status FROM members
                WHERE phone = ? OR LOWER(name) LIKE LOWER(?)
                """;
        String insertSql = "INSERT INTO checkins(member_id, created_by) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement find = conn.prepareStatement(findMemberSql)) {
            find.setString(1, input.trim());
            find.setString(2, "%" + input.trim() + "%");
            try (ResultSet rs = find.executeQuery()) {
                if (!rs.next()) return "Không tìm thấy hội viên!";
                int memberId = rs.getInt("id");
                String name = rs.getString("name");
                String status = rs.getString("status");
                if (!"active".equals(status)) return "Hội viên " + name + " chưa kích hoạt hoặc đã hết hạn!";

                try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                    insert.setInt(1, memberId);
                    Integer uid = com.gympro.store.Session.getUserId();
                    if (uid == null) insert.setNull(2, Types.INTEGER); else insert.setInt(2, uid);
                    insert.executeUpdate();
                    return null;
                } catch (SQLException duplicate) {
                    if (duplicate.getErrorCode() == 2601 || duplicate.getErrorCode() == 2627) {
                        return "Hội viên " + name + " đã check-in hôm nay rồi!";
                    }
                    throw duplicate;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi check-in: " + e.getMessage(), e);
        }
    }
}
