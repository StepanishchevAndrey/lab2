package com.lab2;

import javafx.beans.property.*;
import javafx.scene.paint.Color;

public class GameModel {
    // Свойства для привязки
    private final DoubleProperty ballX = new SimpleDoubleProperty(200);
    private final DoubleProperty ballY = new SimpleDoubleProperty(200);
    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final BooleanProperty gameActive = new SimpleBooleanProperty(true);
    private final ObjectProperty<Color> ballColor = new SimpleObjectProperty<>(Color.RED);

    // Скорость и направление
    private double dx = 1.5;
    private double dy = 1.5;
    private final double radius = 30;
    private double fieldWidth = 400;
    private double fieldHeight = 400;

    // Геттеры для свойств
    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }
    public IntegerProperty scoreProperty() { return score; }
    public BooleanProperty gameActiveProperty() { return gameActive; }
    public ObjectProperty<Color> ballColorProperty() { return ballColor; }

    public double getRadius() { return radius; }
    public double getDx() { return dx; }
    public double getDy() { return dy; }

    public void setDx(double dx) { this.dx = dx; }
    public void setDy(double dy) { this.dy = dy; }

    // Обновление позиции
    public void updatePosition() {
        if (!gameActive.get()) return;

        double newX = ballX.get() + dx;
        double newY = ballY.get() + dy;

        // Отскок от стен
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

    // Убегание от мыши
    public void avoidMouse(double mouseX, double mouseY) {
        if (!gameActive.get()) return;

        double distance = Math.hypot(mouseX - ballX.get(), mouseY - ballY.get());

        if (distance < 100) {
            double angle = Math.atan2(ballY.get() - mouseY, ballX.get() - mouseX);
            dx = Math.cos(angle) * 2;
            dy = Math.sin(angle) * 2;
        }
    }

    // Попадание по шарику
    public void hit() {
        if (!gameActive.get()) return;
        score.set(score.get() + 1);
        setRandomColor();
    }

    // Случайный цвет
    private void setRandomColor() {
        int r = (int)(Math.random() * 256);
        int g = (int)(Math.random() * 256);
        int b = (int)(Math.random() * 256);
        ballColor.set(Color.rgb(r, g, b));
    }

    // Переключение паузы
    public void togglePause() {
        gameActive.set(!gameActive.get());
    }

    // Сброс игры
    public void reset(double width, double height) {
        setFieldSize(width, height);
        ballX.set(fieldWidth / 2);
        ballY.set(fieldHeight / 2);
        score.set(0);
        gameActive.set(true);
        ballColor.set(Color.RED);
        dx = 1.5;
        dy = 1.5;
    }

    public void setFieldSize(double width, double height) {
        this.fieldWidth = width;
        this.fieldHeight = height;
    }
}