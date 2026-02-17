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

    // Для отслеживания времени между кликами
    private long lastClickTime = 0;
    private static final long DOUBLE_CLICK_TIME = 300; // миллисекунды

    @FXML
    public void initialize() {
        model = new GameModel();

        // Привязки
        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());

        scoreLabel.textProperty().bind(model.scoreProperty().asString());

        statusLabel.textProperty().bind(
                javafx.beans.binding.Bindings.when(model.gameActiveProperty())
                        .then("ИГРА АКТИВНА")
                        .otherwise("ПАУЗА")
        );

        statusLabel.textFillProperty().bind(
                javafx.beans.binding.Bindings.when(model.gameActiveProperty())
                        .then(Color.GREEN)
                        .otherwise(Color.RED)
        );

        // Размеры поля
        model.setFieldSize(gamePane.getWidth(), gamePane.getHeight());

        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(newVal.doubleValue(), gamePane.getHeight());
        });

        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(gamePane.getWidth(), newVal.doubleValue());
        });

        // Мышь - убегание
        gamePane.setOnMouseMoved(event -> {
            model.avoidMouse(event.getX(), event.getY());
        });

        // Таймер
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                model.updateBallPosition();
            }
        };
        timer.start();
    }

    @FXML
    private void handleMouseClick(MouseEvent event) {
        long currentTime = System.currentTimeMillis();

        // Проверка на двойной клик
        if (currentTime - lastClickTime < DOUBLE_CLICK_TIME) {
            // Двойной клик - пауза
            boolean isActive = model.gameActiveProperty().get();
            model.gameActiveProperty().set(!isActive);
            ball.setFill(isActive ? Color.GRAY : Color.RED);
            lastClickTime = 0; // сбрасываем, чтобы не сработал тройной клик
        } else {
            // Одиночный клик - проверка попадания
            double dx = event.getX() - model.ballXProperty().get();
            double dy = event.getY() - model.ballYProperty().get();
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= model.getRadius() && model.gameActiveProperty().get()) {
                model.incrementScore();
            }
            lastClickTime = currentTime;
        }
    }

    @FXML
    private void handleNewGame() {
        model.resetGame(gamePane.getWidth(), gamePane.getHeight());
        ball.setFill(Color.RED);
    }
}