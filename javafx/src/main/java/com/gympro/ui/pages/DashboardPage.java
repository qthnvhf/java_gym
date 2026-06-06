package com.gympro.ui.pages;

import com.gympro.store.DataStore;
import com.gympro.ui.components.PageBase;
import javafx.geometry.*;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;

public class DashboardPage extends PageBase {
    public DashboardPage() {
        super("Dashboard", "Tổng quan hoạt động phòng gym");

        DataStore store = DataStore.getInstance();
        long activeMembers = store.getMembers().stream().filter(m -> "active".equals(m.getStatus())).count();
        long totalRevenue = store.getPayments().stream().mapToLong(p -> p.getAmount()).sum();
        int todayCheckins = store.getCheckins().size();

        // Stats grid
        HBox stats = new HBox(20);
        stats.getChildren().addAll(
            createStatCard("👥", String.valueOf(activeMembers), "Hội viên hoạt động", "+12%", true, "purple"),
            createStatCard("💰", String.format("%.1fM đ", totalRevenue / 1000000.0), "Tổng doanh thu", "+8%", true, "green"),
            createStatCard("📅", String.valueOf(todayCheckins), "Check-in hôm nay", "+5", true, "orange"),
            createStatCard("📈", "92%", "Tỷ lệ duy trì", "-2%", false, "red")
        );
        stats.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        // Charts row
        HBox chartsRow = new HBox(20);

        // Revenue chart
        VBox revenuePanel = createPanel("📊 Doanh thu theo tháng");
        CategoryAxis xAxis1 = new CategoryAxis();
        NumberAxis yAxis1 = new NumberAxis();
        yAxis1.setLabel("Triệu đ");
        AreaChart<String, Number> areaChart = new AreaChart<>(xAxis1, yAxis1);
        areaChart.setLegendVisible(false);
        areaChart.setPrefHeight(260);
        XYChart.Series<String, Number> series1 = new XYChart.Series<>();
        series1.getData().addAll(
            new XYChart.Data<>("T1", 4.5), new XYChart.Data<>("T2", 5.2),
            new XYChart.Data<>("T3", 7.8), new XYChart.Data<>("T4", 6.3), new XYChart.Data<>("T5", 8.1)
        );
        areaChart.getData().add(series1);
        areaChart.setStyle("-fx-background-color: transparent;");
        areaChart.setCreateSymbols(true);
        // Style the series
        areaChart.applyCss();
        attachHoverInfo(series1, "💰 Doanh thu tháng %s: %.1f triệu đ", "#6c5ce7");

        // Lớp phủ crosshair: hover bất kỳ đâu cũng hiển thị giá trị nội suy
        Pane overlay = buildRevenueCrosshair(areaChart, xAxis1, yAxis1, series1);
        StackPane chartStack = new StackPane(areaChart, overlay);
        chartStack.setPrefHeight(260);
        ((VBox) revenuePanel.getChildren().get(1)).getChildren().add(chartStack);
        HBox.setHgrow(revenuePanel, Priority.ALWAYS);

        // Activity list
        VBox activityPanel = createPanel("⚡ Hoạt động gần đây");
        VBox actList = new VBox(0);
        String[][] activities = {
            {"checkin", "Lê Hoàng Cường đã check-in", "15 phút trước"},
            {"register", "Đặng Thanh Giang đăng ký gói Basic", "1 giờ trước"},
            {"payment", "Bùi Văn Hải thanh toán 900,000đ", "2 giờ trước"},
            {"checkin", "Hoàng Thị Em đã check-in", "3 giờ trước"},
            {"payment", "Võ Quốc Phong gia hạn gói VIP", "5 giờ trước"},
        };
        for (String[] a : activities) {
            HBox item = new HBox(14);
            item.getStyleClass().add("activity-item");
            item.setAlignment(Pos.CENTER_LEFT);
            item.setPadding(new Insets(14, 8, 14, 8));

            String iconColor = switch(a[0]) {
                case "checkin" -> "rgba(0,206,201,0.2)";
                case "register" -> "rgba(108,92,231,0.3)";
                default -> "rgba(255,165,2,0.2)";
            };
            String iconEmoji = switch(a[0]) {
                case "checkin" -> "🔑";
                case "register" -> "➕";
                default -> "💵";
            };
            Label icon = new Label(iconEmoji);
            icon.setStyle("-fx-background-color: " + iconColor + "; -fx-background-radius: 50; " +
                    "-fx-min-width: 36; -fx-min-height: 36; -fx-max-width: 36; -fx-max-height: 36; " +
                    "-fx-alignment: center; -fx-font-size: 14;");

            VBox textBox = new VBox(3);
            Label text = new Label(a[1]);
            text.getStyleClass().add("activity-text");
            Label time = new Label(a[2]);
            time.getStyleClass().add("activity-time");
            textBox.getChildren().addAll(text, time);

            item.getChildren().addAll(icon, textBox);
            actList.getChildren().add(item);
        }
        ((VBox) activityPanel.getChildren().get(1)).getChildren().add(actList);
        activityPanel.setPrefWidth(350); activityPanel.setMinWidth(300);

        chartsRow.getChildren().addAll(revenuePanel, activityPanel);

        // Member growth chart
        VBox memberPanel = createPanel("👥 Tăng trưởng hội viên");
        CategoryAxis xAxis2 = new CategoryAxis();
        NumberAxis yAxis2 = new NumberAxis();
        BarChart<String, Number> barChart = new BarChart<>(xAxis2, yAxis2);
        barChart.setLegendVisible(false);
        barChart.setPrefHeight(220);
        XYChart.Series<String, Number> series2 = new XYChart.Series<>();
        series2.getData().addAll(
            new XYChart.Data<>("T1", 45), new XYChart.Data<>("T2", 52),
            new XYChart.Data<>("T3", 68), new XYChart.Data<>("T4", 75), new XYChart.Data<>("T5", 82)
        );
        barChart.getData().add(series2);
        barChart.setStyle("-fx-background-color: transparent;");
        barChart.setBarGap(4);
        barChart.applyCss();
        attachHoverInfo(series2, "👥 Tháng %s: %.0f hội viên", "#ffa502");
        ((VBox) memberPanel.getChildren().get(1)).getChildren().add(barChart);

        addContent(stats, chartsRow, memberPanel);
    }

    /**
     * Gắn tooltip giá trị chính xác + hiệu ứng hover (phóng to/phát sáng)
     * cho từng điểm dữ liệu hoặc cột trong biểu đồ.
     */
    private void attachHoverInfo(XYChart.Series<String, Number> series, String format, String accent) {
        for (XYChart.Data<String, Number> data : series.getData()) {
            javafx.application.Platform.runLater(() -> {
                javafx.scene.Node node = data.getNode();
                if (node == null) return;

                double value = data.getYValue().doubleValue();
                String msg = String.format(format, data.getXValue(), value);

                // Tooltip hiển thị thông số chính xác
                Tooltip tip = new Tooltip(msg);
                tip.setShowDelay(javafx.util.Duration.millis(80));
                tip.setStyle("-fx-font-size: 13; -fx-font-weight: 700; -fx-background-radius: 8;");
                Tooltip.install(node, tip);

                node.setStyle("-fx-cursor: hand;");

                // Nhãn giá trị nổi lên khi hover
                node.setOnMouseEntered(e -> {
                    javafx.animation.ScaleTransition st =
                            new javafx.animation.ScaleTransition(javafx.util.Duration.millis(180), node);
                    st.setToX(1.18); st.setToY(1.18);
                    st.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
                    st.play();
                    javafx.scene.effect.DropShadow glow = new javafx.scene.effect.DropShadow();
                    glow.setColor(javafx.scene.paint.Color.web(accent));
                    glow.setRadius(20);
                    node.setEffect(glow);
                });
                node.setOnMouseExited(e -> {
                    javafx.animation.ScaleTransition st =
                            new javafx.animation.ScaleTransition(javafx.util.Duration.millis(180), node);
                    st.setToX(1.0); st.setToY(1.0);
                    st.play();
                    node.setEffect(null);
                });
            });
        }
    }

    /**
     * Tạo lớp phủ crosshair cho biểu đồ doanh thu: khi rê chuột ở bất kỳ đâu trên
     * vùng vẽ, hiển thị đường dọc + chấm bám theo đường + nhãn giá trị nội suy.
     */
    private Pane buildRevenueCrosshair(AreaChart<String, Number> chart,
                                       CategoryAxis xAxis, NumberAxis yAxis,
                                       XYChart.Series<String, Number> series) {
        Pane overlay = new Pane();
        overlay.setMouseTransparent(false);
        overlay.setPickOnBounds(true);

        // Đường dọc theo dõi chuột
        javafx.scene.shape.Line vLine = new javafx.scene.shape.Line();
        vLine.setStroke(javafx.scene.paint.Color.web("#6c5ce7"));
        vLine.setStrokeWidth(1.5);
        vLine.getStrokeDashArray().addAll(6.0, 6.0);
        vLine.setVisible(false);

        // Chấm tròn trên đường biểu đồ
        javafx.scene.shape.Circle dot = new javafx.scene.shape.Circle(6);
        dot.setFill(javafx.scene.paint.Color.web("#a29bfe"));
        dot.setStroke(javafx.scene.paint.Color.WHITE);
        dot.setStrokeWidth(2);
        dot.setVisible(false);
        javafx.scene.effect.DropShadow dotGlow = new javafx.scene.effect.DropShadow();
        dotGlow.setColor(javafx.scene.paint.Color.web("#6c5ce7"));
        dotGlow.setRadius(14);
        dot.setEffect(dotGlow);

        // Nhãn giá trị
        Label tag = new Label();
        tag.setStyle("-fx-background-color: #6c5ce7; -fx-text-fill: white; -fx-font-size: 12.5; " +
                "-fx-font-weight: 800; -fx-padding: 5 10; -fx-background-radius: 8;");
        tag.setVisible(false);
        javafx.scene.effect.DropShadow tagShadow = new javafx.scene.effect.DropShadow();
        tagShadow.setColor(javafx.scene.paint.Color.color(0, 0, 0, 0.4));
        tagShadow.setRadius(10);
        tag.setEffect(tagShadow);

        overlay.getChildren().addAll(vLine, dot, tag);

        // Dữ liệu để nội suy
        final double[] xs = new double[series.getData().size()];
        final double[] ys = new double[series.getData().size()];
        final String[] labels = new String[series.getData().size()];
        for (int i = 0; i < series.getData().size(); i++) {
            labels[i] = series.getData().get(i).getXValue();
            ys[i] = series.getData().get(i).getYValue().doubleValue();
        }

        Runnable hide = () -> { vLine.setVisible(false); dot.setVisible(false); tag.setVisible(false); };

        overlay.setOnMouseExited(e -> hide.run());
        overlay.setOnMouseMoved(e -> {
            // Vị trí chuột trong toạ độ overlay
            double mouseX = e.getX();

            // Lấy toạ độ X màn hình của từng category để nội suy
            for (int i = 0; i < series.getData().size(); i++) {
                javafx.scene.Node n = series.getData().get(i).getNode();
                if (n != null) {
                    javafx.geometry.Bounds b = n.localToScene(n.getBoundsInLocal());
                    javafx.geometry.Point2D p = overlay.sceneToLocal(b.getMinX() + b.getWidth() / 2, b.getMinY());
                    xs[i] = p.getX();
                }
            }

            double plotLeft = xs[0];
            double plotRight = xs[xs.length - 1];
            if (mouseX < plotLeft) mouseX = plotLeft;
            if (mouseX > plotRight) mouseX = plotRight;

            // Tìm đoạn chứa mouseX và nội suy tuyến tính giá trị
            double value = ys[0];
            String segLabel = labels[0];
            for (int i = 0; i < xs.length - 1; i++) {
                if (mouseX >= xs[i] && mouseX <= xs[i + 1]) {
                    double t = (mouseX - xs[i]) / (xs[i + 1] - xs[i]);
                    value = ys[i] + t * (ys[i + 1] - ys[i]);
                    segLabel = t < 0.5 ? labels[i] : labels[i + 1];
                    break;
                }
            }

            // Toạ độ Y trên đường biểu đồ tương ứng value
            javafx.scene.Node plotBg = chart.lookup(".chart-plot-background");
            javafx.geometry.Bounds pb = overlay.sceneToLocal(plotBg.localToScene(plotBg.getBoundsInLocal()));
            double yTop = pb.getMinY();
            double yBot = pb.getMaxY();
            double yMax = yAxis.getUpperBound();
            double yMin = yAxis.getLowerBound();
            double dotY = yBot - (value - yMin) / (yMax - yMin) * (yBot - yTop);

            vLine.setStartX(mouseX); vLine.setEndX(mouseX);
            vLine.setStartY(yTop); vLine.setEndY(yBot);
            vLine.setVisible(true);

            dot.setCenterX(mouseX);
            dot.setCenterY(dotY);
            dot.setVisible(true);

            tag.setText(String.format("%s · %.1fM đ", segLabel, value));
            tag.setVisible(true);
            tag.applyCss(); tag.autosize();
            double tagX = mouseX + 12;
            if (tagX + tag.getWidth() > overlay.getWidth()) tagX = mouseX - tag.getWidth() - 12;
            tag.setLayoutX(tagX);
            tag.setLayoutY(Math.max(yTop, dotY - 34));
        });

        return overlay;
    }

    private VBox createStatCard(String icon, String value, String label, String trend, boolean up, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(22));

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().addAll("stat-card-icon", "stat-card-icon-" + color);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label trendLabel = new Label(trend);
        trendLabel.getStyleClass().addAll("stat-card-trend", up ? "stat-card-trend-up" : "stat-card-trend-down");
        header.getChildren().addAll(iconLabel, spacer, trendLabel);

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-card-value");
        Label labelLabel = new Label(label);
        labelLabel.getStyleClass().add("stat-card-label");

        card.getChildren().addAll(header, valueLabel, labelLabel);

        // Hiệu ứng hover nâng + phát sáng theo màu thẻ
        String glow = switch (color) {
            case "purple" -> "#6c5ce7";
            case "green" -> "#00cec9";
            case "orange" -> "#ffa502";
            default -> "#ff6b6b";
        };
        com.gympro.ui.components.Animations.addHoverLift(card, glow);

        // Đếm số tăng dần nếu giá trị là số nguyên thuần
        try {
            long target = Long.parseLong(value.replaceAll("[^0-9]", ""));
            if (value.matches("\\d+")) {
                com.gympro.ui.components.Animations.countUp(valueLabel, target, "", "");
            }
        } catch (NumberFormatException ignored) {}

        return card;
    }

    private VBox createPanel(String title) {
        VBox panel = new VBox(0);
        panel.getStyleClass().add("panel");
        HBox header = new HBox();
        header.getStyleClass().add("panel-header");
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("panel-header-title");
        header.getChildren().add(titleLabel);
        VBox body = new VBox();
        body.getStyleClass().add("panel-body");
        panel.getChildren().addAll(header, body);
        return panel;
    }
}
