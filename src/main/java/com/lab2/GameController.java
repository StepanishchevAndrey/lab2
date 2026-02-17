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
    @FXML private Label speedLabel;
    @FXML private Label statusLabel;
    @FXML private Label timerLabel;

    // Переменные игры
    private double ballX = 200;
    private double ballY = 200;
    private double dx = 2;
    private double dy = 2;
    private int score = 0;
    private boolean gameActive = true;

    // Для двойного клика
    private long lastClickTime = 0;
    private static final long DOUBLE_CLICK_TIME = 350;

    // Таймер на 60 секунд
    private int timeLeft = 60;
    private long lastTimerUpdate = 0;
    private boolean gameOver = false;

    private AnimationTimer timer;

    @FXML
    public void initialize() {
        // Начальная позиция
        ball.setCenterX(ballX);
        ball.setCenterY(ballY);

        // Показываем начальную скорость
        updateSpeedLabel();

        // Показываем начальное время
        timerLabel.setText("Время: 60");

        // Главный таймер игры
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (gameOver) {
                    return;
                }

                if (gameActive) {
                    moveBall();
                }

                // Обновление времени только если игра активна
                if (gameActive && !gameOver) {
                    if (now - lastTimerUpdate >= 1_000_000_000) {
                        lastTimerUpdate = now;
                        timeLeft--;
                        timerLabel.setText("Время: " + timeLeft);

                        if (timeLeft <= 0) {
                            gameOver = true;
                            gameActive = false;
                            timerLabel.setText("Время: 0");
                            statusLabel.setText("ИГРА ОКОНЧЕНА!");
                            statusLabel.setTextFill(Color.RED);
                            ball.setFill(Color.GRAY);
                        }
                    }
                }
            }
        };
        timer.start();

        // УЛУЧШЕННАЯ ОБРАБОТКА КЛИКОВ
        // 1. Обработка кликов на самом шарике
        ball.setOnMouseClicked(this::handleBallClick);

        // 2. ДОПОЛНИТЕЛЬНО: обрабатываем клики на всей панели
        gamePane.setOnMouseClicked(this::handlePaneClick);
    }

    private void moveBall() {
        ballX += dx;
        ballY += dy;

        // Отскок от стен
        if (ballX < 30 || ballX > gamePane.getWidth() - 30) {
            dx = -dx;
            ballX += dx;
        }
        if (ballY < 30 || ballY > gamePane.getHeight() - 30) {
            dy = -dy;
            ballY += dy;
        }

        ball.setCenterX(ballX);
        ball.setCenterY(ballY);
    }

    private void updateSpeedLabel() {
        double currentSpeed = (Math.abs(dx) + Math.abs(dy)) / 2;
        speedLabel.setText(String.format("Скорость: %.1f", currentSpeed));
    }

    // Обработка кликов на панели (резервная)
    private void handlePaneClick(MouseEvent event) {
        // Проверяем, не обработал ли уже клик шарик
        if (event.isConsumed()) {
            return;
        }

        // Если игра окончена - ничего не делаем
        if (gameOver) {
            return;
        }

        // Проверяем, не двойной ли это клик (для паузы)
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastClickTime < DOUBLE_CLICK_TIME) {
            // Двойной клик по панели - тоже ставим на паузу
            gameActive = !gameActive;
            if (gameActive) {
                statusLabel.setText("ИГРА АКТИВНА");
                statusLabel.setTextFill(Color.GREEN);
            } else {
                statusLabel.setText("ПАУЗА");
                statusLabel.setTextFill(Color.ORANGE);
            }
            lastClickTime = 0;
            event.consume();
            return;
        }
        lastClickTime = currentTime;
    }

    private void handleBallClick(MouseEvent event) {
        // Если игра окончена - ничего не делаем
        if (gameOver) {
            return;
        }

        long currentTime = System.currentTimeMillis();

        // ПРОВЕРКА НА ДВОЙНОЙ КЛИК
        if (currentTime - lastClickTime < DOUBLE_CLICK_TIME) {
            // Двойной клик - пауза
            gameActive = !gameActive;

            if (gameActive) {
                statusLabel.setText("ИГРА АКТИВНА");
                statusLabel.setTextFill(Color.GREEN);
                System.out.println("ДВОЙНОЙ КЛИК: игра возобновлена");
            } else {
                statusLabel.setText("ПАУЗА");
                statusLabel.setTextFill(Color.ORANGE);
                System.out.println("ДВОЙНОЙ КЛИК: игра на паузе");
            }
            lastClickTime = 0;
            event.consume(); // Помечаем как обработанный
            return;
        }

        // Запоминаем время первого клика
        lastClickTime = currentTime;

        // ОДИНОЧНЫЙ КЛИК - попадание (всегда попадание, т.к. клик по шарику)
        if (gameActive) {
            score++;
            scoreLabel.setText(String.valueOf(score));

            // Случайный цвет
            int r = (int)(Math.random() * 256);
            int g = (int)(Math.random() * 256);
            int b = (int)(Math.random() * 256);
            ball.setFill(Color.rgb(r, g, b));

            // УСКОРЕНИЕ: каждое попадание +5%
            double speedFactor = 1.05;

            if (this.dx > 0) {
                this.dx = Math.abs(this.dx) * speedFactor;
            } else {
                this.dx = -Math.abs(this.dx) * speedFactor;
            }

            if (this.dy > 0) {
                this.dy = Math.abs(this.dy) * speedFactor;
            } else {
                this.dy = -Math.abs(this.dy) * speedFactor;
            }

            updateSpeedLabel();

            System.out.println("Попадание! Счет = " + score);
            event.consume(); // Помечаем как обработанный
        }
    }

    @FXML
    private void handleNewGame() {
        // Сброс всех параметров
        ballX = 200;
        ballY = 200;
        dx = 2;
        dy = 2;
        score = 0;
        gameActive = true;
        gameOver = false;
        timeLeft = 60;
        lastTimerUpdate = 0;
        lastClickTime = 0;

        ball.setCenterX(ballX);
        ball.setCenterY(ballY);
        ball.setFill(Color.RED);
        scoreLabel.setText("0");
        updateSpeedLabel();
        timerLabel.setText("Время: 60");
        statusLabel.setText("ИГРА АКТИВНА");
        statusLabel.setTextFill(Color.GREEN);

        System.out.println("Новая игра! 60 секунд");
    }
}