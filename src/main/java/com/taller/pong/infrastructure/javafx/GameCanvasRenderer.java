package com.taller.pong.infrastructure.javafx;

import com.taller.pong.application.GameSnapshot;
import com.taller.pong.domain.constants.GameConfig;
import com.taller.pong.domain.model.Ball;
import com.taller.pong.domain.model.GameState;
import com.taller.pong.domain.model.Paddle;
import com.taller.pong.domain.model.PlayerSide;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class GameCanvasRenderer {
    private static final Font SCORE_FONT = Font.font("Consolas", FontWeight.BOLD, 52);

    private final GraphicsContext graphics;

    public GameCanvasRenderer(GraphicsContext graphics) {
        this.graphics = graphics;
    }

    public void render(GameSnapshot snapshot) {
        clear();
        drawScoreFlash(snapshot);
        drawMiddleLine(snapshot);
        drawScore(snapshot);
        drawMatchPoint(snapshot);
        drawPaddle(snapshot.leftPaddle());
        drawPaddle(snapshot.rightPaddle());
        drawDashCooldown(
                snapshot.leftPaddle(),
                snapshot.leftDashCooldownRatio(),
                snapshot.leftDashCooldownRemaining()
        );
        drawDashCooldown(
                snapshot.rightPaddle(),
                snapshot.rightDashCooldownRatio(),
                snapshot.rightDashCooldownRemaining()
        );
        drawBall(snapshot.ball(), snapshot.hitFlashActive());
        drawStateMessage(snapshot);
        drawFieldBorder();
    }

    private void clear() {
        graphics.setFill(Color.rgb(8, 9, 12));
        graphics.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
    }

    private void drawScoreFlash(GameSnapshot snapshot) {
        if (!snapshot.scoreFlashActive() || snapshot.lastScorer() == null) {
            return;
        }

        graphics.setFill(Color.rgb(255, 255, 255, 0.18));

        if (snapshot.lastScorer() == PlayerSide.LEFT) {
            graphics.fillRect(0, 0, GameConfig.WIDTH / 2, GameConfig.HEIGHT);
        } else {
            graphics.fillRect(GameConfig.WIDTH / 2, 0, GameConfig.WIDTH / 2, GameConfig.HEIGHT);
        }
    }

    private void drawMiddleLine(GameSnapshot snapshot) {
        if (snapshot.scoreFlashActive()) {
            graphics.setStroke(Color.WHITE);
            graphics.setLineWidth(4);
        } else if (snapshot.state() == GameState.PLAYING) {
            graphics.setStroke(Color.GRAY);
            graphics.setLineWidth(3);
        } else {
            graphics.setStroke(Color.DARKGRAY);
            graphics.setLineWidth(2);
        }

        for (int y = 20; y < GameConfig.HEIGHT; y += 32) {
            graphics.strokeLine(GameConfig.WIDTH / 2, y, GameConfig.WIDTH / 2, y + 16);
        }
    }

    private void drawScore(GameSnapshot snapshot) {
        graphics.setFill(Color.WHITE);
        graphics.setFont(SCORE_FONT);
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.fillText(String.valueOf(snapshot.score().left()), GameConfig.WIDTH / 2 - 90, 72);
        graphics.fillText(String.valueOf(snapshot.score().right()), GameConfig.WIDTH / 2 + 90, 72);
    }

    private void drawMatchPoint(GameSnapshot snapshot) {
        if (snapshot.state() != GameState.PLAYING) {
            return;
        }

        boolean leftMatchPoint = snapshot.score().left() == GameConfig.WINNING_SCORE - 1;
        boolean rightMatchPoint = snapshot.score().right() == GameConfig.WINNING_SCORE - 1;

        if (!leftMatchPoint && !rightMatchPoint) {
            return;
        }

        String message;

        if (leftMatchPoint && rightMatchPoint) {
            message = "MATCH POINT";
        } else if (leftMatchPoint) {
            message = "MATCH POINT J1";
        } else {
            message = "MATCH POINT J2";
        }

        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Arial", 22));
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.fillText(message, GameConfig.WIDTH / 2, 110);
    }

    private void drawPaddle(Paddle paddle) {
        graphics.setFill(paddle.side() == PlayerSide.LEFT ? Color.rgb(74, 222, 128) : Color.rgb(96, 165, 250));
        graphics.fillRoundRect(paddle.x(), paddle.y(), paddle.width(), paddle.height(), 6, 6);
    }

    private void drawDashCooldown(Paddle paddle, double cooldownRatio, double cooldownRemaining) {
        double barWidth = 70;
        double barHeight = 6;
        double x = paddle.x() + paddle.width() / 2 - barWidth / 2;
        double y = paddle.y() - 18;

        if (y < 8) {
            y = paddle.y() + paddle.height() + 10;
        }

        graphics.setStroke(Color.WHITE);
        graphics.strokeRect(x, y, barWidth, barHeight);

        if (cooldownRatio <= 0) {
            graphics.setFill(Color.WHITE);
            graphics.fillRect(x, y, barWidth, barHeight);
        } else {
            graphics.setFill(Color.GRAY);
            graphics.fillRect(x, y, barWidth * (1.0 - cooldownRatio), barHeight);
        }

        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Arial", 10));
        graphics.setTextAlign(TextAlignment.CENTER);

        String text = cooldownRatio <= 0 ? "DASH" : "%.1fs".formatted(cooldownRemaining);
        graphics.fillText(text, x + barWidth / 2, y - 3);
    }

    private void drawBall(Ball ball, boolean hitFlashActive) {
        graphics.setFill(Color.WHITE);

        if (hitFlashActive) {
            double extraSize = 8;
            double offset = extraSize / 2;
            graphics.fillOval(ball.x() - offset, ball.y() - offset, ball.size() + extraSize, ball.size() + extraSize);
            return;
        }

        graphics.fillOval(ball.x(), ball.y(), ball.size(), ball.size());
    }

    private void drawFieldBorder() {
        graphics.setStroke(Color.GRAY);
        graphics.setLineWidth(2);
        graphics.strokeRect(1, 1, GameConfig.WIDTH - 2, GameConfig.HEIGHT - 2);
    }

    private void drawStateMessage(GameSnapshot snapshot) {
        if (snapshot.state() == GameState.PLAYING) {
            return;
        }

        graphics.setTextAlign(TextAlignment.CENTER);

        if (snapshot.state() == GameState.START) {
            graphics.setFill(Color.WHITE);
            graphics.setFont(Font.font("Arial", FontWeight.BOLD, 26));
            graphics.fillText("SHRINK SPEED PONG", GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 - 120);

            graphics.setFont(Font.font("Arial", 20));
            graphics.fillText("SPACE o boton Iniciar para empezar", GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 - 75);

            graphics.setFont(Font.font("Arial", 16));
            graphics.fillText("Jugador 1: W/S    Jugador 2: flechas", GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 - 35);
            graphics.fillText("Doble toque en direccion = dash vertical", GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 - 5);
            graphics.fillText("Cada golpe achica tu paleta y acelera la pelota", GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 + 25);
            graphics.fillText("El rebote depende de la zona de impacto", GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 + 55);
            graphics.fillText("Primero a 10 gana", GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 + 85);
        }

        if (snapshot.state() == GameState.FINISHED) {
            PlayerSide winner = snapshot.score().winner();
            String message = winner == PlayerSide.LEFT ? "Gano el Jugador 1" : "Gano el Jugador 2";

            graphics.setFill(Color.WHITE);
            graphics.setFont(Font.font("Arial", FontWeight.BOLD, 28));
            graphics.fillText(message, GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 - 50);

            graphics.setFont(Font.font("Arial", 22));
            graphics.fillText(
                    "Resultado final: " + snapshot.score().left() + " - " + snapshot.score().right(),
                    GameConfig.WIDTH / 2,
                    GameConfig.HEIGHT / 2 - 10
            );

            graphics.setFont(Font.font("Arial", 18));
            graphics.fillText("R para reiniciar", GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2 + 35);
        }
    }
}
