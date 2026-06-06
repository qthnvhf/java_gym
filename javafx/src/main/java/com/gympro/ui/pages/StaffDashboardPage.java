package com.gympro.ui.pages;

import com.gympro.model.Payment;
import com.gympro.store.DataStore;
import com.gympro.store.Session;
import com.gympro.ui.components.Animations;
import com.gympro.ui.components.PageBase;
import javafx.geometry.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Trang tổng quan dành cho nhân viên (staff).
 * Hiển thị lời chào, ngày hiện tại và các thống kê nghiệp vụ đơn giản.
 * Không hiển thị doanh thu tổng hay thông tin quản trị nhạy cảm.
 */
public class StaffDashboardPage extends PageBase {

    public StaffDashboardPage() {
        super("Tổng quan", "Cổng nghiệp vụ nhân viên");

        DataStore store = DataStore.getInstance();
        String name = Session.getUserName().isBlank() ? "Nhân viên" : Session.getUserName();

        // ===== Lời chào + ngày hiện tại =====
        VBox greetBox = new VBox(8);
        greetBox.setPadding(new Insets(28, 30, 28, 30));
        greetBox.setStyle("-fx-background-color: linear-gradient(to right, rgba(108,92,231,0.18), rgba(0,206,201,0.10)); " +
                "-fx-background-radius: 18; -fx-border-color: rgba(108,92,231,0.25); -fx-border-radius: 18;");

        Label hello = new Label("👋  Xin chào, " + name + "!");
        hello.setStyle("-fx-font-size: 26; -fx-font-weight: 900; -fx-text-fill: #ffffff;");

        LocalDate today = LocalDate.now();
        String dateText = today.format(DateTimeFormatter.ofPattern("'Hôm nay là' EEEE, dd/MM/yyyy", Locale.forLanguageTag("vi-VN")));
        Label dateLabel = new Label("📅  " + dateText);
        dateLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #c8c8d8;");

        Label motto = new Label("Chúc bạn một ngày làm việc hiệu quả tại TwoT Fitness 💪");
        motto.setStyle("-fx-font-size: 13.5; -fx-text-fill: #9a9ab0;");

        greetBox.getChildren().addAll(hello, dateLabel, motto);

        // ===== Thống kê nghiệp vụ =====
        long activeMembers = store.getMembers().stream()
                .filter(m -> "active".equals(m.getStatus())).count();
        int todayCheckins = store.getCheckins().size(); // getCheckins() chỉ trả về check-in hôm nay
        String todayStr = today.toString();
        long todayPayments = store.getPayments().stream()
                .filter(p -> todayStr.equals(p.getDate())).count();
        long maintenanceCount = store.getEquipment().stream()
                .filter(e -> "maintenance".equals(e.getStatus()) || "broken".equals(e.getStatus())).count();

        HBox stats = new HBox(20);
        stats.getChildren().addAll(
                statCard("👥", String.valueOf(activeMembers), "Hội viên hoạt động", "purple"),
                statCard("📅", String.valueOf(todayCheckins), "Check-in hôm nay", "green"),
                statCard("💳", String.valueOf(todayPayments), "Thanh toán hôm nay", "orange"),
                statCard("🛠", String.valueOf(maintenanceCount), "Thiết bị cần bảo trì", "red")
        );
        stats.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        // ===== Lối tắt nghiệp vụ =====
        VBox quickPanel = new VBox(0);
        quickPanel.getStyleClass().add("panel");
        HBox qHeader = new HBox();
        qHeader.getStyleClass().add("panel-header");
        Label qTitle = new Label("⚡ Thao tác nhanh");
        qTitle.getStyleClass().add("panel-header-title");
        qHeader.getChildren().add(qTitle);

        VBox qBody = new VBox(10);
        qBody.getStyleClass().add("panel-body");
        qBody.getChildren().addAll(
                quickTip("📅", "Điểm danh hội viên", "Tìm theo SĐT và check-in nhanh tại mục Điểm danh"),
                quickTip("👥", "Thêm hội viên mới", "Đăng ký hội viên tại mục Hội viên"),
                quickTip("💳", "Tạo thanh toán / gia hạn", "Ghi nhận thanh toán và gia hạn gói tại mục Thanh toán"),
                quickTip("🛠", "Ghi nhận bảo trì", "Tạo phiếu bảo trì thiết bị tại mục Thiết bị")
        );
        quickPanel.getChildren().addAll(qHeader, qBody);

        addContent(greetBox, stats, quickPanel);

        // Hiệu ứng
        Animations.fadeSlideIn(greetBox, 0);
    }

    private VBox statCard(String icon, String value, String label, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(22));

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().addAll("stat-card-icon", "stat-card-icon-" + color);

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-card-value");
        Label labelLabel = new Label(label);
        labelLabel.getStyleClass().add("stat-card-label");

        card.getChildren().addAll(iconLabel, valueLabel, labelLabel);

        String glow = switch (color) {
            case "purple" -> "#6c5ce7";
            case "green" -> "#00cec9";
            case "orange" -> "#ffa502";
            default -> "#ff6b6b";
        };
        Animations.addHoverLift(card, glow);
        try {
            long target = Long.parseLong(value.replaceAll("[^0-9]", ""));
            if (value.matches("\\d+")) Animations.countUp(valueLabel, target, "", "");
        } catch (NumberFormatException ignored) {}
        return card;
    }

    private HBox quickTip(String icon, String title, String desc) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 8, 12, 8));
        row.setStyle("-fx-border-color: transparent transparent rgba(255,255,255,0.06) transparent; -fx-border-width: 0 0 1 0;");

        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size: 18; -fx-background-color: rgba(108,92,231,0.15); " +
                "-fx-background-radius: 12; -fx-min-width: 44; -fx-min-height: 44; " +
                "-fx-max-width: 44; -fx-max-height: 44; -fx-alignment: center;");

        VBox txt = new VBox(2);
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 14.5; -fx-font-weight: 700; -fx-text-fill: #f0f0f5;");
        Label d = new Label(desc);
        d.setStyle("-fx-font-size: 12.5; -fx-text-fill: #8888a0;");
        txt.getChildren().addAll(t, d);

        row.getChildren().addAll(ic, txt);
        return row;
    }
}
