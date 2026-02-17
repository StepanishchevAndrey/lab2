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
    @FXML private Label speedLabel;

    private GameModel model;
    private AnimationTimer timer;

    @FXML
    public void initialize() {
        model = new GameModel();

        // Привязка позиции шарика к модели
        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());

        // Привязка счета
        scoreLabel.textProperty().bind(
                javafx.beans.binding.Bindings.concat("Счет: ", model.scoreProperty())
        );

        // Привязка статуса игры
        statusLabel.textProperty().bind(
                javafx.beans.binding.Bindings.when(model.gameActiveProperty())
                        .then("Игра активна")
                        .otherwise("ПАУЗА")
        );

        statusLabel.textFillProperty().bind(
                javafx.beans.binding.Bindings.when(model.gameActiveProperty())
                        .then(Color.GREEN)
                        .otherwise(Color.RED)
        );

        // Привязка скорости (для индивидуального задания)
        speedLabel.textProperty().bind(
                javafx.beans.binding.Bindings.concat("Скорость: ", model.speedProperty())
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

        // Обработка движения мыши (для убегания)
        gamePane.setOnMouseMoved(event -> {
            model.avoidMouse(event.getX(), event.getY());
        });

        // Запуск анимации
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
        // Проверка попадания
        double dx = event.getX() - model.ballXProperty().get();
        double dy = event.getY() - model.ballYProperty().get();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= model.getRadius()) {
            model.incrementScore();

            // Индивидуальное задание: увеличиваем скорость каждые 5 попаданий
            if (model.getScore() % 5 == 0 && model.getScore() > 0) {
                model.increaseSpeed();
            }
        }
    }

    @FXML
    private void handleMouseDoubleClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            boolean isActive = model.gameActiveProperty().get();
            model.gameActiveProperty().set(!isActive);

            // Визуальный индикатор паузы
            if (!isActive) {
                ball.setFill(Color.RED);
            } else {
                ball.setFill(Color.GRAY);
            }
        }
    }

    @FXML
    private void handleNewGame() {
        model.resetGame(gamePane.getWidth(), gamePane.getHeight());
        ball.setFill(Color.RED);
    }
}