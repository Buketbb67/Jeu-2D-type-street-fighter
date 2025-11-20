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

    private Image background;            // Image du décor
    protected PlayerView playerView;     // Vue du joueur
    protected BotView botView;           // Vue du bot
    protected Player player;
    protected Bot bot;

    private Canvas canvas;
    private GraphicsContext gc;

    private Integer countdown = null;
    private String fightStartText = null;
    private String winnerText = null;

    private boolean debug = true;        // afficher les hitboxes pour debug

    // --- CONSTRUCTEUR ---
    public Fightview(Player player, Bot bot) {
        this.player = player;
        this.bot = bot;

        this.playerView = new PlayerView(player);
        this.botView = new BotView(bot);

        // Charger le background
        try {
            background = new Image(getClass().getResourceAsStream("/image/Fightplace.png"));
            if (background == null || background.isError()) {
                System.out.println("[Fightview] Erreur chargement background");
            }
        } catch (Exception e) {
            System.out.println("[Fightview] Exception chargement background : " + e.getMessage());
        }

        // Créer le canvas
        this.canvas = new Canvas(800, 600);
        this.gc = canvas.getGraphicsContext2D();
    }

    // --- METTRE À JOUR ---
    public void update(long now) {
        // Met à jour les animations du joueur et du bot
        playerView.update(now);
        botView.update(now);
    }

    // --- DESSINER TOUT ---
    public void render() {
        // Effacer l’écran
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Dessiner le background
        if (background != null) {
            gc.drawImage(background, 0, 0, canvas.getWidth(), canvas.getHeight());
        } else {
            gc.setFill(Color.LIGHTGRAY);
            gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        }

        double groundY = canvas.getHeight() - 50; // position du sol

        // Dessiner les personnages
        playerView.render(gc, groundY);
        botView.render(gc, groundY);

        // Dessiner les barres de vie
        drawHealthBar();

        // Affichage texte (countdown, fight start, winner)
        if (countdown != null) drawCountdown();
        if (fightStartText != null) drawFightStart();
        if (winnerText != null) drawWinner();

        // Hitboxes debug
        if (debug) drawHitboxes();
    }

    // --- CANVAS ---
    public Canvas getCanvas() {
        return canvas;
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
        gc.setFill(Color.RED);
        gc.fillRect(800 - 50 - bot.getHealth() * 2, 20, bot.getHealth() * 2, 20);

        gc.setFill(Color.WHITE);
        gc.fillText("BOT " + bot.getHealth(), 800 - 150, 60);
    }

    // --- COUNTDOWN ---
    private void drawCountdown() {
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(80));
        gc.fillText(countdown.toString(), 380, 250);
    }

    public void showCountdown(int seconds) {
        this.countdown = seconds;

        new Thread(() -> {
            try {
                while (countdown > 0) {
                    Thread.sleep(1000);
                    countdown--;
                }
                Thread.sleep(500);
                countdown = null;
                showFightStart();
            } catch (Exception ignored) {}
        }).start();
    }

    // --- TEXTE FIGHT START ---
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

    // --- TEXTE WINNER ---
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
        Rectangle2D pHurt = player.getHurtbox();
        if (pHurt != null) {
            gc.setStroke(Color.BLUE);
            gc.setLineWidth(3);
            gc.strokeRect(pHurt.getMinX(), pHurt.getMinY(), pHurt.getWidth(), pHurt.getHeight());
        }

        Rectangle2D pHit = player.getHitbox();
        if (pHit != null) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(3);
            gc.strokeRect(pHit.getMinX(), pHit.getMinY(), pHit.getWidth(), pHit.getHeight());
        }

        Rectangle2D bHurt = bot.getHurtbox();
        if (bHurt != null) {
            gc.setStroke(Color.BLUE);
            gc.strokeRect(bHurt.getMinX(), bHurt.getMinY(), bHurt.getWidth(), bHurt.getHeight());
        }

        Rectangle2D bHit = bot.getHitbox();
        if (bHit != null) {
            gc.setStroke(Color.RED);
            gc.strokeRect(bHit.getMinX(), bHit.getMinY(), bHit.getWidth(), bHit.getHeight());
        }
    }
}
