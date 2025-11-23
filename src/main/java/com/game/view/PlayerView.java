package com.game.view;

import com.game.model.Animation;
import com.game.model.AnimationManager;
import com.game.model.Player;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

public class PlayerView {

    private final Player player;
    private final AnimationManager animations;

    private Animation currentAnim;
    private int frame = 0;
    private long last = 0;

    private final double scale = 5;

    // Durées des animations en nanosecondes
    private final long ATTACK_FRAME_TIME = 120_000_000;
    private final long MOVE_STEP_INTERVAL = 260_000_000;
    private final long IDLE_FRAME_TIME = 300_000_000;
    private final long JUMP_FRAME_TIME = 200_000_000;

    public PlayerView(Player player) {
        this.player = player;
        this.animations = new AnimationManager(player.getSpritePath());
        this.currentAnim = animations.idle;
    }

    // Change d'animation si nécessaire
    private void setAnim(Animation anim) {
        if (currentAnim != anim && anim != null) {
            currentAnim = anim;
            frame = 0;
            last = 0;
        }
    }

    // Retourne la durée d'une animation
    private long getAnimDuration(Animation anim) {
        if (anim == animations.punch || anim == animations.heightPunch || anim == animations.heightKick)
            return ATTACK_FRAME_TIME;
        if (anim == animations.move) return MOVE_STEP_INTERVAL;
        if (anim == animations.jump) return JUMP_FRAME_TIME;
        return IDLE_FRAME_TIME;
    }

    // Choix de l'animation selon l'état du joueur
    private void chooseAnimation() {

        if (player.getisjumping() && player.isAttacking()) {
            switch (player.getAttack().getType()) {
                case "heightpunch" -> setAnim(animations.heightPunch);
                case "heightkick" -> setAnim(animations.heightKick);
            }
            return;
        }

        if (player.getisjumping()) {
            setAnim(animations.jump);
            return;
        }

        if (player.isAttacking()) {
            switch (player.getAttack().getType()) {
                case "punch" -> setAnim(animations.punch);
                case "kick" -> setAnim(animations.kick);
                case "heightpunch" -> setAnim(animations.heightPunch);
                case "heightkick" -> setAnim(animations.heightKick);
            }
            return;
        }

        if (player.isMoving()) {
            setAnim(animations.move);
            return;
        }

        setAnim(animations.idle);
    }

    // Met à jour la frame selon le temps
    public void update(long now) {
        chooseAnimation();

        long duration = getAnimDuration(currentAnim);
        if (currentAnim == animations.move) {
            // Avance lentement pour le déplacement
            if (now - last > MOVE_STEP_INTERVAL) {
                frame = (frame + 1) % currentAnim.framecount;
                last = now;
            }
        } else if (now - last > duration) {
            frame = (frame + 1) % currentAnim.framecount;
            last = now;
        }
    }

    // Dessine le joueur sur le canvas
    public void render(GraphicsContext gc, double groundY) {
        if (currentAnim == null || currentAnim.sheet == null) return;

        int sx = currentAnim.getSX(frame);
        int sy = currentAnim.getSY(frame);

        double drawWidth = currentAnim.frameWidth * scale;
        double drawHeight = currentAnim.frameHeight * scale;

        double drawX = player.getX();
        double drawY = groundY - drawHeight - player.getY() * scale;

        boolean facingRight = player.isFacingRight();

        if (facingRight) {
            // Regarde à droite
            gc.drawImage(currentAnim.sheet, sx, sy, currentAnim.frameWidth, currentAnim.frameHeight,
                    drawX, drawY, drawWidth, drawHeight);
        } else {
            // Regarde à gauche
            gc.drawImage(currentAnim.sheet, sx + currentAnim.frameWidth, sy,
                    -currentAnim.frameWidth, currentAnim.frameHeight,
                    drawX, drawY, drawWidth, drawHeight);
        }
    }
        // Permet d'afficher un personnage à une position précise (utilisé dans le Menu)

    public void renderAt(GraphicsContext gc, double groundY, double centerX, double scaleOverride) {
        if (currentAnim == null || currentAnim.sheet == null) return;

        int sx = currentAnim.getSX(frame);
        int sy = currentAnim.getSY(frame);

        double drawWidth = currentAnim.frameWidth * scaleOverride;
        double drawHeight = currentAnim.frameHeight * scaleOverride;

        // Position centrée horizontalement
        double drawX = centerX - drawWidth / 2.0;
        double drawY = groundY - drawHeight;

        boolean facingRight = player.isFacingRight();

        if (facingRight) {
            gc.drawImage(currentAnim.sheet, sx, sy,
                    currentAnim.frameWidth, currentAnim.frameHeight,
                    drawX, drawY, drawWidth, drawHeight);
        } else {
            gc.drawImage(currentAnim.sheet, sx + currentAnim.frameWidth, sy,
                    -currentAnim.frameWidth, currentAnim.frameHeight,
                    drawX, drawY, drawWidth, drawHeight);
        }
    }

    public Rectangle2D getHurtboxOnScreen(double groundY) {
    if (currentAnim == null) return null;

    double drawWidth = currentAnim.frameWidth * scale;
    double drawHeight = currentAnim.frameHeight * scale;

    double drawX = player.getX();
    double drawY = groundY - drawHeight - player.getY() * scale;

    // Hurtbox = toute la largeur du personnage, hauteur = tout le sprite
    return new Rectangle2D(drawX, drawY, drawWidth, drawHeight);
}


// nv hitbox en fonction du type d'attaque
public Rectangle2D getHitboxOnScreen(double groundY) {

    if (!player.isAttacking() || player.getAttack() == null) return null;

    String type = player.getAttack().getType();
    double s = scale;

    // Hitboxes adaptées au scale pour rester proches du corps
    double width, height, offsetX, offsetY;

    switch (type) {

        case "punch" -> {
            width = 20 * s;
            height = 25 * s;
            offsetX = 25 * s;
            offsetY = -10 * s;
        }

        case "kick" -> {
            width = 30 * s;
            height = 20 * s;
            offsetX = 35 * s;
            offsetY = -5 * s;
        }

        case "heightpunch" -> {
            width = 22 * s;
            height = 35 * s;
            offsetX = 20 * s;
            offsetY = -40 * s;
        }

        case "heightkick" -> {
            width = 32 * s;
            height = 40 * s;
            offsetX = 30 * s;
            offsetY = -45 * s;
        }

        default -> {
            width = 20 * s;
            height = 25 * s;
            offsetX = 25 * s;
            offsetY = -10 * s;
        }
    }

    double drawWidth = currentAnim.frameWidth * s;
    double drawHeight = currentAnim.frameHeight * s;

    double baseX = player.getX();
    double baseY = groundY - drawHeight - player.getY() * s;

    boolean facingRight = player.isFacingRight();

    double hitX = facingRight ? baseX + offsetX : baseX - offsetX - width;
    double hitY = baseY + offsetY;

    return new Rectangle2D(hitX, hitY, width, height);
}



}