package com.taller.pong.application;

import com.taller.pong.domain.model.Ball;
import com.taller.pong.domain.model.GameState;
import com.taller.pong.domain.model.Paddle;
import com.taller.pong.domain.model.PlayerSide;
import com.taller.pong.domain.model.Score;

public record GameSnapshot(
        Ball ball,
        Paddle leftPaddle,
        Paddle rightPaddle,
        Score score,
        GameState state,
        boolean hitFlashActive,
        double leftDashCooldownRemaining,
        double rightDashCooldownRemaining,
        double leftDashCooldownRatio,
        double rightDashCooldownRatio,
        PlayerSide lastScorer,
        boolean scoreFlashActive
) {
}
