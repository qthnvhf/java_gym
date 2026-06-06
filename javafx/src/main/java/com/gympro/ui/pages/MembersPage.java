package com.gympro.ui.pages;

import com.gympro.model.Member;
import com.gympro.store.DataStore;
import com.gympro.ui.components.PageBase;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class MembersPage extends PageBase {
    private final DataStore store = DataStore.getInstance();
    private final TableView<Member> table = new TableView<>();
    private TextField searchField;
    private ComboBox<String> statusFilter;

    public MembersPage() {
        super("Hội viên", "Tổng cộng " + DataStore.getInstance().getMembers().size() + " hội viên");

        // Toolbar
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        searchField = new TextField();
        searchField.getStyleClass().add("form-input");
        searchField.setPromptText("🔍 Tìm theo tên hoặc SĐT...");
        searchField.setPrefWidth(320);

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Tất cả trạng thái", "Đang hoạt động", "Hết hạn", "Chờ duyệt");
        statusFilter.setValue("Tất cả trạng thái");
        statusFilter.getStyleClass().add("form-select");
        statusFilter.setPrefWidth(190);

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button addBtn = new Button("➕  Thêm hội viên");
        addBtn.getStyleClass().add("btn-primary");
        toolbar.getChildren().addAll(searchField, statusFilter, sp, addBtn);

        searchField.textProperty().addListener((o, ov, nv) -> applyFilter());
        statusFilter.valueProperty().addListener((o, ov, nv) -> applyFilter());

        // Table
        buildTable();

        VBox panel = new VBox(0);
        panel.getStyleClass().add("panel");
        panel.getChildren().add(table);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(panel, Priority.ALWAYS);

        addBtn.setOnAction(e -> showMemberDialog(null));
        addContent(toolbar, panel);
    }

    @SuppressWarnings("unchecked")
    private void buildTable() {
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label(""));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Member, String> nameCol = new TableColumn<>("HỘI VIÊN");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                if (empty || name == null) { setGraphic(null); return; }
                Member m = getTableView().getItems().get(getIndex());
                HBox cell = new HBox(12);
                cell.setAlignment(Pos.CENTER_LEFT);
                Label avatar = new Label(name.substring(0, 1));
                avatar.setStyle("-fx-background-color: " + m.getAvatar() + "; -fx-background-radius: 50; " +
                        "-fx-text-fill: white; -fx-font-weight: 700; -fx-font-size: 12; " +
                        "-fx-min-width: 36; -fx-min-height: 36; -fx-max-width: 36; -fx-max-height: 36; -fx-alignment: center;");
                VBox info = new VBox(2);
                Label nameL = new Label(name);
                nameL.getStyleClass().add("member-name");
                Label emailL = new Label(m.getEmail());
                emailL.getStyleClass().add("member-email");
                info.getChildren().addAll(nameL, emailL);
                cell.getChildren().addAll(avatar, info);
                setGraphic(cell);
            }
        });
        nameCol.setPrefWidth(250);

        TableColumn<Member, String> phoneCol = new TableColumn<>("SỐ ĐIỆN THOẠI");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Member, String> planCol = new TableColumn<>("GÓI TẬP");
        planCol.setCellValueFactory(new PropertyValueFactory<>("plan"));
        planCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String plan, boolean empty) {
                super.updateItem(plan, empty);
                if (empty) { setGraphic(null); return; }
                Label l = new Label(plan);
                l.setStyle("-fx-font-weight: 600; -fx-text-fill: #f0f0f5;");
                setGraphic(l);
            }
        });

        TableColumn<Member, String> statusCol = new TableColumn<>("TRẠNG THÁI");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) { setGraphic(null); return; }
                String text = switch(status) { case "active" -> "● Hoạt động"; case "expired" -> "● Hết hạn"; default -> "● Chờ duyệt"; };
                Label badge = new Label(text);
                badge.getStyleClass().add("status-" + status);
                setGraphic(badge);
            }
        });

        TableColumn<Member, String> expiryCol = new TableColumn<>("HẾT HẠN");
        expiryCol.setCellValueFactory(new PropertyValueFactory<>("expiry"));
        expiryCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String d, boolean empty) {
                super.updateItem(d, empty); setText(empty ? null : d);
                setStyle("-fx-text-fill: #8888a0; -fx-font-size: 13;");
            }
        });

        TableColumn<Member, Void> actionCol = new TableColumn<>("THAO TÁC");
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button renewBtn = new Button("🔄");
            final Button editBtn = new Button("✏️");
            final Button delBtn = new Button("🗑️");
            final HBox box = new HBox(8);
            {
                renewBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
                renewBtn.setStyle("-fx-border-color: #00cec9; -fx-text-fill: #00cec9;");
                Tooltip.install(renewBtn, new Tooltip("Gia hạn gói tập"));
                editBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
                delBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                box.setAlignment(Pos.CENTER_RIGHT);
                renewBtn.setOnAction(e -> showRenewDialog(getTableView().getItems().get(getIndex())));
                editBtn.setOnAction(e -> showMemberDialog(getTableView().getItems().get(getIndex())));
                delBtn.setOnAction(e -> confirmDeleteMember(getTableView().getItems().get(getIndex())));
                box.getChildren().addAll(renewBtn, editBtn);
                // Staff không được xóa hội viên
                if (!com.gympro.store.Session.isStaff()) box.getChildren().add(delBtn);
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : box);
            }
        });
        actionCol.setStyle("-fx-alignment: CENTER-RIGHT;");

        table.getColumns().addAll(nameCol, phoneCol, planCol, statusCol, expiryCol, actionCol);
        table.setItems(store.getMembers());
    }

    private void applyFilter() {
        String q = searchField.getText() == null ? "" : searchField.getText().toLowerCase().trim();
        String statusSel = statusFilter.getValue();
        String statusKey = switch (statusSel == null ? "" : statusSel) {
            case "Đang hoạt động" -> "active";
            case "Hết hạn" -> "expired";
            case "Chờ duyệt" -> "pending";
            default -> null;
        };
        table.setItems(store.getMembers().filtered(m -> {
            boolean matchText = q.isEmpty()
                    || m.getName().toLowerCase().contains(q)
                    || (m.getPhone() != null && m.getPhone().contains(q));
            boolean matchStatus = statusKey == null || statusKey.equals(m.getStatus());
            return matchText && matchStatus;
        }));
    }

    private void showMemberDialog(Member existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Thêm hội viên mới" : "Chỉnh sửa hội viên");
        dialog.getDialogPane().setStyle("-fx-background-color: #12121a;");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        dialog.getDialogPane().setPrefWidth(440);

        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        // Header
        VBox headerBox = new VBox(4);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(0, 0, 8, 0));
        Label hIcon = new Label(existing == null ? "➕" : "✏");
        hIcon.setStyle("-fx-font-size: 30;");
        Label hTitle = new Label(existing == null ? "Thêm hội viên mới" : "Chỉnh sửa hội viên");
        hTitle.setStyle("-fx-font-size: 19; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        headerBox.getChildren().addAll(hIcon, hTitle);

        TextField nameF = new TextField(existing != null ? existing.getName() : "");
        nameF.getStyleClass().add("form-input"); nameF.setPromptText("Nhập họ tên");
        TextField emailF = new TextField(existing != null ? existing.getEmail() : "");
        emailF.getStyleClass().add("form-input"); emailF.setPromptText("email@example.com");
        TextField phoneF = new TextField(existing != null ? existing.getPhone() : "");
        phoneF.getStyleClass().add("form-input"); phoneF.setPromptText("0901234567");
        ComboBox<String> planF = new ComboBox<>();
        store.getPlans().forEach(p -> planF.getItems().add(p.getName()));
        planF.setValue(existing != null ? existing.getPlan() : "Basic");
        planF.getStyleClass().add("form-select");
        planF.setMaxWidth(Double.MAX_VALUE);

        // Focus glow
        com.gympro.ui.components.Animations.addInputFocus(nameF, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(emailF, "#00cec9");
        com.gympro.ui.components.Animations.addInputFocus(phoneF, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(planF, "#a29bfe");

        VBox form = new VBox(14);
        form.getChildren().addAll(
                fieldGroup("Họ tên", true, nameF),
                fieldGroup("Email", false, emailF),
                fieldGroup("Số điện thoại", true, phoneF),
                fieldGroup("Gói tập", false, planF)
        );

        content.getChildren().addAll(headerBox, form);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Style nút OK + hiệu ứng
        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText(existing == null ? "✅ Thêm" : "💾 Lưu");
        okBtn.setStyle("-fx-background-color: linear-gradient(to right, #6c5ce7, #a29bfe); -fx-text-fill: white; " +
                "-fx-font-weight: 700; -fx-padding: 10 24; -fx-background-radius: 10; -fx-cursor: hand;");
        com.gympro.ui.components.Animations.addPressBounce(okBtn);
        com.gympro.ui.components.Animations.styleCancelButton((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL));

        // Field xuất hiện lần lượt
        com.gympro.ui.components.Animations.staggerIn(java.util.List.copyOf(form.getChildren()), 100, 80);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK && !nameF.getText().isEmpty()) {
                if (existing == null) {
                    store.addMember(new Member(store.getNextId(), nameF.getText(), emailF.getText(),
                            phoneF.getText(), planF.getValue(), "active",
                            java.time.LocalDate.now().toString(), "", "#6c5ce7"));
                } else {
                    store.updateMember(existing.getId(), nameF.getText(), emailF.getText(),
                            phoneF.getText(), planF.getValue(), existing.getExpiry());
                }
                table.refresh();
            }
        });
    }

    /**
     * Dialog gia hạn gói tập cho hội viên.
     * Tạo membership mới + thanh toán (qua store.registerMembership),
     * trigger DB tự đồng bộ plan_id/expiry/status của hội viên.
     */
    private void showRenewDialog(Member member) {
        if (member == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Gia hạn gói tập");
        dialog.getDialogPane().setStyle("-fx-background-color: #12121a;");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        dialog.getDialogPane().setPrefWidth(440);

        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        // Header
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

        // Thông tin gói hiện tại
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

        // Chọn gói gia hạn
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

        com.gympro.ui.components.Animations.addInputFocus(planF, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(methodF, "#00cec9");

        // Tóm tắt gia hạn (cập nhật theo gói chọn)
        VBox summaryBox = new VBox(4);
        summaryBox.setStyle("-fx-background-color: rgba(0,206,201,0.08); -fx-background-radius: 12; " +
                "-fx-padding: 12 16; -fx-border-color: rgba(0,206,201,0.2); -fx-border-radius: 12;");
        Label sumTitle = new Label("✅ Sau khi gia hạn");
        sumTitle.setStyle("-fx-font-size: 13; -fx-font-weight: 700; -fx-text-fill: #00cec9;");
        Label sumInfo = new Label();
        sumInfo.setStyle("-fx-font-size: 13; -fx-text-fill: #c8c8d8;");
        sumInfo.setWrapText(true);
        summaryBox.getChildren().addAll(sumTitle, sumInfo);

        // Cập nhật tóm tắt khi đổi gói
        Runnable updateSummary = () -> {
            com.gympro.model.Plan p = store.getPlans().stream()
                    .filter(pl -> pl.getName().equals(planF.getValue())).findFirst().orElse(null);
            if (p == null) { sumInfo.setText("Vui lòng chọn gói."); return; }
            java.time.LocalDate start = java.time.LocalDate.now();
            // Gia hạn từ ngày hết hạn hiện tại nếu còn hạn, ngược lại từ hôm nay
            java.time.LocalDate base = start;
            try {
                if (member.getExpiry() != null && !member.getExpiry().isBlank()) {
                    java.time.LocalDate exp = java.time.LocalDate.parse(member.getExpiry());
                    if (exp.isAfter(start)) base = exp;
                }
            } catch (Exception ignored) {}
            java.time.LocalDate newExpiry = p.getDuration() > 0 ? base.plusMonths(p.getDuration()) : base;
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
        com.gympro.ui.components.Animations.addPressBounce(okBtn);
        com.gympro.ui.components.Animations.styleCancelButton((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL));
        com.gympro.ui.components.Animations.staggerIn(java.util.List.copyOf(form.getChildren()), 100, 80);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.OK) return;
            com.gympro.model.Plan p = store.getPlans().stream()
                    .filter(pl -> pl.getName().equals(planF.getValue())).findFirst().orElse(null);
            if (p == null) {
                showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng chọn gói tập để gia hạn.");
                return;
            }
            try {
                java.time.LocalDate start = java.time.LocalDate.now();
                java.time.LocalDate base = start;
                if (member.getExpiry() != null && !member.getExpiry().isBlank()) {
                    java.time.LocalDate exp = java.time.LocalDate.parse(member.getExpiry());
                    if (exp.isAfter(start)) base = exp;
                }
                java.time.LocalDate newExpiry = p.getDuration() > 0 ? base.plusMonths(p.getDuration()) : base;
                String endDateStr = p.getDuration() > 0 ? newExpiry.toString() : "";

                store.registerMembership(
                        member.getPhone(), member.getName(), p.getName(),
                        start.toString(), endDateStr,
                        p.getPrice(), methodF.getValue(),
                        "Gia hạn gói " + p.getName()
                );
                table.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Gia hạn thành công",
                        member.getName() + " đã được gia hạn gói " + p.getName()
                                + (p.getDuration() > 0 ? "\nHạn mới: " + newExpiry : "") + ".");
            } catch (RuntimeException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi gia hạn",
                        "Không thể gia hạn gói. Chi tiết: " + ex.getMessage());
            }
        });
    }

    /** Hiển thị Alert đồng bộ giao diện tối. */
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

    /** Hộp xác nhận trước khi xóa hội viên. */
    private void confirmDeleteMember(Member member) {
        if (member == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa hội viên");
        confirm.setHeaderText(null);
        confirm.setContentText("Bạn có chắc muốn xóa hội viên \"" + member.getName() + "\" (" + member.getPhone() + ")?\n\n"
                + "Toàn bộ lịch sử gói tập, check-in và phân công HLV của hội viên này cũng sẽ bị xóa. "
                + "Hành động này không thể hoàn tác.");
        confirm.getDialogPane().setStyle("-fx-background-color: #12121a;");
        confirm.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        confirm.getDialogPane().lookupAll(".label").forEach(n -> n.setStyle("-fx-text-fill: #f0f0f5;"));

        ButtonType yes = new ButtonType("🗑️ Xóa", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(yes, no);

        confirm.getButtonTypes().setAll(yes, no);

        // Style nút cho nổi bật
        com.gympro.ui.components.Animations.styleDangerButton((Button) confirm.getDialogPane().lookupButton(yes));
        com.gympro.ui.components.Animations.styleCancelButton((Button) confirm.getDialogPane().lookupButton(no));

        confirm.showAndWait().ifPresent(bt -> {
            if (bt != yes) return;
            try {
                store.deleteMember(member.getId());
                applyFilter();
                table.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Đã xóa",
                        "Đã xóa hội viên \"" + member.getName() + "\".");
            } catch (RuntimeException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi",
                        "Không thể xóa hội viên: " + ex.getMessage());
            }
        });
    }

    /** Nhóm field: label nổi trên + control bên dưới. */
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

    private Label styledLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("form-label");
        return l;
    }
}
