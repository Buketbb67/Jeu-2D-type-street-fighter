package com.game.core;

import com.game.model.Name;
import com.game.model.Player;
import com.game.view.PlayerView;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Fight {

    private final GraphicsContext gc;
    private final Scene scene;

    private Player p1;
    private PlayerView p1View;

    private double groundY = 500;

    public Fight(GraphicsContext gc, Scene scene) {
        this.gc = gc;
        this.scene = scene;

        p1 = new Player(Name.Aya, 100, 200, 0);
        p1View = new PlayerView(p1);

        initControls();
    }

    private void initControls() {
        scene.setOnKeyPressed(e -> p1.handleOnClick(e));
        scene.setOnKeyReleased(e -> p1.onKeyReleased(e));
    }

    public void startLoop() {
        new AnimationTimer() {
            @Override
            public void handle(long now) {

                p1.update();
                p1.updatePlayer();
                p1View.update(now);

                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, 800, 600);

                p1View.render(gc, groundY);
            }
        }.start();
    }
}
