package com.lab2;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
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

    @FXML
    public void initialize() {
        model = new GameModel();

        // ПРИВЯЗКИ (BINDINGS)
        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());
        ball.fillProperty().bind(model.ballColorProperty());
        scoreLabel.textProperty().bind(model.scoreProperty().asString());

        // Привязка статуса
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

        // Установка размеров поля
        model.setFieldSize(gamePane.getWidth(), gamePane.getHeight());

        // Слушатели изменения размера
        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(newVal.doubleValue(), gamePane.getHeight());
        });

        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(gamePane.getWidth(), newVal.doubleValue());
        });

        // СОБЫТИЕ 1: Движение мыши - убегание
        gamePane.setOnMouseMoved(this::handleMouseMove);

        // СОБЫТИЯ 2 и 3: Клики по шарику
        ball.setOnMouseClicked(this::handleBallClick);

        // Таймер для анимации
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // ОБНОВЛЕНИЕ ТОЛЬКО ЕСЛИ ИГРА АКТИВНА
                if (model.gameActiveProperty().get()) {
                    model.updatePosition();
                }
            }
        };
        timer.start();
    }

    private void handleBallClick(MouseEvent event) {
        // Проверяем, активна ли игра для кликов
        boolean wasActive = model.gameActiveProperty().get();

        // СОБЫТИЕ 2: Двойной клик - пауза
        if (event.getClickCount() == 2) {
            model.togglePause();
            System.out.println("Двойной клик: игра " + (model.gameActiveProperty().get() ? "возобновлена" : "на паузе"));
        }
        // СОБЫТИЕ 3: Одиночный клик - попадание (только если игра активна)
        else if (event.getClickCount() == 1 && model.gameActiveProperty().get()) {
            // Проверка расстояния
            double dx = event.getX() - model.ballXProperty().get();
            double dy = event.getY() - model.ballYProperty().get();
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= model.getRadius()) {
                model.hit();
                System.out.println("Попадание! Счет: " + model.scoreProperty().get());
            }
        }
    }

    private void handleMouseMove(MouseEvent event) {
        // Убегание только если игра активна
        if (model.gameActiveProperty().get()) {
            model.avoidMouse(event.getX(), event.getY());
        }
    }

    @FXML
    private void handleNewGame() {
        model.reset(gamePane.getWidth(), gamePane.getHeight());
        System.out.println("Новая игра");
    }
}