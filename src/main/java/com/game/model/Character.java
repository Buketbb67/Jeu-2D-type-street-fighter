package com.game.model;


import javafx.geometry.Rectangle2D;

public abstract class Character {

    protected Name name;
    protected Skin skin;
    protected Attack attack;

    protected int health;
    protected float height;
    protected float width;

    protected float positionX;
    protected float positionY;
    protected float velocityX;
    protected float velocityY = 0;

    protected float gravity = -0.15f;       // vers le bas
    protected float jumpStrength = 8f;    // vers le haut
    protected boolean jumpHeld = false;
    protected final float JUMP_FORCE = 5.0f;
    protected final float GRAVITY_FORCE = -0.20f;
    protected final float MAX_JUMP_HEIGHT = 60f;

    protected float screenWidth = 1900f; // valeur par défaut

    protected long jumpStartTime = 0;
    protected final long MAX_HOLD_TIME = 120; // maintien max en ms

    protected boolean isMoving = false;
    protected boolean onground = true;
    protected boolean isjumping = false;
    protected boolean isattacking = false;
    protected boolean moveright = false;
    protected boolean moveleft = false;
    protected float movespeed = 0;
    protected State state = State.IDLE;

    protected Gamepad gamepad;

    protected final float GROUND_LEVEL = 0; // le sol

    protected boolean facingRight = true; // le perso regarde à droite 
    
    // taille hitbox d'attaque 
    protected float attackWidth = 170f; 
    protected float attackHeight = 120f; 

    // l'endroit d'apparition de la hitbox de l'attaque par rapport 
    protected float attackOffsetX = 120f;
    protected float attackOffsetY = 80f; 

    public Character(Name name, int health, int x, int y) {
        this.name = name;
        this.positionX = x;
        this.positionY = y;
        this.health = health;
        this.attack = new Attack();
        this.width = 90;
        this.height = 90;
        this.movespeed = 3.0f;
    }
    public Name getName() {
        return name;
}

    public float getX() {
        return positionX;
    }

    public float getY() {
        return positionY;
    }
    public void setX(int x) {
        this.positionX = x;
}

    public void setY(float y) {
        this.positionY = y;
    }


    public void moveleft() {
        moveleft = true;
        facingRight = false;
        velocityX = -movespeed;
        state = State.MOVE;
        facingRight = false; 
    }

    public void moveright() {
        moveright = true;
        facingRight = true;
        velocityX = movespeed;
        state = State.MOVE;
    }

    public boolean isFacingRight(){ 
        return facingRight; 
    }

    public void jump() {
        if (onground) {
            onground = false;
            isjumping = true;
            jumpStartTime = System.currentTimeMillis(); 
            jumpHeld = true; 
            velocityY = jumpStrength; // vers le haut
            state = State.JUMP;
        }
    }

    public void releaseJump() {
        jumpHeld = false;
    }

    public void applyGravity() {

    if (!onground) {

        long held = System.currentTimeMillis() - jumpStartTime;

        if (jumpHeld && held < MAX_HOLD_TIME && positionY < MAX_JUMP_HEIGHT) {
            velocityY = JUMP_FORCE * 0.55f;
        } else {
            velocityY += GRAVITY_FORCE; // chute
        }
    }
}


    public void updatePosition() {
    positionY += velocityY;

    // limite haute 
    if (positionY > MAX_JUMP_HEIGHT) {
        positionY = MAX_JUMP_HEIGHT;
    }

    // toucher le sol
    if (positionY <= GROUND_LEVEL) {
        positionY = GROUND_LEVEL;
        onground = true;
        isjumping = false;
        velocityY = 0;

        if (!moveright && !moveleft && !isattacking) {
            state = State.IDLE;
        }
    }

    positionX += velocityX;

    // Limite horizontale (empêcher de sortir de l'écran)
    float screenWidth = 1600; // largeur du canvas
    if (positionX < 0) positionX = 0;
    if (positionX + width > screenWidth) positionX = (int)(screenWidth - width);
}



    public void startAttack(String attackType) {
        if (isattacking && state != State.JUMP) return;

        isattacking = true;
        state = State.ATTACK;
        velocityX = 0;
        moveright = false;
        moveleft = false;

        switch (attackType.toLowerCase()) {
            case "punch" -> attack.goPunch();
            case "kick" -> attack.goKick();
            case "heightkick" -> attack.goHeightKick();
            case "heightpunch" -> attack.goHeightPunch();
            case "speedkick" -> attack.goSpeedKick();
            case "speedpunch" -> attack.goSpeedPunch();
            default -> {
                System.out.println("Unknown attack type: " + attackType);
                isattacking = false;
            }
        }
    }

    public boolean attackIsActive() {
        return attack.getDamage() > 0;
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
        if (onground && !isattacking) {
            state = State.IDLE;
        }
    }

    public boolean collision(Character other) {
        boolean collideX = this.positionX < other.positionX + other.width &&
                           this.positionX + this.width > other.positionX;
        boolean collideY = this.positionY < other.positionY + other.height &&
                           this.positionY + this.height > other.positionY;
        return collideX && collideY;
    }

    public void damage(int amount) {
        health -= amount;
        if (health < 0) health = 0;
    }

    public void displayHealth() {
        System.out.println(name + " Health: " + health);
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
         this.health = health;
    }


    public boolean getisjumping() {
        return isjumping;
    }

    public boolean isAttacking() {
        return isattacking;
    }

    public State getState() {
        return state;
    }

    public float getHeight() {
        return height;
    }

    public float getWidth() {
        return width;
    }

    public Attack getAttack() {
        return attack;
    }

    public boolean isMoving() {
        return moveright || moveleft;
    }
    public boolean getmoveleft() {
        return moveleft;
    }

    // hurtbox est l'endroit auquel est touché le personnage 
    public Rectangle2D getHurtbox(){
        return new Rectangle2D(positionX, positionY, width, height);
    }

    // hitbox est une zone active seulement quand le perso attaque

    public Rectangle2D getHitbox(){
        if (!isAttacking() || !attackIsActive()) return null; 
    
    float hitboxhorizontal; // pour calculer la position horizontale de la hitbox = angle sup gauche hitbox 
    
    if(facingRight){ // si le perso regarde à droit 
        hitboxhorizontal = positionX + attackOffsetX; 
    } else { // si le perso regarde à gauche 
        hitboxhorizontal = positionX - attackOffsetX - attackWidth; 
    }

    // calcul de la position verticale hitbox 
    float hitboxvertical = positionY + attackOffsetY; 

    return new Rectangle2D(hitboxhorizontal, hitboxvertical, attackWidth, attackHeight);

    }

    public Gamepad getGamepad() {
        return gamepad;
    }

    public void setGamepad(Gamepad gamepad) {
        this.gamepad = gamepad;
    }

}