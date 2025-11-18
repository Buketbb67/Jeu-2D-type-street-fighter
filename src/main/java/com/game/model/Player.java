package com.game.model;

import java.util.HashSet;
import java.util.Set;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class Player extends Character {

    private final Set<KeyCode> keysPressed = new HashSet<>();
    private final String spritePath;
    private AnimationManager animations;
    
    public Player(Name name, int health, int x, int y) {
        this(name, health, x, y, "/default");
    }


    public Player(Name name, int health, int x, int y, String spritePath) {
        super(name, health, x, y);
        this.movespeed = 5.0f;
        this.spritePath = spritePath;
        this.animations = new AnimationManager(spritePath);
    }

   public void handleOnClick(KeyEvent e) {

        KeyCode code = e.getCode();

        if (keysPressed.contains(code)) return;

        keysPressed.add(code);

        if (code == KeyCode.UP ||
            code == KeyCode.Z ||
            code == KeyCode.SPACE) {
            jumpHeld = true;
            jumpStartTime = System.currentTimeMillis();
        }
    }



    public void onKeyReleased(KeyEvent e) {
        KeyCode code = e.getCode();
        keysPressed.remove(code);

        if (code == KeyCode.UP ||
            code == KeyCode.Z ||
            code == KeyCode.SPACE) {
            jumpHeld = false;
        }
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

        boolean jumpKey =
                keysPressed.contains(KeyCode.UP) ||
                keysPressed.contains(KeyCode.Z) ||
                keysPressed.contains(KeyCode.SPACE);

        boolean attackA = keysPressed.contains(KeyCode.A);
        boolean attackE = keysPressed.contains(KeyCode.E);
        boolean attack = attackA || attackE;

        // jump
        if (jumpKey && onground) {
            jump();
        }

        // priorité attaques en l'air 
        if (!onground && attack) {
            if (attackA) startAttack("heightpunch");
            else startAttack("heightkick");
        }

        //attaques rapides pendant déplacement
        else if (moving && attack) {
            if (attackA) startAttack("speedpunch");
            else startAttack("speedkick");
        }

        // attaques normales au sol 
        else if (attackA) {
            startAttack("punch");
        }

        else if (attackE) {
            startAttack("kick");
        }

        super.update();
    }

    public String getSpritePath() {
        return spritePath;
    } 

    public AnimationManager getAnimations() {
        return animations;
    }
   

}
