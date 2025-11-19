package com.game.model; 

import java.util.HashSet;
import java.util.Set;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


public class Player extends Character {

    public boolean hasAlreadyHit = false; // pour eviter de toucher plusieurs fois par attaque 
    private final Set<KeyCode> keysPressed = new HashSet<>();
    private final String spritePath;
    private AnimationManager animations;

    
    public Player(Name name, int health, int x, int y) {
        this(name, health, x, y, "/default");
    }

    // constructeur pour GameManager
    public Player(Object selectedCharacter) {
        super(Name.Aya, 100, 100, 0); // valeurs par défaut temporaires

        // On suppose que selectedCharacter est de type Name
        Name name;
        if (selectedCharacter instanceof Name) {
            name = (Name) selectedCharacter;
        } else {
            name = Name.Aya;
        }
        this.name = name;

        // Définir stats et sprite en fonction du personnage choisi
        int health = 100;
        int startX = 100;
        float startY = 0;
        String spritePath = "/default/";

        switch (name) {
            case Aya -> {
                health = 100;
                spritePath = "Ryu/anim.json";
            }
            case Buket -> {
                health = 100;
                spritePath = "Sakura/anim.json";
            }
            case Dims -> {
                health = 100;
                spritePath = "Terry/anim.json";
            }
            case Theo -> {
                health = 100;
                spritePath = "Chunli/anim.json";
            }

            default -> {
            }
        }

        this.health = health;
        this.positionX = startX;
        this.positionY = startY;
        this.movespeed = 5.0f;
        this.spritePath = spritePath;
        this.animations = new AnimationManager(spritePath);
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

        if (!moving) {
            stopMoving();
        }

        boolean jumpKey =
                keysPressed.contains(KeyCode.UP) ||
                keysPressed.contains(KeyCode.Z) ||
                keysPressed.contains(KeyCode.SPACE);

        if (jumpKey && onground) {
            jump();
        }

        boolean LR = keysPressed.contains(KeyCode.LEFT) || keysPressed.contains(KeyCode.Q) || keysPressed.contains(KeyCode.RIGHT) || keysPressed.contains(KeyCode.D);

                  
        if (jumpKey && (keysPressed.contains(KeyCode.A) || keysPressed.contains(KeyCode.E))) {
            if (keysPressed.contains(KeyCode.A)) startAttack("heightpunch");
            else startAttack("heightkick");
        }

        else if (LR && (keysPressed.contains(KeyCode.A) || keysPressed.contains(KeyCode.E))) {
            if (keysPressed.contains(KeyCode.A)) startAttack("speedpunch");
            else startAttack("speedkick");
        }

        else if (keysPressed.contains(KeyCode.A)) {
            startAttack("punch");
        }

        else if (keysPressed.contains(KeyCode.E)) {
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
