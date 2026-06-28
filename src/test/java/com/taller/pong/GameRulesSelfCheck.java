package com.taller.pong;

import com.taller.pong.application.GameSnapshot;
import com.taller.pong.application.GameUseCase;
import com.taller.pong.application.InputState;
import com.taller.pong.application.SoundEffects;
import com.taller.pong.domain.constants.GameConfig;
import com.taller.pong.domain.model.Ball;
import com.taller.pong.domain.model.DashDirection;
import com.taller.pong.domain.model.GameState;
import com.taller.pong.domain.model.Paddle;
import com.taller.pong.domain.model.PlayerSide;
import com.taller.pong.domain.rules.BallSpawnService;
import com.taller.pong.domain.rules.CollisionService;
import com.taller.pong.domain.rules.DifficultyService;
import com.taller.pong.domain.rules.ScoringService;

import java.util.Random;

public class GameRulesSelfCheck {

    public static void main(String[] args) {
        startsPausedAndStartsWithSpace();
        randomSpawnCanGoLeftOrRight();
        hitShrinksPaddleAndSpeedsBall();
        directionalBounceUsesImpactZone();
        paddleHitActivatesShortFlash();
        dashRequestsStartFrameBasedDashOnlyWhilePlaying();
        dashKeepsPaddleInsideScreen();
        dashCooldownIsExposedInSnapshot();
        pointActivatesScoreFlash();
        pointResetsRound();

        System.out.println("GameRulesSelfCheck OK");
    }

    private static void startsPausedAndStartsWithSpace() {
        GameUseCase game = newGame();
        InputState input = new InputState();

        assert game.snapshot().state() == GameState.START;
        assert game.snapshot().score().left() == 0;
        assert game.snapshot().score().right() == 0;

        input.setStartPressed(true);
        game.update(0, input);

        GameSnapshot snapshot = game.snapshot();
        assert snapshot.state() == GameState.PLAYING;
        assert Math.abs(snapshot.ball().velocityX()) > 0;
    }

    private static void randomSpawnCanGoLeftOrRight() {
        Ball ball = new Ball();
        BallSpawnService spawnService = new BallSpawnService(new Random(0));
        boolean wentLeft = false;
        boolean wentRight = false;

        for (int i = 0; i < 20; i++) {
            spawnService.spawnFromCenterRandomDirection(ball);
            wentLeft = wentLeft || ball.velocityX() < 0;
            wentRight = wentRight || ball.velocityX() > 0;
        }

        assert wentLeft;
        assert wentRight;
    }

    private static void hitShrinksPaddleAndSpeedsBall() {
        Ball ball = new Ball();
        Paddle paddle = new Paddle(PlayerSide.LEFT, 40, 100);
        ball.setVelocity(100, 50);

        new DifficultyService().applyHitDifficulty(ball, paddle);

        assert close(ball.velocityX(), 100 * GameConfig.SPEED_MULTIPLIER_ON_HIT);
        assert close(ball.velocityY(), 50 * GameConfig.SPEED_MULTIPLIER_ON_HIT);
        assert close(
                paddle.height(),
                GameConfig.PADDLE_INITIAL_HEIGHT - GameConfig.PADDLE_SHRINK_ON_HIT
        );
    }

    private static void directionalBounceUsesImpactZone() {
        CollisionService collisionService = new CollisionService();
        Paddle leftPaddle = new Paddle(PlayerSide.LEFT, 40, 100);
        Paddle rightPaddle = new Paddle(PlayerSide.RIGHT, 800, 100);
        Ball ball = new Ball();

        ball.setVelocity(200, 0);
        ball.setY(leftPaddle.y() - ball.size() / 2);
        collisionService.resolvePaddleCollision(ball, leftPaddle);
        assert ball.velocityX() > 0;
        assert ball.velocityY() < 0;
        assert close(ball.speed(), 200);

        ball.setVelocity(200, 0);
        ball.setY(leftPaddle.centerY() - ball.size() / 2);
        collisionService.resolvePaddleCollision(ball, leftPaddle);
        assert ball.velocityX() > 0;
        assert close(ball.velocityY(), 0);

        ball.setVelocity(200, 0);
        ball.setY(leftPaddle.y() + leftPaddle.height() - ball.size() / 2);
        collisionService.resolvePaddleCollision(ball, leftPaddle);
        assert ball.velocityX() > 0;
        assert ball.velocityY() > 0;

        ball.setVelocity(200, 0);
        ball.setY(rightPaddle.centerY() - ball.size() / 2);
        collisionService.resolvePaddleCollision(ball, rightPaddle);
        assert ball.velocityX() < 0;
    }

    private static void paddleHitActivatesShortFlash() {
        GameUseCase game = newGame();
        game.startGame();

        GameSnapshot snapshot = game.snapshot();
        Ball ball = snapshot.ball();
        Paddle leftPaddle = snapshot.leftPaddle();

        ball.setVelocity(-200, 0);
        ball.setX(leftPaddle.x() + leftPaddle.width() - 1);
        ball.setY(leftPaddle.centerY() - ball.size() / 2);

        game.update(0, new InputState());
        assert game.snapshot().hitFlashActive();

        game.update(0.13, new InputState());
        assert !game.snapshot().hitFlashActive();
    }

    private static void dashRequestsStartFrameBasedDashOnlyWhilePlaying() {
        GameUseCase game = newGame();
        InputState input = new InputState();

        Paddle leftPaddle = game.snapshot().leftPaddle();
        double startY = leftPaddle.y();

        input.setLeftDashUpRequested(true);
        game.update(0, input);

        assert close(leftPaddle.y(), startY);
        assert !input.leftDashUpRequested();

        game.startGame();

        input.setLeftDashDownRequested(true);
        game.update(0, input);

        assert close(leftPaddle.y(), startY);
        assert !input.leftDashDownRequested();
        assert close(
                game.snapshot().leftDashCooldownRemaining(),
                GameConfig.DASH_COOLDOWN_SECONDS
        );

        game.update(0.03, new InputState());
        assert close(leftPaddle.y(), startY + GameConfig.DASH_SPEED * 0.03);

        game.update(GameConfig.DASH_DURATION_SECONDS, new InputState());
        assert leftPaddle.y() > startY + GameConfig.DASH_SPEED * 0.03;
    }

    private static void dashKeepsPaddleInsideScreen() {
        Paddle paddle = new Paddle(PlayerSide.LEFT, 40, 5);
        paddle.dashMove(DashDirection.UP, GameConfig.DASH_DURATION_SECONDS);
        assert close(paddle.y(), 0);

        paddle = new Paddle(
                PlayerSide.RIGHT,
                800,
                GameConfig.HEIGHT - GameConfig.PADDLE_INITIAL_HEIGHT - 5
        );

        paddle.dashMove(DashDirection.DOWN, GameConfig.DASH_DURATION_SECONDS);
        assert close(paddle.y(), GameConfig.HEIGHT - paddle.height());
    }

    private static void dashCooldownIsExposedInSnapshot() {
        GameUseCase game = newGame();
        InputState input = new InputState();

        game.startGame();

        input.setRightDashUpRequested(true);
        game.update(0, input);

        GameSnapshot snapshot = game.snapshot();

        assert close(
                snapshot.rightDashCooldownRemaining(),
                GameConfig.DASH_COOLDOWN_SECONDS
        );
        assert close(snapshot.rightDashCooldownRatio(), 1);
        assert close(snapshot.leftDashCooldownRatio(), 0);

        game.update(GameConfig.DASH_COOLDOWN_SECONDS / 2, new InputState());
        assert close(game.snapshot().rightDashCooldownRatio(), 0.5);
    }

    private static void pointActivatesScoreFlash() {
        GameUseCase game = newGame();
        game.startGame();

        game.snapshot().ball().setX(-game.snapshot().ball().size() - 1);

        game.update(0, new InputState());

        GameSnapshot snapshot = game.snapshot();

        assert snapshot.scoreFlashActive();
        assert snapshot.lastScorer() == PlayerSide.RIGHT;

        game.update(GameConfig.SCORE_FLASH_DURATION_SECONDS + 0.01, new InputState());
        assert !game.snapshot().scoreFlashActive();
    }

    private static void pointResetsRound() {
        GameUseCase game = newGame();
        game.startGame();

        GameSnapshot beforePoint = game.snapshot();

        beforePoint.leftPaddle().shrink();
        beforePoint.ball().setX(-beforePoint.ball().size() - 1);

        game.update(0, new InputState());

        GameSnapshot afterPoint = game.snapshot();

        assert afterPoint.score().right() == 1;
        assert afterPoint.state() == GameState.PLAYING;
        assert close(afterPoint.leftPaddle().height(), GameConfig.PADDLE_INITIAL_HEIGHT);
        assert Math.abs(afterPoint.ball().velocityX()) > 0;
        assert close(speed(afterPoint.ball()), GameConfig.BALL_INITIAL_SPEED);
    }

    private static GameUseCase newGame() {
        return new GameUseCase(
                new CollisionService(),
                new ScoringService(),
                new DifficultyService(),
                new BallSpawnService(),
                SoundEffects.none()
        );
    }

    private static double speed(Ball ball) {
        return Math.hypot(ball.velocityX(), ball.velocityY());
    }

    private static boolean close(double left, double right) {
        return Math.abs(left - right) < 0.000001;
    }
}

