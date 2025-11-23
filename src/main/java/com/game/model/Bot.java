package com.game.model;

import java.util.Random;

import com.game.sound.SoundManager;

public class Bot extends Character {

    protected Random random = new Random();
    protected Attack attack;
    protected State state;
    protected Player player;

    private final String spritePath;  // 
    private AnimationManager animations;

    protected long lastDecisionTime = 0;
    protected static final long DECISION_INTERVAL = 200;

    public boolean hasAlreadyHit = false;

    // constructeur avec name
    public Bot(Name name, int health, int x, int y, Player player) {
        super(name, health, x, y);
        this.attack = new Attack();
        this.state = State.IDLE;
        this.player = player;
        this.movespeed = 5f;
        
        
        String path = "default";
        
        switch (name) {
            case Aya -> path = "Chunli";
            case Buket -> path = "Sakura";
            case Dims -> path = "Terry";
            case Theo -> path = "Ryu";
        }
        
        this.spritePath = path;
        this.animations = new AnimationManager(spritePath);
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
            startAttack("heightkick");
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
        return Math.abs(player.getX() - this.getX());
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
            if (distance < 50) attack.goPunch();
            else if (distance < 70) startAttack("kick");
            else if (distance < 90) startAttack("speedpunch");
            else if (distance < 110) startAttack("speedkick");
            else if (distance < 130) startAttack("heightpunch");
            else startAttack("heightkick");
        } else {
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
        if (state == State.ATTACK && attackIsActive()) return;

        int proba = random.nextInt(6);
        switch (proba) {
            case 0 -> startAttack("punch");
            case 1 -> startAttack("kick");
            case 2 -> startAttack("heightkick");
            case 3 -> startAttack("heightpunch");
            case 4 -> startAttack("speedkick");
            case 5 -> startAttack("speedpunch");
        }

        state = State.ATTACK;
    }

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
        attack.update();

        long now = System.currentTimeMillis();

        if (attackIsActive()) return;
        if (reactToPlayer()) return;

        if (now - lastDecisionTime >= DECISION_INTERVAL) {
            decideaction();
            lastDecisionTime = now;
        }

        switch (state) {
            case MOVE -> { }
            case ATTACK -> {
                attack.update();
                if (!attackIsActive()) state = State.IDLE;
            }
            case IDLE -> { }
            default -> {}
        }
    }

    public String getSpritePath() {
        return spritePath;
    }

    public AnimationManager getAnimations() {
        return animations;
    }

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