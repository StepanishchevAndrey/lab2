package com.lab2;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;

public class GameController {

    @FXML private Pane gamePane;
    @FXML private Circle ball;
    @FXML private Label scoreLabel;
    @FXML private Label speedLabel;
    @FXML private Label statusLabel;
    @FXML private Label timerLabel;

    private GameModel model;
    private AnimationTimer timer;

    @FXML
    public void initialize() {
        model = new GameModel();

        // привязки
        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());
        ball.fillProperty().bind(model.ballColorProperty());

        scoreLabel.textProperty().bind(model.scoreProperty().asString());
        speedLabel.textProperty().bind(model.speedProperty().asString("Скорость: %.1f"));
        timerLabel.textProperty().bind(model.timeLeftProperty().asString("Время: %d"));
        statusLabel.textProperty().bind(model.statusTextProperty());
        statusLabel.textFillProperty().bind(model.statusColorProperty());

        // поле
        model.setFieldSize(gamePane.getWidth(), gamePane.getHeight());

        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(newVal.doubleValue(), gamePane.getHeight());
        });

        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(gamePane.getWidth(), newVal.doubleValue());
        });

        // обработчики событий
        ball.setOnMouseClicked(this::handleBallClick);
        gamePane.setOnMouseClicked(this::handlePaneClick);

        // таймер
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                model.moveBall();
                model.updateTimer(now);
            }
        };
        timer.start();
    }

    private void handleBallClick(MouseEvent event) {
        if (model.gameOverProperty().get()) return;

        long currentTime = System.currentTimeMillis();

        // 2клик
        if (currentTime - model.getLastClickTime() < GameModel.getDoubleClickTime()) {
            model.togglePause();
            model.setLastClickTime(0);
            event.consume();
            return;
        }

        model.setLastClickTime(currentTime);

        // 1клик
        if (model.gameActiveProperty().get() && model.checkHit(event.getX(), event.getY())) {
            model.hit();
            event.consume();
        }
    }

    private void handlePaneClick(MouseEvent event) {
        if (event.isConsumed() || model.gameOverProperty().get()) return;

        long currentTime = System.currentTimeMillis();

        if (currentTime - model.getLastClickTime() < GameModel.getDoubleClickTime()) {
            model.togglePause();
            model.setLastClickTime(0);
            event.consume();
        } else {
            model.setLastClickTime(currentTime);

            // проверка попадания
            if (model.gameActiveProperty().get() && model.checkHit(event.getX(), event.getY())) {
                model.hit();
                event.consume();
            }
        }
    }

    @FXML
    private void handleNewGame() {
        model.reset();
    }
}