package com.lab2;

import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import java.util.Random;

public class GameController {

    @FXML
    private Pane gamePane;

    @FXML
    private Circle ball;

    private Random random = new Random();

    @FXML
    public void initialize() {
        // Ждем, пока панель отрисуется, потом ставим шарик в центр левой панели
        ball.setCenterX(gamePane.getWidth() / 2);
        ball.setCenterY(gamePane.getHeight() / 2);

        // Добавляем слушатели на случай изменения размера окна
        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> {
            if (ball.getCenterX() > newVal.doubleValue() - ball.getRadius()) {
                ball.setCenterX(newVal.doubleValue() - ball.getRadius());
            }
        });

        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> {
            if (ball.getCenterY() > newVal.doubleValue() - ball.getRadius()) {
                ball.setCenterY(newVal.doubleValue() - ball.getRadius());
            }
        });
    }

    @FXML
    private void handleMouseClick(MouseEvent event) {
        // Проверка попадания
        double dx = event.getX() - ball.getCenterX();
        double dy = event.getY() - ball.getCenterY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= ball.getRadius()) {
            // При попадании перемещаем шарик в случайное место
            moveBallToRandomPosition();
        }
    }

    private void moveBallToRandomPosition() {
        double newX = ball.getRadius() +
                random.nextDouble() * (gamePane.getWidth() - 2 * ball.getRadius());
        double newY = ball.getRadius() +
                random.nextDouble() * (gamePane.getHeight() - 2 * ball.getRadius());

        ball.setCenterX(newX);
        ball.setCenterY(newY);
    }
}