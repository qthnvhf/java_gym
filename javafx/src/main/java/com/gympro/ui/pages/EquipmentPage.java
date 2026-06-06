package com.gympro.ui.pages;

import com.gympro.model.Equipment;
import com.gympro.model.Maintenance;
import com.gympro.store.DataStore;
import com.gympro.ui.components.PageBase;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.util.List;

public class EquipmentPage extends PageBase {
    private final DataStore store = DataStore.getInstance();
    private final TableView<Equipment> table = new TableView<>();

    public EquipmentPage() {
        super("Thiết bị", DataStore.getInstance().getEquipment().size() + " thiết bị");

        // Status summary
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        long good = store.getEquipment().stream().filter(e -> "good".equals(e.getStatus())).count();
        long maint = store.getEquipment().stream().filter(e -> "maintenance".equals(e.getStatus())).count();
        long broken = store.getEquipment().stream().filter(e -> "broken".equals(e.getStatus())).count();

        Label goodBadge = new Label("● Tốt: " + good); goodBadge.getStyleClass().add("status-active");
        goodBadge.setStyle(goodBadge.getStyle() + "-fx-padding: 6 14;");
        Label maintBadge = new Label("● Bảo trì: " + maint); maintBadge.getStyleClass().add("status-pending");
        maintBadge.setStyle(maintBadge.getStyle() + "-fx-padding: 6 14;");
        Label brokenBadge = new Label("● Hỏng: " + broken); brokenBadge.getStyleClass().add("status-expired");
        brokenBadge.setStyle(brokenBadge.getStyle() + "-fx-padding: 6 14;");

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Tất cả", "Tốt", "Bảo trì", "Hỏng");
        statusFilter.setValue("Tất cả");
        statusFilter.getStyleClass().add("form-select");
        statusFilter.setPrefWidth(150);

        Button addBtn = new Button("➕ Thêm thiết bị");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> showAddDialog());
        toolbar.getChildren().addAll(goodBadge, maintBadge, brokenBadge, sp, statusFilter);
        // Staff không được thêm thiết bị (chỉ được tạo phiếu bảo trì)
        if (!com.gympro.store.Session.isStaff()) toolbar.getChildren().add(addBtn);

        // Table
        buildTable();

        // Bộ lọc theo trạng thái
        javafx.collections.transformation.FilteredList<Equipment> filtered =
                new javafx.collections.transformation.FilteredList<>(store.getEquipment(), e -> true);
        table.setItems(filtered);
        statusFilter.valueProperty().addListener((o, ov, nv) -> {
            String key = switch (nv == null ? "" : nv) {
                case "Tốt" -> "good"; case "Bảo trì" -> "maintenance"; case "Hỏng" -> "broken"; default -> null;
            };
            filtered.setPredicate(eq -> key == null || key.equals(eq.getStatus()));
        });
        VBox panel = new VBox(0);
        panel.getStyleClass().add("panel");
        panel.getChildren().add(table);
        VBox.setVgrow(panel, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        addContent(toolbar, panel);
    }

    @SuppressWarnings("unchecked")
    private void buildTable() {
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label(""));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Equipment, String> nameCol = new TableColumn<>("THIẾT BỊ");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean e) {
                super.updateItem(s, e); setText(e ? null : s); setStyle("-fx-font-weight: 600;");
            }
        });

        TableColumn<Equipment, String> brandCol = new TableColumn<>("THƯƠNG HIỆU");
        brandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        brandCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean e) {
                super.updateItem(s, e); setText(e ? null : s); setStyle("-fx-text-fill: #8888a0;");
            }
        });

        TableColumn<Equipment, Integer> qtyCol = new TableColumn<>("SỐ LƯỢNG");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<Equipment, String> statusCol = new TableColumn<>("TÌNH TRẠNG");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean e) {
                super.updateItem(s, e);
                if (e || s == null) { setGraphic(null); return; }
                String text = switch(s) { case "good" -> "● Tốt"; case "maintenance" -> "● Bảo trì"; default -> "● Hỏng"; };
                String cls = switch(s) { case "good" -> "status-active"; case "maintenance" -> "status-pending"; default -> "status-expired"; };
                Label badge = new Label(text); badge.getStyleClass().add(cls);
                setGraphic(badge);
            }
        });

        TableColumn<Equipment, String> dateCol = new TableColumn<>("BẢO TRÌ GẦN NHẤT");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("lastMaintenance"));
        dateCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean e) {
                super.updateItem(s, e); setText(e ? null : s); setStyle("-fx-text-fill: #8888a0; -fx-font-size: 13;");
            }
        });

        TableColumn<Equipment, Void> actionCol = new TableColumn<>("THAO TÁC");
        actionCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Equipment eq = getTableView().getItems().get(getIndex());
                HBox box = new HBox(8);
                box.setAlignment(Pos.CENTER_RIGHT);

                Button historyBtn = new Button("📋 Lịch sử");
                historyBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
                historyBtn.setOnAction(e -> showMaintenanceDialog(eq));
                box.getChildren().add(historyBtn);

                if ("broken".equals(eq.getStatus())) {
                    Button b = new Button("🔧 Bảo trì");
                    b.getStyleClass().addAll("btn-secondary", "btn-sm");
                    b.setOnAction(e -> { store.updateEquipmentStatus(eq.getId(), "maintenance"); table.refresh(); });
                    box.getChildren().add(b);
                } else if ("maintenance".equals(eq.getStatus())) {
                    Button b = new Button("✓ Hoàn tất");
                    b.getStyleClass().addAll("btn-secondary", "btn-sm");
                    b.setStyle("-fx-border-color: #00cec9; -fx-text-fill: #00cec9;");
                    b.setOnAction(e -> { store.updateEquipmentStatus(eq.getId(), "good"); table.refresh(); });
                    box.getChildren().add(b);
                }

                // Nút xóa - chỉ admin (staff không được xóa thiết bị)
                if (!com.gympro.store.Session.isStaff()) {
                    Button delBtn = new Button("🗑️");
                    delBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                    Tooltip.install(delBtn, new Tooltip("Xóa thiết bị"));
                    delBtn.setOnAction(e -> confirmDeleteEquipment(eq));
                    box.getChildren().add(delBtn);
                }
                setGraphic(box);
            }
        });
        actionCol.setStyle("-fx-alignment: CENTER-RIGHT;");

        table.getColumns().addAll(nameCol, brandCol, qtyCol, statusCol, dateCol, actionCol);
        // Dữ liệu được gán qua FilteredList ở constructor
    }

    /** Xác nhận trước khi xóa thiết bị. */
    private void confirmDeleteEquipment(Equipment eq) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText(null);
        confirm.setContentText("Xóa thiết bị \"" + eq.getName() + "\"?\n"
                + "Toàn bộ lịch sử bảo trì của thiết bị này cũng sẽ bị xóa.");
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
                store.deleteEquipment(eq.getId());
                table.refresh();
            } catch (RuntimeException ex) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setHeaderText(null);
                err.setContentText("Không thể xóa thiết bị: " + ex.getMessage());
                err.getDialogPane().setStyle("-fx-background-color: #12121a;");
                err.showAndWait();
            }
        });
    }

    private void showAddDialog() {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Thêm thiết bị mới");
        d.getDialogPane().setStyle("-fx-background-color: #12121a;");
        d.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        d.getDialogPane().setPrefWidth(420);

        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        VBox headerBox = new VBox(4);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(0, 0, 8, 0));
        Label hIcon = new Label("🏋");
        hIcon.setStyle("-fx-font-size: 30;");
        Label hTitle = new Label("Thêm thiết bị mới");
        hTitle.setStyle("-fx-font-size: 19; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        headerBox.getChildren().addAll(hIcon, hTitle);

        TextField nameF = new TextField(); nameF.getStyleClass().add("form-input"); nameF.setPromptText("VD: Máy chạy bộ");
        TextField brandF = new TextField(); brandF.getStyleClass().add("form-input"); brandF.setPromptText("VD: Life Fitness");
        Spinner<Integer> qtyF = new Spinner<>(1, 100, 1);
        qtyF.setMaxWidth(Double.MAX_VALUE);
        qtyF.setEditable(true);
        qtyF.getStyleClass().add("form-input");

        com.gympro.ui.components.Animations.addInputFocus(nameF, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(brandF, "#00cec9");

        VBox form = new VBox(14);
        form.getChildren().addAll(
                fieldGroup("Tên thiết bị", true, nameF),
                fieldGroup("Thương hiệu", false, brandF),
                fieldGroup("Số lượng", false, qtyF)
        );

        content.getChildren().addAll(headerBox, form);
        d.getDialogPane().setContent(content);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okBtn = (Button) d.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("✅ Thêm");
        okBtn.setStyle("-fx-background-color: linear-gradient(to right, #6c5ce7, #a29bfe); -fx-text-fill: white; " +
                "-fx-font-weight: 700; -fx-padding: 10 24; -fx-background-radius: 10; -fx-cursor: hand;");
        com.gympro.ui.components.Animations.addPressBounce(okBtn);
        com.gympro.ui.components.Animations.styleCancelButton((Button) d.getDialogPane().lookupButton(ButtonType.CANCEL));
        com.gympro.ui.components.Animations.staggerIn(java.util.List.copyOf(form.getChildren()), 100, 80);

        d.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK && !nameF.getText().isEmpty()) {
                store.addEquipment(new Equipment(store.getNextId(), nameF.getText(), brandF.getText(),
                        qtyF.getValue(), "good", java.time.LocalDate.now().toString()));
                table.refresh();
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
     * Dialog lịch sử bảo trì của thiết bị + form thêm lần bảo trì mới.
     */
    private void showMaintenanceDialog(Equipment eq) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Lịch sử bảo trì - " + eq.getName());
        d.getDialogPane().setStyle("-fx-background-color: #12121a;");
        d.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        d.getDialogPane().setPrefWidth(520);

        VBox content = new VBox(16);
        content.setPadding(new Insets(22));

        // Header
        VBox headerBox = new VBox(4);
        headerBox.setAlignment(Pos.CENTER);
        Label hIcon = new Label("🛠");
        hIcon.setStyle("-fx-font-size: 28;");
        Label hTitle = new Label(eq.getName());
        hTitle.setStyle("-fx-font-size: 18; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        Label hSub = new Label(eq.getBrand() + " • SL: " + eq.getQuantity());
        hSub.setStyle("-fx-font-size: 12; -fx-text-fill: #8888a0;");
        headerBox.getChildren().addAll(hIcon, hTitle, hSub);

        // Form thêm bảo trì
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Định kỳ", "Sửa chữa", "Kiểm tra");
        typeBox.setValue("Định kỳ");
        typeBox.getStyleClass().add("form-select");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        TextField techF = new TextField();
        techF.getStyleClass().add("form-input");
        techF.setPromptText("Người phụ trách");
        com.gympro.ui.components.Animations.addInputFocus(techF, "#6c5ce7");

        TextField costF = new TextField();
        costF.getStyleClass().add("form-input");
        costF.setPromptText("Chi phí (đ)");
        com.gympro.ui.components.Animations.addInputFocus(costF, "#00cec9");

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Tốt", "Bảo trì", "Hỏng");
        statusBox.setValue("Tốt");
        statusBox.getStyleClass().add("form-select");
        statusBox.setMaxWidth(Double.MAX_VALUE);

        TextField descF = new TextField();
        descF.getStyleClass().add("form-input");
        descF.setPromptText("Mô tả công việc bảo trì");
        com.gympro.ui.components.Animations.addInputFocus(descF, "#ffa502");

        HBox row = new HBox(12);
        VBox typeGroup = fieldGroup("Loại", false, typeBox);
        VBox statusGroup = fieldGroup("Trạng thái sau", false, statusBox);
        HBox.setHgrow(typeGroup, Priority.ALWAYS);
        HBox.setHgrow(statusGroup, Priority.ALWAYS);
        row.getChildren().addAll(typeGroup, statusGroup);

        HBox row2 = new HBox(12);
        VBox techGroup = fieldGroup("Người phụ trách", false, techF);
        VBox costGroup = fieldGroup("Chi phí", false, costF);
        HBox.setHgrow(techGroup, Priority.ALWAYS);
        HBox.setHgrow(costGroup, Priority.ALWAYS);
        row2.getChildren().addAll(techGroup, costGroup);

        VBox form = new VBox(12);
        form.getChildren().addAll(row, row2, fieldGroup("Mô tả", false, descF));

        Button addBtn = new Button("➕ Ghi nhận bảo trì");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        com.gympro.ui.components.Animations.addPressBounce(addBtn);

        Label listTitle = new Label("📋 Lịch sử bảo trì");
        listTitle.setStyle("-fx-font-size: 14; -fx-font-weight: 700; -fx-text-fill: #a29bfe; -fx-padding: 8 0 0 0;");

        VBox historyList = new VBox(8);
        Runnable refresh = () -> {
            historyList.getChildren().clear();
            List<Maintenance> list = store.getMaintenancesByEquipment(eq.getId());
            if (list.isEmpty()) {
                Label empty = new Label("Chưa có lịch sử bảo trì.");
                empty.setStyle("-fx-text-fill: #55556a; -fx-font-size: 13; -fx-padding: 8;");
                historyList.getChildren().add(empty);
            } else {
                for (Maintenance m : list) {
                    VBox item = new VBox(4);
                    item.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 10; -fx-padding: 12 14;");

                    HBox head = new HBox(8);
                    head.setAlignment(Pos.CENTER_LEFT);
                    Label typeBadge = new Label(m.getTypeLabel());
                    String tColor = switch (m.getType()) {
                        case "repair" -> "#ff6b6b"; case "inspection" -> "#ffa502"; default -> "#00cec9";
                    };
                    typeBadge.setStyle("-fx-background-color: " + tColor + "22; -fx-text-fill: " + tColor + "; " +
                            "-fx-padding: 2 10; -fx-background-radius: 20; -fx-font-size: 11; -fx-font-weight: 700;");
                    Label dateL = new Label("📅 " + m.getMaintenanceDate());
                    dateL.setStyle("-fx-font-size: 12; -fx-text-fill: #f0f0f5; -fx-font-weight: 600;");
                    Region spc = new Region(); HBox.setHgrow(spc, Priority.ALWAYS);
                    Label costL = new Label(m.getCost() > 0 ? String.format("%,dđ", m.getCost()) : "Miễn phí");
                    costL.setStyle("-fx-font-size: 12; -fx-text-fill: #00cec9; -fx-font-weight: 700;");
                    head.getChildren().addAll(typeBadge, dateL, spc, costL);

                    Label tech = new Label("👷 " + (m.getTechnician() == null || m.getTechnician().isBlank() ? "N/A" : m.getTechnician()));
                    tech.setStyle("-fx-font-size: 12; -fx-text-fill: #8888a0;");
                    item.getChildren().addAll(head, tech);

                    if (m.getDescription() != null && !m.getDescription().isBlank()) {
                        Label desc = new Label(m.getDescription());
                        desc.setStyle("-fx-font-size: 12; -fx-text-fill: #b8b8c8;");
                        desc.setWrapText(true);
                        item.getChildren().add(desc);
                    }
                    historyList.getChildren().add(item);
                }
            }
        };
        refresh.run();

        addBtn.setOnAction(e -> {
            String type = switch (typeBox.getValue()) {
                case "Sửa chữa" -> "repair"; case "Kiểm tra" -> "inspection"; default -> "routine";
            };
            String statusAfter = switch (statusBox.getValue()) {
                case "Bảo trì" -> "maintenance"; case "Hỏng" -> "broken"; default -> "good";
            };
            long cost = 0;
            try { cost = Long.parseLong(costF.getText().replaceAll("[^0-9]", "")); } catch (NumberFormatException ignored) {}
            store.addMaintenance(eq.getId(), LocalDate.now().toString(), type,
                    techF.getText().trim(), cost, descF.getText().trim(), "", statusAfter);
            techF.clear(); costF.clear(); descF.clear();
            refresh.run();
            table.refresh();
        });

        ScrollPane scroll = new ScrollPane(historyList);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scroll.setPrefHeight(220);

        content.getChildren().addAll(headerBox, form, addBtn, listTitle, scroll);
        d.getDialogPane().setContent(content);
        d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        com.gympro.ui.components.Animations.staggerIn(java.util.List.copyOf(form.getChildren()), 80, 70);

        d.showAndWait();
    }

    private Label lbl(String t) { Label l = new Label(t); l.getStyleClass().add("form-label"); return l; }
}
