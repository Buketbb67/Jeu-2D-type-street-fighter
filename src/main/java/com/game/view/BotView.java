package com.game.view;

import com.game.model.Animation;
import com.game.model.AnimationManager;
import com.game.model.Bot;

import javafx.scene.canvas.GraphicsContext;

public class BotView {

    private final Bot bot;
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

    public BotView(Bot bot) {
        this.bot = bot;
        this.animations = new AnimationManager(bot.getSpritePath());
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

        double drawX = bot.getX();
        double drawY = groundY - currentAnim.frameHeight * scale - bot.getY() * scale;

        double w = currentAnim.frameWidth * scale;
        double h = currentAnim.frameHeight * scale;

        boolean facingLeft = bot.getmoveleft();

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
}