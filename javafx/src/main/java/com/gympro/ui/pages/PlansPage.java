package com.gympro.ui.pages;

import com.gympro.model.Member;
import com.gympro.model.Payment;
import com.gympro.model.Plan;
import com.gympro.store.DataStore;
import com.gympro.ui.components.PageBase;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PlansPage extends PageBase {
    private String activeTab = "individual";
    private final FlowPane cardsContainer = new FlowPane(24, 24);
    private final DataStore store = DataStore.getInstance();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public PlansPage() {
        super("Gói tập", "Chọn gói phù hợp với bạn");

        // Tab switcher
        HBox tabs = new HBox(0);
        tabs.setAlignment(Pos.CENTER);
        tabs.setMaxWidth(500);
        tabs.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 16; -fx-border-color: rgba(255,255,255,0.06); -fx-border-radius: 16; -fx-padding: 4;");

        Button indivTab = new Button("🏋  Tập cá nhân");
        Button ptTab = new Button("👨‍🏫  Tập có PT");
        for (Button b : new Button[]{indivTab, ptTab}) {
            b.setPrefWidth(240); b.setPrefHeight(44);
            b.setStyle("-fx-background-radius: 12; -fx-font-size: 14; -fx-font-weight: 700; -fx-cursor: hand;");
        }
        updateTabStyles(indivTab, ptTab);

        indivTab.setOnAction(e -> { activeTab = "individual"; updateTabStyles(indivTab, ptTab); buildCards(); });
        ptTab.setOnAction(e -> { activeTab = "pt"; updateTabStyles(indivTab, ptTab); buildCards(); });
        tabs.getChildren().addAll(indivTab, ptTab);

        HBox tabWrapper = new HBox(tabs);
        tabWrapper.setAlignment(Pos.CENTER);

        // Title
        VBox titleBox = new VBox(8);
        titleBox.setAlignment(Pos.CENTER);
        Label sectionTitle = new Label("🏋️ Gói tập cá nhân");
        sectionTitle.setStyle("-fx-font-size: 24; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        Label sectionSub = new Label("Tự do tập luyện với đầy đủ thiết bị hiện đại");
        sectionSub.setStyle("-fx-font-size: 14; -fx-text-fill: #8888a0;");
        titleBox.getChildren().addAll(sectionTitle, sectionSub);

        cardsContainer.setAlignment(Pos.CENTER);
        cardsContainer.setPrefWrapLength(900);
        buildCards();

        // Nút thêm gói (chỉ admin) - đặt góc trên bên phải
        if (!com.gympro.store.Session.isStaff()) {
            Button addPlanBtn = new Button("➕  Thêm gói tập");
            addPlanBtn.getStyleClass().add("btn-primary");
            addPlanBtn.setOnAction(e -> showPlanDialog());
            com.gympro.ui.components.Animations.addPressBounce(addPlanBtn);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox adminBar = new HBox(spacer, addPlanBtn);
            adminBar.setAlignment(Pos.CENTER_RIGHT);

            addContent(adminBar, tabWrapper, titleBox, cardsContainer);
        } else {
            addContent(tabWrapper, titleBox, cardsContainer);
        }
    }

    private void buildCards() {
        cardsContainer.getChildren().clear();
        store.getPlans().stream()
                .filter(p -> p.getCategory().equals(activeTab))
                .forEach(p -> cardsContainer.getChildren().add(createPlanCard(p)));
        // Hiệu ứng lần lượt cho các card khi đổi tab / mở trang
        com.gympro.ui.components.Animations.staggerIn(
                java.util.List.copyOf(cardsContainer.getChildren()), 60, 100);
    }

    private VBox createPlanCard(Plan plan) {
        VBox card = new VBox(8);
        card.getStyleClass().add("plan-card");
        card.setPrefWidth(280); card.setMinWidth(260);
        card.setAlignment(Pos.CENTER);

        // Color bar
        Region bar = new Region();
        bar.setPrefHeight(4);
        bar.setStyle("-fx-background-color: linear-gradient(to right, " + plan.getColor() + ", " + plan.getColor() + "88); -fx-background-radius: 16 16 0 0;");

        VBox body = new VBox(8);
        body.setPadding(new Insets(36, 28, 28, 28));
        body.setAlignment(Pos.CENTER);

        Label icon = new Label(plan.getName().substring(0, 1));
        icon.setStyle("-fx-background-color: " + plan.getColor() + "20; -fx-text-fill: " + plan.getColor() + "; " +
                "-fx-background-radius: 50; -fx-min-width: 56; -fx-min-height: 56; -fx-max-width: 56; -fx-max-height: 56; " +
                "-fx-alignment: center; -fx-font-size: 22; -fx-font-weight: 800;");

        Label name = new Label(plan.getName());
        name.setStyle("-fx-font-size: 20; -fx-font-weight: 700; -fx-text-fill: #f0f0f5;");

        Label price = new Label(String.format("%,d", plan.getPrice()));
        price.setStyle("-fx-font-size: 30; -fx-font-weight: 800; -fx-text-fill: " + plan.getColor() + ";");

        String unitText = plan.getUnit().equals("buổi") ? "/buổi" : (plan.getDuration() > 0 ? "/" + plan.getDuration() + " tháng" : "");
        Label unit = new Label("đ" + unitText);
        unit.setStyle("-fx-font-size: 13; -fx-text-fill: #55556a;");

        body.getChildren().addAll(icon, name, price, unit);

        // Features
        VBox featBox = new VBox(6);
        featBox.setPadding(new Insets(8, 28, 0, 28));
        featBox.setAlignment(Pos.CENTER_LEFT);
        for (String f : plan.getFeatures()) {
            Label feat = new Label("✓  " + f);
            feat.setStyle("-fx-font-size: 13; -fx-text-fill: #8888a0;");
            featBox.getChildren().add(feat);
        }

        Button selectBtn = new Button("Chọn gói này");
        selectBtn.getStyleClass().add("btn-primary");
        selectBtn.setStyle("-fx-background-color: linear-gradient(to right, " + plan.getColor() + ", " + plan.getColor() + "cc);");
        HBox.setHgrow(selectBtn, Priority.ALWAYS);
        selectBtn.setMaxWidth(Double.MAX_VALUE);

        // ===== Click -> Mở form đăng ký =====
        selectBtn.setOnAction(e -> showRegisterDialog(plan));

        // Hàng nút thao tác: Chọn gói + (Xóa - chỉ admin) nằm cạnh nhau
        HBox actionRow = new HBox(10);
        actionRow.setAlignment(Pos.CENTER);
        actionRow.getChildren().add(selectBtn);

        if (!com.gympro.store.Session.isStaff()) {
            Button delBtn = new Button("🗑️");
            delBtn.getStyleClass().addAll("btn-danger", "btn-sm");
            delBtn.setMinWidth(46);
            delBtn.setPrefHeight(40);
            javafx.scene.control.Tooltip.install(delBtn, new javafx.scene.control.Tooltip("Xóa gói tập"));
            delBtn.setOnAction(e -> confirmDeletePlan(plan));
            com.gympro.ui.components.Animations.addPressBounce(delBtn);
            actionRow.getChildren().add(delBtn);
        }
        VBox.setMargin(actionRow, new Insets(20, 28, 28, 28));

        card.getChildren().addAll(bar, body, featBox, actionRow);

        // Hiệu ứng hover nâng + phát sáng theo màu gói, nút nhấn nảy
        com.gympro.ui.components.Animations.addHoverLift(card, plan.getColor());
        com.gympro.ui.components.Animations.addPressBounce(selectBtn);

        // Badge "Phổ biến" nhịp đập cho gói popular
        if (plan.isPopular()) {
            Label popular = new Label("🔥 PHỔ BIẾN");
            popular.setStyle("-fx-background-color: " + plan.getColor() + "; -fx-text-fill: white; " +
                    "-fx-font-size: 11; -fx-font-weight: 800; -fx-padding: 4 12; -fx-background-radius: 20;");
            StackPane.setAlignment(popular, Pos.TOP_CENTER);
            StackPane wrapper = new StackPane(card, popular);
            StackPane.setMargin(popular, new Insets(-12, 0, 0, 0));
            com.gympro.ui.components.Animations.pulse(popular);
            return wrapHack(wrapper, card);
        }
        return card;
    }

    /** Trả về StackPane chứa card + badge nhưng vẫn giữ kiểu trả về VBox cho FlowPane. */
    private VBox wrapHack(StackPane wrapper, VBox card) {
        VBox holder = new VBox(wrapper);
        holder.setAlignment(Pos.CENTER);
        return holder;
    }

    /**
     * Hiển thị dialog đăng ký hội viên mới cho gói tập đã chọn.
     * Sau khi đăng ký, dữ liệu được thêm vào Members, Payments.
     */
    private void showRegisterDialog(Plan plan) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Đăng ký gói " + plan.getName());
        dialog.getDialogPane().setStyle("-fx-background-color: #12121a; -fx-pref-width: 520;");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        dialog.getDialogPane().setPrefWidth(520);

        VBox content = new VBox(20);
        content.setPadding(new Insets(24));

        // ===== Header =====
        VBox header = new VBox(8);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 12, 0));
        header.setStyle("-fx-border-color: transparent transparent rgba(255,255,255,0.06) transparent; -fx-border-width: 0 0 1 0;");

        Label titleIcon = new Label("📋");
        titleIcon.setStyle("-fx-font-size: 32;");
        Label titleLabel = new Label("Đăng ký gói " + plan.getName());
        titleLabel.setStyle("-fx-font-size: 20; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");

        // Plan summary
        HBox planInfo = new HBox(16);
        planInfo.setAlignment(Pos.CENTER);
        planInfo.setStyle("-fx-background-color: " + plan.getColor() + "12; -fx-background-radius: 12; -fx-padding: 12 20; -fx-border-color: " + plan.getColor() + "30; -fx-border-radius: 12;");
        Label planName = new Label("🏷 " + plan.getName());
        planName.setStyle("-fx-font-size: 14; -fx-font-weight: 700; -fx-text-fill: " + plan.getColor() + ";");
        Label planPrice = new Label("💰 " + String.format("%,d", plan.getPrice()) + "đ");
        planPrice.setStyle("-fx-font-size: 14; -fx-font-weight: 700; -fx-text-fill: #00cec9;");
        String durText = plan.getDuration() > 0 ? "⏱ " + plan.getDuration() + " tháng" : "⏱ 1 buổi";
        Label planDur = new Label(durText);
        planDur.setStyle("-fx-font-size: 14; -fx-text-fill: #8888a0;");
        planInfo.getChildren().addAll(planName, planPrice, planDur);

        header.getChildren().addAll(titleIcon, titleLabel, planInfo);

        // ===== Form fields (label nổi trên input, bố cục dọc hiện đại) =====
        VBox form = new VBox(14);

        TextField nameField = createInput("Nhập họ tên đầy đủ");
        TextField emailField = createInput("email@example.com");
        TextField phoneField = createInput("0901234567");

        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Nam", "Nữ");
        genderBox.setValue("Nam");
        genderBox.getStyleClass().add("form-select");
        genderBox.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> paymentMethod = new ComboBox<>();
        paymentMethod.getItems().addAll("Tiền mặt", "Chuyển khoản", "Thẻ");
        paymentMethod.setValue("Tiền mặt");
        paymentMethod.getStyleClass().add("form-select");
        paymentMethod.setMaxWidth(Double.MAX_VALUE);

        // Expiry date info
        LocalDate startDate = LocalDate.now();
        LocalDate expiryDate = plan.getDuration() > 0 ? startDate.plusMonths(plan.getDuration()) : startDate;

        VBox dateInfo = new VBox(4);
        dateInfo.setStyle("-fx-background-color: rgba(0,206,201,0.08); -fx-background-radius: 12; -fx-padding: 12 16; -fx-border-color: rgba(0,206,201,0.15); -fx-border-radius: 12;");
        Label dateTitle = new Label("📅 Thời hạn gói tập");
        dateTitle.setStyle("-fx-font-size: 13; -fx-font-weight: 700; -fx-text-fill: #00cec9;");
        Label dateRange = new Label("Từ " + startDate.format(FMT) + "  →  " + expiryDate.format(FMT));
        dateRange.setStyle("-fx-font-size: 13; -fx-text-fill: #8888a0;");
        dateInfo.getChildren().addAll(dateTitle, dateRange);

        // Error label
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-background-color: rgba(255,107,107,0.15); -fx-text-fill: #ff6b6b; " +
                "-fx-padding: 10 16; -fx-background-radius: 10; -fx-font-size: 13; -fx-font-weight: 600;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Hàng 2 cột cho Giới tính + Thanh toán
        HBox row2 = new HBox(16);
        VBox genderGroup = fieldGroup("Giới tính", false, genderBox);
        VBox payGroup = fieldGroup("Thanh toán", false, paymentMethod);
        HBox.setHgrow(genderGroup, Priority.ALWAYS);
        HBox.setHgrow(payGroup, Priority.ALWAYS);
        row2.getChildren().addAll(genderGroup, payGroup);

        form.getChildren().addAll(
                fieldGroup("Họ tên", true, nameField),
                fieldGroup("Email", false, emailField),
                fieldGroup("Số điện thoại", true, phoneField),
                row2
        );

        // Hiệu ứng focus phát sáng cho các ô nhập
        com.gympro.ui.components.Animations.addInputFocus(nameField, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(emailField, "#00cec9");
        com.gympro.ui.components.Animations.addInputFocus(phoneField, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(genderBox, "#a29bfe");
        com.gympro.ui.components.Animations.addInputFocus(paymentMethod, "#a29bfe");

        // Total
        HBox totalBox = new HBox();
        totalBox.setAlignment(Pos.CENTER);
        totalBox.setStyle("-fx-background-color: rgba(108,92,231,0.1); -fx-background-radius: 12; -fx-padding: 16 24; -fx-border-color: rgba(108,92,231,0.2); -fx-border-radius: 12;");
        Label totalLabel = new Label("💳 Tổng thanh toán:  ");
        totalLabel.setStyle("-fx-font-size: 15; -fx-text-fill: #8888a0;");
        Label totalAmount = new Label(String.format("%,dđ", plan.getPrice()));
        totalAmount.setStyle("-fx-font-size: 22; -fx-font-weight: 800; -fx-text-fill: #a29bfe;");
        totalBox.getChildren().addAll(totalLabel, totalAmount);

        // ===== QR Banking Section =====
        VBox qrSection = new VBox(12);
        qrSection.setAlignment(Pos.CENTER);
        qrSection.setStyle("-fx-background-color: rgba(0,206,201,0.06); -fx-background-radius: 16; " +
                "-fx-padding: 20; -fx-border-color: rgba(0,206,201,0.15); -fx-border-radius: 16;");
        qrSection.setVisible(false);
        qrSection.setManaged(false);

        Label qrTitle = new Label("🏦 Quét mã QR để chuyển khoản");
        qrTitle.setStyle("-fx-font-size: 15; -fx-font-weight: 700; -fx-text-fill: #00cec9;");

        // QR Image
        ImageView qrImage = new ImageView();
        try {
            Image qrImg = new Image(getClass().getResourceAsStream("/images/qr_banking.png"));
            qrImage.setImage(qrImg);
            qrImage.setFitWidth(240);
            qrImage.setPreserveRatio(true);
            qrImage.setSmooth(true);
            qrImage.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 16, 0, 0, 4);");
        } catch (Exception ex) {
            // fallback if image not found
        }

        // Bank info
        VBox bankInfo = new VBox(4);
        bankInfo.setAlignment(Pos.CENTER);
        bankInfo.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10; -fx-padding: 12 20;");
        Label bankName = new Label("LE QUANG THANH");
        bankName.setStyle("-fx-font-size: 14; -fx-font-weight: 700; -fx-text-fill: #f0f0f5;");
        Label bankAccount = new Label("STK: 6661705207");
        bankAccount.setStyle("-fx-font-size: 14; -fx-font-weight: 600; -fx-text-fill: #a29bfe;");
        Label bankAmount = new Label("Số tiền: " + String.format("%,d", plan.getPrice()) + "đ");
        bankAmount.setStyle("-fx-font-size: 14; -fx-font-weight: 700; -fx-text-fill: #00cec9;");
        Label bankNote = new Label("Nội dung: TWOT " + plan.getName().toUpperCase().replace(" ", ""));
        bankNote.setStyle("-fx-font-size: 13; -fx-text-fill: #8888a0;");
        bankInfo.getChildren().addAll(bankName, bankAccount, bankAmount, bankNote);

        Label qrHint = new Label("⚠ Vui lòng chuyển khoản đúng nội dung để xác nhận tự động");
        qrHint.setStyle("-fx-font-size: 11; -fx-text-fill: #55556a; -fx-font-style: italic;");
        qrHint.setWrapText(true);

        qrSection.getChildren().addAll(qrTitle, qrImage, bankInfo, qrHint);

        // Show/hide QR when payment method changes
        paymentMethod.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean showQR = "Chuyển khoản".equals(newVal);
            qrSection.setVisible(showQR);
            qrSection.setManaged(showQR);
        });

        content.getChildren().addAll(header, errorLabel, form, dateInfo, totalBox, qrSection);

        // Wrap in ScrollPane for scrollability
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setPrefHeight(600);
        scrollPane.setMaxHeight(650);

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().setPrefHeight(700);
        dialog.setResizable(true);

        // Hiệu ứng các field xuất hiện lần lượt khi mở dialog
        com.gympro.ui.components.Animations.staggerIn(
                java.util.List.copyOf(form.getChildren()), 120, 80);

        // Custom buttons
        ButtonType registerBtn = new ButtonType("✅ Xác nhận đăng ký", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(registerBtn, cancelBtn);

        // Style the register button
        Button okButton = (Button) dialog.getDialogPane().lookupButton(registerBtn);
        okButton.setStyle("-fx-background-color: linear-gradient(to right, #6c5ce7, #a29bfe); -fx-text-fill: white; " +
                "-fx-font-size: 14; -fx-font-weight: 700; -fx-padding: 12 28; -fx-background-radius: 12; -fx-cursor: hand;");
        com.gympro.ui.components.Animations.addPressBounce(okButton);
        com.gympro.ui.components.Animations.styleCancelButton((Button) dialog.getDialogPane().lookupButton(cancelBtn));

        dialog.showAndWait().ifPresent(bt -> {
            if (bt.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                String memberName = nameField.getText().trim();
                String memberPhone = phoneField.getText().trim();
                String memberEmail = emailField.getText().trim();

                // Validate
                if (memberName.isEmpty() || memberPhone.isEmpty()) {
                    Alert warn = new Alert(Alert.AlertType.WARNING);
                    warn.setTitle("Thiếu thông tin");
                    warn.setHeaderText(null);
                    warn.setContentText("Vui lòng nhập đầy đủ họ tên và số điện thoại!");
                    warn.getDialogPane().setStyle("-fx-background-color: #12121a;");
                    warn.showAndWait();
                    showRegisterDialog(plan);
                    return;
                }

                // Check duplicate phone
                boolean phoneDuplicate = store.getMembers().stream()
                        .anyMatch(m -> m.getPhone().equals(memberPhone));
                if (phoneDuplicate) {
                    showDuplicateAlert(memberPhone, plan);
                    return;
                }

                // Create member
                int newId = store.getNextId();
                String[] colors = {"#6c5ce7", "#00cec9", "#e17055", "#ffa502", "#0984e3", "#a29bfe", "#ff6b6b", "#00b894"};
                String avatarColor = colors[newId % colors.length];

                Member newMember = new Member(
                        newId, memberName, memberEmail, memberPhone,
                        plan.getName(), "active",
                        startDate.format(FMT), expiryDate.format(FMT), avatarColor
                );
                store.addMember(newMember);

                // Ghi lịch sử đăng ký gói (bảng trung gian memberships) + thanh toán
                String endDateStr = plan.getDuration() > 0 ? expiryDate.format(FMT) : "";
                store.registerMembership(
                        memberPhone, memberName, plan.getName(),
                        startDate.format(FMT), endDateStr,
                        plan.getPrice(), paymentMethod.getValue(),
                        "Đăng ký gói " + plan.getName()
                );

                System.out.println("[TwoT Fitness] Đã đăng ký: " + memberName + " - Gói: " + plan.getName());
                System.out.println("[TwoT Fitness] Tổng hội viên: " + store.getMembers().size());
                System.out.println("[TwoT Fitness] Tổng lượt đăng ký gói: " + store.getMemberships().size());

                // Show success
                showSuccessAlert(memberName, plan);
            }
        });
    }

    private void showSuccessAlert(String memberName, Plan plan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Đăng ký thành công!");
        alert.setHeaderText(null);
        alert.getDialogPane().setStyle("-fx-background-color: #12121a;");

        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));

        Label icon = new Label("🎉");
        icon.setStyle("-fx-font-size: 48;");
        Label title = new Label("Đăng ký thành công!");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: 800; -fx-text-fill: #00cec9;");
        Label detail = new Label(memberName + " đã đăng ký gói " + plan.getName() + " thành công!\n" +
                "Số tiền: " + String.format("%,d", plan.getPrice()) + "đ");
        detail.setStyle("-fx-font-size: 14; -fx-text-fill: #8888a0; -fx-text-alignment: center;");
        detail.setWrapText(true);

        Label hint = new Label("💡 Dữ liệu đã được cập nhật vào Hội viên & Thanh toán");
        hint.setStyle("-fx-font-size: 12; -fx-text-fill: #55556a; -fx-background-color: rgba(108,92,231,0.1); " +
                "-fx-background-radius: 8; -fx-padding: 8 14;");

        box.getChildren().addAll(icon, title, detail, hint);
        alert.getDialogPane().setContent(box);
        alert.showAndWait();
    }

    private void showDuplicateAlert(String phone, Plan plan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("SĐT đã tồn tại");
        alert.setHeaderText(null);
        alert.setContentText("Số điện thoại " + phone + " đã được đăng ký.\nVui lòng dùng SĐT khác hoặc gia hạn ở trang Hội viên.");
        alert.getDialogPane().setStyle("-fx-background-color: #12121a;");
        alert.showAndWait();
    }

    private void showError(Label errorLabel, String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private TextField createInput(String prompt) {
        TextField tf = new TextField();
        tf.getStyleClass().add("form-input");
        tf.setPromptText(prompt);
        return tf;
    }

    /** Dialog thêm gói tập mới (chỉ admin). */
    private void showPlanDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Thêm gói tập mới");
        dialog.getDialogPane().setStyle("-fx-background-color: #12121a;");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        dialog.getDialogPane().setPrefWidth(460);

        VBox content = new VBox(16);
        content.setPadding(new Insets(24));

        VBox headerBox = new VBox(4);
        headerBox.setAlignment(Pos.CENTER);
        Label hIcon = new Label("📦");
        hIcon.setStyle("-fx-font-size: 30;");
        Label hTitle = new Label("Thêm gói tập mới");
        hTitle.setStyle("-fx-font-size: 19; -fx-font-weight: 800; -fx-text-fill: #f0f0f5;");
        headerBox.getChildren().addAll(hIcon, hTitle);

        TextField nameF = createInput("VD: 12 Tháng");
        TextField priceF = createInput("VD: 2000000");
        TextField durationF = createInput("Số tháng (0 nếu theo buổi)");
        ComboBox<String> categoryF = new ComboBox<>();
        categoryF.getItems().addAll("individual", "pt");
        categoryF.setValue("individual");
        categoryF.getStyleClass().add("form-select");
        categoryF.setMaxWidth(Double.MAX_VALUE);
        TextField unitF = createInput("VD: tháng / buổi");
        unitF.setText("tháng");
        ComboBox<String> colorF = new ComboBox<>();
        colorF.getItems().addAll("#6c5ce7", "#00cec9", "#ffa502", "#ff6b6b", "#0984e3", "#a29bfe", "#e17055", "#00b894");
        colorF.setValue("#6c5ce7");
        colorF.getStyleClass().add("form-select");
        colorF.setMaxWidth(Double.MAX_VALUE);
        CheckBox popularF = new CheckBox("Đánh dấu gói phổ biến");
        popularF.setStyle("-fx-text-fill: #c8c8d8;");
        TextArea featuresF = new TextArea();
        featuresF.getStyleClass().add("form-input");
        featuresF.setPromptText("Mỗi tiện ích 1 dòng\nVD:\nPhòng tập chính\nTủ khóa cá nhân");
        featuresF.setPrefRowCount(4);
        featuresF.setWrapText(true);

        com.gympro.ui.components.Animations.addInputFocus(nameF, "#6c5ce7");
        com.gympro.ui.components.Animations.addInputFocus(priceF, "#00cec9");
        com.gympro.ui.components.Animations.addInputFocus(durationF, "#ffa502");

        HBox row1 = new HBox(12);
        VBox g1 = fieldGroupP("Số tháng", false, durationF);
        VBox g2 = fieldGroupP("Phân loại", false, categoryF);
        HBox.setHgrow(g1, Priority.ALWAYS); HBox.setHgrow(g2, Priority.ALWAYS);
        row1.getChildren().addAll(g1, g2);

        HBox row2 = new HBox(12);
        VBox g3 = fieldGroupP("Đơn vị", false, unitF);
        VBox g4 = fieldGroupP("Màu sắc", false, colorF);
        HBox.setHgrow(g3, Priority.ALWAYS); HBox.setHgrow(g4, Priority.ALWAYS);
        row2.getChildren().addAll(g3, g4);

        VBox form = new VBox(14);
        form.getChildren().addAll(
                fieldGroupP("Tên gói", true, nameF),
                fieldGroupP("Giá (đ)", true, priceF),
                row1, row2,
                fieldGroupP("Tiện ích", false, featuresF),
                popularF
        );

        content.getChildren().addAll(headerBox, form);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("✅ Thêm gói");
        okBtn.setStyle("-fx-background-color: linear-gradient(to right, #6c5ce7, #a29bfe); -fx-text-fill: white; " +
                "-fx-font-weight: 700; -fx-padding: 10 24; -fx-background-radius: 10; -fx-cursor: hand;");
        com.gympro.ui.components.Animations.styleCancelButton((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL));

        // Chặn đóng dialog nếu dữ liệu chưa hợp lệ
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String name = nameF.getText().trim();
            if (name.isEmpty()) { planAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng nhập tên gói."); ev.consume(); return; }
            try { Long.parseLong(priceF.getText().replaceAll("[^0-9]", "")); }
            catch (NumberFormatException ex) { planAlert(Alert.AlertType.WARNING, "Giá không hợp lệ", "Vui lòng nhập giá là số."); ev.consume(); }
        });

        dialog.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.OK) return;
            try {
                long price = Long.parseLong(priceF.getText().replaceAll("[^0-9]", ""));
                int duration = 0;
                try { duration = Integer.parseInt(durationF.getText().replaceAll("[^0-9]", "")); } catch (NumberFormatException ignored) {}
                java.util.List<String> feats = new java.util.ArrayList<>();
                for (String line : featuresF.getText().split("\\r?\\n")) {
                    if (!line.isBlank()) feats.add(line.trim());
                }
                Plan p = new Plan(0, nameF.getText().trim(), price, duration,
                        colorF.getValue(), categoryF.getValue(),
                        unitF.getText().isBlank() ? "tháng" : unitF.getText().trim(),
                        popularF.isSelected(), feats);
                store.addPlan(p);
                buildCardsRefresh();
                planAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm gói \"" + p.getName() + "\".");
            } catch (RuntimeException ex) {
                planAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể thêm gói: " + ex.getMessage());
            }
        });
    }

    /** Xác nhận xóa gói tập. */
    private void confirmDeletePlan(Plan plan) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa gói");
        confirm.setHeaderText(null);
        confirm.setContentText("Xóa gói \"" + plan.getName() + "\"?\n"
                + "Nếu gói đang được hội viên sử dụng, gói sẽ được ẩn thay vì xóa hẳn "
                + "để giữ toàn vẹn dữ liệu lịch sử.");
        confirm.getDialogPane().setStyle("-fx-background-color: #12121a;");
        confirm.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        confirm.getDialogPane().lookupAll(".label").forEach(n -> n.setStyle("-fx-text-fill: #f0f0f5;"));
        ButtonType yes = new ButtonType("🗑️ Xóa", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(yes, no);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt != yes) return;
            try {
                boolean hard = store.deletePlan(plan.getId());
                buildCardsRefresh();
                planAlert(Alert.AlertType.INFORMATION, "Hoàn tất",
                        hard ? "Đã xóa gói \"" + plan.getName() + "\"."
                             : "Gói \"" + plan.getName() + "\" đang được sử dụng nên đã được ẩn khỏi danh sách.");
            } catch (RuntimeException ex) {
                planAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể xóa gói: " + ex.getMessage());
            }
        });
    }

    private void buildCardsRefresh() {
        cardsContainer.getChildren().clear();
        store.getPlans().stream()
                .filter(p -> p.getCategory().equals(activeTab))
                .forEach(p -> cardsContainer.getChildren().add(createPlanCard(p)));
    }

    private VBox fieldGroupP(String labelText, boolean required, javafx.scene.Node control) {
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

    private void planAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.getDialogPane().setStyle("-fx-background-color: #12121a;");
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/gympro.css").toExternalForm());
        alert.getDialogPane().lookupAll(".label").forEach(n -> n.setStyle("-fx-text-fill: #f0f0f5;"));
        alert.showAndWait();
    }

    /** Nhóm 1 field: label nổi phía trên + control bên dưới. */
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
        if (control instanceof Region r) r.setStyle(r.getStyle());
        group.getChildren().addAll(labelFlow, control);
        return group;
    }

    private Label styledLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("form-label");
        return l;
    }

    private void updateTabStyles(Button indiv, Button pt) {
        if ("individual".equals(activeTab)) {
            indiv.setStyle(indiv.getStyle() + "-fx-background-color: linear-gradient(to right, #6c5ce7, #a29bfe); -fx-text-fill: white;");
            pt.setStyle(pt.getStyle() + "-fx-background-color: transparent; -fx-text-fill: #8888a0;");
        } else {
            pt.setStyle(pt.getStyle() + "-fx-background-color: linear-gradient(to right, #e17055, #ff6b6b); -fx-text-fill: white;");
            indiv.setStyle(indiv.getStyle() + "-fx-background-color: transparent; -fx-text-fill: #8888a0;");
        }
    }
}
