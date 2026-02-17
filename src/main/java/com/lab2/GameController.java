package com.lab2;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import java.util.Random;

public class GameController {

    @FXML
    private Pane gamePane;

    @FXML
    private Circle ball;

    @FXML
    private Label scoreLabel;

    private IntegerProperty score = new SimpleIntegerProperty(0);
    private Random random = new Random();

    @FXML
    public void initialize() {
        // Привязываем label к свойству score
        scoreLabel.textProperty().bind(
                javafx.beans.binding.Bindings.concat("Счет: ", score)
        );

        // Устанавливаем начальную позицию шарика
        ball.setCenterX(gamePane.getWidth() / 2);
        ball.setCenterY(gamePane.getHeight() / 2);

        // Слушатели изменения размера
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
            // Увеличиваем счет - UI обновится автоматически
            score.set(score.get() + 1);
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