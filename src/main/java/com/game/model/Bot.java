package com.game.model;

import java.util.Random;

public class Bot extends Character{

    protected Random random = new Random(); 
    protected Character character; 
    protected Attack attack; 
    protected State state; 

// constructeur 
    public Bot(Name name, int health, int x, int y){
        super(name, health, x, y);
        this.attack = new Attack();
        this.state = State.IDLE; 
    }

// decider l'action en fonction action du joueur 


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

// rajouter la vitesse d'attaque en mode prise de décision toutes les secondes 
// tester 
