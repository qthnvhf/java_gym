package com.gympro.ui.components;

import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Base class for all pages - provides TopBar + scrollable content area
 */
public class PageBase extends VBox {
    private final VBox contentBox;

    public PageBase(String title, String subtitle) {
        setStyle("-fx-background-color: #0a0a0f;");
        VBox.setVgrow(this, Priority.ALWAYS);

        // TopBar
        HBox topBar = new HBox();
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 32, 16, 32));

        VBox titleBox = new VBox(2);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("top-bar-title");
        Label subLabel = new Label(subtitle);
        subLabel.getStyleClass().add("top-bar-subtitle");
        titleBox.getChildren().addAll(titleLabel, subLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField search = new TextField();
        search.getStyleClass().add("search-box");
        search.setPromptText("🔍 Tìm kiếm...");

        topBar.getChildren().addAll(titleBox, spacer, search);

        // Content
        contentBox = new VBox(20);
        contentBox.getStyleClass().add("page-content");
        contentBox.setPadding(new Insets(28, 36, 28, 36));

        ScrollPane scroll = new ScrollPane(contentBox);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(topBar, scroll);

        // Hiệu ứng top bar trượt xuống khi mở trang
        Animations.fadeSlideIn(topBar, 0);
    }

    protected void addContent(Node... nodes) {
        contentBox.getChildren().addAll(nodes);
        // Stagger từng khối nội dung khi trang được dựng
        Animations.staggerIn(java.util.List.of(nodes), 80, 90);
    }

    protected VBox getContentBox() { return contentBox; }
}
