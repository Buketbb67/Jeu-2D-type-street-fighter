package com.game.model;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

import com.game.model.Player;
import com.game.model.Bot;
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
        background = new Image("file:main/image/Fightplace.png");

        canvas = new Canvas(800, 600); // taille du fight, à adapter
        gc = canvas.getGraphicsContext2D();
    }

    // dessiner ce qu'on voit à l'écran 
    public void render() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight()); // efface l'image précédente
        gc.drawImage(background, 0, 0, canvas.getWidth(), canvas.getHeight());
        playerview.render(gc);
        botview.render(gc);
}

}
