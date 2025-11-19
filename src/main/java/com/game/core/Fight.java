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

    protected boolean startedFight = false; 
    protected final long COUNTDOWN_DURATION = 3000; // 3 sec
    protected long countdownStart;
    protected AnimationTimer gameLoop; 

    // Constructor
    public Fight(Player player, Bot bot, Fightview fightView, Stage stage, StackPane root, Scene mainScene){
        this.player = player;
        this.bot = bot; 
        this.fightView = fightView; 

        this.stage = stage;
        this.root = root;
        this.mainScene = mainScene;
    }


    // ----------------------------------------------------------
    // --------------------- START FIGHT -------------------------
    // ----------------------------------------------------------
    public void startfight(){

        countdownStart = System.currentTimeMillis();
        startedFight = false; 

        gameLoop = new AnimationTimer(){
            @Override
            public void handle(long now){
                runGameLoop();
            }
        };

        gameLoop.start();
    }


    // ----------------------------------------------------------
    // --------------------- GAME LOOP ---------------------------
    // ----------------------------------------------------------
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


    // ----------------------------------------------------------
    // --------------------- COUNTDOWN ---------------------------
    // ----------------------------------------------------------
    private void handleCountdown() {

        long now = System.currentTimeMillis();
        long elapsed = now - countdownStart;

        if (elapsed < COUNTDOWN_DURATION) {
            int secondsLeft = 3 - (int)(elapsed / 1000);
            fightView.showCountdown(secondsLeft);
        } 
        else {
            startedFight = true;
            fightView.showFightStart();
            System.out.println("FIGHT !");
        }
    }


    // ----------------------------------------------------------
    // ----------------------- UPDATE ----------------------------
    // ----------------------------------------------------------
    public void update() {

        // Update characters
        player.update();
        bot.update();

        // Player hit / Bot hurt
        Rectangle2D playerHitbox = player.getHitbox();
        Rectangle2D botHurtbox = bot.getHurtbox();

        // Bot hit / Player hurt
        Rectangle2D botHitbox = bot.getHitbox();
        Rectangle2D playerHurtbox = player.getHurtbox();

        // ************ PLAYER → BOT ************
        if (playerHitbox != null && botHurtbox != null) {
            if (playerHitbox.intersects(botHurtbox)) {

                if (!player.hasAlreadyHit) {
                    bot.damage((int) player.getAttack().getDamage());
                    player.hasAlreadyHit = true;

                    System.out.println("BOT prend un coup ! Il reste : " + bot.getHealth());
                }
            }
        }

        // ************ BOT → PLAYER ************
        if (botHitbox != null && playerHurtbox != null) {
            if (botHitbox.intersects(playerHurtbox)) {

                if (!bot.hasAlreadyHit) {
                    player.damage((int) bot.getAttack().getDamage());
                    bot.hasAlreadyHit = true;

                    System.out.println("PLAYER prend un coup ! Il reste : " + player.getHealth());
                }
            }
        }

        // Reset des touches uniques par attaque
        if (!player.attackIsActive()) player.hasAlreadyHit = false;
        if (!bot.attackIsActive()) bot.hasAlreadyHit = false;
    }


    // ----------------------------------------------------------
    // --------------------- END FIGHT ---------------------------
    // ----------------------------------------------------------
    public void endFight(){
        
        gameLoop.stop();

        if (player.getHealth() <= 0) { 
            fightView.showWinner("BOT"); 
        }
        else if (bot.getHealth() <= 0) {
            fightView.showWinner("PLAYER");
        }
    }

    public boolean fightIsOver() {
        return player.getHealth() <= 0 || bot.getHealth() <= 0;
    }


    // ----------------------------------------------------------
    // ----------------------- REPLAY ----------------------------
    // ----------------------------------------------------------
    public void replay() {

        player.setHealth(100); //ajouter les setters dans char
        bot.setHealth(100);

        player.setX(100);
        bot.setX(100);;

        startedFight = false;

        startfight();
    }


    // ----------------------------------------------------------
    // ----------------------- MENU ------------------------------
    // ----------------------------------------------------------
    public void goBackMenu(){
        Menu.showMenu(stage, root, mainScene);
        stage.setScene(mainScene);
    }


    // ----------------------------------------------------------
    // ------------------------ QUIT -----------------------------
    // ----------------------------------------------------------
    public void quitGame(){
        System.exit(0);
    }
}