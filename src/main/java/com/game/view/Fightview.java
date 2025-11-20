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
    this.background = new Image(getClass().getResourceAsStream("/image/Fight.png"));
    if (this.background.isError()) {
        System.out.println("ERREUR image : " + this.background.getException());
    } else {
        System.out.println("Background chargé : " + this.background.getWidth() + "x" + this.background.getHeight());
    }
} catch (Exception e) {
    System.out.println("Fichier introuvable : /image/Fight.png");
}


        this.canvas = new Canvas(1900, 1080);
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

    double offsetY = 50; // hauteur générale des barres

    double screenWidth = canvas.getWidth();

    // --- PLAYER HP (gauche) ---
    gc.setFill(Color.BLUE);
    gc.fillRect(50, offsetY, player.getHealth() * 4, 20);

    gc.setFill(Color.BLACK);
    gc.setFont(Font.font(18));
    gc.fillText("PLAYER : " + player.getHealth(), 50, offsetY + 40);


    // --- BOT HP (droite) ---
    double botBarWidth = bot.getHealth() * 4;
    double botBarX = screenWidth - 50 - botBarWidth;

    gc.setFill(Color.RED);
    gc.fillRect(botBarX, offsetY, botBarWidth, 20);

    gc.setFill(Color.BLACK);
    gc.fillText("BOT : " + bot.getHealth(), screenWidth - 200, offsetY + 40);


    // --- TEXTE VS AU CENTRE ---
    gc.setFill(Color.BLACK);
    gc.setFont(Font.font(50));

    String vsText = "VS";

    // position horizontale = centre de l’écran - légère correction
    double textWidthCorrection = 20; // ajuste finement si besoin
    double vsX = (screenWidth / 2) - textWidthCorrection;

    // position verticale juste en dessous des barres
    double vsY = offsetY + 35;

    gc.fillText(vsText, vsX, vsY);
}

    // --- COMPTE À REBOURS ---
  

    public void showCountdown(Integer seconds) {
    this.countdown = seconds; // juste mettre à jour la valeur
}

    private void drawCountdown() {
    if (countdown == null) return;

    gc.setFill(Color.BLACK);
    gc.setFont(Font.font(120));

    String text = countdown.toString();

    double x = canvas.getWidth() / 2 - 30; // centré approx
    double y = canvas.getHeight() / 2;

    gc.fillText(text, x, y);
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
        if (fightStartText == null) return;

    gc.setFill(Color.BLACK);
    gc.setFont(Font.font(120)); // plus grand pour être bien visible

    String text = fightStartText;

    double x = (canvas.getWidth() / 2) - 10;  // correction pour centrer
    double y = (canvas.getHeight() / 2);      // pile au milieu

    gc.fillText(text, x, y);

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
    // --- PLAYER ---
    // Hurtbox
    Rectangle2D pHurt = playerView.getHurtboxOnScreen(canvas.getHeight() - 50);
    if (pHurt != null) {
        gc.setStroke(Color.BLUE);
        gc.setLineWidth(5);
        gc.strokeRect(pHurt.getMinX(), pHurt.getMinY(), pHurt.getWidth(), pHurt.getHeight());
    }

    // Hitbox uniquement si le joueur attaque
    if (player.isAttacking()) {
        Rectangle2D pHit = playerView.getHitboxOnScreen(canvas.getHeight() - 50);
        if (pHit != null) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(5);
            gc.strokeRect(pHit.getMinX(), pHit.getMinY(), pHit.getWidth(), pHit.getHeight());
        }
    }

    // --- BOT ---
    // Hurtbox
    Rectangle2D bHurt = botView.getHurtboxOnScreen(canvas.getHeight() - 50);
    if (bHurt != null) {
        gc.setStroke(Color.BLUE);
        gc.setLineWidth(5);
        gc.strokeRect(bHurt.getMinX(), bHurt.getMinY(), bHurt.getWidth(), bHurt.getHeight());
    }

    // Hitbox uniquement si le bot attaque
    if (bot.isAttacking()) {
        Rectangle2D bHit = botView.getHitboxOnScreen(canvas.getHeight() - 50);
        if (bHit != null) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(5);
            gc.strokeRect(bHit.getMinX(), bHit.getMinY(), bHit.getWidth(), bHit.getHeight());
        }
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