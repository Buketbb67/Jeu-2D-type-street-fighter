package com.game.view;

import com.game.model.Bot;
import com.game.model.Player;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class Fightview {

    // --- RESSOURCES ---
    private Image background;
    protected PlayerView playerView; 
    protected BotView botView;
    protected Player player; 
    protected Bot bot; 

    // --- CANVAS ---
    private Canvas canvas;
    private GraphicsContext gc;

    // --- TEXTE / EVENEMENTS ---
    private Integer countdown = null;
    private String fightStartText = null;
    private String winnerText = null;

    // Mode debug pour hitbox/hurtbox
    private boolean debug = true;

    // --- CONSTRUCTEUR ---
    public Fightview(Player player, Bot bot) {
        this.player = player;
        this.bot = bot;

        this.playerView = new PlayerView(player);
        this.botView = new BotView(bot);

        // Chargement du background
       try {
    this.background = new Image(getClass().getResourceAsStream("/image/Fightplace.png"));
    if (this.background.isError()) {
        System.out.println("ERREUR image : " + this.background.getException());
    } else {
        System.out.println("Background chargé : " + this.background.getWidth() + "x" + this.background.getHeight());
    }
} catch (Exception e) {
    System.out.println("Fichier introuvable : /image/Fightplace.png");
}


        this.canvas = new Canvas(800, 600);
        this.gc = canvas.getGraphicsContext2D();
    }

    // --- AFFICHAGE PRINCIPAL ---
    public void render() {

    gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

    if (background != null) {
        gc.drawImage(background, 0, 0, canvas.getWidth(), canvas.getHeight());
    }

    // SOL RÉEL EN BAS
    double groundY = canvas.getHeight() - 50;

    playerView.render(gc, groundY);
    botView.render(gc, groundY);

    drawHealthBar();

    if (countdown != null) drawCountdown();
    if (fightStartText != null) drawFightStart();
    if (winnerText != null) drawWinner();
    if (debug) drawHitboxes();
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

        new Thread(() -> {
            try {
                while (countdown > 0) {
                    Thread.sleep(1000);
                    countdown--;
                }
                Thread.sleep(500);
                countdown = null;   // ÉTEINT le compte à rebours
                showFightStart();   // Lance FIGHT !
            } catch (Exception ignored) {}
        }).start();
    }




    private void drawCountdown() {
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(80));
        gc.fillText(countdown.toString(), 380, 250);
    }

    // --- TEXTE "FIGHT !" ---
    public void showFightStart() {
        this.fightStartText = "FIGHT !";

        // Disparaît après 0.8s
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
            gc.setLineWidth(5);
            gc.strokeRect(pHurt.getMinX(), pHurt.getMinY(), pHurt.getWidth(), pHurt.getHeight());
        }

        // Player hitbox
        Rectangle2D pHit = player.getHitbox();
        if (pHit != null) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(5);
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

    // --- ACCÈS AU CANVAS ---
    public Canvas getCanvas() {
        return canvas;
    }
    public void update(long now) { //declencher le mouvement 
        playerView.update(now);
        botView.update(now);
}


}
