package com.gympro.store;

/**
 * Lưu thông tin nhân viên đang đăng nhập trong phiên làm việc hiện tại.
 * Dùng để gán created_by cho các bản ghi và phân quyền admin/staff.
 */
public final class Session {
    private static int currentUserId = 0;
    private static String currentUserName = "";
    private static String currentUserRole = "";

    private Session() {}

    public static void login(int userId, String name, String role) {
        currentUserId = userId;
        currentUserName = name == null ? "" : name;
        currentUserRole = role == null ? "" : role;
    }

    public static void logout() {
        currentUserId = 0;
        currentUserName = "";
        currentUserRole = "";
    }

    /** @return id của nhân viên đang đăng nhập, hoặc null nếu chưa đăng nhập (cho created_by). */
    public static Integer getUserId() {
        return currentUserId > 0 ? currentUserId : null;
    }

    public static String getUserName() { return currentUserName; }
    public static String getUserRole() { return currentUserRole; }
    public static boolean isLoggedIn() { return currentUserId > 0; }

    /** Vai trò quản trị viên - toàn quyền. */
    public static boolean isAdmin() { return "admin".equalsIgnoreCase(currentUserRole); }

    /** Vai trò nhân viên - chỉ thao tác nghiệp vụ hằng ngày. */
    public static boolean isStaff() { return "staff".equalsIgnoreCase(currentUserRole); }

    /** Nhãn vai trò hiển thị tiếng Việt. */
    public static String getRoleLabel() {
        return isAdmin() ? "Quản trị viên" : "Nhân viên";
    }
}
