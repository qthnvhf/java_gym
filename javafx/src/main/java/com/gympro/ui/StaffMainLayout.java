package com.gympro.ui;

import com.gympro.store.Session;
import com.gympro.ui.pages.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Giao diện dành cho nhân viên (staff).
 * Sidebar rút gọn, không có các mục quản trị (quản lý gói tập nâng cao,
 * quản lý tài khoản...). Tái sử dụng các page hiện có; các page tự ẩn
 * nút xóa/sửa nhạy cảm dựa trên Session.isStaff().
 */
public class StaffMainLayout extends BorderPane {
    private StackPane contentArea;
    private VBox navContainer;
    private String activePage = "dashboard";
    private final Runnable onLogout;

    public StaffMainLayout(Runnable onLogout) {
        this.onLogout = onLogout;
        setStyle("-fx-background-color: #0a0a0f;");

        setLeft(createSidebar());
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #0a0a0f;");

        ScrollPane scroll = new ScrollPane(contentArea);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        setCenter(scroll);
        navigate("dashboard");
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.getStyleClass().add("sidebar");

        // Logo
        HBox logo = new HBox(12);
        logo.getStyleClass().add("sidebar-logo");
        logo.setAlignment(Pos.CENTER_LEFT);

        Label logoIcon = new Label("T");
        logoIcon.getStyleClass().add("logo-icon");
        VBox logoText = new VBox(2);
        Label title = new Label("TwoT Fitness");
        title.getStyleClass().add("logo-title");
        Label sub = new Label("Cổng nhân viên");
        sub.getStyleClass().add("logo-subtitle");
        logoText.getChildren().addAll(title, sub);
        logo.getChildren().addAll(logoIcon, logoText);

        // Nav
        navContainer = new VBox(2);
        navContainer.setPadding(new Insets(8, 12, 8, 12));
        VBox.setVgrow(navContainer, Priority.ALWAYS);

        addSection("TỔNG QUAN");
        addNav("dashboard", "📊", "Tổng quan");
        addSection("NGHIỆP VỤ");
        addNav("checkin", "📅", "Điểm danh");
        addNav("members", "👥", "Hội viên");
        addNav("payments", "💳", "Thanh toán");
        addSection("THAM KHẢO");
        addNav("plans", "📦", "Gói tập");
        addNav("coaches", "👨‍🏫", "Huấn luyện viên");
        addNav("equipment", "🏋", "Thiết bị");

        // User info + logout
        VBox bottom = new VBox(8);
        bottom.setPadding(new Insets(12));
        bottom.setStyle("-fx-border-color: rgba(255,255,255,0.06); -fx-border-width: 1 0 0 0;");

        HBox userInfo = new HBox(10);
        userInfo.setAlignment(Pos.CENTER_LEFT);
        userInfo.setPadding(new Insets(8, 14, 8, 14));
        String name = Session.getUserName().isBlank() ? "Nhân viên" : Session.getUserName();
        Label avatar = new Label(name.substring(0, 1).toUpperCase());
        avatar.setStyle("-fx-background-color: #00cec9; -fx-background-radius: 50; -fx-text-fill: white; " +
                "-fx-font-size: 11; -fx-font-weight: 700; -fx-min-width: 32; -fx-min-height: 32; " +
                "-fx-max-width: 32; -fx-max-height: 32; -fx-alignment: center;");
        VBox userText = new VBox(1);
        Label userName = new Label(name);
        userName.setStyle("-fx-font-size: 14; -fx-font-weight: 700; -fx-text-fill: #ffffff;");
        Label userRole = new Label("Nhân viên");
        userRole.setStyle("-fx-font-size: 11; -fx-text-fill: #8888a0; -fx-font-weight: 500;");
        userText.getChildren().addAll(userName, userRole);
        userInfo.getChildren().addAll(avatar, userText);

        Button logoutBtn = new Button("🚪  Đăng xuất");
        logoutBtn.getStyleClass().addAll("nav-item", "nav-item-logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> onLogout.run());

        bottom.getChildren().addAll(userInfo, logoutBtn);

        sidebar.getChildren().addAll(logo, navContainer, bottom);
        return sidebar;
    }

    private void addSection(String title) {
        Label label = new Label(title);
        label.getStyleClass().add("nav-section-title");
        navContainer.getChildren().add(label);
    }

    private void addNav(String page, String icon, String text) {
        Button btn = new Button(icon + "  " + text);
        btn.getStyleClass().add("nav-item");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setUserData(page);
        btn.setOnAction(e -> navigate(page));
        if (page.equals(activePage)) btn.getStyleClass().add("nav-item-active");

        javafx.animation.TranslateTransition slideIn =
                new javafx.animation.TranslateTransition(javafx.util.Duration.millis(160), btn);
        slideIn.setToX(6);
        javafx.animation.TranslateTransition slideOut =
                new javafx.animation.TranslateTransition(javafx.util.Duration.millis(160), btn);
        slideOut.setToX(0);
        btn.setOnMouseEntered(e -> slideIn.playFromStart());
        btn.setOnMouseExited(e -> slideOut.playFromStart());

        navContainer.getChildren().add(btn);
    }

    private void navigate(String page) {
        activePage = page;
        navContainer.getChildren().forEach(n -> {
            if (n instanceof Button btn) {
                btn.getStyleClass().remove("nav-item-active");
                if (page.equals(btn.getUserData())) btn.getStyleClass().add("nav-item-active");
            }
        });

        contentArea.getChildren().clear();
        Node pageNode = switch (page) {
            case "dashboard" -> new StaffDashboardPage();
            case "members" -> new MembersPage();      // tự ẩn nút xóa cho staff
            case "payments" -> new PaymentsPage();
            case "checkin" -> new CheckinPage();
            case "equipment" -> new EquipmentPage();  // tự ẩn xóa, vẫn cho bảo trì
            case "coaches" -> new CoachesPage();       // tự ẩn xóa
            case "plans" -> new PlansPage();           // chỉ xem (staff không sửa giá)
            default -> new StaffDashboardPage();
        };
        contentArea.getChildren().add(pageNode);
        com.gympro.ui.components.Animations.fadeIn(pageNode, 350, 0);
    }
}
