package com.game.model; 

import java.util.HashSet;
import java.util.Set;

import com.game.sound.SoundManager;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class Player extends Character {

    public boolean hasAlreadyHit = false;
    private final Set<KeyCode> keysPressed = new HashSet<>();
    private final String spritePath;
    private AnimationManager animations;

    private SoundManager soundManager;

    public Player(Name name, int health, int x, int y) {
        this(name, health, x, y, "/default");
    }

    public Player(Name selected) {
        super(selected, 100, 100, 0);

        this.name = selected;

        String path = "default";

        switch (selected) {
            case Aya -> path = "Chunli";
            case Buket -> path = "Sakura";
            case Dims -> path = "Terry";
            case Theo -> path = "Ryu";
        }

        this.spritePath = path;
        this.health = 100;
        this.movespeed = 3.0f;
        this.animations = new AnimationManager(spritePath);
    }

    public Player(Name name, int health, int x, int y, String spritePath) {
        super(name, health, x, y);
        this.movespeed = 3.0f;
        this.spritePath = spritePath;
        this.animations = new AnimationManager(spritePath);
    }

    public void handleOnClick(KeyEvent e) {
        KeyCode code = e.getCode();
        Gamepad gp = getGamepad();

        // Filtrer : accepter seulement les touches de notre gamepad
        if (gp != null && !gp.contains(code)) {
            System.out.println("[Player] Touche " + code + " ignoree (pas dans gamepad)");
            return;
        }

        if (keysPressed.contains(code)) return;
        keysPressed.add(code);
        
        System.out.println("[Player] Touche ajoutee: " + code + ", Total touches: " + keysPressed.size());

        // Gestion du saut avec toutes les touches possibles
        if (gp != null && code == gp.jump) {
            jumpHeld = true;
            jumpStartTime = System.currentTimeMillis();
        }
    }

    public void onKeyReleased(KeyEvent e) {
        KeyCode code = e.getCode();
        keysPressed.remove(code);
        
        Gamepad gp = getGamepad();
        if (gp != null && code == gp.jump) {
            jumpHeld = false;
        }
    }

    public void updatePlayer() {
        Gamepad gp = getGamepad();
        if (gp == null) {
            System.err.println("[Player] ERREUR: Gamepad null dans updatePlayer");
            return;
        }
        
        boolean moving = false;

        // Deplacements avec le gamepad
        if (keysPressed.contains(gp.right)) {
            moveright();
            moving = true;
        }

        if (keysPressed.contains(gp.left)) {
            moveleft();
            moving = true;
        }

        if (!moving) {
            stopMoving();
        }

        // Saut avec le gamepad
        boolean jumpKey = keysPressed.contains(gp.jump);

        if (jumpKey && onground) {
            jump();
        }

        // Deplacement actif
        boolean movingKeys = keysPressed.contains(gp.left) || keysPressed.contains(gp.right);
        
        // Detection des touches d'attaque
        boolean punchPressed = keysPressed.contains(gp.punch);
        boolean kickPressed = keysPressed.contains(gp.kick);
        
        System.out.println("[Player] Jump=" + jumpKey + ", Moving=" + movingKeys + ", Punch=" + punchPressed + ", Kick=" + kickPressed);

        // LOGIQUE DES ATTAQUES avec touches dynamiques
        if (jumpKey && (punchPressed || kickPressed)) {
            // Attaques en l'air
            if (punchPressed) {
                System.out.println("[Player] Declenchement heightpunch");
                startAttack("heightpunch");
            } else {
                System.out.println("[Player] Declenchement heightkick");
                startAttack("heightkick");
            }
        }
        else if (movingKeys && (punchPressed || kickPressed)) {
            // Attaques en mouvement
            if (punchPressed) {
                System.out.println("[Player] Declenchement speedpunch");
                startAttack("speedpunch");
            } else {
                System.out.println("[Player] Declenchement speedkick");
                startAttack("speedkick");
            }
        }
        else if (punchPressed) {
            // Punch simple
            System.out.println("[Player] Declenchement punch");
            startAttack("punch");
        }
        else if (kickPressed) {
            // Kick simple
            System.out.println("[Player] Declenchement kick");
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

    // Bruitages 

    @Override
    public void jump() {
        super.jump();
        SoundManager.getInstance().playJumpEffect();
    }

    @Override
    public void startAttack(String attackName) {
        super.startAttack(attackName);

        switch (attackName) {
            case "punch" -> SoundManager.getInstance().playPunchEffect();
            case "kick" -> SoundManager.getInstance().playKickEffect();
            case "heightpunch" -> SoundManager.getInstance().playPunchEffect();
            case "heightkick" -> SoundManager.getInstance().playKickEffect();
            case "speedpunch" -> SoundManager.getInstance().playPunchEffect();
            case "speedkick" -> SoundManager.getInstance().playKickEffect();
        }
    }
}