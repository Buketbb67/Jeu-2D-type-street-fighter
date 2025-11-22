package com.game.model;

import java.util.Random;

import com.game.sound.SoundManager;

public class Bot extends Character {

    protected Random random = new Random();
    protected Attack attack;
    protected State state;
    protected Player player;

    private final String spritePath = "Sakura"; // le perso par défaut est Ryu 
    private AnimationManager animations;

    protected long lastDecisionTime = 0;
    protected static final long DECISION_INTERVAL = 200; // 5 décisions par seconde

    public boolean hasAlreadyHit = false; // pour éviter de toucher plusieurs fois par attaque

    // Constructeur
    public Bot(Name name, int health, int x, int y, Player player) {
        super(name, health, x, y);
        this.attack = new Attack();
        this.state = State.IDLE;
        this.player = player;
        this.movespeed = 5.0f;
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
            System.out.println(chance);
            if (distance < 50) attack.goPunch();            // très proche
            else if (distance < 70) startAttack("kick");       // proche
            else if (distance < 90) startAttack("speedpunch"); // distance moyenne
            else if (distance < 110) startAttack("speedkick");
            else if (distance < 130) startAttack("heightpunch");
            else startAttack("heightkick");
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
            case 0 -> startAttack("punch");
            case 1 -> startAttack("kick");
            case 2 -> startAttack("heightkick");
            case 3 -> startAttack("heightpunch");
            case 4 -> startAttack("speedkick");
            case 5 -> startAttack("speedpunch");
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

        attack.update(); // maj de l'attaque 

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
            case MOVE -> { /* le bot bouge */ }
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

// bruitages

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