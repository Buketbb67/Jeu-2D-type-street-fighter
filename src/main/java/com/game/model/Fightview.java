package com.game.model;

import com.game.model.Bot;
import com.game.model.Player;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Fightview {

    protected Image background; 

    protected Playerview playerview; 
    protected Botview botview;

    protected Player player, 
    protected Bot bot; 

    protected Canvas canvas;
    protected GraphicsContext gc;

    // constructeur 
    public Fightview(Player player, Bot bot){
        this.player = player;
        this.bot = bot; 
        
        this.playerview = new Playerview(player);
        this.botview = new Botview(bot); 
        this.background = new Image("/image/Fightplace.png");

        this.canvas = new Canvas(800, 600); // taille du fight, à adapter
        this.gc = canvas.getGraphicsContext2D();
    }

    // dessiner ce qu'on voit à l'écran 
    public void render() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight()); // efface l'image précédente
        gc.drawImage(background, 0, 0, canvas.getWidth(), canvas.getHeight());
        playerview.render(gc); // dessiner joueur 
        botview.render(gc); // dessiner bot 

        drawHealthBar(gc); // dessiner barre de vie 
}

// methode barre de vie 

 private void drawHealthBars() {
        // Dessiner la barre de vie du player (en haut à gauche)
        gc.setFill(javafx.scene.paint.Color.RED);
        gc.fillRect(50, 20, player.getHealth() * 2, 20); // Taille de la barre = santé * 2 pixels

        // Dessiner la barre de vie du bot (en haut à droite)
        gc.setFill(javafx.scene.paint.Color.GREEN);
        gc.fillRect(650, 20, bot.getHealth() * 2, 20); // Taille de la barre = santé * 2 pixels

        // Ajouter du texte pour l'affichage des points de vie
        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.fillText("Player HP: " + player.getHealth(), 50, 50);
        gc.fillText("Bot HP: " + bot.getHealth(), 650, 50);
    }

// getter pour intégration au menu 

public Canvas getCanvas() {
    return canvas;
}
 
}
