package com.gympro.ui.pages;

import com.gympro.dao.UserDAO;
import com.gympro.ui.components.Animations;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

public class LoginPage extends StackPane {
    private final UserDAO userDAO = new UserDAO();

    public LoginPage(Runnable onLoginSuccess) {
        setStyle("-fx-background-color: #0a0a0f;");
        setAlignment(Pos.CENTER);

        HBox container = new HBox(60);
        container.setAlignment(Pos.CENTER);
        container.setMaxWidth(1000);
        container.setPadding(new Insets(40));

        // ===== Left side =====
        VBox left = new VBox(0);
        left.setMaxWidth(460);
        left.setAlignment(Pos.CENTER_LEFT);

        // Brand
        HBox brand = new HBox(14);
        brand.setAlignment(Pos.CENTER_LEFT);
        Label logoIcon = new Label("🏋");
        logoIcon.setStyle("-fx-font-size: 30; -fx-background-color: linear-gradient(to bottom right, #6c5ce7, #00cec9); " +
                "-fx-background-radius: 18; -fx-padding: 12 16; -fx-text-fill: white;");
        Label brandName = new Label("TwoT Fitness");
        brandName.getStyleClass().add("logo-title");
        brandName.setStyle("-fx-font-size: 30; -fx-font-weight: 900; -fx-text-fill: #a29bfe;");
        brand.getChildren().addAll(logoIcon, brandName);

        // Badge nhỏ phía trên tiêu đề
        Label badge = new Label("💪  NỀN TẢNG QUẢN LÝ GYM #1");
        badge.setStyle("-fx-background-color: rgba(108,92,231,0.15); -fx-text-fill: #a29bfe; " +
                "-fx-font-size: 12; -fx-font-weight: 800; -fx-padding: 7 16; -fx-background-radius: 20; " +
                "-fx-border-color: rgba(108,92,231,0.3); -fx-border-radius: 20;");

        Label heroTitle = new Label("Quản lý phòng gym\nthông minh & hiện đại");
        heroTitle.setStyle("-fx-font-size: 36; -fx-font-weight: 900; -fx-text-fill: #ffffff; -fx-line-spacing: 6;");
        heroTitle.setWrapText(true);

        Label heroDesc = new Label("Hệ thống quản lý toàn diện giúp bạn kiểm soát hội viên, doanh thu và thiết bị một cách dễ dàng.");
        heroDesc.setStyle("-fx-font-size: 15; -fx-text-fill: #9a9ab0; -fx-line-spacing: 5;");
        heroDesc.setWrapText(true);
        heroDesc.setMaxWidth(440);

        // Hàng thẻ thống kê (hình ảnh minh hoạ gym)
        HBox statRow = new HBox(14);
        statRow.setAlignment(Pos.CENTER_LEFT);
        statRow.getChildren().addAll(
                miniStat("👥", "500+", "Hội viên"),
                miniStat("🏋", "50+", "Thiết bị"),
                miniStat("⭐", "4.9", "Đánh giá")
        );

        // Danh sách tính năng (mỗi dòng 1 thẻ có icon)
        VBox featureList = new VBox(12);
        String[][] feats = {
                {"👤", "Quản lý hội viên", "Theo dõi gói tập, hạn sử dụng"},
                {"💰", "Theo dõi doanh thu", "Báo cáo biểu đồ trực quan"},
                {"📅", "Điểm danh tự động", "Check-in nhanh bằng SĐT"},
                {"📊", "Báo cáo thống kê", "Phân tích hoạt động phòng gym"},
        };
        for (String[] f : feats) {
            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            Label fIcon = new Label(f[0]);
            fIcon.setStyle("-fx-font-size: 18; -fx-background-color: rgba(108,92,231,0.15); " +
                    "-fx-background-radius: 12; -fx-min-width: 44; -fx-min-height: 44; " +
                    "-fx-max-width: 44; -fx-max-height: 44; -fx-alignment: center;");
            VBox txt = new VBox(1);
            Label ft = new Label(f[1]);
            ft.setStyle("-fx-font-size: 15; -fx-font-weight: 700; -fx-text-fill: #f0f0f5;");
            Label fd = new Label(f[2]);
            fd.setStyle("-fx-font-size: 12.5; -fx-text-fill: #8888a0;");
            txt.getChildren().addAll(ft, fd);
            row.getChildren().addAll(fIcon, txt);
            featureList.getChildren().add(row);
        }

        left.getChildren().addAll(brand, badge, heroTitle, heroDesc, statRow, featureList);
        VBox.setMargin(badge, new Insets(28, 0, 16, 0));
        VBox.setMargin(heroDesc, new Insets(14, 0, 24, 0));
        VBox.setMargin(statRow, new Insets(0, 0, 28, 0));

        // Hiệu ứng xuất hiện lần lượt cho phần bên trái
        Animations.staggerIn(java.util.List.of(brand, badge, heroTitle, heroDesc, statRow, featureList), 100, 110);
        // Logo tạ nhịp đập nhẹ
        Animations.pulse(logoIcon);

        // ===== Right side (Auth card) =====
        VBox card = new VBox(0);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(420); card.setPrefWidth(420);

        // Header
        VBox cardHeader = new VBox(6);
        cardHeader.setPadding(new Insets(32, 32, 20, 32));
        Label cardTitle = new Label("Đăng nhập");
        cardTitle.getStyleClass().add("auth-card-header-title");
        Label cardSub = new Label("Chào mừng bạn quay lại! 👋");
        cardSub.getStyleClass().add("auth-card-header-sub");
        cardHeader.getChildren().addAll(cardTitle, cardSub);

        // Form
        VBox form = new VBox(16);
        form.setPadding(new Insets(8, 32, 28, 32));

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-background-color: rgba(255,107,107,0.2); -fx-text-fill: #ff6b6b; " +
                "-fx-padding: 12 16; -fx-background-radius: 12; -fx-font-size: 13; -fx-font-weight: 600;");
        errorLabel.setVisible(false); errorLabel.setManaged(false);

        VBox emailField = createField("Email hoặc SĐT");
        TextField emailInput = (TextField) emailField.getChildren().get(1);
        emailInput.setPromptText("email@example.com hoặc 0901234567");

        VBox pwField = createField("Mật khẩu");
        PasswordField pwInput = new PasswordField();
        pwInput.setPromptText("Nhập mật khẩu");
        pwInput.getStyleClass().add("auth-input");
        pwField.getChildren().set(1, pwInput);

        // Hiệu ứng focus phát sáng
        Animations.addInputFocus(emailInput, "#6c5ce7");
        Animations.addInputFocus(pwInput, "#6c5ce7");

        HBox options = new HBox();
        options.setAlignment(Pos.CENTER_LEFT);
        CheckBox remember = new CheckBox("Ghi nhớ đăng nhập");
        remember.setSelected(true);
        remember.setStyle("-fx-text-fill: #8888a0; -fx-font-size: 12;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Hyperlink forgot = new Hyperlink("Quên mật khẩu?");
        forgot.setStyle("-fx-text-fill: #a29bfe; -fx-font-size: 12; -fx-border-color: transparent;");
        options.getChildren().addAll(remember, spacer, forgot);

        Button submitBtn = new Button("Đăng nhập  →");
        submitBtn.getStyleClass().add("auth-submit");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        Animations.addPressBounce(submitBtn);

        // Demo info
        VBox demoBox = new VBox(4);
        demoBox.getStyleClass().add("auth-demo-box");
        demoBox.setAlignment(Pos.CENTER);
        Label demoText = new Label("🔑 Tài khoản demo: admin@twotfitness.vn / admin123");
        demoText.setStyle("-fx-font-size: 12; -fx-text-fill: #8888a0;");
        demoBox.getChildren().add(demoText);

        form.getChildren().addAll(errorLabel, emailField, pwField, options, submitBtn, demoBox);

        // Footer
        HBox footer = new HBox(4);
        footer.getStyleClass().add("auth-footer");
        footer.setAlignment(Pos.CENTER);
        Label footerText = new Label("Chưa có tài khoản?");
        footerText.setStyle("-fx-text-fill: #8888a0; -fx-font-size: 13;");
        Button switchBtn = new Button("Đăng ký tại đây");
        switchBtn.getStyleClass().add("auth-footer-link");
        switchBtn.setStyle("-fx-text-fill: #a29bfe; -fx-font-weight: 700; -fx-font-size: 13; " +
                "-fx-background-color: transparent; -fx-cursor: hand;");
        footer.getChildren().addAll(footerText, switchBtn);

        card.getChildren().addAll(cardHeader, form, footer);

        // ===== Login action =====
        submitBtn.setOnAction(e -> {
            String email = emailInput.getText().trim();
            String pw = pwInput.getText().trim();
            if (email.isEmpty() || pw.isEmpty()) {
                showError(errorLabel, "Vui lòng điền đầy đủ thông tin!");
                return;
            }
            try {
                String[] u = userDAO.loginAndGetUser(email, pw);
                if (u != null) {
                    com.gympro.store.Session.login(
                            Integer.parseInt(u[0]), u[1], u[2]);
                    onLoginSuccess.run();
                } else {
                    showError(errorLabel, "Email/SĐT hoặc mật khẩu không đúng!");
                }
            } catch (RuntimeException ex) {
                showError(errorLabel, "Lỗi kết nối CSDL: " + ex.getMessage());
            }
        });

        pwInput.setOnAction(e -> submitBtn.fire());

        // ===== Mở form đăng ký tài khoản mới =====
        switchBtn.setOnAction(e -> showRegisterDialog());

        container.getChildren().addAll(left, card);
        HBox.setHgrow(left, Priority.ALWAYS);

        // ===== Nền động: các vòng tròn gradient trôi nổi =====
        javafx.scene.layout.Pane bgLayer = buildAnimatedBackground();
        bgLayer.setMouseTransparent(true);
        getChildren().addAll(bgLayer, container);
    }

    /** Tạo nền động với các quả cầu gradient trôi nổi nhẹ nhàng. */
    private javafx.scene.layout.Pane buildAnimatedBackground() {
        javafx.scene.layout.Pane pane = new javafx.scene.layout.Pane();

        String[] colors = {"#6c5ce7", "#00cec9", "#a29bfe", "#0984e3"};
        double[][] config = {
                {140, 120, 100, 8},   // radius, x, y, durationSec
                {200, 800, 400, 11},
                {110, 500, 650, 9},
                {170, 1050, 100, 13},
        };
        for (int i = 0; i < config.length; i++) {
            javafx.scene.shape.Circle c = new javafx.scene.shape.Circle(config[i][0]);
            javafx.scene.paint.Color col = javafx.scene.paint.Color.web(colors[i]);
            c.setFill(javafx.scene.paint.Color.color(col.getRed(), col.getGreen(), col.getBlue(), 0.10));
            c.setLayoutX(config[i][1]);
            c.setLayoutY(config[i][2]);
            javafx.scene.effect.GaussianBlur blur = new javafx.scene.effect.GaussianBlur(60);
            c.setEffect(blur);
            pane.getChildren().add(c);

            // Trôi nổi lên-xuống liên tục
            javafx.animation.TranslateTransition t =
                    new javafx.animation.TranslateTransition(javafx.util.Duration.seconds(config[i][3]), c);
            t.setFromY(-30); t.setToY(30);
            t.setAutoReverse(true);
            t.setCycleCount(javafx.animation.Animation.INDEFINITE);
            t.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
            t.play();

            // Đổi kích thước nhẹ (thở)
            javafx.animation.ScaleTransition s =
                    new javafx.animation.ScaleTransition(javafx.util.Duration.seconds(config[i][3] + 2), c);
            s.setFromX(0.9); s.setFromY(0.9); s.setToX(1.1); s.setToY(1.1);
            s.setAutoReverse(true);
            s.setCycleCount(javafx.animation.Animation.INDEFINITE);
            s.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
            s.play();
        }
        return pane;
    }

    /** Dialog đăng ký tài khoản mới, ghi vào bảng users qua UserDAO. */
    private void showRegisterDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Đăng ký tài khoản");
        dialog.getDialogPane().setStyle("-fx-background-color: #12121a;");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        dialog.getDialogPane().setPrefWidth(420);

        VBox content = new VBox(14);
        content.setPadding(new Insets(20, 8, 8, 8));

        Label heading = new Label("Tạo tài khoản mới");
        heading.setStyle("-fx-font-size: 20; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");

        Label err = new Label();
        err.setStyle("-fx-background-color: rgba(255,107,107,0.2); -fx-text-fill: #ff6b6b; " +
                "-fx-padding: 10 14; -fx-background-radius: 10; -fx-font-size: 13; -fx-font-weight: 600;");
        err.setVisible(false); err.setManaged(false);
        err.setWrapText(true);

        VBox nameField = createField("Họ và tên");
        TextField nameInput = (TextField) nameField.getChildren().get(1);
        nameInput.setPromptText("Nguyễn Văn A");

        VBox emailField = createField("Email (dùng để đăng nhập)");
        TextField emailInput = (TextField) emailField.getChildren().get(1);
        emailInput.setPromptText("email@example.com");

        VBox phoneField = createField("Số điện thoại");
        TextField phoneInput = (TextField) phoneField.getChildren().get(1);
        phoneInput.setPromptText("0901234567");

        VBox pwField = createField("Mật khẩu");
        PasswordField pwInput = new PasswordField();
        pwInput.setPromptText("Tối thiểu 6 ký tự");
        pwInput.getStyleClass().add("auth-input");
        pwField.getChildren().set(1, pwInput);

        // Hiệu ứng focus phát sáng cho từng ô
        Animations.addInputFocus(nameInput, "#6c5ce7");
        Animations.addInputFocus(emailInput, "#00cec9");
        Animations.addInputFocus(phoneInput, "#6c5ce7");
        Animations.addInputFocus(pwInput, "#a29bfe");

        content.getChildren().addAll(heading, err, nameField, emailField, phoneField, pwField);
        dialog.getDialogPane().setContent(content);

        // Các field xuất hiện lần lượt
        Animations.staggerIn(java.util.List.of(nameField, emailField, phoneField, pwField), 100, 80);

        ButtonType okType = new ButtonType("Đăng ký", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, cancelType);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(okType);
        okButton.setStyle("-fx-background-color: linear-gradient(to right, #6c5ce7, #a29bfe); -fx-text-fill: white; " +
                "-fx-font-weight: 700; -fx-padding: 10 24; -fx-background-radius: 10; -fx-cursor: hand;");
        Animations.styleCancelButton((Button) dialog.getDialogPane().lookupButton(cancelType));

        // Chặn đóng dialog khi dữ liệu chưa hợp lệ
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String name = nameInput.getText().trim();
            String email = emailInput.getText().trim();
            String phone = phoneInput.getText().trim();
            String pw = pwInput.getText().trim();

            if (name.isEmpty() || email.isEmpty() || pw.isEmpty()) {
                showDialogError(err, "Vui lòng điền họ tên, email và mật khẩu!");
                ev.consume();
                return;
            }
            if (pw.length() < 6) {
                showDialogError(err, "Mật khẩu phải có ít nhất 6 ký tự!");
                ev.consume();
                return;
            }
            try {
                String error = userDAO.register(name, email, phone, pw);
                if (error != null) {
                    showDialogError(err, error);
                    ev.consume();
                }
            } catch (RuntimeException ex) {
                showDialogError(err, "Lỗi CSDL: " + ex.getMessage());
                ev.consume();
            }
        });

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == okType) {
                Alert ok = new Alert(Alert.AlertType.INFORMATION);
                ok.setTitle("Thành công");
                ok.setHeaderText(null);
                ok.setContentText("Đăng ký tài khoản thành công! Bạn có thể đăng nhập ngay bây giờ.");
                ok.getDialogPane().setStyle("-fx-background-color: #12121a;");
                ok.showAndWait();
            }
        });
    }

    private void showDialogError(Label label, String msg) {
        label.setText(msg);
        label.setVisible(true);
        label.setManaged(true);
        Animations.shake(label);
    }

    private VBox createField(String labelText) {
        VBox field = new VBox(8);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 13; -fx-font-weight: 600; -fx-text-fill: #8888a0;");
        TextField input = new TextField();
        input.getStyleClass().add("auth-input");
        field.getChildren().addAll(label, input);
        return field;
    }

    /** Thẻ thống kê nhỏ minh hoạ cho phần giới thiệu. */
    private VBox miniStat(String icon, String value, String label) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(14, 18, 14, 16));
        box.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 14; " +
                "-fx-border-color: rgba(255,255,255,0.08); -fx-border-radius: 14;");
        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size: 18;");
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 20; -fx-font-weight: 900; -fx-text-fill: #a29bfe;");
        Label lab = new Label(label);
        lab.setStyle("-fx-font-size: 11.5; -fx-text-fill: #8888a0;");
        box.getChildren().addAll(ic, val, lab);
        // Hover nâng nhẹ
        Animations.addHoverLift(box, "#6c5ce7");
        return box;
    }

    private void showError(Label errorLabel, String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
