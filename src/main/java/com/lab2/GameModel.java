package com.lab2;

import javafx.beans.property.*;

public class GameModel {
    private final DoubleProperty ballX = new SimpleDoubleProperty();
    private final DoubleProperty ballY = new SimpleDoubleProperty();
    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final BooleanProperty gameActive = new SimpleBooleanProperty(true);

    // НЕБОЛЬШАЯ СКОРОСТЬ
    private double dx = 1.2;
    private double dy = 1.2;
    private final double radius = 30;
    private double fieldWidth = 400;
    private double fieldHeight = 400;

    public GameModel() {
        ballX.set(fieldWidth / 2);
        ballY.set(fieldHeight / 2);
    }

    public void updateBallPosition() {
        if (!gameActive.get()) return;

        double newX = ballX.get() + dx;
        double newY = ballY.get() + dy;

        // Отражение от границ
        if (newX < radius || newX > fieldWidth - radius) {
            dx *= -1;
            newX = ballX.get() + dx;
        }
        if (newY < radius || newY > fieldHeight - radius) {
            dy *= -1;
            newY = ballY.get() + dy;
        }

        ballX.set(newX);
        ballY.set(newY);
    }

    public void avoidMouse(double mouseX, double mouseY) {
        if (!gameActive.get()) return;

        double ballCenterX = ballX.get();
        double ballCenterY = ballY.get();
        double distance = Math.hypot(mouseX - ballCenterX, mouseY - ballCenterY);

        // Если мышь ближе 100 пикселей - убегаем
        if (distance < 100) {
            // Вектор от мыши к шарику
            double avoidX = ballCenterX - mouseX;
            double avoidY = ballCenterY - mouseY;
            double length = Math.hypot(avoidX, avoidY);

            if (length > 0) {
                // Двигаемся в противоположную сторону от мыши с небольшой скоростью
                dx = avoidX / length * 1.8;
                dy = avoidY / length * 1.8;
            }
        }
    }

    public void resetGame(double width, double height) {
        setFieldSize(width, height);
        ballX.set(fieldWidth / 2);
        ballY.set(fieldHeight / 2);
        score.set(0);
        gameActive.set(true);
        // Возвращаем обычную небольшую скорость
        dx = 1.2;
        dy = 1.2;
    }

    // Properties
    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }
    public IntegerProperty scoreProperty() { return score; }
    public BooleanProperty gameActiveProperty() { return gameActive; }
    public double getRadius() { return radius; }
    public void incrementScore() { score.set(score.get() + 1); }
    public void setFieldSize(double width, double height) {
        this.fieldWidth = width;
        this.fieldHeight = height;
    }
}