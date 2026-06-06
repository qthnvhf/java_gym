package com.gympro.ui.components;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Bộ tiện ích animation dùng chung cho toàn ứng dụng TwoT Fitness.
 * Cung cấp các hiệu ứng hiện đại: fade-in, slide-up, stagger, hover scale, pulse...
 */
public final class Animations {
    private Animations() {}

    /** Hiện dần + trượt lên từ dưới. */
    public static void fadeSlideIn(Node node, double delayMs) {
        node.setOpacity(0);
        node.setTranslateY(24);

        FadeTransition fade = new FadeTransition(Duration.millis(450), node);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(450), node);
        slide.setFromY(24);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.SPLINE(0.25, 0.1, 0.25, 1));

        ParallelTransition pt = new ParallelTransition(fade, slide);
        pt.setDelay(Duration.millis(delayMs));
        pt.play();
    }

    /** Áp hiệu ứng stagger (lần lượt) cho danh sách node con. */
    public static void staggerIn(Iterable<Node> nodes, double startDelayMs, double stepMs) {
        double delay = startDelayMs;
        for (Node n : nodes) {
            fadeSlideIn(n, delay);
            delay += stepMs;
        }
    }

    /** Hiện dần đơn giản. */
    public static void fadeIn(Node node, double durationMs, double delayMs) {
        node.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setDelay(Duration.millis(delayMs));
        fade.play();
    }

    /** Phóng to nhẹ + đổ bóng khi hover (dùng cho card). */
    public static void addHoverLift(Node node, String glowColor) {
        Color glow = Color.web(glowColor);
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.color(glow.getRed(), glow.getGreen(), glow.getBlue(), 0.0));
        shadow.setRadius(0);
        shadow.setSpread(0.05);
        node.setEffect(shadow);

        ScaleTransition grow = new ScaleTransition(Duration.millis(200), node);
        grow.setToX(1.04); grow.setToY(1.04);

        ScaleTransition shrink = new ScaleTransition(Duration.millis(200), node);
        shrink.setToX(1.0); shrink.setToY(1.0);

        Timeline glowIn = new Timeline(new KeyFrame(Duration.millis(200),
                new KeyValue(shadow.colorProperty(), Color.color(glow.getRed(), glow.getGreen(), glow.getBlue(), 0.55)),
                new KeyValue(shadow.radiusProperty(), 28)));
        Timeline glowOut = new Timeline(new KeyFrame(Duration.millis(200),
                new KeyValue(shadow.colorProperty(), Color.color(glow.getRed(), glow.getGreen(), glow.getBlue(), 0.0)),
                new KeyValue(shadow.radiusProperty(), 0)));

        node.setOnMouseEntered(e -> { grow.playFromStart(); glowIn.playFromStart(); });
        node.setOnMouseExited(e -> { shrink.playFromStart(); glowOut.playFromStart(); });
    }

    /** Hiệu ứng nhấn (scale nhỏ lại rồi bật về) khi click. */
    public static void addPressBounce(Node node) {
        node.setOnMousePressed(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(90), node);
            st.setToX(0.95); st.setToY(0.95);
            st.play();
        });
        node.setOnMouseReleased(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(140), node);
            st.setToX(1.0); st.setToY(1.0);
            st.setInterpolator(Interpolator.EASE_OUT);
            st.play();
        });
    }

    /** Nhịp đập liên tục (dùng cho badge/biểu tượng nổi bật). */
    public static void pulse(Node node) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(900), node);
        pulse.setFromX(1.0); pulse.setFromY(1.0);
        pulse.setToX(1.08); pulse.setToY(1.08);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setInterpolator(Interpolator.EASE_BOTH);
        pulse.play();
    }

    /** Đếm số tăng dần từ 0 đến giá trị đích (cho stat card). */
    public static void countUp(javafx.scene.control.Label label, long target, String prefix, String suffix) {
        Timeline timeline = new Timeline();
        int steps = 30;
        for (int i = 0; i <= steps; i++) {
            double frac = i / (double) steps;
            // ease-out
            double eased = 1 - Math.pow(1 - frac, 3);
            long value = Math.round(target * eased);
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(18.0 * i),
                    e -> label.setText(prefix + String.format("%,d", value) + suffix)));
        }
        timeline.play();
    }

    /** Xoay vòng liên tục (cho icon loading). */
    public static RotateTransition spin(Node node) {
        RotateTransition rt = new RotateTransition(Duration.millis(1000), node);
        rt.setByAngle(360);
        rt.setCycleCount(Animation.INDEFINITE);
        rt.setInterpolator(Interpolator.LINEAR);
        rt.play();
        return rt;
    }

    /**
     * Hiệu ứng khi ô nhập được focus: viền sáng lên + phóng nhẹ + đổ bóng glow.
     * Dùng cho TextField, PasswordField, ComboBox...
     */
    public static void addInputFocus(javafx.scene.control.Control input, String accentColor) {
        Color accent = Color.web(accentColor);
        DropShadow glow = new DropShadow();
        glow.setColor(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.0));
        glow.setRadius(0);
        input.setEffect(glow);

        Timeline focusIn = new Timeline(
                new KeyFrame(Duration.millis(220),
                        new KeyValue(glow.colorProperty(),
                                Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.45)),
                        new KeyValue(glow.radiusProperty(), 18),
                        new KeyValue(input.scaleXProperty(), 1.015),
                        new KeyValue(input.scaleYProperty(), 1.015)));
        Timeline focusOut = new Timeline(
                new KeyFrame(Duration.millis(220),
                        new KeyValue(glow.colorProperty(),
                                Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.0)),
                        new KeyValue(glow.radiusProperty(), 0),
                        new KeyValue(input.scaleXProperty(), 1.0),
                        new KeyValue(input.scaleYProperty(), 1.0)));

        input.focusedProperty().addListener((obs, was, isNow) -> {
            if (isNow) focusIn.playFromStart();
            else focusOut.playFromStart();
        });
    }

    /** Lắc ngang (shake) báo lỗi nhập liệu. */
    public static void shake(Node node) {
        TranslateTransition t = new TranslateTransition(Duration.millis(60), node);
        t.setFromX(0); t.setByX(8);
        t.setCycleCount(6);
        t.setAutoReverse(true);
        t.setOnFinished(e -> node.setTranslateX(0));
        t.play();
    }

    /** Style nút "Hủy" trong Dialog cho nổi bật (viền tím, hover sáng). */
    public static void styleCancelButton(javafx.scene.control.Button btn) {
        if (btn == null) return;
        String base = "-fx-background-color: #2a2a40; -fx-text-fill: #ffffff; -fx-font-weight: 700; "
                + "-fx-padding: 9 22; -fx-background-radius: 10; -fx-border-color: #6c5ce7; "
                + "-fx-border-width: 1.5; -fx-border-radius: 10; -fx-cursor: hand;";
        String hover = base + "-fx-background-color: rgba(108,92,231,0.25);";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    /** Style nút hành động nguy hiểm (Xóa) trong Dialog. */
    public static void styleDangerButton(javafx.scene.control.Button btn) {
        if (btn == null) return;
        btn.setStyle("-fx-background-color: linear-gradient(to right, #ff6b6b, #e17055); -fx-text-fill: white; "
                + "-fx-font-weight: 700; -fx-padding: 9 22; -fx-background-radius: 10; -fx-cursor: hand;");
    }
}
