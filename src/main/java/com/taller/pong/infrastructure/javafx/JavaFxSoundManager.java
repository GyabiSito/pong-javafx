package com.taller.pong.infrastructure.javafx;

import com.taller.pong.application.SoundEffects;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public final class JavaFxSoundManager implements SoundEffects {

    private final Map<String, Clip> clips = new HashMap<>();

    public JavaFxSoundManager() {
        load("paddle", "/sounds/paddle.wav");
        load("wall", "/sounds/wall.wav");
        load("score", "/sounds/score.wav");
        load("start", "/sounds/start.wav");
    }

    @Override
    public void paddleHit() {
        play("paddle");
    }

    @Override
    public void wallHit() {
        play("wall");
    }

    @Override
    public void score() {
        play("score");
    }

    @Override
    public void start() {
        play("start");
    }

    private void load(String key, String resourcePath) {
        try {
            URL url = getClass().getResource(resourcePath);

            if (url == null) {
                System.err.println("[audio] No se encontró el recurso: " + resourcePath);
                return;
            }

            try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(url)) {
                Clip clip = AudioSystem.getClip();
                clip.open(audioInputStream);
                clips.put(key, clip);
            }
        } catch (Exception exception) {
            System.err.println("[audio] No se pudo cargar " + resourcePath + ": " + exception.getMessage());
        }
    }

    private void play(String key) {
        Clip clip = clips.get(key);

        if (clip == null) {
            return;
        }

        if (clip.isRunning()) {
            clip.stop();
        }

        clip.setFramePosition(0);
        clip.start();
    }
}