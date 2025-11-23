package com.game.model;

import com.game.core.ScreeenManager;
import com.game.sound.SoundManager;
import com.game.view.Fightview;

import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Fight {
    
    protected Fightview fightView; 
    protected Player player; 
    protected Player player2;
    protected Bot bot; 
    protected ScreeenManager screenManager;

    protected Stage stage;
    protected StackPane root;
    protected Scene mainScene;

    protected boolean startedFight = false; 
    protected final long COUNTDOWN_DURATION = 3000; // 3 sec
    protected long countdownStart;
    protected AnimationTimer gameLoop; 

    private boolean fightEnded = false; // pour afficher le gagnant une seule fois

    // --------------------- CONSTRUCTEURS ----------------------
    public Fight(Player player, Bot bot, Fightview fightView, Stage stage, StackPane root, Scene mainScene){
        this.player = player;
        this.bot = bot; 
        this.fightView = fightView; 
        this.stage = stage;
        this.root = root;
        this.mainScene = mainScene;
    }

    public Fight(Player player, Player player2, Fightview fightView, Stage stage, StackPane root, Scene mainScene){
        this.player = player;
        this.player2 = player2;
        this.fightView = fightView;
        this.stage = stage;
        this.root = root;
        this.mainScene = mainScene;
    }

    public void setScreenManager(ScreeenManager screenManager) {
    this.screenManager = screenManager;
}

    // --------------------- START FIGHT ------------------------
    public void startfight(){
        countdownStart = System.currentTimeMillis();
        startedFight = false;
        fightEnded = false;

        gameLoop = new AnimationTimer(){
            @Override
            public void handle(long now){
                runGameLoop(now);
            }
        };

        gameLoop.start();
    }

    // --------------------- GAME LOOP --------------------------
    private void runGameLoop(long now) {
        if (!startedFight) {
            handleCountdown();
            fightView.render();
            return;
        }

        // --- LOGIQUE DE COMBAT ---
        if (!fightIsOver()) {
            update(); // déjà met à jour player, bot et player2
        } else {
            if (!fightEnded) {
                endFight(); // afficher gagnant une seule fois
                fightEnded = true;
            }
        }

        // --- TOUJOURS mettre à jour les animations des vues ---
        fightView.update(now);

        // --- RENDER ---
        fightView.render();
}


    // --------------------- COUNTDOWN ---------------------------
    private void handleCountdown() {
    long now = System.currentTimeMillis();
    long elapsed = now - countdownStart;

    if (elapsed < COUNTDOWN_DURATION) {
        int secondsLeft = 3 - (int)(elapsed / 1000);
        fightView.showCountdown(secondsLeft);
    } else {
        if (!startedFight) {
            startedFight = true;
            SoundManager.getInstance().getSound().playFightMusic(); // joueur la musique du combat 
            // Efface le countdown
            fightView.showCountdown(null);

            // Affiche "FIGHT !"
            fightView.showFightStart("FIGHT !");

            // Le retire après 1 seconde
            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(e -> fightView.showFightStart(null));
            pause.play();
        }
    }
}


    // ----------------------- UPDATE ----------------------------
    public void update() {

        if (player2 == null) {
            // ---------------------- MODE SOLO ----------------------
            player.updatePlayer();
            bot.update();

            // Hitboxes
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

            // Reset attaques
            if (!player.attackIsActive()) player.hasAlreadyHit = false;
            if (!bot.attackIsActive()) bot.hasAlreadyHit = false;

        } else {
            // ---------------------- MODE MULTI ----------------------
            player.updatePlayer();
            player2.updatePlayer();

            // Hitboxes
            Rectangle2D player1Hitbox = player.getHitbox();
            Rectangle2D player2Hurtbox = player2.getHurtbox();
            Rectangle2D player2Hitbox = player2.getHitbox();
            Rectangle2D player1Hurtbox = player.getHurtbox();

            // PLAYER 1 → PLAYER 2
            if (player1Hitbox != null && player2Hurtbox != null && player1Hitbox.intersects(player2Hurtbox)) {
                if (!player.hasAlreadyHit) {
                    player2.damage((int) player.getAttack().getDamage());
                    player.hasAlreadyHit = true;
                    System.out.println("PLAYER 2 prend un coup ! Il reste : " + player2.getHealth());
                }
            }

            // PLAYER 2 → PLAYER 1
            if (player2Hitbox != null && player1Hurtbox != null && player2Hitbox.intersects(player1Hurtbox)) {
                if (!player2.hasAlreadyHit) {
                    player.damage((int) player2.getAttack().getDamage());
                    player2.hasAlreadyHit = true;
                    System.out.println("PLAYER 1 prend un coup ! Il reste : " + player.getHealth());
                }
            }

            // Reset attaques
            if (!player.attackIsActive()) player.hasAlreadyHit = false;
            if (!player2.attackIsActive()) player2.hasAlreadyHit = false;
        }
    }

    // --------------------- END FIGHT ---------------------------
   // ================== DANS Fight.java ==================

    private void endFight() {
        fightEnded = true; 
        
        String winnerName = null;  // ✅ Nom du personnage gagnant
        
        if (player2 == null) {
            // Mode SOLO : Player vs Bot
            if (player.getHealth() <= 0) {
                // Le bot gagne
                winnerName = bot.getName().name();  // "Aya", "Buket", etc.
            } else {
                // Le player gagne
                winnerName = player.getName().name();
            }
        } else {
            // Mode MULTI : Player vs Player
            if (player.getHealth() <= 0 && player2.getHealth() <= 0) {
                winnerName = "DRAW";  // Match nul
            } else if (player.getHealth() <= 0) {
                // Player 2 gagne
                winnerName = player2.getName().name();
            } else {
                // Player 1 gagne
                winnerName = player.getName().name();
            }
        }
        
        // Overlay semi-transparent
        StackPane overlay = new StackPane();
        overlay.setPrefSize(root.getWidth(), root.getHeight());
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.5);");
        
        // Label avec le nom du gagnant (nom enum directement, pas de conversion)
        Label winnerLabel = new Label(winnerName.toUpperCase() + " IS THE GOAT !");
        winnerLabel.setStyle(
            "-fx-font-size: 100px;" +
            "-fx-font-family: 'VT323', 'Consolas', monospace;" +
            "-fx-text-fill: linear-gradient(#005A9C, white);" +
            "-fx-font-weight: bold;" +
            "-fx-effect: dropshadow(gaussian, black, 40, 0.9, 4, 4)," +
                        "dropshadow(gaussian, #005A9C, 10, 0.9, -4, -4);"
        );
        
        overlay.getChildren().add(winnerLabel);
        StackPane.setAlignment(winnerLabel, Pos.CENTER);
        root.getChildren().add(overlay);
        
        // Retour au menu après 3 secondes
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> {
            root.getChildren().remove(overlay);
            SoundManager.getInstance().playMenuMusic();
            goBackMenu();
        });
        pause.play();
    }




    public boolean fightIsOver() {
        if (player2 == null) {
            return bot != null && (player.getHealth() <= 0 || bot.getHealth() <= 0);
        } else {
            return player.getHealth() <= 0 || player2.getHealth() <= 0;
        }
    }

    // ----------------------- REPLAY ----------------------------
    public void replay() {
        player.setHealth(100); 
        player.setX(100);

        if (bot != null) {
            bot.setHealth(100);
            bot.setX(100);
        }

        if (player2 != null) {
            player2.setHealth(100);
            player2.setX(100);
        }

        startedFight = false;
        fightEnded = false;

        startfight();
    }

    // ----------------------- MENU ------------------------------
    public void goBackMenu(){
        screenManager.showMenu();

    }

    // ------------------------ QUIT -----------------------------
    public void quitGame(){
        System.exit(0);
    }
}
