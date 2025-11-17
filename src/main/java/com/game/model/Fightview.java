package com.game.model;

import com.game.model.Bot;
import com.game.model.Player;
import com.game.view.PlayerView;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class Fightview {

    protected Image background; 

    protected PlayerView playerView; 
    protected BotView botView;

    protected Player player; 
    protected Bot bot; 

    protected Canvas canvas;
    protected GraphicsContext gc;

    private Integer countdown = null; // pour afficher compte à rebours
    private String fightStartText = null; // pour afficher "FIGHT !"
    private String winnerText = null; // pour afficher le gagnant

    // constructeur 
    public Fightview(Player player, Bot bot){
        
        this.player = player;
        this.bot = bot; 
        
        this.playerView = new PlayerView(player);
        this.botview = new Botview(bot); 

        this.background = new Image("/image/Fightplace.png");

        this.canvas = new Canvas(800, 600); // taille du fight, à adapter
        this.gc = canvas.getGraphicsContext2D();
    }

    // dessiner ce qu'on voit à l'écran 
    public void render() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight()); // efface l'image précédente
        gc.drawImage(background, 0, 0, canvas.getWidth(), canvas.getHeight()); // dessiner le decor 
        playerView.render(gc); // dessiner joueur 
        botView.render(gc); // dessiner bot 

        drawHealthBar(); // dessiner barre de vie 

        // afficher compte à rebours s'il est actif 
        if (countdown != null) {
            drawCountdown(); 
        }

        // afficher le message fight pour lancer combat 
        if (fightStartText != null) {
            drawFightStart(); 
        }

        // afficher nom du gagnant 
        if (winnerText != null){
            drawWinner(); 
        }
}

// dessiner les barres de vie 

 private void drawHealthBar() {
        
        // Dessiner la barre de vie du player (en haut à gauche)
        gc.setFill(Color.BLUE); // couleur barre de vie 
        gc.fillRect(50, 20, player.getHealth() * 2, 20); // Taille de la barre = santé * 2 pixels

        gc.setFill(Color.WHITE); // texte en blanc 
        gc.setFont(Font.font(18)); 
        gc.fillText("PLAYER" + player.getHealth(), 50, 60); // le texte 

        // Dessiner la barre de vie du bot (en haut à droite)
        gc.setFill(Color.BLUE);
        gc.fillRect(800 - 50 - bot.getHealth() * 2, 20, bot.getHealth() * 2, 20);

        gc.setFill(Color.WHITE);
        gc.fillText("BOT" + bot.getHealth(), 800 - 150, 60);
    }

// montrer compte à rebours (cf handlecountdown dans le fight)

public void showCountdown(int seconds){
    this.countdown = seconds; 
}

// dessiner compte à rebours 

public void drawCountdown(){
    gc.setFill(Color.WHITE);  // afficher en blanc 
    gc.setFont(Font.font(80)); // taille des nombres 
    gc.fillText(countdown.toString(), 380, 250); // au centre de l'écran 

}

public void showFightStart(){
    this.fightStartText = "FIGHT !"; 

    // effacer le fight au bout de 500 ms

    new Thread(() ->{
        try { Thread.sleep(800); } catch (Exception e) {}
            fightStartText = null;
        }).start();
    }

public void drawFightStart() {
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(60));
        gc.fillText(fightStartText, 320, 250);
    }

// afficher le gagnant 

public void showWinner(String winner){
    this.winnerText = winner + " wins !";
}

public void drawWinner(){
    gc.setFill(Color.BLACK);
    gc.setFont(Font.font(60));
    gc.fillText(fightStartText, 320, 250);
}

// getter pour intégration au menu 

public Canvas getCanvas() {
    return canvas;
}
 
}
