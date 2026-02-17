package com.lab2;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;

public class GameController {

    @FXML private Pane gamePane;
    @FXML private Circle ball;
    @FXML private Label scoreLabel;
    @FXML private Label statusLabel;

    private GameModel model;
    private AnimationTimer timer;

    // Для отслеживания двойного клика
    private long lastClickTime = 0;
    private static final long DOUBLE_CLICK_TIME = 300;

    @FXML
    public void initialize() {
        model = new GameModel();

        // Привязка позиции шарика к модели
        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());

        // Привязка счета
        scoreLabel.textProperty().bind(model.scoreProperty().asString());

        // Размеры поля
        model.setFieldSize(gamePane.getWidth(), gamePane.getHeight());

        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(newVal.doubleValue(), gamePane.getHeight());
        });

        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(gamePane.getWidth(), newVal.doubleValue());
        });

        // СОБЫТИЕ 1: Движение мыши по полю - шарик убегает
        gamePane.setOnMouseMoved(event -> {
            model.avoidMouse(event.getX(), event.getY());
        });

        // Таймер для анимации
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                model.updateBallPosition();
            }
        };
        timer.start();

        // Обновление статуса игры
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        if (model.gameActiveProperty().get()) {
            statusLabel.setText("ИГРА АКТИВНА");
            statusLabel.setTextFill(Color.GREEN);
        } else {
            statusLabel.setText("ПАУЗА");
            statusLabel.setTextFill(Color.RED);
        }
    }

    @FXML
    private void handleMouseClick(MouseEvent event) {
        long currentTime = System.currentTimeMillis();

        // Проверка на двойной клик
        if (currentTime - lastClickTime < DOUBLE_CLICK_TIME) {
            // СОБЫТИЕ 2: Двойной клик - приостановка/возобновление игры
            boolean isActive = model.gameActiveProperty().get();
            model.gameActiveProperty().set(!isActive);
            updateStatusLabel();
            lastClickTime = 0;
        } else {
            // СОБЫТИЕ 3: Одиночный клик - проверка попадания
            if (model.gameActiveProperty().get()) {
                double dx = event.getX() - model.ballXProperty().get();
                double dy = event.getY() - model.ballYProperty().get();
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance <= model.getRadius()) {
                    // Попадание - увеличиваем счет
                    model.incrementScore();

                    // Меняем цвет шарика на случайный
                    changeBallColor();
                }
            }
            lastClickTime = currentTime;
        }
    }

    private void changeBallColor() {
        // Генерация случайного цвета через Color.rgb()
        int red = (int)(Math.random() * 256);
        int green = (int)(Math.random() * 256);
        int blue = (int)(Math.random() * 256);

        ball.setFill(Color.rgb(red, green, blue));
    }

    @FXML
    private void handleNewGame() {
        model.resetGame(gamePane.getWidth(), gamePane.getHeight());
        ball.setFill(Color.RED); // Возвращаем красный цвет
        updateStatusLabel();
    }
}