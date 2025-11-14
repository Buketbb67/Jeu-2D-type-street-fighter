package com.game.model;

public class Player extends Character {

    // pour simplifier, on met la vitesse horizontale publique
    public int velocityX = 0;

    // états du joueur
    private boolean attacking = false;
    private boolean jumping = false;

    // constructeur
    public Player(Name name, int health, int x, int y) {
        super(name, health, x, y);
    }

    // getter pour savoir si le joueur attaque
    public boolean isattacking() {
        return attacking;
    }

    // setter pour changer l'état d'attaque
    public void setAttacking(boolean attacking) {
        this.attacking = attacking;
    }

    // getter pour savoir si le joueur saute
    public boolean isjumping() {
        return jumping;
    }

    // setter pour changer l'état de saut
    public void setJumping(boolean jumping) {
        this.jumping = jumping;
    }

    // getter pour la position X (utilisé par le Bot)
    @Override
    public int getX() {
        return super.getX();
    }

    // setter pour velocityX
    public void setVelocityX(int vx) {
        this.velocityX = vx;
    }

}
