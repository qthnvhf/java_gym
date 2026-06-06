package com.gympro.ui.pages;

import com.gympro.model.Coach;
import com.gympro.model.CoachAssignment;
import com.gympro.model.Member;
import com.gympro.store.DataStore;
import com.gympro.ui.components.PageBase;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;
import java.util.Map;

public class CoachesPage extends PageBase {
    private final DataStore store = DataStore.getInstance();
    private final GridPane cardsGrid = new GridPane();
    private String filter = "all";
    private String specialtyFilter = null;
    private static final int COLUMNS = 3;

    private static final Map<String, String> SPECIALTY_COLORS = Map.of(
            "Gym & Tạ", "#6c5ce7", "Yoga", "#00cec9", "Cardio", "#e17055",
            "Boxing", "#ff6b6b", "CrossFit", "#ffa502", "Pilates", "#a29bfe"
    );

    public CoachesPage() {
        super("Huấn luyện viên", DataStore.getInstance().getCoaches().size() + " HLV");

        // Stats
        long active = store.getCoaches().stream().filter(c -> "active".equals(c.getStatus())).count();
        HBox stats = new HBox(20);
        stats.getChildren().addAll(
                statCard("👥", String.valueOf(store.getCoaches().size()), "Tổng HLV", "purple"),
                statCard("⭐", String.valueOf(active), "Đang hoạt động", "green"),
                statCard("🏷", String.valueOf(store.getCoaches().stream().map(Coach::getSpecialty).distinct().count()), "Chuyên môn", "red")
        );
        stats.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        // Toolbar
        HBox toolbar = new HBox(8);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        
        Button allBtn = filterBtn("Tất cả (" + store.getCoaches().size() + ")", "all");
        Button activeBtn = filterBtn("Đang làm (" + active + ")", "active");

        ComboBox<String> specFilter = new ComboBox<>();
        specFilter.getItems().add("Tất cả chuyên môn");
        store.getCoaches().stream().map(Coach::getSpecialty).distinct().forEach(specFilter.getItems()::add);
        specFilter.setValue("Tất cả chuyên môn");
        specFilter.getStyleClass().add("form-select");
        specFilter.setPrefWidth(190);
        specFilter.valueProperty().addListener((o, ov, nv) -> {
            specialtyFilter = (nv == null || nv.startsWith("Tất cả")) ? null : nv;
            buildCards();
        });

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button addBtn = new Button("➕ Thêm HLV");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> showCoachDialog(null));
        toolbar.getChildren().addAll(allBtn, activeBtn, specFilter, sp);
        // Staff không được thêm HLV
        if (!com.gympro.store.Session.isStaff()) toolbar.getChildren().add(addBtn);

        cardsGrid.setHgap(20);
        cardsGrid.setVgap(20);
        // 3 cột đều nhau, mỗi cột chiếm 1/3 chiều rộng
        for (int i = 0; i < COLUMNS; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / COLUMNS);
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            cardsGrid.getColumnConstraints().add(cc);
        }
        buildCards();

        addContent(stats, toolbar, cardsGrid);
    }

    private void buildCards() {
        cardsGrid.getChildren().clear();
        java.util.List<Coach> coaches = store.getCoaches().stream()
                .filter(c -> "all".equals(filter) || ("active".equals(filter) ? "active".equals(c.getStatus()) : c.getSpecialty().equals(filter)))
                .filter(c -> specialtyFilter == null || specialtyFilter.equals(c.getSpecialty()))
                .collect(java.util.stream.Collectors.toList());
        int idx = 0;
        for (Coach c : coaches) {
            VBox card = createCoachCard(c);
            GridPane.setColumnIndex(card, idx % COLUMNS);
            GridPane.setRowIndex(card, idx / COLUMNS);
            GridPane.setHgrow(card, Priority.ALWAYS);
            cardsGrid.getChildren().add(card);
            idx++;
        }
        com.gympro.ui.components.Animations.staggerIn(java.util.List.copyOf(cardsGrid.getChildren()), 40, 60);
    }

    private VBox createCoachCard(Coach coach) {
        VBox card = new VBox(0);
        card.getStyleClass().add("coach-card");
        card.setMinWidth(280);
        card.setMaxWidth(Double.MAX_VALUE);

        String color = SPECIALTY_COLORS.getOrDefault(coach.getSpecialty(), "#6c5ce7");

        // Accent bar
        Region bar = new Region();
        bar.setPrefHeight(4);
        bar.setStyle("-fx-background-color: linear-gradient(to right, " + color + ", " + color + "88);");

        VBox body = new VBox(12);
        body.setPadding(new Insets(20));

        // Top row
        HBox top = new HBox(14);
        top.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(coach.getName().substring(0, 1));
        avatar.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 50; -fx-text-fill: white; " +
                "-fx-font-weight: 800; -fx-font-size: 16; -fx-min-width: 48; -fx-min-height: 48; " +
                "-fx-max-width: 48; -fx-max-height: 48; -fx-alignment: center;");

        VBox info = new VBox(4);
        Label name = new Label(coach.getName());
        name.setStyle("-fx-font-size: 15; -fx-font-weight: 700; -fx-text-fill: #f0f0f5;");
        Label specialty = new Label(coach.getSpecialty());
        specialty.setStyle("-fx-background-color: " + color + "18; -fx-text-fill: " + color + "; " +
                "-fx-padding: 2 10; -fx-background-radius: 20; -fx-font-size: 11; -fx-font-weight: 600;");
        info.getChildren().addAll(name, specialty);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label statusBadge = new Label("active".equals(coach.getStatus()) ? "● Đang làm" : "● Nghỉ");
        statusBadge.getStyleClass().add("active".equals(coach.getStatus()) ? "status-active" : "status-expired");
        top.getChildren().addAll(avatar, info, statusBadge);

        // Bio
        if (coach.getBio() != null && !coach.getBio().isEmpty()) {
            Label bio = new Label(coach.getBio());
            bio.setStyle("-fx-font-size: 13; -fx-text-fill: #8888a0; -fx-wrap-text: true;");
            bio.setWrapText(true);
            body.getChildren().add(bio);
        }

        // Stats
        HBox coachStats = new HBox(16);
        coachStats.setStyle("-fx-padding: 4 0;");
        Label exp = new Label("🏆 " + (coach.getExperience() != null ? coach.getExperience() : "N/A"));
        exp.setStyle("-fx-font-size: 12; -fx-text-fill: #8888a0;");
        Label phone = new Label("📞 " + coach.getPhone());
        phone.setStyle("-fx-font-size: 12; -fx-text-fill: #8888a0;");
        int memberCount = store.countMembersOfCoach(coach.getId());
        Label members = new Label("👥 " + memberCount + " hội viên");
        members.setStyle("-fx-font-size: 12; -fx-text-fill: " + color + "; -fx-font-weight: 700;");
        coachStats.getChildren().addAll(exp, phone, members);

        // Certs
        if (coach.getCertifications() != null && !coach.getCertifications().isEmpty()) {
            HBox certs = new HBox(6);
            for (String cert : coach.getCertifications().split(",")) {
                Label certBadge = new Label(cert.trim());
                certBadge.setStyle("-fx-background-color: rgba(108,92,231,0.1); -fx-text-fill: #a29bfe; " +
                        "-fx-padding: 3 8; -fx-background-radius: 6; -fx-font-size: 11; -fx-font-weight: 600; " +
                        "-fx-border-color: rgba(108,92,231,0.15); -fx-border-radius: 6;");
                certs.getChildren().add(certBadge);
            }
            body.getChildren().add(certs);
        }

        // Actions
        Button assignBtn = new Button("👥  Phân công hội viên");
        assignBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
        assignBtn.setStyle("-fx-border-color: " + color + "; -fx-text-fill: " + color + "; -fx-font-weight: 700;");
        assignBtn.setMaxWidth(Double.MAX_VALUE);
        assignBtn.setOnAction(e -> showAssignDialog(coach));

        VBox actions = new VBox(8);
        actions.getChildren().add(assignBtn);

        boolean staff = com.gympro.store.Session.isStaff();
        // Staff chỉ được phân công; admin có thêm Sửa / Đổi trạng thái / Xóa
        if (!staff) {
            Button editBtn = new Button("✏️  Sửa");
            editBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
            editBtn.setMaxWidth(Double.MAX_VALUE);
            editBtn.setOnAction(e -> showCoachDialog(coach));

            boolean isActive = "active".equals(coach.getStatus());
            Button toggleBtn = new Button(isActive ? "⏸  Cho nghỉ" : "▶  Kích hoạt");
            toggleBtn.getStyleClass().addAll(isActive ? "btn-danger" : "btn-primary", "btn-sm");
            toggleBtn.setMaxWidth(Double.MAX_VALUE);
            toggleBtn.setOnAction(e -> {
                store.updateCoachStatus(coach.getId(), isActive ? "inactive" : "active");
                buildCards();
            });

            Button delBtn = new Button("🗑️  Xóa");
            delBtn.getStyleClass().addAll("btn-danger", "btn-sm");
            delBtn.setMaxWidth(Double.MAX_VALUE);
            delBtn.setOnAction(e -> confirmDeleteCoach(coach));

            // Hàng nút quản lý: chia đều 3 cột
            HBox manageRow = new HBox(8, editBtn, toggleBtn, delBtn);
            HBox.setHgrow(editBtn, Priority.ALWAYS);
            HBox.setHgrow(toggleBtn, Priority.ALWAYS);
            HBox.setHgrow(delBtn, Priority.ALWAYS);
            actions.getChildren().add(manageRow);
        }

        body.getChildren().addAll(0, java.util.List.of(top));
        body.getChildren().addAll(coachStats, actions);
        card.getChildren().addAll(bar, body);
        return card;
    }

    /** Xác nhận trước khi xóa HLV. */
    private void confirmDeleteCoach(Coach coach) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText(null);
        confirm.setContentText("Xóa huấn luyện viên \"" + coach.getName() + "\"?\n"
                + "Các phân công của HLV này với hội viên cũng sẽ bị xóa.");
        confirm.getDialogPane().setStyle("-fx-background-color: #12121a;");
        confirm.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        confirm.getDialogPane().lookupAll(".label").forEach(n -> n.setStyle("-fx-text-fill: #f0f0f5;"));
        ButtonType yes = new ButtonType("🗑️ Xóa", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(yes, no);
        com.gympro.ui.components.Animations.styleDangerButton((Button) confirm.getDialogPane().lookupButton(yes));
        com.gympro.ui.components.Animations.styleCancelButton((Button) confirm.getDialogPane().lookupButton(no));
        confirm.showAndWait().ifPresent(bt -> {
            if (bt != yes) return;
            try {
                store.deleteCoach(coach.getId());
                buildCards();
            } catch (RuntimeException ex) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setHeaderText(null);
                err.setContentText("Không thể xóa HLV: " + ex.getMessage());
                err.getDialogPane().setStyle("-fx-background-color: #12121a;");
                err.showAndWait();
            }
        });
    }

    private Button filterBtn(String text, String filterValue) {
        Button btn = new Button(text);
        btn.getStyleClass().addAll("btn-sm", filter.equals(filterValue) ? "btn-primary" : "btn-secondary");
        btn.setOnAction(e -> { filter = filterValue; buildCards(); });
        return btn;
    }

    private VBox statCard(String icon, String value, String label, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(22));
        Label ic = new Label(icon);
        ic.getStyleClass().addAll("stat-card-icon", "stat-card-icon-" + color);
        Label val = new Label(value); val.getStyleClass().add("stat-card-value");
        Label lab = new Label(label); lab.getStyleClass().add("stat-card-label");
        card.getChildren().addAll(ic, val, lab);
        return card;
    }

    private void showCoachDialog(Coach existing) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle(existing == null ? "Thêm huấn luyện viên" : "Chỉnh sửa HLV");
        d.getDialogPane().setStyle("-fx-background-color: #12121a;");
        d.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        d.getDialogPane().setPrefWidth(460);

        VBox contentBox = new VBox(18);
        contentBox.setPadding(new Insets(24));

        VBox headerBox = new VBox(4);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(0, 0, 8, 0));
        Label hIcon = new Label(existing == null ? "👨‍🏫" : "✏");
        hIcon.setStyle("-fx-font-size: 30;");
        Label hTitle = new Label(existing == null ? "Thêm huấn luyện viên" : "Chỉnh sửa HLV");
        hTitle.setStyle("-fx-font-size: 19; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        headerBox.getChildren().addAll(hIcon, hTitle);

        TextField nameF = new TextField(existing != null ? existing.getName() : "");
        nameF.getStyleClass().add("form-input"); nameF.setPromptText("Nhập họ tên");
        TextField phoneF = new TextField(existing != null ? existing.getPhone() : "");
        phoneF.getStyleClass().add("form-input"); phoneF.setPromptText("0901234567");
        TextField emailF = new TextField(existing != null ? existing.getEmail() : "");
        emailF.getStyleClass().add("form-input"); emailF.setPromptText("email@example.com");
        ComboBox<String> specF = new ComboBox<>();
        SPECIALTY_COLORS.keySet().forEach(s -> specF.getItems().add(s));
        specF.setValue(existing != null ? existing.getSpecialty() : "Gym & Tạ");
        specF.getStyleClass().add("form-select");
        specF.setMaxWidth(Double.MAX_VALUE);
        TextField expF = new TextField(existing != null ? existing.getExperience() : "");
        expF.getStyleClass().add("form-input"); expF.setPromptText("VD: 5 năm");
        TextField certF = new TextField(existing != null ? existing.getCertifications() : "");
        certF.getStyleClass().add("form-input"); certF.setPromptText("VD: ACE-CPT, NASM");

        com.gympro.ui.components.Animations.addInputFocus(nameF, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(phoneF, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(emailF, "#00cec9");
        com.gympro.ui.components.Animations.addInputFocus(specF, "#a29bfe");
        com.gympro.ui.components.Animations.addInputFocus(expF, "#ffa502");
        com.gympro.ui.components.Animations.addInputFocus(certF, "#ffa502");

        HBox row = new HBox(16);
        VBox expGroup = fieldGroup("Kinh nghiệm", false, expF);
        VBox specGroup = fieldGroup("Chuyên môn", false, specF);
        HBox.setHgrow(expGroup, Priority.ALWAYS);
        HBox.setHgrow(specGroup, Priority.ALWAYS);
        row.getChildren().addAll(specGroup, expGroup);

        VBox form = new VBox(14);
        form.getChildren().addAll(
                fieldGroup("Họ tên", true, nameF),
                fieldGroup("Số điện thoại", false, phoneF),
                fieldGroup("Email", false, emailF),
                row,
                fieldGroup("Chứng chỉ", false, certF)
        );

        contentBox.getChildren().addAll(headerBox, form);

        ScrollPane sp = new ScrollPane(contentBox);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        sp.setPrefHeight(520);
        d.getDialogPane().setContent(sp);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okBtn = (Button) d.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText(existing == null ? "✅ Thêm" : "💾 Lưu");
        okBtn.setStyle("-fx-background-color: linear-gradient(to right, #6c5ce7, #a29bfe); -fx-text-fill: white; " +
                "-fx-font-weight: 700; -fx-padding: 10 24; -fx-background-radius: 10; -fx-cursor: hand;");
        com.gympro.ui.components.Animations.addPressBounce(okBtn);
        com.gympro.ui.components.Animations.styleCancelButton((Button) d.getDialogPane().lookupButton(ButtonType.CANCEL));
        com.gympro.ui.components.Animations.staggerIn(java.util.List.copyOf(form.getChildren()), 100, 70);

        d.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK && !nameF.getText().isEmpty()) {
                if (existing == null) {
                    String color = SPECIALTY_COLORS.getOrDefault(specF.getValue(), "#6c5ce7");
                    store.addCoach(new Coach(store.getNextId(), nameF.getText(), phoneF.getText(),
                            emailF.getText(), specF.getValue(), expF.getText(), certF.getText(), "", "active", color));
                } else {
                    existing.setName(nameF.getText()); existing.setPhone(phoneF.getText());
                    existing.setEmail(emailF.getText()); existing.setSpecialty(specF.getValue());
                    existing.setExperience(expF.getText()); existing.setCertifications(certF.getText());
                }
                buildCards();
            }
        });
    }

    /** Nhóm field: label nổi trên + control bên dưới. */
    private VBox fieldGroup(String labelText, boolean required, javafx.scene.Node control) {
        VBox group = new VBox(6);
        javafx.scene.text.TextFlow labelFlow = new javafx.scene.text.TextFlow();
        javafx.scene.text.Text l = new javafx.scene.text.Text(labelText);
        l.setStyle("-fx-fill: #a29bfe; -fx-font-size: 12; -fx-font-weight: 700;");
        labelFlow.getChildren().add(l);
        if (required) {
            javafx.scene.text.Text star = new javafx.scene.text.Text(" *");
            star.setStyle("-fx-fill: #ff6b6b; -fx-font-size: 12; -fx-font-weight: 800;");
            labelFlow.getChildren().add(star);
        }
        group.getChildren().addAll(labelFlow, control);
        return group;
    }

    /**
     * Dialog phân công HLV phụ trách hội viên + hiển thị danh sách đang phụ trách.
     */
    private void showAssignDialog(Coach coach) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Phân công HLV - " + coach.getName());
        d.getDialogPane().setStyle("-fx-background-color: #12121a;");
        d.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        d.getDialogPane().setPrefWidth(480);

        VBox content = new VBox(16);
        content.setPadding(new Insets(22));

        // Header
        VBox headerBox = new VBox(4);
        headerBox.setAlignment(Pos.CENTER);
        Label hIcon = new Label("🧑‍🏫");
        hIcon.setStyle("-fx-font-size: 28;");
        Label hTitle = new Label("Phân công cho " + coach.getName());
        hTitle.setStyle("-fx-font-size: 18; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        Label hSub = new Label("Chuyên môn: " + coach.getSpecialty());
        hSub.setStyle("-fx-font-size: 12; -fx-text-fill: #8888a0;");
        headerBox.getChildren().addAll(hIcon, hTitle, hSub);

        // Form phân công mới
        ComboBox<String> memberBox = new ComboBox<>();
        for (Member m : store.getMembers()) {
            memberBox.getItems().add(m.getName() + " (" + m.getPhone() + ")");
        }
        memberBox.setPromptText("Chọn hội viên");
        memberBox.getStyleClass().add("form-select");
        memberBox.setMaxWidth(Double.MAX_VALUE);

        TextField scheduleF = new TextField();
        scheduleF.getStyleClass().add("form-input");
        scheduleF.setPromptText("VD: Thứ 2,4,6 - 18:00");
        com.gympro.ui.components.Animations.addInputFocus(scheduleF, "#6c5ce7");

        TextField noteF = new TextField();
        noteF.getStyleClass().add("form-input");
        noteF.setPromptText("Ghi chú (tùy chọn)");
        com.gympro.ui.components.Animations.addInputFocus(noteF, "#00cec9");

        VBox form = new VBox(12);
        form.getChildren().addAll(
                fieldGroup("Hội viên", true, memberBox),
                fieldGroup("Lịch tập", false, scheduleF),
                fieldGroup("Ghi chú", false, noteF)
        );

        Button addAssignBtn = new Button("➕ Phân công hội viên này");
        addAssignBtn.getStyleClass().add("btn-primary");
        addAssignBtn.setMaxWidth(Double.MAX_VALUE);
        com.gympro.ui.components.Animations.addPressBounce(addAssignBtn);

        // Danh sách đang phụ trách
        Label listTitle = new Label("📋 Hội viên đang phụ trách");
        listTitle.setStyle("-fx-font-size: 14; -fx-font-weight: 700; -fx-text-fill: #a29bfe; -fx-padding: 8 0 0 0;");

        VBox assignList = new VBox(8);
        Runnable refreshList = () -> {
            assignList.getChildren().clear();
            List<CoachAssignment> list = store.getAssignmentsByCoach(coach.getId());
            if (list.isEmpty()) {
                Label empty = new Label("Chưa phân công hội viên nào.");
                empty.setStyle("-fx-text-fill: #55556a; -fx-font-size: 13; -fx-padding: 8;");
                assignList.getChildren().add(empty);
            } else {
                for (CoachAssignment a : list) {
                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 10; -fx-padding: 10 14;");

                    VBox info = new VBox(2);
                    Label nm = new Label(a.getMemberName());
                    nm.setStyle("-fx-font-size: 13.5; -fx-font-weight: 700; -fx-text-fill: #f0f0f5;");
                    Label sc = new Label((a.getSchedule() == null || a.getSchedule().isBlank() ? "Chưa có lịch" : a.getSchedule())
                            + "  •  " + a.getStartDate());
                    sc.setStyle("-fx-font-size: 11.5; -fx-text-fill: #8888a0;");
                    info.getChildren().addAll(nm, sc);
                    HBox.setHgrow(info, Priority.ALWAYS);

                    Label statusBadge = new Label("active".equals(a.getStatus()) ? "● Đang tập"
                            : "ended".equals(a.getStatus()) ? "● Kết thúc" : "● Tạm dừng");
                    statusBadge.getStyleClass().add("active".equals(a.getStatus()) ? "status-active" : "status-expired");

                    info.getChildren().add(statusBadge);

                    if ("active".equals(a.getStatus()) && !com.gympro.store.Session.isStaff()) {
                        Button endBtn = new Button("Kết thúc");
                        endBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                        endBtn.setOnAction(ev -> { store.endAssignment(a.getId()); });
                        row.getChildren().addAll(info, endBtn);
                    } else {
                        row.getChildren().add(info);
                    }
                    assignList.getChildren().add(row);
                }
            }
        };
        refreshList.run();

        addAssignBtn.setOnAction(e -> {
            if (memberBox.getValue() == null) return;
            String sel = memberBox.getValue();
            String phone = sel.substring(sel.lastIndexOf("(") + 1, sel.lastIndexOf(")"));
            try {
                store.assignCoach(coach.getName(), phone, scheduleF.getText().trim(),
                        noteF.getText().trim());
                scheduleF.clear(); noteF.clear(); memberBox.setValue(null);
                refreshList.run();
                buildCards();
            } catch (RuntimeException ex) {
                Alert a = new Alert(Alert.AlertType.WARNING);
                a.setHeaderText(null);
                a.setContentText("Không thể phân công: hội viên này có thể đã được gán cho HLV này rồi.");
                a.getDialogPane().setStyle("-fx-background-color: #12121a;");
                a.showAndWait();
            }
        });

        ScrollPane scroll = new ScrollPane(assignList);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scroll.setPrefHeight(180);

        content.getChildren().addAll(headerBox, form, addAssignBtn, listTitle, scroll);
        d.getDialogPane().setContent(content);
        d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        com.gympro.ui.components.Animations.staggerIn(java.util.List.copyOf(form.getChildren()), 80, 70);

        d.showAndWait();
    }

    private Label lbl(String t) { Label l = new Label(t); l.getStyleClass().add("form-label"); return l; }
}
