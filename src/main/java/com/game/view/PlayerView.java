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

    public PlayerView(Player player) {
        this.player = player;
        this.animations = new AnimationManager();
        this.currentAnim = animations.idle;
    }

    private void chooseAnimation() {

        boolean jumping = player.getisjumping();

        if (jumping && player.isAttacking()) {

            String type = player.getAttack().getType();

            if (type.equals("heightpunch")) {
                currentAnim = animations.heightPunch;
                return;
            }

            if (type.equals("heightkick")) {
                currentAnim = animations.heightKick;
                return;
            }
        }

        if (jumping) {
            currentAnim = animations.jump;
            return;
        }

        if (player.isAttacking()) {

            String type = player.getAttack().getType();

            if (type.equals("punch")) currentAnim = animations.punch;
            else if (type.equals("kick")) currentAnim = animations.kick;
            else if (type.equals("speedpunch")) currentAnim = animations.speedPunch;
            else if (type.equals("speedkick")) currentAnim = animations.speedKick;
            else if (type.equals("heightpunch")) currentAnim = animations.heightPunch;
            else if (type.equals("heightkick")) currentAnim = animations.heightKick;

            return;
        }

        currentAnim = animations.idle;
    }

    public void update(long now) {

        chooseAnimation();

        if (now - last > currentAnim.frameDuration) {
            frame = (frame + 1) % currentAnim.framecount;
            last = now;
        }
    }

    public void render(GraphicsContext gc, double groundY) {

        int sx = currentAnim.getSX(frame);
        int sy = currentAnim.getSY(frame);

        double drawX = player.getX();
        double drawY = groundY - currentAnim.frameHeight * scale - player.getY() * scale;

        gc.drawImage(
                currentAnim.sheet,
                sx, sy,
                currentAnim.frameWidth, currentAnim.frameHeight,
                drawX, drawY,
                currentAnim.frameWidth * scale,
                currentAnim.frameHeight * scale
        );
    }
}
