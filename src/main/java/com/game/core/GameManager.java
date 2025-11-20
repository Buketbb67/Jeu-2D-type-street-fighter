package com.game.core;

import com.game.model.Bot;
import com.game.model.Name;
import com.game.model.Player;
import com.game.view.Fightview;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GameManager {

    private Player player;
    private Bot bot;
    private Fightview fightview;

    private final Stage stage;
    private final Scene scene;
    private final StackPane root;

    public GameManager(Stage stage, Scene scene, StackPane root) {
        this.stage = stage;
        this.scene = scene;
        this.root = root;
    }

    public void startGame(Name selectedCharacter) {

        player = new Player(selectedCharacter);
        bot = new Bot(Name.Buket, 100, 500, 0, player);

        fightview = new Fightview(player, bot);

        root.getChildren().clear();
        root.getChildren().add(fightview.getCanvas());

        AnimationTimer loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                player.updatePlayer();
                bot.update();
                fightview.update(now);
                fightview.render();

                if (player.getHealth() <= 0 || bot.getHealth() <= 0) {
                    stop();
                    fightview.showWinner(
                            player.getHealth() > 0 ? "PLAYER" : "BOT"
                    );
                }
            }
        };

        loop.start();
    }
}
