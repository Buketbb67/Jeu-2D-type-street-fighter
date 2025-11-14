package com.game.model;

import java.util.Random;

public class Bot extends Character{

    protected Random random = new Random(); 
    protected Character character; 
    protected Attack attack; 
    protected State state; 
    protected Player player; 

    protected long lastDecisionTime = 0;
    protected static final long DECISION_INTERVAL = 500; // une décision toutes les demi secondes 

// constructeur 
    public Bot(Name name, int health, int x, int y, Player player){
        super(name, health, x, y);
        this.attack = new Attack();
        this.state = State.IDLE; 
        this.player = player; 
    }

// le bot réagit aux actions du player 
private boolean reactToPlayer(){
    // si le joueur attaque, le bot recule
    if(player.isattacking() && distanceToPlayer() < 80){
        moveleft();
        state = State.MOVE;
        return true; 
    }
    // si le joueur saute, le bot attaque 
    if (player.isjumping()){
        attack.goHeightKick(); 
        state = State.ATTACK;
        return true; 
    }

    // si le joueur avance, le bot recul 

    if (player.velocityX > 0){
        moveleft();
        state = State.MOVE;
        return true; 
    }

    // si le joueur recul, le bot avance 

    if (player.velocityX < 0){
        moveright();
        state = State.MOVE;
        return true; 
    }

    return false; 
}

// calculer distance 
private float distanceToPlayer(){
    return Math.abs(player.getX() - this.getX()); // distance absolue
}

// attaquer en fonction de la disance 

public void attackBasedOnDistance(){

    float distance = distanceToPlayer();

    if (distance < 50) { // proche donc coup de poing 
        attack.goPunch();
    } else if (distance < 100) { // moins proche donc coup de poing en l'air 
        attack.goHeightPunch(); 
    } else if (distance < 120) { // encore moins proche donc coup de pied en l'air
        attack.goHeightKick();
    } else if (distance < 150) { // encore plus loin donc coup de poing rapide
        attack.goSpeedPunch();
    } else { // s'il est bcp trop loin, il s'approche du player 
        moveright();
        state = State.MOVE; 
    }

    state = State.ATTACK; 

}

public void decideaction(){

int proba = random.nextInt(100); // generer un nbr aleatoire pour creer des proba

if (proba < 20) {
    moveleft();
    state = State.MOVE;
} else if (proba < 30) {
    jump(); 
    state = State.JUMP; 
} else if (proba < 50) {
    moveright();
    state = State.MOVE;
} else if (proba < 80) {
    chooserandomattack();
    state = State.ATTACK; 
} else {
    state = State.IDLE; 
}

}

// decider de l'attaque si c'est l'action choisi 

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

}

