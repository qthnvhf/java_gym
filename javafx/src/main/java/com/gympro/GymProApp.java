package com.gympro;

import com.gympro.ui.MainLayout;
import com.gympro.ui.StaffMainLayout;
import com.gympro.ui.pages.LoginPage;
import com.gympro.store.Session;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GymProApp extends Application {
    private Stage primaryStage;
    private StackPane root;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.root = new StackPane();
        root.setStyle("-fx-background-color: #0a0a0f;");

        Scene scene = new Scene(root, 1440, 900);
        scene.getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());

        stage.setTitle("TwoT Fitness - Quản Lý Phòng Gym");
        stage.setScene(scene);
        stage.setMinWidth(1024);
        stage.setMinHeight(700);

        showLogin();
        stage.show();
        stage.centerOnScreen();
    }

    public void showLogin() {
        com.gympro.store.Session.logout();
        root.getChildren().clear();
        root.getChildren().add(new LoginPage(this::showMain));
    }

    public void showMain() {
        root.getChildren().clear();
        // Điều hướng theo vai trò: admin → giao diện đầy đủ, staff → giao diện nhân viên
        if (Session.isStaff()) {
            root.getChildren().add(new StaffMainLayout(this::showLogin));
        } else {
            root.getChildren().add(new MainLayout(this::showLogin));
        }
    }

    public static void main(String[] args) { launch(args); }
}
