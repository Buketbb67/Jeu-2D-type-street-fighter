package com.game.model;
import javafx.scene.image.Image;

public class Animation {

    public Image sheet;
    public int frameWidth; //largeur/colonne d'une frame
    public int frameHeight;//hauteur/ligne d'une frame
    public int columns;
    public int rows;
    public int framecount;
    public long frameDuration;


    public Animation(String path, int frameWidth, int frameHeight, int columns, int rows, long frameDuration) {
        this.sheet = new Image(getClass().getResourceAsStream(path));
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.columns = columns;
        this.rows = rows;
        this.framecount = columns * rows;
        this.frameDuration = frameDuration;
    }
    
    public int getSX(int frame) { //calcul x en pixels où commence la frame dans la sprite sheet
        return (frame % columns) * frameWidth;
    }

    public int getSY(int frame) { // et ça calcul y en pixels où commence la frame dans la sprite sheet
        return (frame / columns) * frameHeight;
    }

}
