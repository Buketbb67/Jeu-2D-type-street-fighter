package com.game.model;

import com.game.view.Fightview;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;

public class Fight {

    protected Player player;
    protected Bot bot;
    protected Fightview fightView;

    protected AnimationTimer gameLoop;
    protected boolean startedFight = false;
    protected long countdownStart;
    protected final long COUNTDOWN_DURATION = 3000; // 3 sec

    public Fight(Player player, Bot bot, Fightview fightView) {
        this.player = player;
        this.bot = bot;
        this.fightView = fightView;
    }

    public void startFight() {
        countdownStart = System.currentTimeMillis();
        startedFight = false;

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                runGameLoop();
            }
        };
        gameLoop.start();
    }

    private void runGameLoop() {
        if (!startedFight) {
            handleCountdown();
            return;
        }
        if (!fightIsOver()) {
            update();
            fightView.render();
        } else {
            endFight();
        }
    }

    private void handleCountdown() {
        long now = System.currentTimeMillis();
        long elapsed = now - countdownStart;

        if (elapsed < COUNTDOWN_DURATION) {
            int secondsLeft = 3 - (int)(elapsed / 1000);
            fightView.showCountdown(secondsLeft);
        } else {
            startedFight = true;
            fightView.showFightStart();
        }
    }

    public void update() {
        player.update();
        bot.update();

        Rectangle2D playerHitbox = player.getHitbox();
        Rectangle2D botHurtbox = bot.getHurtbox();
        Rectangle2D botHitbox = bot.getHitbox();
        Rectangle2D playerHurtbox = player.getHurtbox();

        if (playerHitbox != null && botHurtbox != null && playerHitbox.intersects(botHurtbox)) {
            if (!player.hasAlreadyHit) {
                bot.damage((int) player.getAttack().getDamage());
                player.hasAlreadyHit = true;
            }
        }

        if (botHitbox != null && playerHurtbox != null && botHitbox.intersects(playerHurtbox)) {
            if (!bot.hasAlreadyHit) {
                player.damage((int) bot.getAttack().getDamage());
                bot.hasAlreadyHit = true;
            }
        }

        if (!player.attackIsActive()) player.hasAlreadyHit = false;
        if (!bot.attackIsActive()) bot.hasAlreadyHit = false;
    }

    public boolean fightIsOver() {
        return player.getHealth() <= 0 || bot.getHealth() <= 0;
    }

    public void endFight() {
        gameLoop.stop();
        fightView.showWinner(player.getHealth() <= 0 ? "BOT" : "PLAYER");
    }
}
