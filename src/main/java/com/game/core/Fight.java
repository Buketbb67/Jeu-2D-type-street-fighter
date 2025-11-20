package com.game.core;

import com.game.menu.Menu;
import com.game.model.Bot;
import com.game.model.Player;
import com.game.view.Fightview;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Fight {

    protected Fightview fightView; 
    protected Player player; 
    protected Bot bot; 

    protected Stage stage;
    protected StackPane root;
    protected Scene mainScene;

    protected ScreenManager screenManager;
    protected Menu menu;

    protected boolean startedFight = false; 
    protected final long COUNTDOWN_DURATION = 3000; // 3 sec
    protected long countdownStart;
    protected AnimationTimer gameLoop; 

    // -------------------------
    // Constructor
    // -------------------------
    public Fight(Player player, Bot bot, Fightview fightView, Stage stage, StackPane root, Scene mainScene,
                 ScreenManager screenManager, Menu menu) {
        this.player = player;
        this.bot = bot;
        this.fightView = fightView;

        this.stage = stage;
        this.root = root;
        this.mainScene = mainScene;

        this.screenManager = screenManager;
        this.menu = menu;
    }

    // -------------------------
    // Start fight
    // -------------------------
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

    // -------------------------
    // Game loop
    // -------------------------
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

    // -------------------------
    // Countdown
    // -------------------------
    private void handleCountdown() {
        long now = System.currentTimeMillis();
        long elapsed = now - countdownStart;

        if (elapsed < COUNTDOWN_DURATION) {
            int secondsLeft = 3 - (int)(elapsed / 1000);
            fightView.showCountdown(secondsLeft);
        } else {
            startedFight = true;
            fightView.showFightStart();
            System.out.println("FIGHT !");
        }
    }

    // -------------------------
    // Update characters
    // -------------------------
    public void update() {
        player.update();
        bot.update();

        Rectangle2D playerHitbox = player.getHitbox();
        Rectangle2D botHurtbox = bot.getHurtbox();

        Rectangle2D botHitbox = bot.getHitbox();
        Rectangle2D playerHurtbox = player.getHurtbox();

        // PLAYER → BOT
        if (playerHitbox != null && botHurtbox != null && playerHitbox.intersects(botHurtbox)) {
            if (!player.hasAlreadyHit) {
                bot.damage((int) player.getAttack().getDamage());
                player.hasAlreadyHit = true;
                System.out.println("BOT prend un coup ! Il reste : " + bot.getHealth());
            }
        }

        // BOT → PLAYER
        if (botHitbox != null && playerHurtbox != null && botHitbox.intersects(playerHurtbox)) {
            if (!bot.hasAlreadyHit) {
                player.damage((int) bot.getAttack().getDamage());
                bot.hasAlreadyHit = true;
                System.out.println("PLAYER prend un coup ! Il reste : " + player.getHealth());
            }
        }

        // Reset des touches uniques par attaque
        if (!player.attackIsActive()) player.hasAlreadyHit = false;
        if (!bot.attackIsActive()) bot.hasAlreadyHit = false;
    }

    // -------------------------
    // End fight
    // -------------------------
    public void endFight() {
        gameLoop.stop();

        if (player.getHealth() <= 0) {
            fightView.showWinner("BOT");
        } else if (bot.getHealth() <= 0) {
            fightView.showWinner("PLAYER");
        }
    }

    // -------------------------
    // Fight over ?
    // -------------------------
    public boolean fightIsOver() {
        return player.getHealth() <= 0 || bot.getHealth() <= 0;
    }

    // -------------------------
    // Replay fight
    // -------------------------
    public void replay() {
        player.setHealth(100);
        bot.setHealth(100);

        player.setX(100);
        bot.setX(600);

        startedFight = false;
        startFight();
    }

    // -------------------------
    // Back to menu
    // -------------------------
    public void goBackMenu() {
        gameLoop.stop();
        if (screenManager != null && menu != null) {
            screenManager.showMenu(); // Affiche le menu via ScreenManager
            stage.setScene(mainScene);
        }
    }

    // -------------------------
    // Quit game
    // -------------------------
    public void quitGame() {
        System.exit(0);
    }
}
