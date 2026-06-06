package com.gympro.ui.pages;

import com.gympro.model.Payment;
import com.gympro.store.DataStore;
import com.gympro.ui.components.PageBase;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class PaymentsPage extends PageBase {
    public PaymentsPage() {
        super("Thanh toán", "Lịch sử giao dịch");
        DataStore store = DataStore.getInstance();
        long total = store.getPayments().stream().mapToLong(Payment::getAmount).sum();

        HBox stats = new HBox(20);
        stats.getChildren().addAll(
            statCard("💰", String.format("%.1fM đ", total / 1e6), "Tổng doanh thu", "green"),
            statCard("📊", String.valueOf(store.getPayments().size()), "Số giao dịch", "purple"),
            statCard("📈", String.format("%dK đ", Math.round(total / store.getPayments().size() / 1000.0)), "TB / giao dịch", "orange")
        );
        stats.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        VBox panel = new VBox(0);
        panel.getStyleClass().add("panel");
        HBox panelHeader = new HBox();
        panelHeader.getStyleClass().add("panel-header");
        panelHeader.getChildren().add(new Label("💳 Lịch sử thanh toán") {{ getStyleClass().add("panel-header-title"); }});

        TableView<Payment> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label(""));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Payment, String> nameCol = new TableColumn<>("HỘI VIÊN");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("memberName"));
        nameCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean e) {
                super.updateItem(s, e); setText(e ? null : s);
                setStyle("-fx-font-weight: 600;");
            }
        });

        TableColumn<Payment, String> planCol = new TableColumn<>("GÓI TẬP");
        planCol.setCellValueFactory(new PropertyValueFactory<>("plan"));

        TableColumn<Payment, Long> amountCol = new TableColumn<>("SỐ TIỀN");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Long a, boolean e) {
                super.updateItem(a, e);
                if (e || a == null) { setText(null); return; }
                setText(String.format("%,dđ", a));
                setStyle("-fx-text-fill: #00cec9; -fx-font-weight: 700;");
            }
        });

        TableColumn<Payment, String> methodCol = new TableColumn<>("PHƯƠNG THỨC");
        methodCol.setCellValueFactory(new PropertyValueFactory<>("method"));
        methodCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean e) {
                super.updateItem(s, e);
                if (e) { setGraphic(null); return; }
                Label badge = new Label("● " + s);
                badge.getStyleClass().add("status-active");
                setGraphic(badge);
            }
        });

        TableColumn<Payment, String> dateCol = new TableColumn<>("NGÀY");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean e) {
                super.updateItem(s, e); setText(e ? null : s);
                setStyle("-fx-text-fill: #8888a0;");
            }
        });

        table.getColumns().addAll(nameCol, planCol, amountCol, methodCol, dateCol);

        // ===== Toolbar lọc =====
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(14, 18, 0, 18));

        ComboBox<String> methodFilter = new ComboBox<>();
        methodFilter.getItems().addAll("Tất cả phương thức", "Tiền mặt", "Chuyển khoản", "Thẻ tín dụng", "Thẻ");
        methodFilter.setValue("Tất cả phương thức");
        methodFilter.getStyleClass().add("form-select");
        methodFilter.setPrefWidth(200);

        DatePicker fromDate = new DatePicker();
        fromDate.setPromptText("Từ ngày");
        fromDate.getStyleClass().add("form-select");
        fromDate.setPrefWidth(160);

        DatePicker toDate = new DatePicker();
        toDate.setPromptText("Đến ngày");
        toDate.getStyleClass().add("form-select");
        toDate.setPrefWidth(160);

        Button clearBtn = new Button("✕ Xóa lọc");
        clearBtn.getStyleClass().addAll("btn-secondary", "btn-sm");

        Label fromLbl = new Label("📅"); fromLbl.setStyle("-fx-font-size: 16;");
        filterBar.getChildren().addAll(methodFilter, fromLbl, fromDate, new Label("→"){{ setStyle("-fx-text-fill:#8888a0;"); }}, toDate, clearBtn);

        javafx.collections.transformation.FilteredList<Payment> filtered =
                new javafx.collections.transformation.FilteredList<>(store.getPayments(), p -> true);
        table.setItems(filtered);

        Runnable applyFilter = () -> {
            String method = methodFilter.getValue();
            java.time.LocalDate from = fromDate.getValue();
            java.time.LocalDate to = toDate.getValue();
            filtered.setPredicate(p -> {
                boolean matchMethod = method == null || method.startsWith("Tất cả")
                        || method.equals(p.getMethod());
                boolean matchDate = true;
                try {
                    java.time.LocalDate d = java.time.LocalDate.parse(p.getDate());
                    if (from != null && d.isBefore(from)) matchDate = false;
                    if (to != null && d.isAfter(to)) matchDate = false;
                } catch (Exception ignored) {}
                return matchMethod && matchDate;
            });
        };

        methodFilter.valueProperty().addListener((o, ov, nv) -> applyFilter.run());
        fromDate.valueProperty().addListener((o, ov, nv) -> applyFilter.run());
        toDate.valueProperty().addListener((o, ov, nv) -> applyFilter.run());
        clearBtn.setOnAction(e -> {
            methodFilter.setValue("Tất cả phương thức");
            fromDate.setValue(null);
            toDate.setValue(null);
        });

        panel.getChildren().addAll(panelHeader, filterBar, table);
        VBox.setVgrow(panel, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);
        addContent(stats, panel);
    }

    private VBox statCard(String icon, String value, String label, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(22));
        Label ic = new Label(icon);
        ic.getStyleClass().addAll("stat-card-icon", "stat-card-icon-" + color);
        Label val = new Label(value);
        val.getStyleClass().add("stat-card-value");
        Label lab = new Label(label);
        lab.getStyleClass().add("stat-card-label");
        card.getChildren().addAll(ic, val, lab);
        return card;
    }
}
