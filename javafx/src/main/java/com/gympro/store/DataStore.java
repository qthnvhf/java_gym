package com.gympro.store;

import com.gympro.dao.*;
import com.gympro.database.DBConnection;
import com.gympro.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * DataStore phiên bản SQL Server.
 * File này dùng để thay thế DataStore.java cũ đang lưu dữ liệu trong RAM.
 */
public class DataStore {
    private static DataStore instance;

    private final MemberDAO memberDAO = new MemberDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final PlanDAO planDAO = new PlanDAO();
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final CoachDAO coachDAO = new CoachDAO();
    private final CheckinDAO checkinDAO = new CheckinDAO();
    private final MembershipDAO membershipDAO = new MembershipDAO();
    private final CoachAssignmentDAO assignmentDAO = new CoachAssignmentDAO();
    private final MaintenanceDAO maintenanceDAO = new MaintenanceDAO();

    private final ObservableList<Member> members = FXCollections.observableArrayList();
    private final ObservableList<Payment> payments = FXCollections.observableArrayList();
    private final ObservableList<Plan> plans = FXCollections.observableArrayList();
    private final ObservableList<Equipment> equipment = FXCollections.observableArrayList();
    private final ObservableList<Coach> coaches = FXCollections.observableArrayList();
    private final ObservableList<String[]> checkins = FXCollections.observableArrayList();
    private final ObservableList<Membership> memberships = FXCollections.observableArrayList();
    private final ObservableList<CoachAssignment> assignments = FXCollections.observableArrayList();
    private final ObservableList<Maintenance> maintenances = FXCollections.observableArrayList();

    private int nextId = 100;

    private DataStore() {
        reloadAll();
        nextId = loadNextId();
    }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    public void reloadAll() {
        plans.setAll(planDAO.getAll());
        members.setAll(memberDAO.getAll());
        payments.setAll(paymentDAO.getAll());
        equipment.setAll(equipmentDAO.getAll());
        coaches.setAll(coachDAO.getAll());
        checkins.setAll(checkinDAO.getTodayCheckins());
        memberships.setAll(membershipDAO.getAll());
        assignments.setAll(assignmentDAO.getAll());
        maintenances.setAll(maintenanceDAO.getAll());
    }

    public ObservableList<Member> getMembers() { return members; }

    public void addMember(Member m) {
        memberDAO.insert(m);
        members.setAll(memberDAO.getAll());
        nextId = loadNextId();
    }

    public void deleteMember(int id) {
        memberDAO.delete(id);
        members.removeIf(m -> m.getId() == id);
    }

    /**
     * Dọn hội viên hết hạn quá {@code days} ngày (gọi stored procedure
     * sp_cleanup_expired_members). Trả về số hội viên đã xóa.
     */
    public int cleanupExpiredMembers(int days) {
        int deleted = 0;
        String sql = "{call sp_cleanup_expired_members(?, ?)}";
        try (java.sql.Connection conn = com.gympro.database.DBConnection.getConnection();
             java.sql.CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, days);
            cs.registerOutParameter(2, java.sql.Types.INTEGER);
            cs.execute();
            deleted = cs.getInt(2);
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Lỗi dọn hội viên hết hạn: " + e.getMessage(), e);
        }
        // Làm mới dữ liệu liên quan
        reloadAll();
        nextId = loadNextId();
        return deleted;
    }

    public void updateMember(int id, String name, String email, String phone, String plan, String expiry) {
        memberDAO.update(id, name, email, phone, plan, expiry);
        members.stream().filter(m -> m.getId() == id).findFirst().ifPresent(m -> {
            m.setName(name);
            m.setEmail(email);
            m.setPhone(phone);
            m.setPlan(plan);
            m.setExpiry(expiry);
        });
    }

    public ObservableList<Payment> getPayments() { return payments; }

    public void addPayment(String memberPhone, String memberName, String planName, long amount, String method, String date) {
        paymentDAO.insertByPhoneAndPlanName(memberPhone, planName, amount, method, date);
        payments.setAll(paymentDAO.getAll());
        nextId = loadNextId();
    }

    public ObservableList<Membership> getMemberships() { return memberships; }

    /**
     * Đăng ký / gia hạn gói tập: ghi 1 dòng vào bảng trung gian memberships
     * VÀ 1 dòng thanh toán tương ứng. Dùng khi hội viên chọn gói ở trang Gói tập.
     */
    public void registerMembership(String memberPhone, String memberName, String planName,
                                   String startDate, String endDate,
                                   long price, String method, String note) {
        // 1) Ghi giao dịch thanh toán
        paymentDAO.insertByPhoneAndPlanName(memberPhone, planName, price, method, startDate);
        // 2) Ghi lịch sử đăng ký gói (đồng thời đánh dấu gói cũ là expired)
        membershipDAO.insertByPhoneAndPlanName(memberPhone, planName, startDate, endDate, price, note, null);
        // 3) Làm mới dữ liệu liên quan
        //    (trigger DB đã tự đồng bộ members.plan_id/expiry/status từ memberships,
        //     nên reload members để bộ nhớ khớp với CSDL)
        payments.setAll(paymentDAO.getAll());
        memberships.setAll(membershipDAO.getAll());
        members.setAll(memberDAO.getAll());
        nextId = loadNextId();
    }

    /** Lịch sử đăng ký gói của 1 hội viên. */
    public java.util.List<Membership> getMembershipsByMember(int memberId) {
        return membershipDAO.getByMember(memberId);
    }

    public ObservableList<Plan> getPlans() { return plans; }

    /** Thêm gói tập mới. */
    public void addPlan(Plan p) {
        planDAO.insert(p);
        plans.setAll(planDAO.getAll());
    }

    /**
     * Xóa gói tập. Trả về true nếu xóa hẳn, false nếu chỉ ẩn (còn ràng buộc dữ liệu).
     */
    public boolean deletePlan(int id) {
        boolean hardDeleted = planDAO.delete(id);
        plans.setAll(planDAO.getAll());
        return hardDeleted;
    }

    public ObservableList<Equipment> getEquipment() { return equipment; }

    public void addEquipment(Equipment e) {
        equipmentDAO.insert(e);
        equipment.setAll(equipmentDAO.getAll());
        nextId = loadNextId();
    }

    public void updateEquipmentStatus(int id, String status) {
        equipmentDAO.updateStatus(id, status);
        equipment.setAll(equipmentDAO.getAll());
    }

    public void deleteEquipment(int id) {
        equipmentDAO.delete(id);
        equipment.removeIf(e -> e.getId() == id);
    }

    // ===== Equipment Maintenance (lịch sử bảo trì thiết bị) =====
    public ObservableList<Maintenance> getMaintenances() { return maintenances; }

    public java.util.List<Maintenance> getMaintenancesByEquipment(int equipmentId) {
        return maintenanceDAO.getByEquipment(equipmentId);
    }

    public int countMaintenances(int equipmentId) {
        return maintenanceDAO.countByEquipment(equipmentId);
    }

    /** Ghi một lần bảo trì + đồng bộ trạng thái thiết bị. */
    public void addMaintenance(int equipmentId, String date, String type, String technician,
                               long cost, String description, String nextDueDate, String statusAfter) {
        maintenanceDAO.insert(equipmentId, date, type, technician, cost, description, nextDueDate, statusAfter);
        maintenances.setAll(maintenanceDAO.getAll());
        equipment.setAll(equipmentDAO.getAll());
    }

    public ObservableList<Coach> getCoaches() { return coaches; }

    public void addCoach(Coach c) {
        coachDAO.insert(c);
        coaches.setAll(coachDAO.getAll());
        nextId = loadNextId();
    }

    public void updateCoachStatus(int id, String status) {
        coachDAO.updateStatus(id, status);
        coaches.setAll(coachDAO.getAll());
    }

    public void deleteCoach(int id) {
        coachDAO.delete(id);
        coaches.removeIf(c -> c.getId() == id);
    }

    // ===== Coach Assignments (phân công HLV phụ trách hội viên) =====
    public ObservableList<CoachAssignment> getAssignments() { return assignments; }

    public java.util.List<CoachAssignment> getAssignmentsByCoach(int coachId) {
        return assignmentDAO.getByCoach(coachId);
    }

    public java.util.List<CoachAssignment> getAssignmentsByMember(int memberId) {
        return assignmentDAO.getByMember(memberId);
    }

    public int countMembersOfCoach(int coachId) {
        return assignmentDAO.countActiveByCoach(coachId);
    }

    public void assignCoach(String coachName, String memberPhone, String schedule, String note) {
        assignmentDAO.assign(coachName, memberPhone, schedule, note);
        assignments.setAll(assignmentDAO.getAll());
    }

    public void endAssignment(int assignmentId) {
        assignmentDAO.end(assignmentId);
        assignments.setAll(assignmentDAO.getAll());
    }

    public ObservableList<String[]> getCheckins() { return checkins; }

    public String addCheckin(String input) {
        String error = checkinDAO.addCheckin(input);
        checkins.setAll(checkinDAO.getTodayCheckins());
        return error;
    }

    public int getNextId() { return nextId++; }

    private int loadNextId() {
        String sql = """
                SELECT (
                    SELECT MAX(v) FROM (VALUES
                        (COALESCE((SELECT MAX(id) FROM members), 0)),
                        (COALESCE((SELECT MAX(id) FROM payments), 0)),
                        (COALESCE((SELECT MAX(id) FROM equipment), 0)),
                        (COALESCE((SELECT MAX(id) FROM coaches), 0))
                    ) AS T(v)
                ) + 1 AS next_id
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("next_id") : 100;
        } catch (Exception e) {
            return 100;
        }
    }
}
