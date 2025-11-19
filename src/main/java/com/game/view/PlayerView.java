package com.game.view;

import com.game.model.Animation;
import com.game.model.AnimationManager;
import com.game.model.Player;

import javafx.scene.canvas.GraphicsContext;

public class PlayerView {

    private final Player player;
    private final AnimationManager animations;

    private Animation currentAnim;
    private int frame = 0;
    private long last = 0;

    private final double scale = 3.0;

    private final long ATTACK_FRAME_TIME = 120_000_000;
    private final long MOVE_STEP_INTERVAL = 260_000_000; // marche plus lente
    private final long IDLE_FRAME_TIME = 300_000_000;
    private final long JUMP_FRAME_TIME = 200_000_000;

    private boolean moveStepReady = true;

    public PlayerView(Player player) {
        this.player = player;
        this.animations = new AnimationManager(player.getSpritePath());
        this.currentAnim = animations.idle;
    }

    private void setAnim(Animation anim) {
        if (currentAnim != anim && anim != null) {
            currentAnim = anim;
            frame = 0;
            last = 0;
            moveStepReady = true;
        }
    }

    private long getAnimDuration(Animation anim) {
        if (anim == animations.punch || anim == animations.heightPunch ||  anim == animations.heightKick)
           
            return ATTACK_FRAME_TIME;

        if (anim == animations.move)
            return MOVE_STEP_INTERVAL;

        if (anim == animations.jump)
            return JUMP_FRAME_TIME;

        return IDLE_FRAME_TIME;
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

        if (player.isMoving()) {
            setAnim(animations.move);
            return;
        }

        setAnim(animations.idle);
    }

    public void update(long now) {

        chooseAnimation();

        // pas step pour le run  avancer une frame par interval
        if (currentAnim == animations.move) {
            if (now - last > MOVE_STEP_INTERVAL) {
                frame = (frame + 1) % currentAnim.framecount;
                last = now;
            }
            return;
        }

        // idle/jump/attack : avance par timer normal
        long dur = getAnimDuration(currentAnim);
        if (now - last > dur) {
            frame = (frame + 1) % currentAnim.framecount;
            last = now;
        }
    }

    public void render(GraphicsContext gc, double groundY) {

        int sx = currentAnim.getSX(frame);
        int sy = currentAnim.getSY(frame);

        double drawX = player.getX();
        double drawY = groundY - currentAnim.frameHeight * scale - player.getY() * scale;

        double w = currentAnim.frameWidth * scale;
        double h = currentAnim.frameHeight * scale;

        boolean facingLeft = player.getmoveleft();

        if (!facingLeft) {
            gc.drawImage(currentAnim.sheet, sx, sy, 
                    currentAnim.frameWidth, currentAnim.frameHeight,
                    drawX, drawY, w, h);
        } else {
            gc.drawImage(currentAnim.sheet, sx + currentAnim.frameWidth, sy,
                    -currentAnim.frameWidth, currentAnim.frameHeight,
                    drawX, drawY, w, h);
        }
    }

    /**
     * Render the current animation centered on centerX with a custom scale.
     * Useful for selection preview where we want the character bigger and centered.
     */
    public void renderAt(GraphicsContext gc, double groundY, double centerX, double customScale) {

        int sx = currentAnim.getSX(frame);
        int sy = currentAnim.getSY(frame);

        double drawWidth = currentAnim.frameWidth * customScale;
        double drawHeight = currentAnim.frameHeight * customScale;

        double drawX = centerX - drawWidth / 2.0;
        double drawY = groundY - drawHeight - player.getY() * customScale;

        // Désactiver le lissage pour préserver un rendu pixel-art net
        try { gc.setImageSmoothing(false); } catch (Exception ignored) {}

        gc.drawImage(
                currentAnim.sheet,
                sx, sy,
                currentAnim.frameWidth, currentAnim.frameHeight,
                drawX, drawY,
                drawWidth,
                drawHeight
        );

        try { gc.setImageSmoothing(true); } catch (Exception ignored) {}
    }

    /**
     * Compatibilité : render sans groundY utilise la hauteur du canvas comme groundY.
     */
    public void render(GraphicsContext gc) {
        double groundY = gc.getCanvas() != null ? gc.getCanvas().getHeight() : 600;
        render(gc, groundY);
    }
}
