package com.game.model;

import java.util.HashSet;
import java.util.Set;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class Player extends Character {

    private final Set<KeyCode> keysPressed = new HashSet<>();

    private Image idleSprite;
    private int frameWidth = 64;
    private int frameHeight = 64;
    private int frameCount = 6;
    private int currentFrame = 0;
    private long lastFrameTime = 0;
    private double frameDuration = 120_000_000;

    public Player(Name name, int health, int x, int y) {
        super(name, health, x, y);
        this.movespeed = 5.0f;
        idleSprite = new Image(getClass().getResourceAsStream("/idle.png"));
    }

    public void handleOnClick(KeyEvent event) {
        keysPressed.add(event.getCode());
    }

    public void onKeyReleased(KeyEvent event) {
        keysPressed.remove(event.getCode());
    }

    public void updatePlayer() {
        boolean moving = false;

        if (keysPressed.contains(KeyCode.RIGHT) || keysPressed.contains(KeyCode.D)) {
            moveright();
            moving = true;
        }

        if (keysPressed.contains(KeyCode.LEFT) || keysPressed.contains(KeyCode.Q)) {
            moveleft();
            moving = true;
        }

        if (!moving) {
            stopMoving();
        }

        if (keysPressed.contains(KeyCode.UP) || keysPressed.contains(KeyCode.Z) || keysPressed.contains(KeyCode.SPACE)) {
            jump();
        }

        if (keysPressed.contains(KeyCode.A)) {
            startAttack("punch");
        }

        if (keysPressed.contains(KeyCode.E)) {
            startAttack("kick");
        }

        if (keysPressed.contains(KeyCode.A) &&
           (keysPressed.contains(KeyCode.Q) || keysPressed.contains(KeyCode.D) ||
            keysPressed.contains(KeyCode.LEFT) || keysPressed.contains(KeyCode.RIGHT))) {
            startAttack("speedpunch");
        }

        if (keysPressed.contains(KeyCode.E) &&
           (keysPressed.contains(KeyCode.Q) || keysPressed.contains(KeyCode.D) ||
            keysPressed.contains(KeyCode.LEFT) || keysPressed.contains(KeyCode.RIGHT))) {
            startAttack("speedkick");
        }

        if (keysPressed.contains(KeyCode.A) &&
           (keysPressed.contains(KeyCode.UP) || keysPressed.contains(KeyCode.Z) || keysPressed.contains(KeyCode.SPACE))) {
            startAttack("heightpunch");
        }

        if (keysPressed.contains(KeyCode.E) &&
           (keysPressed.contains(KeyCode.UP) || keysPressed.contains(KeyCode.Z) || keysPressed.contains(KeyCode.SPACE))) {
            startAttack("heightkick");
        }

        long now = System.nanoTime();
        if (now - lastFrameTime > frameDuration) {
            currentFrame = (currentFrame + 1) % frameCount;
            lastFrameTime = now;
        }
    }

    public void render(GraphicsContext gc) {
        gc.drawImage(
            idleSprite,
            currentFrame * frameWidth, 0, frameWidth, frameHeight,
            positionX, 400 - frameHeight * 2,
            frameWidth * 2, frameHeight * 2
        );
    }
}
