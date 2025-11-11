package com.game.model;

public abstract class Character {

    protected Name name;
    protected Skin skin;
    protected Attack attack;

    protected int health;
    protected float height;
    protected float width;

    protected int positionX;
    protected int positionY;
    protected float velocityX;
    protected float velocityY = 0;
    protected float gravity = 0.98f; // acceleration vers le bas
    protected float jumpStrength = -10; // vitesse initiale vers le haut
 
    protected boolean onground = true;
    protected boolean isjumping = false;
    protected boolean isattacking = false;
    protected boolean moveright = false;
    protected boolean moveleft = false;
    protected float movespeed;  
    protected State state = State.IDLE;


    public Character(Name name, int health, int x, int y) {
        this.name = name;
        this.health = health;
        this.positionX = x;
        this.positionY = y;

        this.attack = new Attack();
        this.width = 50;
        this.height = 100;
    }


    public int getX () {
        return positionX;
    }

    public int getY () {
        return positionY;
    }

    public void moveleft() {
        moveleft = true;
        velocityX =- movespeed; // la vitesse hozizontale 
        state = State.MOVE;
    }

    public void moveright() {
        moveright = true;
        velocityX = movespeed;
        state = State.MOVE;
    }

    public void jump(){
        if (onground) {
            onground = false;
            isjumping = true;
            velocityY = jumpStrength; 
            state = State.JUMP;
        }
    }

    public void applyGravity() {
        if (!onground) {
            velocityY = velocityY + gravity;  
        }
    }

    public void updatePosition() {
        positionX += velocityX;
        positionY += velocityY;

        // quand le plaeyer touche le sol
        if (positionY >= 0) { // y = 0 est le sol
            positionY = 0;
            onground = true;
            isjumping = false;
            velocityY = 0;
            if (!moveright && !moveleft) {
                state = State.IDLE;
            }
        }
    }

    public void startAttack (String attackType){
        if (isattacking) {
            return; // ignore si deja en train d'attaquer
        }
        isattacking = true;
        state = State.ATTACK;

        //on désactive les deplacements pendant l'attaque 
        velocityX = 0;
        moveright = false;
        moveleft = false;

        switch (attackType.toLowerCase()) {
            case "punch"      -> attack.goPunch();
            case "kick"       -> attack.goKick();
            case "heightkick" -> attack.goHeightKick();
            case "heightpunch"-> attack.goHeightPunch();
            case "speedkick"  -> attack.goSpeedKick();
            case "speedpunch" -> attack.goSpeedPunch();
            default -> {
                System.out.println("Unknown attack type: " + attackType);
                isattacking = false;

            }
        }
    }

    public boolean attackIsActive() {
    return attack.getDamage() > 0; // si une attaque est active → damage > 0
}


    public void update() {
        applyGravity();
        updatePosition();
        attack.update();

        if (!attackIsActive()) {
        isattacking = false;
        if (onground && velocityX == 0) {
            state = State.IDLE;
        }
    }
    }

    public void stopMoving() {
        moveright = false;
        moveleft = false;
        velocityX = 0;
        if (onground) {
            state = State.IDLE;
        }
    }

    public boolean collision (Character other){
        boolean collideX = this.positionX < other.positionX + other.width &&
                   this.positionX + this.width > other.positionX;

        boolean collideY = this.positionY < other.positionY + other.height &&
                   this.positionY + this.height > other.positionY;

        return collideX && collideY;
    }

    public void damage (int amount){
        health = health - amount;
        if (health < 0) {
            health = 0;
        }
    }

    public void displayHealth (){
        System.out.println(name + " Health: " + health);
    }   

}






