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
    private final DoubleProperty speed = new SimpleDoubleProperty(2.0);

    // Параметры движения
    private double dx = 2.0;
    private double dy = 2.0;
    private final double radius = 30;
    private double fieldWidth = 400;
    private double fieldHeight = 400;

    // Геттеры для свойств
    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }
    public IntegerProperty scoreProperty() { return score; }
    public BooleanProperty gameActiveProperty() { return gameActive; }
    public ObjectProperty<Color> ballColorProperty() { return ballColor; }
    public DoubleProperty speedProperty() { return speed; }
    public double getRadius() { return radius; }

    // Движение шарика
    public void moveBall() {
        if (!gameActive.get()) return;

        double newX = ballX.get() + dx;
        double newY = ballY.get() + dy;

        // Отскок от стен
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

    // Убегание от мыши
    public void avoidMouse(double mouseX, double mouseY) {
        if (!gameActive.get()) return;

        double distance = Math.sqrt(
                Math.pow(mouseX - ballX.get(), 2) +
                        Math.pow(mouseY - ballY.get(), 2)
        );

        // Если мышь ближе 100 пикселей - убегаем
        if (distance < 100) {
            double angle = Math.atan2(ballY.get() - mouseY, ballX.get() - mouseX);
            dx = Math.cos(angle) * speed.get() * 1.2; // Убегает чуть быстрее
            dy = Math.sin(angle) * speed.get() * 1.2;
        }
    }

    // Попадание по шарику
    public void hit() {
        if (!gameActive.get()) return;

        // Увеличиваем счет
        score.set(score.get() + 1);

        // Увеличиваем скорость (на 5% за каждое очко)
        double newSpeed = 2.0 + (score.get() * 0.1); // База 2.0 + по 0.1 за очко
        speed.set(newSpeed);

        // Обновляем текущую скорость
        double currentSpeed = Math.sqrt(dx * dx + dy * dy);
        if (currentSpeed > 0) {
            double ratio = newSpeed / currentSpeed;
            dx *= ratio;
            dy *= ratio;
        } else {
            dx = newSpeed;
            dy = newSpeed;
        }

        // Случайный цвет
        int r = (int)(Math.random() * 256);
        int g = (int)(Math.random() * 256);
        int b = (int)(Math.random() * 256);
        ballColor.set(Color.rgb(r, g, b));

        System.out.println("Попадание! Счет: " + score.get() + ", Скорость: " + speed.get());
    }

    // Переключение паузы
    public void togglePause() {
        gameActive.set(!gameActive.get());
        System.out.println("Пауза: " + !gameActive.get());
    }

    // Сброс игры
    public void reset() {
        ballX.set(fieldWidth / 2);
        ballY.set(fieldHeight / 2);
        score.set(0);
        gameActive.set(true);
        ballColor.set(Color.RED);
        speed.set(2.0);
        dx = 2.0;
        dy = 2.0;
        System.out.println("Новая игра");
    }

    public void setFieldSize(double width, double height) {
        this.fieldWidth = width;
        this.fieldHeight = height;
    }
}