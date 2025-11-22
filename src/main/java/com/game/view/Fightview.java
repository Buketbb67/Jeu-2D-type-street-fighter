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

    private Image background;
    protected PlayerView playerView1;
    protected PlayerView playerView2; // joueur 2 pour multi
    protected BotView botView;         // uniquement pour solo

    protected Player player;
    protected Player player2;          // null si solo
    protected Bot bot;                 // null si multi

    private Canvas canvas;
    private GraphicsContext gc;

    private Integer countdown = null;
    private String fightStartText = null;
    private String winnerText = null;

    private boolean debug = true;

    // --- Constructeur SOLO ---
    public Fightview(Player player, Bot bot) {
        this.player = player;
        this.bot = bot;
        this.playerView1 = new PlayerView(player);
        this.botView = new BotView(bot);

        initCanvas();
        initPositions();
    }

    // --- Constructeur MULTI ---
    public Fightview(Player player1, Player player2) {
        this.player = player1;
        this.player2 = player2;
        this.playerView1 = new PlayerView(player);
        this.playerView2 = new PlayerView(player2);

        initCanvas();
        initPositions();
    }

    // --- Initialisation du canvas ---
    private void initCanvas() {
        try {
            this.background = new Image(getClass().getResourceAsStream("/image/Fight.png"));
        } catch (Exception e) {
            System.out.println("Fichier introuvable : /image/Fight.png");
        }

        this.canvas = new Canvas(1900, 1080);
        this.gc = canvas.getGraphicsContext2D();
    }

    // --- Positions initiales pour player/bot ou player1/player2 ---
    private void initPositions() {
        double canvasWidth = canvas.getWidth();
        double groundY = canvas.getHeight() - 50;

        int canvasW = (int) this.getCanvas().getWidth();

        if (bot != null) {
            // SOLO
            player.setX(100);
            player.setY(0);
            bot.setX(canvasW - 200); // casté en int
            bot.setY(0);
        } else if (player2 != null) {
            // MULTI
            player.setX(100);
            player.setY(0);
            player2.setX(canvasW - 200);
            player2.setY(0);
        }
    }
    // --- Rendu principal ---
    public void render() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (background != null) {
            gc.drawImage(background, 0, 0, canvas.getWidth(), canvas.getHeight());
        }

        double groundY = canvas.getHeight() - 50;

        if (bot != null) {
            // SOLO
            playerView1.render(gc, groundY);
            botView.render(gc, groundY);
        } else if (player2 != null) {
            // MULTI
            playerView1.render(gc, groundY);
            playerView2.render(gc, groundY);
        }

        drawHealthBar();
        if (countdown != null) drawCountdown();
        if (fightStartText != null) drawFightStart();
        if (winnerText != null) drawWinner();
        if (debug) drawHitboxes();
    }

    // --- Barre de vie ---
    private void drawHealthBar() {
        double offsetY = 50;
        double screenWidth = canvas.getWidth();

        // PLAYER1
        gc.setFill(Color.BLUE);
        gc.fillRect(50, offsetY, player.getHealth() * 4, 20);
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(18));
        gc.fillText("PLAYER 1 : " + player.getHealth(), 50, offsetY + 40);

        if (bot != null) {
            double botBarWidth = bot.getHealth() * 4;
            double botBarX = screenWidth - 50 - botBarWidth;
            gc.setFill(Color.RED);
            gc.fillRect(botBarX, offsetY, botBarWidth, 20);
            gc.setFill(Color.BLACK);
            gc.fillText("BOT : " + bot.getHealth(), screenWidth - 200, offsetY + 40);
        } else if (player2 != null) {
            double p2BarWidth = player2.getHealth() * 4;
            double p2BarX = screenWidth - 50 - p2BarWidth;
            gc.setFill(Color.RED);
            gc.fillRect(p2BarX, offsetY, p2BarWidth, 20);
            gc.setFill(Color.BLACK);
            gc.fillText("PLAYER 2 : " + player2.getHealth(), screenWidth - 200, offsetY + 40);
        }

        // VS
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(50));
        gc.fillText("VS", (screenWidth / 2) - 20, offsetY + 35);
    }

    // --- Countdown, Fight Start, Winner ---
    private void drawCountdown() {
        if (countdown == null) return; // plus de countdown à afficher
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(120));
        gc.fillText(countdown.toString(), canvas.getWidth() / 2 - 30, canvas.getHeight() / 2);
    }

    public void showCountdown(Integer seconds) { 
        this.countdown = seconds; 
    }

    // --- FIGHT ! ---
    public void showFightStart() { 
        this.fightStartText = "FIGHT !"; 
    }

    public void clearFightStartText() {
        this.fightStartText = null;
    }

    private void drawFightStart() { 
        if (fightStartText != null) {
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font(120));
            gc.fillText(fightStartText, canvas.getWidth()/2-50, canvas.getHeight()/2);
        }

        }
    private void drawWinner() { 
        if (winnerText != null) {
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font(60));
            gc.fillText(winnerText, 240, 300);
        }
    }

    // --- Hitboxes pour debug ---
    private void drawHitboxes() {
        double groundY = canvas.getHeight() - 50;
        if (playerView1 != null) drawPlayerHitboxes(playerView1, player, groundY);
        if (botView != null) drawBotHitboxes(botView, bot, groundY);
        if (playerView2 != null) drawPlayerHitboxes(playerView2, player2, groundY);
    }

    private void drawPlayerHitboxes(PlayerView pv, Player p, double groundY) {
        Rectangle2D hurt = pv.getHurtboxOnScreen(groundY);
        if (hurt != null) { gc.setStroke(Color.BLUE); gc.setLineWidth(5); gc.strokeRect(hurt.getMinX(), hurt.getMinY(), hurt.getWidth(), hurt.getHeight()); }
        if (p.isAttacking()) { 
            Rectangle2D hit = pv.getHitboxOnScreen(groundY); 
            if (hit != null) { gc.setStroke(Color.RED); gc.setLineWidth(5); gc.strokeRect(hit.getMinX(), hit.getMinY(), hit.getWidth(), hit.getHeight()); } 
        }
    }

    private void drawBotHitboxes(BotView bv, Bot b, double groundY) {
        Rectangle2D hurt = bv.getHurtboxOnScreen(groundY);
        if (hurt != null) { gc.setStroke(Color.BLUE); gc.setLineWidth(5); gc.strokeRect(hurt.getMinX(), hurt.getMinY(), hurt.getWidth(), hurt.getHeight()); }
        if (b.isAttacking()) { 
            Rectangle2D hit = bv.getHitboxOnScreen(groundY); 
            if (hit != null) { gc.setStroke(Color.RED); gc.setLineWidth(5); gc.strokeRect(hit.getMinX(), hit.getMinY(), hit.getWidth(), hit.getHeight()); } 
        }
    }

    // --- Update frames ---
    public void update(long now) {
        if (playerView1 != null) playerView1.update(now);
        if (playerView2 != null) playerView2.update(now);
        if (botView != null) botView.update(now);
    }

    public Canvas getCanvas() { return canvas; }
}
