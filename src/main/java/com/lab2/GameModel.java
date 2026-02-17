package com.lab2;

import javafx.beans.property.*;

public class GameModel {
    private final DoubleProperty ballX = new SimpleDoubleProperty();
    private final DoubleProperty ballY = new SimpleDoubleProperty();
    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final BooleanProperty gameActive = new SimpleBooleanProperty(true);

    // Скорость и направление
    private double dx = 3;
    private double dy = 3;
    private final double radius = 30;

    // Границы игрового поля (левая панель 400x400)
    private double fieldWidth = 400;
    private double fieldHeight = 400;

    public GameModel() {
        // Стартовая позиция - центр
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

    // Метод для убегания от мыши
    public void avoidMouse(double mouseX, double mouseY) {
        if (!gameActive.get()) return;

        double ballCenterX = ballX.get();
        double ballCenterY = ballY.get();

        double distance = Math.hypot(mouseX - ballCenterX, mouseY - ballCenterY);

        if (distance < 100) { // Если мышь ближе 100 пикселей
            // Вектор от мыши к шарику
            double avoidX = ballCenterX - mouseX;
            double avoidY = ballCenterY - mouseY;

            double length = Math.hypot(avoidX, avoidY);
            if (length > 0) {
                // Увеличиваем скорость в направлении от мыши
                dx = avoidX / length * 5;
                dy = avoidY / length * 5;
            }
        }
    }

    // Getters and setters
    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }
    public IntegerProperty scoreProperty() { return score; }
    public BooleanProperty gameActiveProperty() { return gameActive; }

    public void incrementScore() { score.set(score.get() + 1); }
    public double getRadius() { return radius; }

    public void setFieldSize(double width, double height) {
        this.fieldWidth = width;
        this.fieldHeight = height;
    }
}