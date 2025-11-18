package com.game.test;

import com.game.model.Name;
import com.game.model.Player;
import com.game.view.PlayerView;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GameTestMain extends Application {

    @Override
    public void start(Stage stage) {

        
        String sprite = "Sakura";  

        // Le player utilise le sprite choisi
        Player player = new Player(Name.Aya, 100, 200, 0, sprite);

        // La vue va charger anim.json automatiquement
        PlayerView view = new PlayerView(player);

        Canvas canvas = new Canvas(800, 600);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Scene scene = new Scene(new StackPane(canvas));

        scene.setOnKeyPressed(e -> player.handleOnClick(e));
        scene.setOnKeyReleased(e -> player.onKeyReleased(e));

        new AnimationTimer() {
            @Override
            public void handle(long now) {

                // update modèle
                player.updatePlayer();
                player.update();

                // update animation (frames)
                view.update(now);

                // dessin
                gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
                view.render(gc, 500);  // 500 = Y du sol
            }
        }.start();

        stage.setScene(scene);
        stage.setTitle("TEST SPRITES : " + sprite);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
    

}
