package com.game.view;

import com.game.model.Bot;
import com.game.model.Player;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class Fightview extends StackPane {

    // --- RESSOURCES ---
    private Image background;

    protected PlayerView playerView; 
    protected BotView botView;

    protected Player player; 
    protected Bot bot; 

    // --- CANVAS ---
    private Canvas canvas;
    private GraphicsContext gc;

    // --- TEXTES / EVENEMENTS ---
    private Integer countdown = null;
    private String fightStartText = null;
    private String winnerText = null;

    // Mode debug (hitbox/hurtbox)
    private boolean debug = true;

    // CONSTRUCTEUR 

    public Fightview(Player player, Bot bot) {
        this.player = player;
        this.bot = bot;

        this.playerView = new PlayerView(player);
        this.botView = new BotView(bot);

        this.background = new Image("/image/Fightplace.png");

        this.canvas = new Canvas(800, 600);
        this.gc = canvas.getGraphicsContext2D();

        this.getChildren().add(canvas); // on ajoute le canva dans fightviw 
    }

    // --- FONCTION PRINCIPALE D'AFFICHAGE ---
    public void render() {

        // Nettoyage + décor
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.drawImage(background, 0, 0, canvas.getWidth(), canvas.getHeight());

        // Personnages
        playerView.render(gc, 12);
        botView.render(gc, 24);

        // Barres de vie
        drawHealthBar();

        // Compte à rebours
        if (countdown != null) {
            drawCountdown();
        }

        // Texte "FIGHT !"
        if (fightStartText != null) {
            drawFightStart();
        }

        // Texte gagnant
        if (winnerText != null) {
            drawWinner();
        }

        // Mode debug (hitbox + hurtbox)
        if (debug) {
            drawHitboxes();
        }
    }

    // --- BARRES DE VIE ---
    private void drawHealthBar() {
        // Joueur
        gc.setFill(Color.BLUE);
        gc.fillRect(50, 20, player.getHealth() * 2, 20);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(18));
        gc.fillText("PLAYER " + player.getHealth(), 50, 60);

        // Bot
        gc.setFill(Color.BLUE);
        gc.fillRect(800 - 50 - bot.getHealth() * 2, 20, bot.getHealth() * 2, 20);

        gc.setFill(Color.WHITE);
        gc.fillText("BOT " + bot.getHealth(), 800 - 150, 60);
    }

    // --- COMPTE À REBOURS ---
    public void showCountdown(int seconds) {
        this.countdown = seconds;
    }

    private void drawCountdown() {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(80));
        gc.fillText(countdown.toString(), 380, 250);
    }

    // --- TEXTE "FIGHT !" ---
    public void showFightStart() {
        this.fightStartText = "FIGHT !";

        new Thread(() -> {
            try { Thread.sleep(800); } catch (Exception ignored) {}
            fightStartText = null;
        }).start();
    }

    private void drawFightStart() {
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(60));
        gc.fillText(fightStartText, 320, 250);
    }

    // --- TEXTE GAGNANT ---
    public void showWinner(String winner) {
        this.winnerText = winner + " wins !";
    }

    private void drawWinner() {
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(60));
        gc.fillText(winnerText, 240, 300);
    }

    // --- HITBOXES DEBUG ---
    private void drawHitboxes() {

        // Player hurtbox 
        Rectangle2D pHurt = player.getHurtbox();
        if (pHurt != null) {
            gc.setStroke(Color.BLUE);
            gc.setLineWidth(2);
            gc.strokeRect(pHurt.getMinX(), pHurt.getMinY(), pHurt.getWidth(), pHurt.getHeight());
        }

        // Player hitbox 
        Rectangle2D pHit = player.getHitbox();
        if (pHit != null) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(2);
            gc.strokeRect(pHit.getMinX(), pHit.getMinY(), pHit.getWidth(), pHit.getHeight());
        }

        // Bot hurtbox 
        Rectangle2D bHurt = bot.getHurtbox();
        if (bHurt != null) {
            gc.setStroke(Color.BLUE);
            gc.strokeRect(bHurt.getMinX(), bHurt.getMinY(), bHurt.getWidth(), bHurt.getHeight());
        }

        // Bot hitbox 
        Rectangle2D bHit = bot.getHitbox();
        if (bHit != null) {
            gc.setStroke(Color.RED);
            gc.strokeRect(bHit.getMinX(), bHit.getMinY(), bHit.getWidth(), bHit.getHeight());
        }
    }

    // --- ACCÈS CANVAS ---
    public Canvas getCanvas() {
        return canvas;
    }

}