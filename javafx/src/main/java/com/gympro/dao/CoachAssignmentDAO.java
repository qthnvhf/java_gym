package com.gympro.dao;

import com.gympro.database.DBConnection;
import com.gympro.model.CoachAssignment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng trung gian coach_assignments - phân công HLV phụ trách hội viên.
 */
public class CoachAssignmentDAO {

    private static final String BASE_SELECT = """
            SELECT ca.id, ca.coach_id, c.name AS coach_name,
                   ca.member_id, m.name AS member_name,
                   ca.schedule, ca.start_date, ca.end_date, ca.status, ca.note
            FROM coach_assignments ca
            JOIN coaches c ON ca.coach_id = c.id
            JOIN members m ON ca.member_id = m.id
            """;

    public List<CoachAssignment> getAll() {
        return query(BASE_SELECT + " ORDER BY ca.status, c.name, m.name", null);
    }

    /** Danh sách hội viên do 1 HLV phụ trách. */
    public List<CoachAssignment> getByCoach(int coachId) {
        return query(BASE_SELECT + " WHERE ca.coach_id = ? ORDER BY ca.status, m.name", coachId);
    }

    /** Các HLV đang phụ trách 1 hội viên. */
    public List<CoachAssignment> getByMember(int memberId) {
        return query(BASE_SELECT + " WHERE ca.member_id = ? ORDER BY ca.status, c.name", memberId);
    }

    private List<CoachAssignment> query(String sql, Integer param) {
        List<CoachAssignment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CoachAssignment(
                            rs.getInt("id"),
                            rs.getInt("coach_id"),
                            rs.getString("coach_name"),
                            rs.getInt("member_id"),
                            rs.getString("member_name"),
                            rs.getString("schedule"),
                            String.valueOf(rs.getDate("start_date")),
                            rs.getDate("end_date") == null ? "" : String.valueOf(rs.getDate("end_date")),
                            rs.getString("status"),
                            rs.getString("note")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy phân công HLV: " + e.getMessage(), e);
        }
        return list;
    }

    /** Đếm số hội viên đang được mỗi HLV phụ trách. */
    public int countActiveByCoach(int coachId) {
        String sql = "SELECT COUNT(*) FROM coach_assignments WHERE coach_id = ? AND status = 'active'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, coachId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm phân công: " + e.getMessage(), e);
        }
    }

    /** Phân công HLV (theo tên HLV và SĐT hội viên) phụ trách hội viên. */
    public int assign(String coachName, String memberPhone, String schedule, String note) {
        String sql = """
                INSERT INTO coach_assignments(coach_id, member_id, schedule, start_date, status, note)
                VALUES (
                    (SELECT TOP 1 id FROM coaches WHERE name = ?),
                    (SELECT TOP 1 id FROM members WHERE phone = ?),
                    ?, CAST(GETDATE() AS DATE), 'active', ?
                )
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, coachName);
            ps.setString(2, memberPhone);
            ps.setString(3, schedule);
            ps.setString(4, note);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi phân công HLV: " + e.getMessage(), e);
        }
    }

    /** Kết thúc một phân công (đổi status thành 'ended'). */
    public void end(int assignmentId) {
        String sql = "UPDATE coach_assignments SET status='ended', end_date=CAST(GETDATE() AS DATE) WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kết thúc phân công: " + e.getMessage(), e);
        }
    }
}
