package com.game.view;

import com.game.model.Bot;
import com.game.model.Player;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

// Affiche le combat (joueurs, barres de vie, etc.)
public class Fightview {

    private Image background;
    protected PlayerView playerView1;
    protected PlayerView playerView2;
    protected BotView botView;

    protected Player player;
    protected Player player2;
    protected Bot bot;

    private Canvas canvas;
    private GraphicsContext gc;

    private Integer countdown = null;
    private String fightStartText = null;
    private String winnerText = null;

    private boolean debug = true;

    // ================== CONSTRUCTEURS ==================

    // Mode SOLO (joueur vs bot)
    public Fightview(Player player, Bot bot) {
        this.player = player;
        this.bot = bot;
        this.playerView1 = new PlayerView(player);
        this.botView = new BotView(bot);

        initCanvas();
        initPositions();
    }

    // Mode MULTI (joueur vs joueur)
    public Fightview(Player player1, Player player2) {
        this.player = player1;
        this.player2 = player2;
        this.playerView1 = new PlayerView(player);
        this.playerView2 = new PlayerView(player2);

        initCanvas();
        initPositions();
    }

    // ================== INITIALISATION ==================

    // Créer le canvas
    private void initCanvas() {
        try {
            this.background = new Image(getClass().getResourceAsStream("/image/Fight.png"));
        } catch (Exception e) {
            System.out.println("Fichier introuvable : /image/Fight.png");
        }

        javafx.stage.Screen screen = javafx.stage.Screen.getPrimary();
        Rectangle2D bounds = screen.getVisualBounds();

        this.canvas = new Canvas(bounds.getWidth(), bounds.getHeight());
        this.gc = canvas.getGraphicsContext2D();
    }

    // Positionner les personnages
    private void initPositions() {
        int canvasW = (int) this.getCanvas().getWidth();

        if (bot != null) {
            // Solo : joueur à gauche, bot à droite
            player.setX(100);
            player.setY(0);
            bot.setX(canvasW - 200);
            bot.setY(0);
        } else if (player2 != null) {
            // Multi : P1 à gauche, P2 à droite
            player.setX(100);
            player.setY(0);
            player2.setX(canvasW - 200);
            player2.setY(0);
        }
    }

    // ================== RENDU PRINCIPAL ==================

    public void render() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Fond
        if (background != null) {
            gc.drawImage(background, 0, 0, canvas.getWidth(), canvas.getHeight());
        }

        double groundY = canvas.getHeight() - 50;

        // Dessiner les personnages
        if (bot != null) {
            playerView1.render(gc, groundY);
            botView.render(gc, groundY);
        } else if (player2 != null) {
            playerView1.render(gc, groundY);
            playerView2.render(gc, groundY);
        }

        // UI
        drawHealthBar();
        if (countdown != null) drawCountdown();
        if (fightStartText != null) drawFightStart();
        if (winnerText != null) drawWinner();
        if (debug) drawHitboxes();
    }

    // ================== BARRES DE VIE ==================

    private void drawHealthBar() {
        double offsetY = 40;
        double screenWidth = canvas.getWidth();

        gc.setFont(Font.font("Consolas", 22));

        // ===== JOUEUR 1 (gauche) =====
        double p1Width = player.getHealth() * 4;

        gc.setFill(Color.web("#005A9C"));
        gc.fillRect(48, offsetY, p1Width, 26);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(4);
        gc.strokeRect(48, offsetY, 400, 26);

        // Nom du perso P1
        String p1Label = player.getName().name() + " : " + player.getHealth();
        gc.setFill(Color.WHITE);
        gc.fillText(p1Label, 50, offsetY + 50);

        // ===== JOUEUR 2 / BOT (droite) =====
        double p2HealthWidth;
        String p2Label;

        if (bot != null) {
            p2HealthWidth = bot.getHealth() * 4;
            // Nom du perso bot
            p2Label = bot.getName().name() + " : " + bot.getHealth();
        } else {
            p2HealthWidth = player2.getHealth() * 4;
            // Nom du perso P2
            p2Label = player2.getName().name() + " : " + player2.getHealth();
        }

        double p2X = screenWidth - 48 - 400;

        gc.setFill(Color.web("#005A9C"));
        gc.fillRect(p2X + (400 - p2HealthWidth), offsetY, p2HealthWidth, 26);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(4);
        gc.strokeRect(p2X, offsetY, 400, 26);

        gc.setFill(Color.WHITE);
        gc.fillText(p2Label, p2X, offsetY + 50);

        // VS au milieu
        gc.setFill(Color.BLUE);
        gc.setFont(Font.font("Monospaced", 50));
        gc.fillText("VS", (screenWidth / 2) - 25, offsetY + 40);
    }

    // ================== COUNTDOWN / FIGHT / WINNER ==================

    private void drawCountdown() {
        if (countdown == null) return;

        gc.setFill(Color.WHITE);
        gc.setStroke(Color.web("#005A9C"));
        gc.setLineWidth(6);
        gc.setFont(Font.font("Consolas", 150));

        String txt = countdown.toString();
        double x = canvas.getWidth() / 2 - 40;
        double y = canvas.getHeight() / 2;

        gc.fillText(txt, x, y);
        gc.strokeText(txt, x, y);
    }

    public void showCountdown(Integer seconds) {
        this.countdown = seconds;
    }

    public void showFightStart(String text) {
        this.fightStartText = text;
    }

    private void drawFightStart() {
        if (fightStartText == null) return;

        gc.setFill(Color.WHITE);
        gc.setStroke(Color.web("#005A9C"));
        gc.setLineWidth(8);
        gc.setFont(Font.font("Consolas", 130));

        double x = canvas.getWidth() / 2 - 180;
        double y = canvas.getHeight() / 2;

        gc.fillText(fightStartText, x, y);
        gc.strokeText(fightStartText, x, y);
    }

    private void drawWinner() {
        if (winnerText != null) {
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font(60));
            gc.fillText(winnerText, 240, 300);
        }
    }

    // ================== HITBOXES (debug) ==================

    private void drawHitboxes() {
        double groundY = canvas.getHeight() - 50;
        if (playerView1 != null) drawPlayerHitboxes(playerView1, player, groundY);
        if (botView != null) drawBotHitboxes(botView, bot, groundY);
        if (playerView2 != null) drawPlayerHitboxes(playerView2, player2, groundY);
    }

    private void drawPlayerHitboxes(PlayerView pv, Player p, double groundY) {
        Rectangle2D hurt = pv.getHurtboxOnScreen(groundY);
        if (hurt != null) {
            gc.setStroke(Color.TRANSPARENT);
            gc.setLineWidth(5);
            gc.strokeRect(hurt.getMinX(), hurt.getMinY(), hurt.getWidth(), hurt.getHeight());
        }
        if (p.isAttacking()) {
            Rectangle2D hit = pv.getHitboxOnScreen(groundY);
            if (hit != null) {
                gc.setStroke(Color.TRANSPARENT);
                gc.setLineWidth(5);
                gc.strokeRect(hit.getMinX(), hit.getMinY(), hit.getWidth(), hit.getHeight());
            }
        }
    }

    private void drawBotHitboxes(BotView bv, Bot b, double groundY) {
        Rectangle2D hurt = bv.getHurtboxOnScreen(groundY);
        if (hurt != null) {
            gc.setStroke(Color.TRANSPARENT);
            gc.setLineWidth(5);
            gc.strokeRect(hurt.getMinX(), hurt.getMinY(), hurt.getWidth(), hurt.getHeight());
        }
        if (b.isAttacking()) {
            Rectangle2D hit = bv.getHitboxOnScreen(groundY);
            if (hit != null) {
                gc.setStroke(Color.TRANSPARENT);
                gc.setLineWidth(5);
                gc.strokeRect(hit.getMinX(), hit.getMinY(), hit.getWidth(), hit.getHeight());
            }
        }
    }

    // ================== MISE À JOUR ==================

    public void update(long now) {
        if (playerView1 != null) playerView1.update(now);
        if (playerView2 != null) playerView2.update(now);
        if (botView != null) botView.update(now);
    }

    // ================== GETTERS ==================

    // Nom du perso P1 (pour écran de fin)
    public String getPlayer1Name() {
        return player.getName().name();
    }

    // Nom du perso P2/Bot (pour écran de fin)
    public String getPlayer2Name() {
        if (bot != null) {
            return bot.getName().name();
        } else if (player2 != null) {
            return player2.getName().name();
        }
        return "Unknown";
    }

    public Canvas getCanvas() {
        return canvas;
    }
}