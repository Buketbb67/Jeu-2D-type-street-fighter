package com.game.view;

import com.game.model.Animation;
import com.game.model.AnimationManager;
import com.game.model.Player;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

/**
 * Classe responsable d'afficher un joueur à l'écran avec ses animations.
 */
public class PlayerView {

    private final Player player;                  // Le joueur associé
    private final AnimationManager animations;    // Gestionnaire d'animations
    private Animation currentAnim;                // Animation actuelle
    private int frame = 0;                         // Frame actuelle
    private long last = 0;                         // Temps de la dernière frame
    private final double scale = 5;                // Échelle par défaut
    private Image currentFrame;                    // Image de la frame actuelle

    // Durée des animations en nanosecondes
    private final long ATTACK_FRAME_TIME = 120_000_000;
    private final long MOVE_STEP_INTERVAL = 260_000_000;
    private final long IDLE_FRAME_TIME = 300_000_000;
    private final long JUMP_FRAME_TIME = 200_000_000;

    public PlayerView(Player player) {
        this.player = player;
        this.animations = player.getAnimations();
        this.currentAnim = animations.idle;
    }

    // ----------------------
    // Choix et gestion animations
    // ----------------------
    private void setAnim(Animation anim) {
        if (currentAnim != anim && anim != null) {
            currentAnim = anim;
            frame = 0;
            last = 0;
        }
    }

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
        if (player.isMoving()) setAnim(animations.move);
        else setAnim(animations.idle);
    }

    private long getAnimDuration(Animation anim) {
        if (anim == animations.punch || anim == animations.heightPunch || anim == animations.heightKick)
            return ATTACK_FRAME_TIME;
        if (anim == animations.move) return MOVE_STEP_INTERVAL;
        if (anim == animations.jump) return JUMP_FRAME_TIME;
        return IDLE_FRAME_TIME;
    }

    // ----------------------
    // Mise à jour de la frame
    // ----------------------
    public void update(long now) {
        chooseAnimation();

        long duration = getAnimDuration(currentAnim);
        if (currentAnim == animations.move) {
            if (now - last > MOVE_STEP_INTERVAL) {
                frame = (frame + 1) % currentAnim.framecount;
                last = now;
            }
        } else if (now - last > duration) {
            frame = (frame + 1) % currentAnim.framecount;
            last = now;
        }

        // Met à jour l'image actuelle
        if (currentAnim != null && currentAnim.sheet != null) {
            currentFrame = new WritableImage(
                    currentAnim.sheet.getPixelReader(),
                    currentAnim.getSX(frame),
                    currentAnim.getSY(frame),
                    currentAnim.frameWidth,
                    currentAnim.frameHeight
            );
        }
    }

    // ----------------------
    // Dessine le joueur sur le canvas
    // ----------------------
    public void render(GraphicsContext gc, double groundY) {
        renderAt(gc, groundY, player.getX(), scale);
    }

    /**
     * Dessine le joueur à une position spécifique et avec une échelle personnalisée.
     * Utile pour les aperçus dans le menu.
     */
   
    public void renderAt(GraphicsContext gc, double groundY, double centerX, double scale) {
        if (currentFrame == null) return;

        double drawWidth = currentAnim.frameWidth * scale;
        double drawHeight = currentAnim.frameHeight * scale;
        double drawX = centerX - drawWidth / 2; // centrer le personnage
        double drawY = groundY - drawHeight - player.getY() * scale;

        boolean facingLeft = player.getmoveleft();

        if (!facingLeft) {
            gc.drawImage(currentFrame, drawX, drawY, drawWidth, drawHeight);
        } else {
            gc.save();
            gc.translate(drawX + drawWidth, drawY);
            gc.scale(-1, 1);
            gc.drawImage(currentFrame, 0, 0, drawWidth, drawHeight);
            gc.restore();
        }
    }

}
