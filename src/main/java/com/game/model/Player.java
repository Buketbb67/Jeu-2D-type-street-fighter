package com.game.model;

import java.util.HashSet;
import java.util.Set;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class Player extends Character {

    public boolean hasAlreadyHit = false;
    private final Set<KeyCode> keysPressed = new HashSet<>();
    private final String spritePath;
    private AnimationManager animations;

    public Player(Name selectedCharacter) {
        super(selectedCharacter, 100, 100, 0); // health, position, etc.

        this.name = selectedCharacter;

        // Chemins des sprites selon personnage
        switch (selectedCharacter) {
            case Aya -> spritePath = "/Ryu/Ryu.png";
            case Buket -> spritePath = "/Sakura/Sakura-1.png";
            case Dims -> spritePath = "/Terry/terry.png";
            case Theo -> spritePath = "/Chunli/chunli.png";
            default -> spritePath = "/Ryu/Ryu.png";
        }

        this.positionX = 400;
        this.positionY = 0;
        this.health = 100;
        this.movespeed = 5.0f;

        this.animations = new AnimationManager(spritePath);
    }

    public String getSpritePath() {
        return spritePath;
    }

    public AnimationManager getAnimations() {
        return animations;
    }

    // -------------------
    // Gestion clavier
    // -------------------
    public void handleOnClick(KeyEvent e) {
        KeyCode code = e.getCode();
        if (!keysPressed.contains(code)) keysPressed.add(code);

        if (code == KeyCode.UP || code == KeyCode.Z || code == KeyCode.SPACE) {
            jumpHeld = true;
            jumpStartTime = System.currentTimeMillis();
        }
    }

    public void onKeyReleased(KeyEvent e) {
        KeyCode code = e.getCode();
        keysPressed.remove(code);

        if (code == KeyCode.UP || code == KeyCode.Z || code == KeyCode.SPACE) {
            jumpHeld = false;
        }
    }

    // -------------------
    // Mise à jour du joueur chaque frame
    // -------------------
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
        if (!moving) stopMoving();

        boolean jumpKey = keysPressed.contains(KeyCode.UP) || keysPressed.contains(KeyCode.Z) || keysPressed.contains(KeyCode.SPACE);
        if (jumpKey && onground) jump();

        // Attaques
        if (jumpKey && (keysPressed.contains(KeyCode.A) || keysPressed.contains(KeyCode.E))) {
            if (keysPressed.contains(KeyCode.A)) startAttack("heightpunch");
            else startAttack("heightkick");
        } else if ((keysPressed.contains(KeyCode.LEFT) || keysPressed.contains(KeyCode.RIGHT) || keysPressed.contains(KeyCode.Q) || keysPressed.contains(KeyCode.D))
                && (keysPressed.contains(KeyCode.A) || keysPressed.contains(KeyCode.E))) {
            if (keysPressed.contains(KeyCode.A)) startAttack("speedpunch");
            else startAttack("speedkick");
        } else if (keysPressed.contains(KeyCode.A)) {
            startAttack("punch");
        } else if (keysPressed.contains(KeyCode.E)) {
            startAttack("kick");
        }

        super.update();
    }
}
