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

    private double ballX = 200;
    private double ballY = 200;
    private double dx = 1.5;
    private double dy = 1.5;
    private int score = 0;
    private boolean gameActive = true;

    private AnimationTimer timer;

    @FXML
    public void initialize() {
        // Устанавливаем начальную позицию
        ball.setCenterX(ballX);
        ball.setCenterY(ballY);

        // СОБЫТИЕ 1: Обработка кликов мыши на шарике
        ball.setOnMouseClicked(this::handleBallClick);

        // СОБЫТИЕ 2: Обработка движения мыши по полю (для убегания)
        gamePane.setOnMouseMoved(this::handleMouseMove);

        // Таймер для движения шарика
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (gameActive) {
                    moveBall();
                }
            }
        };
        timer.start();
    }

    private void moveBall() {
        // Движение
        ballX += dx;
        ballY += dy;

        // Отскок от стен
        if (ballX < 30 || ballX > gamePane.getWidth() - 30) {
            dx *= -1;
            ballX += dx;
        }
        if (ballY < 30 || ballY > gamePane.getHeight() - 30) {
            dy *= -1;
            ballY += dy;
        }

        ball.setCenterX(ballX);
        ball.setCenterY(ballY);
    }

    // Обработка кликов по шарику
    private void handleBallClick(MouseEvent event) {
        // СОБЫТИЕ 3: Двойной клик - пауза
        if (event.getClickCount() == 2) {
            gameActive = !gameActive;
            if (gameActive) {
                statusLabel.setText("ИГРА АКТИВНА");
                statusLabel.setTextFill(Color.GREEN);
            } else {
                statusLabel.setText("ПАУЗА");
                statusLabel.setTextFill(Color.RED);
            }
        }
        // Одиночный клик - попадание
        else if (event.getClickCount() == 1 && gameActive) {
            // Проверка попадания (уже по шарику кликнули, значит попали)
            score++;
            scoreLabel.setText(String.valueOf(score));

            // Случайный цвет
            int r = (int)(Math.random() * 256);
            int g = (int)(Math.random() * 256);
            int b = (int)(Math.random() * 256);
            ball.setFill(Color.rgb(r, g, b));
        }
    }

    // Обработка движения мыши по полю
    private void handleMouseMove(MouseEvent event) {
        if (!gameActive) return;

        double mouseX = event.getX();
        double mouseY = event.getY();

        // Расстояние от мыши до шарика
        double distance = Math.sqrt(
                Math.pow(mouseX - ballX, 2) +
                        Math.pow(mouseY - ballY, 2)
        );

        // Если мышь близко - убегаем
        if (distance < 100) {
            // Направление от мыши
            double angle = Math.atan2(ballY - mouseY, ballX - mouseX);

            // Устанавливаем скорость в направлении от мыши
            dx = Math.cos(angle) * 2;
            dy = Math.sin(angle) * 2;
        }
    }

    @FXML
    private void handleNewGame() {
        // Сброс игры
        ballX = 200;
        ballY = 200;
        dx = 1.5;
        dy = 1.5;
        score = 0;
        gameActive = true;

        ball.setCenterX(ballX);
        ball.setCenterY(ballY);
        ball.setFill(Color.RED);
        scoreLabel.setText("0");
        statusLabel.setText("ИГРА АКТИВНА");
        statusLabel.setTextFill(Color.GREEN);
    }
}