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
        if (event.getClickCount() == 2) {
            // Двойной клик - пауза
            boolean isActive = model.gameActiveProperty().get();
            model.gameActiveProperty().set(!isActive);
            ball.setFill(isActive ? Color.GRAY : Color.RED);
        } else {
            // Одиночный клик - проверка попадания
            double dx = event.getX() - model.ballXProperty().get();
            double dy = event.getY() - model.ballYProperty().get();
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= model.getRadius()) {
                model.incrementScore();
            }
        }
    }

    @FXML
    private void handleNewGame() {
        model.resetGame(gamePane.getWidth(), gamePane.getHeight());
        ball.setFill(Color.RED);
    }
}