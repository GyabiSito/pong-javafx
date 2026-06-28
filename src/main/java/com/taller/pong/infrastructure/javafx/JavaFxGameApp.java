package com.taller.pong.infrastructure.javafx;

import com.taller.pong.application.GameUseCase;
import com.taller.pong.application.InputState;
import com.taller.pong.domain.constants.GameConfig;
import com.taller.pong.domain.rules.BallSpawnService;
import com.taller.pong.domain.rules.CollisionService;
import com.taller.pong.domain.rules.DifficultyService;
import com.taller.pong.domain.rules.ScoringService;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class JavaFxGameApp extends Application {
    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(GameConfig.WIDTH, GameConfig.HEIGHT);
        InputState inputState = new InputState();

        JavaFxSoundManager soundManager = new JavaFxSoundManager();

        GameUseCase gameUseCase = new GameUseCase(
                new CollisionService(),
                new ScoringService(),
                new DifficultyService(),
                new BallSpawnService(),
                soundManager
        );

        GameCanvasRenderer renderer = new GameCanvasRenderer(canvas.getGraphicsContext2D());
        KeyboardInputHandler keyboardInputHandler = new KeyboardInputHandler(inputState);

        Button startButton = new Button("Iniciar");
        startButton.setFocusTraversable(false);
        startButton.setMaxWidth(Double.MAX_VALUE);
        startButton.setMinHeight(40);
        startButton.setOnAction(event -> {
            gameUseCase.startGame();
            canvas.requestFocus();
        });

        VBox root = new VBox(canvas, startButton);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: black;");

        Scene scene = new Scene(root, GameConfig.WIDTH, GameConfig.HEIGHT + 40);
        keyboardInputHandler.attachTo(scene);

        JavaFxGameLoop gameLoop = new JavaFxGameLoop(gameUseCase, renderer, inputState);

        stage.setTitle("Pong");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        canvas.requestFocus();
        gameLoop.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}