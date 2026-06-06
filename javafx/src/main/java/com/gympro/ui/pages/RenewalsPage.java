package com.gympro.ui.pages;

import com.gympro.model.Member;
import com.gympro.model.Membership;
import com.gympro.model.Plan;
import com.gympro.store.DataStore;
import com.gympro.ui.components.Animations;
import com.gympro.ui.components.PageBase;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Trang Gia hạn gói tập (phần Quản lý).
 * - Thống kê hội viên hết hạn / sắp hết hạn.
 * - Bảng hội viên cần gia hạn với nút gia hạn nhanh.
 * - Lịch sử các lượt đăng ký / gia hạn gói.
 */
public class RenewalsPage extends PageBase {
    private final DataStore store = DataStore.getInstance();
    private final TableView<Member> memberTable = new TableView<>();
    private static final int SOON_DAYS = 7;

    public RenewalsPage() {
        super("Gia hạn gói tập", "Quản lý gia hạn và lịch sử đăng ký gói");

        addContent(buildStats(), buildMembersPanel());
    }

    // ===== Thống kê =====
    private HBox buildStats() {
        LocalDate today = LocalDate.now();
        long expired = store.getMembers().stream().filter(m -> "expired".equals(m.getStatus())).count();
        long soon = store.getMembers().stream().filter(m -> daysToExpiry(m, today) >= 0 && daysToExpiry(m, today) <= SOON_DAYS).count();
        long renews = store.getMemberships().size();

        HBox stats = new HBox(20);
        stats.getChildren().addAll(
                statCard("⏰", String.valueOf(expired), "Hội viên hết hạn", "red"),
                statCard("⚠", String.valueOf(soon), "Sắp hết hạn (" + SOON_DAYS + " ngày)", "orange"),
                statCard("🔄", String.valueOf(renews), "Tổng lượt đăng ký/gia hạn", "purple")
        );
        stats.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        return stats;
    }

    private long daysToExpiry(Member m, LocalDate today) {
        try {
            if (m.getExpiry() == null || m.getExpiry().isBlank()) return Long.MAX_VALUE;
            LocalDate exp = LocalDate.parse(m.getExpiry());
            return ChronoUnit.DAYS.between(today, exp);
        } catch (Exception e) { return Long.MAX_VALUE; }
    }

    // ===== Bảng hội viên cần gia hạn =====
    @SuppressWarnings("unchecked")
    private VBox buildMembersPanel() {
        VBox panel = new VBox(0);
        panel.getStyleClass().add("panel");

        HBox header = new HBox();
        header.getStyleClass().add("panel-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("👥 Hội viên cần gia hạn");
        title.getStyleClass().add("panel-header-title");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("Hết hạn + sắp hết hạn", "Đã hết hạn", "Sắp hết hạn", "Tất cả");
        filter.setValue("Hết hạn + sắp hết hạn");
        filter.getStyleClass().add("form-select");
        filter.setPrefWidth(220);

        Button cleanupBtn = new Button("🧹 Dọn hết hạn >30 ngày");
        cleanupBtn.getStyleClass().addAll("btn-danger", "btn-sm");
        cleanupBtn.setOnAction(e -> confirmCleanup());

        header.getChildren().addAll(title, sp, cleanupBtn, filter);

        memberTable.getStyleClass().add("data-table");
        memberTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        memberTable.setPlaceholder(new Label("Không có hội viên nào cần gia hạn 🎉"));
        VBox.setVgrow(memberTable, Priority.ALWAYS);

        TableColumn<Member, String> nameCol = new TableColumn<>("HỘI VIÊN");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean e) {
                super.updateItem(s, e); setText(e ? null : s); setStyle("-fx-font-weight: 600;");
            }
        });

        TableColumn<Member, String> phoneCol = new TableColumn<>("SỐ ĐIỆN THOẠI");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Member, String> planCol = new TableColumn<>("GÓI HIỆN TẠI");
        planCol.setCellValueFactory(new PropertyValueFactory<>("plan"));
        planCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String p, boolean e) {
                super.updateItem(p, e);
                if (e) { setText(null); setGraphic(null); return; }
                if (p == null || p.isBlank()) {
                    setText("Chưa có gói");
                    setStyle("-fx-text-fill: #55556a; -fx-font-style: italic;");
                } else {
                    setText(p);
                    setStyle("-fx-text-fill: #f0f0f5; -fx-font-weight: 600;");
                }
            }
        });

        TableColumn<Member, String> expiryCol = new TableColumn<>("HẾT HẠN");
        expiryCol.setCellValueFactory(new PropertyValueFactory<>("expiry"));
        expiryCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String d, boolean e) {
                super.updateItem(d, e);
                if (e || d == null || d.isBlank()) { setText(e ? null : "—"); setStyle("-fx-text-fill:#55556a;"); return; }
                Member m = getTableView().getItems().get(getIndex());
                long days = daysToExpiry(m, LocalDate.now());
                setText(d + (days < 0 ? "  (quá hạn)" : days <= SOON_DAYS ? "  (còn " + days + " ngày)" : ""));
                String color = days < 0 ? "#ff6b6b" : days <= SOON_DAYS ? "#ffa502" : "#8888a0";
                setStyle("-fx-text-fill:" + color + "; -fx-font-size:13; -fx-font-weight:600;");
            }
        });

        TableColumn<Member, Void> actionCol = new TableColumn<>("THAO TÁC");
        actionCol.setCellFactory(c -> new TableCell<>() {
            final Button renewBtn = new Button("🔄 Gia hạn");
            {
                renewBtn.getStyleClass().addAll("btn-primary", "btn-sm");
                renewBtn.setOnAction(e -> showRenewDialog(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                HBox box = new HBox(renewBtn); box.setAlignment(Pos.CENTER_RIGHT);
                setGraphic(box);
            }
        });
        actionCol.setStyle("-fx-alignment: CENTER-RIGHT;");

        memberTable.getColumns().addAll(nameCol, phoneCol, planCol, expiryCol, actionCol);

        filter.valueProperty().addListener((o, ov, nv) -> reloadMembers(nv));
        reloadMembers(filter.getValue());

        panel.getChildren().addAll(header, memberTable);
        VBox.setVgrow(memberTable, Priority.ALWAYS);
        VBox.setVgrow(panel, Priority.ALWAYS);
        return panel;
    }

    private void reloadMembers(String filterMode) {
        LocalDate today = LocalDate.now();
        memberTable.setItems(store.getMembers().filtered(m -> {
            long days = daysToExpiry(m, today);
            boolean expired = "expired".equals(m.getStatus()) || days < 0;
            boolean soon = days >= 0 && days <= SOON_DAYS;
            return switch (filterMode == null ? "" : filterMode) {
                case "Đã hết hạn" -> expired;
                case "Sắp hết hạn" -> soon;
                case "Tất cả" -> true;
                default -> expired || soon;
            };
        }));
    }

    // ===== Dialog gia hạn =====
    private void showRenewDialog(Member member) {
        if (member == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Gia hạn gói tập");
        dialog.getDialogPane().setStyle("-fx-background-color: #12121a;");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        dialog.getDialogPane().setPrefWidth(440);

        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        VBox headerBox = new VBox(4);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(0, 0, 8, 0));
        Label hIcon = new Label("🔄");
        hIcon.setStyle("-fx-font-size: 30;");
        Label hTitle = new Label("Gia hạn gói tập");
        hTitle.setStyle("-fx-font-size: 19; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        Label hSub = new Label(member.getName() + "  •  " + member.getPhone());
        hSub.setStyle("-fx-font-size: 13; -fx-text-fill: #8888a0;");
        headerBox.getChildren().addAll(hIcon, hTitle, hSub);

        VBox curBox = new VBox(4);
        curBox.setStyle("-fx-background-color: rgba(255,165,2,0.08); -fx-background-radius: 12; " +
                "-fx-padding: 12 16; -fx-border-color: rgba(255,165,2,0.2); -fx-border-radius: 12;");
        Label curTitle = new Label("📦 Gói hiện tại");
        curTitle.setStyle("-fx-font-size: 13; -fx-font-weight: 700; -fx-text-fill: #ffa502;");
        String expiryText = (member.getExpiry() == null || member.getExpiry().isBlank())
                ? "Không có hạn" : "Hết hạn: " + member.getExpiry();
        Label curInfo = new Label(member.getPlan() + "  •  " + expiryText);
        curInfo.setStyle("-fx-font-size: 13; -fx-text-fill: #c8c8d8;");
        curBox.getChildren().addAll(curTitle, curInfo);

        ComboBox<String> planF = new ComboBox<>();
        store.getPlans().forEach(p -> planF.getItems().add(p.getName()));
        planF.setValue(member.getPlan() != null && !member.getPlan().isBlank()
                ? member.getPlan() : (planF.getItems().isEmpty() ? null : planF.getItems().get(0)));
        planF.getStyleClass().add("form-select");
        planF.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> methodF = new ComboBox<>();
        methodF.getItems().addAll("Tiền mặt", "Chuyển khoản", "Thẻ tín dụng");
        methodF.setValue("Tiền mặt");
        methodF.getStyleClass().add("form-select");
        methodF.setMaxWidth(Double.MAX_VALUE);

        Animations.addInputFocus(planF, "#6c5ce7");
        Animations.addInputFocus(methodF, "#00cec9");

        VBox summaryBox = new VBox(4);
        summaryBox.setStyle("-fx-background-color: rgba(0,206,201,0.08); -fx-background-radius: 12; " +
                "-fx-padding: 12 16; -fx-border-color: rgba(0,206,201,0.2); -fx-border-radius: 12;");
        Label sumTitle = new Label("✅ Sau khi gia hạn");
        sumTitle.setStyle("-fx-font-size: 13; -fx-font-weight: 700; -fx-text-fill: #00cec9;");
        Label sumInfo = new Label();
        sumInfo.setStyle("-fx-font-size: 13; -fx-text-fill: #c8c8d8;");
        sumInfo.setWrapText(true);
        summaryBox.getChildren().addAll(sumTitle, sumInfo);

        Runnable updateSummary = () -> {
            Plan p = findPlan(planF.getValue());
            if (p == null) { sumInfo.setText("Vui lòng chọn gói."); return; }
            LocalDate newExpiry = computeNewExpiry(member, p);
            String expStr = p.getDuration() > 0 ? newExpiry.toString() : "(theo buổi)";
            sumInfo.setText(String.format("Gói: %s\nGiá: %,dđ\nHạn mới: %s", p.getName(), p.getPrice(), expStr));
        };
        updateSummary.run();
        planF.valueProperty().addListener((o, ov, nv) -> updateSummary.run());

        VBox form = new VBox(14);
        form.getChildren().addAll(
                fieldGroup("Gói gia hạn", true, planF),
                fieldGroup("Phương thức thanh toán", false, methodF)
        );

        content.getChildren().addAll(headerBox, curBox, form, summaryBox);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("🔄 Xác nhận gia hạn");
        okBtn.setStyle("-fx-background-color: linear-gradient(to right, #00cec9, #6c5ce7); -fx-text-fill: white; " +
                "-fx-font-weight: 700; -fx-padding: 10 24; -fx-background-radius: 10; -fx-cursor: hand;");
        Animations.addPressBounce(okBtn);
        Animations.styleCancelButton((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL));
        Animations.staggerIn(java.util.List.copyOf(form.getChildren()), 100, 80);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.OK) return;
            Plan p = findPlan(planF.getValue());
            if (p == null) {
                showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng chọn gói tập để gia hạn.");
                return;
            }
            try {
                LocalDate newExpiry = computeNewExpiry(member, p);
                String endDateStr = p.getDuration() > 0 ? newExpiry.toString() : "";
                store.registerMembership(
                        member.getPhone(), member.getName(), p.getName(),
                        LocalDate.now().toString(), endDateStr,
                        p.getPrice(), methodF.getValue(),
                        "Gia hạn gói " + p.getName()
                );
                // Làm mới dữ liệu trên bảng
                reloadMembers("Hết hạn + sắp hết hạn");
                memberTable.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Gia hạn thành công",
                        member.getName() + " đã được gia hạn gói " + p.getName()
                                + (p.getDuration() > 0 ? "\nHạn mới: " + newExpiry : "") + ".");
            } catch (RuntimeException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi gia hạn",
                        "Không thể gia hạn gói. Chi tiết: " + ex.getMessage());
            }
        });
    }

    private Plan findPlan(String name) {
        return store.getPlans().stream().filter(p -> p.getName().equals(name)).findFirst().orElse(null);
    }

    /** Hộp xác nhận trước khi dọn hội viên hết hạn quá 30 ngày. */
    private void confirmCleanup() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận dọn dữ liệu");
        confirm.setHeaderText(null);
        confirm.setContentText("Hành động này sẽ XÓA VĨNH VIỄN các hội viên hết hạn quá 30 ngày "
                + "cùng dữ liệu liên quan (lịch sử gói, check-in, phân công HLV).\n\n"
                + "Lịch sử thanh toán được giữ lại. Bạn có chắc chắn?");
        confirm.getDialogPane().setStyle("-fx-background-color: #12121a;");
        confirm.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        confirm.getDialogPane().lookupAll(".label").forEach(n -> n.setStyle("-fx-text-fill: #f0f0f5;"));

        ButtonType yes = new ButtonType("🧹 Xóa", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(yes, no);
        com.gympro.ui.components.Animations.styleDangerButton((Button) confirm.getDialogPane().lookupButton(yes));
        com.gympro.ui.components.Animations.styleCancelButton((Button) confirm.getDialogPane().lookupButton(no));

        confirm.showAndWait().ifPresent(bt -> {
            if (bt != yes) return;
            try {
                int deleted = store.cleanupExpiredMembers(30);
                reloadMembers("Hết hạn + sắp hết hạn");
                memberTable.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Hoàn tất",
                        "Đã dọn " + deleted + " hội viên hết hạn quá 30 ngày.");
            } catch (RuntimeException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể dọn dữ liệu: " + ex.getMessage());
            }
        });
    }

    private LocalDate computeNewExpiry(Member member, Plan p) {
        LocalDate base = LocalDate.now();
        try {
            if (member.getExpiry() != null && !member.getExpiry().isBlank()) {
                LocalDate exp = LocalDate.parse(member.getExpiry());
                if (exp.isAfter(base)) base = exp;   // gia hạn nối tiếp nếu còn hạn
            }
        } catch (Exception ignored) {}
        return p.getDuration() > 0 ? base.plusMonths(p.getDuration()) : base;
    }

    // ===== Helpers =====
    private VBox statCard(String icon, String value, String label, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(22));
        Label ic = new Label(icon);
        ic.getStyleClass().addAll("stat-card-icon", "stat-card-icon-" + color);
        Label val = new Label(value); val.getStyleClass().add("stat-card-value");
        Label lab = new Label(label); lab.getStyleClass().add("stat-card-label");
        card.getChildren().addAll(ic, val, lab);
        String glow = switch (color) {
            case "purple" -> "#6c5ce7"; case "green" -> "#00cec9"; case "orange" -> "#ffa502"; default -> "#ff6b6b";
        };
        Animations.addHoverLift(card, glow);
        return card;
    }

    private VBox fieldGroup(String labelText, boolean required, javafx.scene.Node control) {
        VBox group = new VBox(6);
        javafx.scene.text.TextFlow labelFlow = new javafx.scene.text.TextFlow();
        javafx.scene.text.Text lbl = new javafx.scene.text.Text(labelText);
        lbl.setStyle("-fx-fill: #a29bfe; -fx-font-size: 12; -fx-font-weight: 700;");
        labelFlow.getChildren().add(lbl);
        if (required) {
            javafx.scene.text.Text star = new javafx.scene.text.Text(" *");
            star.setStyle("-fx-fill: #ff6b6b; -fx-font-size: 12; -fx-font-weight: 800;");
            labelFlow.getChildren().add(star);
        }
        group.getChildren().addAll(labelFlow, control);
        return group;
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.getDialogPane().setStyle("-fx-background-color: #12121a;");
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        alert.getDialogPane().lookupAll(".label").forEach(n -> n.setStyle("-fx-text-fill: #f0f0f5;"));
        alert.showAndWait();
    }
}
