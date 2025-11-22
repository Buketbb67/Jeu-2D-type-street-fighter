package com.game.model;

import java.io.InputStream;

import javafx.scene.image.Image;

public class Animation {

    public Image sheet;
    public int frameWidth;
    public int frameHeight;
    public int columns;
    public int rows;
    public int framecount;
    public long frameDuration;

    // Nouveau constructeur : prend InputStream
    public Animation(InputStream stream, int columns, int rows, long frameDuration) {
        this.sheet = new Image(stream);

        this.columns = columns;
        this.rows = rows;

        this.frameWidth = (int)(sheet.getWidth() / columns);
        this.frameHeight = (int)(sheet.getHeight() / rows);

        this.framecount = columns * rows;
        this.frameDuration = frameDuration;
        
    }

    public int getSX(int frame) {
        return (frame % columns) * frameWidth;
    }

    public int getSY(int frame) {
        return (frame / columns) * frameHeight;
    }
}
