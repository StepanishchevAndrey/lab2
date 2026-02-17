package com.lab2;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import java.util.Random;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.binding.Bindings;

public class GameController {

    @FXML
    private Pane gamePane;

    @FXML
    private Circle ball;

    @FXML
    private Label scoreLabel;

    private Random random = new Random();

    private IntegerProperty score = new SimpleIntegerProperty(0);

    @FXML
    public void initialize() {
        javafx.application.Platform.runLater(() -> {
            ball.setCenterX(gamePane.getWidth() / 2);
            ball.setCenterY(gamePane.getHeight() / 2);
        });

        scoreLabel.textProperty().bind(
                Bindings.concat("Счет: ", score)
        );

    }

    @FXML
    private void handleMouseClick(MouseEvent event) {
        double dx = event.getX() - ball.getCenterX();
        double dy = event.getY() - ball.getCenterY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= ball.getRadius()) {
            score.set(score.get() + 1);

            moveBallToRandomPosition();
        }
    }

    private void moveBallToRandomPosition() {
        double minX = ball.getRadius();
        double maxX = gamePane.getWidth() - ball.getRadius();
        double minY = ball.getRadius();
        double maxY = gamePane.getHeight() - ball.getRadius();

        if (maxX > minX && maxY > minY) {
            double newX = minX + random.nextDouble() * (maxX - minX);
            double newY = minY + random.nextDouble() * (maxY - minY);

            ball.setCenterX(newX);
            ball.setCenterY(newY);
        }
    }
}