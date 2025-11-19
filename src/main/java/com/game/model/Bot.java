package com.game.model;

import java.util.Random;

public class Bot extends Character{
    
    protected Random random = new Random(); 
    protected Attack attack; 
    protected State state; 
    protected Player player; 

    private final String spritePath = "/default";
    private AnimationManager animations;

    protected long lastDecisionTime = 0;
    protected static final long DECISION_INTERVAL = 500; // une décision toutes les demi secondes 

    public boolean hasAlreadyHit = false; // pour eviter de toucher plusieurs fois par attaque 

    // constructeur 


    public Bot(Name name, int health, int x, int y, Player player){
        super(name, health, x, y);
        this.attack = new Attack();
        this.state = State.IDLE; 
        this.player = player; 
        this.movespeed = 5.0f; 
        this.movespeed = 5.0f; 
    }

// le bot réagit aux actions du player 

private boolean reactToPlayer() {
    float distance = distanceToPlayer();

    // si le joueur attaque
    if (player.isAttacking()) {
    if (player.isAttacking()) {
        if (distance < 50) {        // quand trop proche alors bot va reculer
            moveleft();
            state = State.MOVE;
        } else if (distance > 120) { // quand trop loin alors le bot va s'approcher
            moveright();
            state = State.MOVE;
        }
        return true;
    }

    // Si le joueur saute on attaque si le bot est proche
    if (player.getisjumping() && distance < 100) {
    if (player.getisjumping() && distance < 100) {
        attack.goHeightKick();
        state = State.ATTACK;
        return true;
    }

    // si le joueur avance, reculer si trop proche, sinon rester
    if (player.velocityX > 0) { // zero c'est quand le joueur ne bouge pas 
        if (distance < 60) {   // trop proche
            moveleft();
            state = State.MOVE;
            return true;
        }
    }

    // si le joueur recule, le bot avance si trop loin
    if (player.velocityX < 0) {
        if (distance > 100) {  // trop loin
            moveright();
            state = State.MOVE;
            return true;
        }
    }

    return false; 
}


// calculer distance entre bot et player 

private float distanceToPlayer(){
    return Math.abs(player.getX() - this.getX()); // distance absolue
}


public void attackBasedOnDistance() {
    float distance = distanceToPlayer();

    // trop loin donc le bot s'approche
    if (distance > 150) {
        moveright(); // le bot se rapproche du joueur
        state = State.MOVE;
        return;
    }

    // joueur à portée = attaque stratégique
    int chance = random.nextInt(100);
    if (chance < 80) { 
        if (distance < 50) {           // très proche = coup de poing
            attack.goPunch();
        } else if (distance < 70) {    // proche = coup de pied
            attack.goKick();
        } else if (distance < 90) {    // distance moyenne = coup de poing rapide
            attack.goSpeedPunch();
        } else if (distance < 110) {   // un peu plus loin = coup de pied rapide
            attack.goSpeedKick();
        } else if (distance < 130) {   // encore plus loin = coup de poing en l'air
            attack.goHeightPunch();
        } else {                        // presque à la limite = coup de pied en l'air
            attack.goHeightKick();
        }
    } else { 
        // 20% du temps = attaque aléatoire
        chooserandomattack();
    }

    state = State.ATTACK;
}


// quelle action attaquer ou se deplacer 

public void decideaction(){

float distance = distanceToPlayer(); 

// attaquer si on est assez proche 
if (distance < 150) {
    attackBasedOnDistance();
    return; 
}

// sinon on fait des mouvements en random 
int proba = random.nextInt(100); // generer un nbr aleatoire pour creer des proba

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

// decider de l'attaque random

public void chooserandomattack(){

    if (state == State.ATTACK && attackIsActive()) return; // si une attaque est déjà en cours, le bot ne peut pas en lancer une autre cf boolean dans character

    int proba = random.nextInt(6); // pour choisir en random une attaque parmi les 6

    switch(proba) {
        case 0 -> attack.goPunch(); 
        case 1 -> attack.goKick(); 
        case 2 -> attack.goHeightKick();
        case 3 -> attack.goHeightPunch();
        case 4 -> attack.goSpeedKick();
        case 5 -> attack.goSpeedPunch(); 
    }
    state = State.ATTACK; // permet de gerer l'animation par la suite 
    System.out.println("le bot attaque avec un " + getCurrentAttackName());

}

// cette methode c'est juste pour le print de choose random attack pour faire les verif 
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
public void update(){
    
    super.update();

    long now = System.currentTimeMillis();

    // si le bot attaque, pas de decision prise 
    if (attackIsActive()){
        return; 
    }

    // bot react aux actions joueur 

    if(reactToPlayer()){
        return;
    }
    
    // si une demi seconde est passé, on prend une nouvelle décision 
    if (now - lastDecisionTime >= DECISION_INTERVAL){
            decideaction();
            lastDecisionTime = now; 
        }

    
    switch (state) {
        
        case MOVE -> { // il ne bouge pas en continu
        }

        case ATTACK -> {
            attack.update(); // maj timer attaque
            if(!attackIsActive()){
                state = State.IDLE; // on passe en mode idle apres l'attaque
            }
        }

        case IDLE -> { // il ne bouge pas 

        }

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