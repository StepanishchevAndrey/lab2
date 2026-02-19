package com.lab2;

import javafx.beans.property.*;
import javafx.scene.paint.Color;

public class GameModel {
    // привязка к view
    private final DoubleProperty ballX = new SimpleDoubleProperty(200);
    private final DoubleProperty ballY = new SimpleDoubleProperty(200);
    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final BooleanProperty gameActive = new SimpleBooleanProperty(true);
    private final ObjectProperty<Color> ballColor = new SimpleObjectProperty<>(Color.RED);
    private final DoubleProperty speed = new SimpleDoubleProperty(2.0);
    private final IntegerProperty timeLeft = new SimpleIntegerProperty(60);
    private final BooleanProperty gameOver = new SimpleBooleanProperty(false);
    private final StringProperty statusText = new SimpleStringProperty("ИГРА АКТИВНА");
    private final ObjectProperty<Color> statusColor = new SimpleObjectProperty<>(Color.GREEN);

    //движение
    private double dx = 2.0;
    private double dy = 2.0;
    private final double radius = 30;
    private final double hitRadius = 45;

    private double fieldWidth = 400;
    private double fieldHeight = 400;

    private long lastTimerUpdate = 0;

    // 2клик
    private long lastClickTime = 0;
    private static final long DOUBLE_CLICK_TIME = 350;

    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }
    public IntegerProperty scoreProperty() { return score; }
    public BooleanProperty gameActiveProperty() { return gameActive; }
    public ObjectProperty<Color> ballColorProperty() { return ballColor; }
    public DoubleProperty speedProperty() { return speed; }
    public IntegerProperty timeLeftProperty() { return timeLeft; }
    public BooleanProperty gameOverProperty() { return gameOver; }
    public StringProperty statusTextProperty() { return statusText; }
    public ObjectProperty<Color> statusColorProperty() { return statusColor; }

    public double getHitRadius() { return hitRadius; }
    public double getVisualRadius() { return radius; } // для отрисовки

    public long getLastClickTime() { return lastClickTime; }
    public void setLastClickTime(long time) { this.lastClickTime = time; }
    public static long getDoubleClickTime() { return DOUBLE_CLICK_TIME; }

    // движение шарика
    public void moveBall() {
        if (!gameActive.get() || gameOver.get()) return;

        double newX = ballX.get() + dx;
        double newY = ballY.get() + dy;

        // Отскок от стен (используем визуальный радиус)
        if (newX < radius || newX > fieldWidth - radius) {
            dx = -dx;
            newX = ballX.get() + dx;
        }
        if (newY < radius || newY > fieldHeight - radius) {
            dy = -dy;
            newY = ballY.get() + dy;
        }

        ballX.set(newX);
        ballY.set(newY);
    }

    // таймер
    public void updateTimer(long now) {
        if (!gameActive.get() || gameOver.get()) return;

        if (now - lastTimerUpdate >= 1_000_000_000) {
            lastTimerUpdate = now;
            timeLeft.set(timeLeft.get() - 1);

            if (timeLeft.get() <= 0) {
                gameOver.set(true);
                gameActive.set(false);
                timeLeft.set(0);
                statusText.set("ИГРА ОКОНЧЕНА!");
                statusColor.set(Color.RED);
                ballColor.set(Color.GRAY);
            }
        }
    }

    // попал ли, проверка
    public boolean checkHit(double mouseX, double mouseY) {
        if (!gameActive.get() || gameOver.get()) return false;

        double dx = mouseX - ballX.get();
        double dy = mouseY - ballY.get();
        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance <= hitRadius;
    }

    public void hit() {
        if (!gameActive.get() || gameOver.get()) return;

        score.set(score.get() + 1);

        int r = (int)(Math.random() * 256);
        int g = (int)(Math.random() * 256);
        int b = (int)(Math.random() * 256);
        ballColor.set(Color.rgb(r, g, b));

        double speedFactor = 1.05;
        dx = (dx > 0 ? 1 : -1) * Math.abs(dx) * speedFactor;
        dy = (dy > 0 ? 1 : -1) * Math.abs(dy) * speedFactor;

        speed.set((Math.abs(dx) + Math.abs(dy)) / 2);
    }

    // пауза
    public void togglePause() {
        if (gameOver.get()) return;

        gameActive.set(!gameActive.get());

        if (gameActive.get()) {
            statusText.set("ИГРА АКТИВНА");
            statusColor.set(Color.GREEN);
        } else {
            statusText.set("ПАУЗА");
            statusColor.set(Color.ORANGE);
        }
    }

    // сброс
    public void reset() {
        ballX.set(fieldWidth / 2);
        ballY.set(fieldHeight / 2);
        dx = 2.0;
        dy = 2.0;
        score.set(0);
        gameActive.set(true);
        gameOver.set(false);
        timeLeft.set(60);
        ballColor.set(Color.RED);
        speed.set(2.0);
        statusText.set("ИГРА АКТИВНА");
        statusColor.set(Color.GREEN);
        lastTimerUpdate = 0;
    }

    public void setFieldSize(double width, double height) {
        this.fieldWidth = width;
        this.fieldHeight = height;
    }
}