package com.game.model;

import java.util.HashSet;
import java.util.Set;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


public class Player extends Character {

    public boolean hasAlreadyHit = false; // pour eviter de toucher plusieurs fois par attaque 
    private final Set<KeyCode> keysPressed = new HashSet<>();

    public Player(Name name, int health, int x, int y) {
        super(name, health, x, y);
        this.movespeed = 5.0f;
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
    if (!moving) stopMoving();

  
    boolean jumpKey = keysPressed.contains(KeyCode.UP)
                   || keysPressed.contains(KeyCode.Z)
                   || keysPressed.contains(KeyCode.SPACE);
    if (jumpKey) jump();

    boolean leftOrRight = keysPressed.contains(KeyCode.LEFT) || keysPressed.contains(KeyCode.Q)
                       || keysPressed.contains(KeyCode.RIGHT) || keysPressed.contains(KeyCode.D);

    if ((keysPressed.contains(KeyCode.A) || keysPressed.contains(KeyCode.E)) && jumpKey) {
        if (keysPressed.contains(KeyCode.A))
            startAttack("heightpunch");
        else
            startAttack("heightkick");
        return;
    }

  
    if ((keysPressed.contains(KeyCode.A) || keysPressed.contains(KeyCode.E)) && leftOrRight) {
        if (keysPressed.contains(KeyCode.A))
            startAttack("speedpunch");
        else
            startAttack("speedkick");
        return;
    }

   
    if (keysPressed.contains(KeyCode.A)) {
        startAttack("punch");
        return;
    }

    if (keysPressed.contains(KeyCode.E)) {
        startAttack("kick");
        return;
    }
}
}

