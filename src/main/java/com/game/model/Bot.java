package com.game.model;

import java.util.Random;

public class Bot extends Character {

    protected Random random = new Random();
    protected Attack attack;
    protected State state;
    protected Player player;

    private final String spritePath = "/default";
    private AnimationManager animations;

    protected long lastDecisionTime = 0;
    protected static final long DECISION_INTERVAL = 500; // une décision toutes les demi-secondes

    public boolean hasAlreadyHit = false; // pour éviter de toucher plusieurs fois par attaque

    // Constructeur
    public Bot(Name name, int health, int x, int y, Player player) {
        super(name, health, x, y);
        this.attack = new Attack();
        this.state = State.IDLE;
        this.player = player;
        this.movespeed = 5.0f;
    }

    // Le bot réagit aux actions du joueur
    private boolean reactToPlayer() {
        float distance = distanceToPlayer();

        // Si le joueur attaque
        if (player.isAttacking()) {
            if (distance < 50) {        // trop proche → reculer
                moveleft();
                state = State.MOVE;
            } else if (distance > 120) { // trop loin → s'approcher
                moveright();
                state = State.MOVE;
            }
            return true;
        }

        // Si le joueur saute → attaque si proche
        if (player.getisjumping() && distance < 100) {
            attack.goHeightKick();
            state = State.ATTACK;
            return true;
        }

        // Si le joueur avance → reculer si trop proche
        if (player.velocityX > 0 && distance < 60) {
            moveleft();
            state = State.MOVE;
            return true;
        }

        // Si le joueur recule → avancer si trop loin
        if (player.velocityX < 0 && distance > 100) {
            moveright();
            state = State.MOVE;
            return true;
        }

        return false;
    }

    // Calculer distance entre bot et player
    private float distanceToPlayer() {
        return Math.abs(player.getX() - this.getX()); // distance absolue
    }

    // Attaque en fonction de la distance
    public void attackBasedOnDistance() {
        float distance = distanceToPlayer();

        // Trop loin → le bot s'approche
        if (distance > 150) {
            moveright();
            state = State.MOVE;
            return;
        }

        // Joueur à portée → attaque stratégique
        int chance = random.nextInt(100);
        if (chance < 80) {
            if (distance < 50) attack.goPunch();            // très proche
            else if (distance < 70) attack.goKick();       // proche
            else if (distance < 90) attack.goSpeedPunch(); // distance moyenne
            else if (distance < 110) attack.goSpeedKick();
            else if (distance < 130) attack.goHeightPunch();
            else attack.goHeightKick();
        } else {
            // 20% du temps → attaque aléatoire
            chooserandomattack();
        }

        state = State.ATTACK;
    }

    // Décider quelle action réaliser
    public void decideaction() {
        float distance = distanceToPlayer();

        // Attaquer si assez proche
        if (distance < 150) {
            attackBasedOnDistance();
            return;
        }

        // Sinon mouvements aléatoires
        int proba = random.nextInt(100);

        if (proba < 30) {
            moveleft();
            state = State.MOVE;
        } else if (proba < 60) {
            moveright();
            state = State.MOVE;
        } else if (proba < 75) {
            jump();
            state = State.JUMP;
        } else {
            state = State.IDLE;
        }
    }

    // Décider d'une attaque aléatoire
    public void chooserandomattack() {
        if (state == State.ATTACK && attackIsActive()) return; // une attaque est déjà en cours

        int proba = random.nextInt(6); // choisir une attaque parmi 6
        switch (proba) {
            case 0 -> attack.goPunch();
            case 1 -> attack.goKick();
            case 2 -> attack.goHeightKick();
            case 3 -> attack.goHeightPunch();
            case 4 -> attack.goSpeedKick();
            case 5 -> attack.goSpeedPunch();
        }

        state = State.ATTACK;
        System.out.println("Le bot attaque avec un " + getCurrentAttackName());
    }

    // Nom de l'attaque actuelle (pour debug)
    private String getCurrentAttackName() {
        if (attack.getDamage() == attack.punchDamage) return "Punch";
        if (attack.getDamage() == attack.kickDamage) return "Kick";
        if (attack.getDamage() == attack.heightkickDamage) return "High Kick";
        if (attack.getDamage() == attack.heightpunchDamage) return "High Punch";
        if (attack.getDamage() == attack.speedkickDamage) return "Speed Kick";
        if (attack.getDamage() == attack.speedpunchDamage) return "Speed Punch";
        return "Rien";
    }

    @Override
    public void update() {
        super.update();

        long now = System.currentTimeMillis();

        // Si le bot attaque, pas de nouvelle décision
        if (attackIsActive()) return;

        // Le bot réagit aux actions du joueur
        if (reactToPlayer()) return;

        // Nouvelle décision toutes les demi-secondes
        if (now - lastDecisionTime >= DECISION_INTERVAL) {
            decideaction();
            lastDecisionTime = now;
        }

        switch (state) {
            case MOVE -> { /* le bot bouge via moveleft/moveright */ }
            case ATTACK -> {
                attack.update(); // mise à jour timer attaque
                if (!attackIsActive()) state = State.IDLE;
            }
            case IDLE -> { /* le bot ne bouge pas */ }
            default -> {}
        }
    }

    public String getSpritePath() {
        return spritePath;
    }

    public AnimationManager getAnimations() {
        return animations;
    }
}
