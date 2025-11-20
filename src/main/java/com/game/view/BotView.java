package com.game.view;

import com.game.model.Animation;
import com.game.model.AnimationManager;
import com.game.model.Bot;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class BotView {

    private final Bot bot;
    private final AnimationManager animations;

    private Animation currentAnim;
    private int frame = 0;
    private long last = 0;
private Image currentFrame;

    private final double scale = 1.5;

    // Durées des animations
    private final long ATTACK_FRAME_TIME = 120_000_000;
    private final long MOVE_STEP_INTERVAL = 260_000_000;
    private final long IDLE_FRAME_TIME = 300_000_000;
    private final long JUMP_FRAME_TIME = 200_000_000;

    public BotView(Bot bot) {
        this.bot = bot;
        this.animations = new AnimationManager(bot.getSpritePath());
        this.currentAnim = animations.idle;
    }




public Image getCurrentFrame() {
    return currentFrame;
}



    // Change d'animation
    private void setAnim(Animation anim) {
        if (currentAnim != anim && anim != null) {
            currentAnim = anim;
            frame = 0;
            last = 0;
        }
    }

    private long getAnimDuration(Animation anim) {
        if (anim == animations.punch || anim == animations.heightPunch || anim == animations.heightKick)
            return ATTACK_FRAME_TIME;
        if (anim == animations.move) return MOVE_STEP_INTERVAL;
        if (anim == animations.jump) return JUMP_FRAME_TIME;
        return IDLE_FRAME_TIME;
    }

    private void chooseAnimation() {

        if (bot.getisjumping() && bot.isAttacking()) {
            switch (bot.getAttack().getType()) {
                case "heightpunch" -> setAnim(animations.heightPunch);
                case "heightkick" -> setAnim(animations.heightKick);
            }
            return;
        }

        if (bot.getisjumping()) {
            setAnim(animations.jump);
            return;
        }

        if (bot.isAttacking()) {
            switch (bot.getAttack().getType()) {
                case "punch" -> setAnim(animations.punch);
                case "kick" -> setAnim(animations.kick);
            }
            return;
        }

        if (bot.isMoving()) {
            setAnim(animations.move);
            return;
        }

        setAnim(animations.idle);
    }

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
    }

    public void render(GraphicsContext gc, double groundY) {
        if (currentAnim == null || currentAnim.sheet == null) return;

        int sx = currentAnim.getSX(frame);
        int sy = currentAnim.getSY(frame);

        double drawWidth = currentAnim.frameWidth * scale;
        double drawHeight = currentAnim.frameHeight * scale;

        double drawX = bot.getX();
        double drawY = groundY - drawHeight - bot.getY() * scale;

        boolean facingLeft = bot.getmoveleft();

        if (!facingLeft) {
            gc.drawImage(currentAnim.sheet, sx, sy, currentAnim.frameWidth, currentAnim.frameHeight,
                    drawX, drawY, drawWidth, drawHeight);
        } else {
            gc.drawImage(currentAnim.sheet, sx + currentAnim.frameWidth, sy,
                    -currentAnim.frameWidth, currentAnim.frameHeight,
                    drawX, drawY, drawWidth, drawHeight);
        }
    }

}
