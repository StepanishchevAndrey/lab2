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

        // Привязки
        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());
        ball.fillProperty().bind(model.ballColorProperty());
        scoreLabel.textProperty().bind(model.scoreProperty().asString());

        // Статус
        model.gameActiveProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                statusLabel.setText("ИГРА АКТИВНА");
                statusLabel.setTextFill(Color.GREEN);
            } else {
                statusLabel.setText("ПАУЗА");
                statusLabel.setTextFill(Color.RED);
            }
        });

        // Размер поля
        model.setFieldSize(gamePane.getWidth(), gamePane.getHeight());

        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(newVal.doubleValue(), gamePane.getHeight());
        });

        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(gamePane.getWidth(), newVal.doubleValue());
        });

        // Обработчики событий
        gamePane.setOnMouseMoved(this::handleMouseMove);
        ball.setOnMouseClicked(this::handleBallClick);

        // Таймер
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                model.moveBall();
            }
        };
        timer.start();
    }

    private void handleBallClick(MouseEvent event) {
        // Двойной клик - пауза
        if (event.getClickCount() == 2) {
            model.togglePause();
            return;
        }

        // Одиночный клик - попадание (только если игра активна)
        if (event.getClickCount() == 1 && model.gameActiveProperty().get()) {
            // Проверяем, точно ли кликнули по шарику
            double dx = event.getX() - model.ballXProperty().get();
            double dy = event.getY() - model.ballYProperty().get();
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= model.getRadius()) {
                model.hit();
            }
        }
    }

    private void handleMouseMove(MouseEvent event) {
        model.avoidMouse(event.getX(), event.getY());
    }

    @FXML
    private void handleNewGame() {
        model.reset();
    }
}