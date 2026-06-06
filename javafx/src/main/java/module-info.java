module com.gympro {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;

    opens com.gympro to javafx.fxml;
    opens com.gympro.model to javafx.base;
    opens com.gympro.ui.pages to javafx.fxml;

    exports com.gympro;
    exports com.gympro.model;
    exports com.gympro.store;
    exports com.gympro.ui;
    exports com.gympro.ui.pages;
    exports com.gympro.ui.components;
}
