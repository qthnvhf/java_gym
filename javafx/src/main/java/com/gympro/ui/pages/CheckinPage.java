package com.gympro.ui.pages;

import com.gympro.store.DataStore;
import com.gympro.ui.components.PageBase;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class CheckinPage extends PageBase {
    private final DataStore store = DataStore.getInstance();
    private final FlowPane checkinGrid = new FlowPane(16, 16);

    public CheckinPage() {
        super("Điểm danh", "Check-in hội viên");

        // Hero section
        VBox hero = new VBox(12);
        hero.getStyleClass().add("checkin-hero");
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(40, 20, 40, 20));

        Label heroTitle = new Label("🏋️ Check-in Phòng Gym");
        heroTitle.setStyle("-fx-font-size: 24; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        Label heroSub = new Label("Nhập tên hoặc số điện thoại hội viên để điểm danh");
        heroSub.setStyle("-fx-font-size: 14; -fx-text-fill: #8888a0;");

        HBox inputGroup = new HBox(12);
        inputGroup.setAlignment(Pos.CENTER);
        inputGroup.setMaxWidth(500);
        TextField input = new TextField();
        input.setPromptText("Tên hoặc SĐT hội viên...");
        input.getStyleClass().add("auth-input");
        input.setPrefWidth(350);
        HBox.setHgrow(input, Priority.ALWAYS);
        Button checkBtn = new Button("🔑 Check-in");
        checkBtn.getStyleClass().add("btn-primary");
        checkBtn.setStyle("-fx-padding: 14 28;");
        inputGroup.getChildren().addAll(input, checkBtn);

        Label msgLabel = new Label();
        msgLabel.setVisible(false);

        hero.getChildren().addAll(heroTitle, heroSub, inputGroup, msgLabel);

        // Checkin action
        Runnable doCheckin = () -> {
            if (input.getText().trim().isEmpty()) return;
            String err = store.addCheckin(input.getText());
            if (err != null) {
                msgLabel.setText(err);
                msgLabel.setStyle("-fx-background-color: rgba(255,107,107,0.2); -fx-text-fill: #ff6b6b; " +
                        "-fx-padding: 10 20; -fx-background-radius: 12; -fx-font-weight: 600; -fx-font-size: 14;");
            } else {
                msgLabel.setText("✅ Check-in thành công!");
                msgLabel.setStyle("-fx-background-color: rgba(0,206,201,0.2); -fx-text-fill: #00cec9; " +
                        "-fx-padding: 10 20; -fx-background-radius: 12; -fx-font-weight: 600; -fx-font-size: 14;");
                refreshGrid();
            }
            msgLabel.setVisible(true);
            input.clear();
            new java.util.Timer().schedule(new java.util.TimerTask() {
                @Override public void run() { javafx.application.Platform.runLater(() -> msgLabel.setVisible(false)); }
            }, 3000);
        };
        checkBtn.setOnAction(e -> doCheckin.run());
        input.setOnAction(e -> doCheckin.run());

        // Checkin list
        VBox panel = new VBox(0);
        panel.getStyleClass().add("panel");
        HBox panelHeader = new HBox();
        panelHeader.getStyleClass().add("panel-header");
        Label panelTitle = new Label("📋 Đã check-in hôm nay (" + store.getCheckins().size() + ")");
        panelTitle.getStyleClass().add("panel-header-title");
        panelHeader.getChildren().add(panelTitle);

        VBox panelBody = new VBox();
        panelBody.getStyleClass().add("panel-body");
        checkinGrid.setPrefWrapLength(800);
        panelBody.getChildren().add(checkinGrid);
        panel.getChildren().addAll(panelHeader, panelBody);

        refreshGrid();
        addContent(hero, panel);
    }

    private void refreshGrid() {
        checkinGrid.getChildren().clear();
        for (String[] c : store.getCheckins()) {
            HBox card = new HBox(14);
            card.getStyleClass().add("checkin-card");
            card.setAlignment(Pos.CENTER_LEFT);
            card.setPadding(new Insets(18));
            card.setPrefWidth(280);

            Label avatar = new Label(c[0].substring(0, 1));
            avatar.setStyle("-fx-background-color: " + (c.length > 2 ? c[2] : "#6c5ce7") +
                    "; -fx-background-radius: 50; -fx-text-fill: white; -fx-font-weight: 700; -fx-font-size: 12; " +
                    "-fx-min-width: 36; -fx-min-height: 36; -fx-max-width: 36; -fx-max-height: 36; -fx-alignment: center;");

            VBox info = new VBox(4);
            Label name = new Label(c[0]);
            name.setStyle("-fx-font-weight: 600; -fx-font-size: 14; -fx-text-fill: #f0f0f5;");
            Label time = new Label("🕐 " + c[1]);
            time.setStyle("-fx-font-size: 12; -fx-text-fill: #55556a;");
            info.getChildren().addAll(name, time);

            card.getChildren().addAll(avatar, info);
            checkinGrid.getChildren().add(card);
        }
    }
}
