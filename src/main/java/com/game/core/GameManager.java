package com.game.core;

import com.game.model.Bot;
import com.game.model.Name;
import com.game.model.Player;
import com.game.view.Fightview;

import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GameManager {


    // VARIABLES
  
    private Player player1;
    private Player player2;
    private Bot bot;

    private Fightview fightView;

    private Stage primaryStage;
    private StackPane root;

    private boolean isMultiplayer = false;

    private AnimationTimer gameLoop;


     // CONSTRUCTEUR
    
    public GameManager(Stage stage, StackPane root) {
        this.primaryStage = stage;
        this.root = root;
    }

    // START GAME
   
    public void startGame(String selectedCharacter, boolean multiplayer) {

        System.out.println("startGame called with " + selectedCharacter
                + ", multiplayer=" + multiplayer);

        this.isMultiplayer = multiplayer;

        if (!isMultiplayer) {
            player1 = new Player(Name.Aya, 100, 100, 0, selectedCharacter);
            bot = new Bot(Name.Buket, 100, 1600, 0, player1);
            fightView = new Fightview(player1, bot);
        } else {
            player1 = new Player(Name.Aya, 100, 100, 0, selectedCharacter);
            player2 = new Player(Name.Buket, 100, 1600, 0, "Sakura");
            fightView = new Fightview(player1, player2);
        }

        root.getChildren().clear();
        root.getChildren().add(fightView.getCanvas());

        attachInput();
        startGameLoop();
    }


    // INPUT
   
    private void attachInput() {
        root.getScene().setOnKeyPressed(this::handleKeyPressed);
        root.getScene().setOnKeyReleased(this::handleKeyReleased);
    }

    private void handleKeyPressed(KeyEvent event) {
        KeyCode code = event.getCode();

        if (code == KeyCode.Q || code == KeyCode.D || code == KeyCode.Z
                || code == KeyCode.A || code == KeyCode.E) {
            player1.handleOnClick(event);
        }

        if (isMultiplayer && (code == KeyCode.LEFT || code == KeyCode.RIGHT
                || code == KeyCode.UP || code == KeyCode.DOWN
                || code == KeyCode.A || code == KeyCode.E)) {
            player2.handleOnClick(event);
        }
    }

    private void handleKeyReleased(KeyEvent event) {
        KeyCode code = event.getCode();

        if (code == KeyCode.Q || code == KeyCode.D || code == KeyCode.Z
                || code == KeyCode.A || code == KeyCode.E) {
            player1.onKeyReleased(event);
        }

        if (isMultiplayer && (code == KeyCode.LEFT || code == KeyCode.RIGHT
                || code == KeyCode.UP || code == KeyCode.DOWN
                || code == KeyCode.A || code == KeyCode.E)) {
            player2.onKeyReleased(event);
        }
    }


    // GAME LOOP
   
    private void startGameLoop() {

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {

                player1.updatePlayer();

                if (!isMultiplayer) {
                    bot.update();
                } else {
                    player2.updatePlayer();
                }

                fightView.update(now);
                fightView.render();

                int health1 = player1.getHealth();
                int health2 = isMultiplayer ? player2.getHealth() : bot.getHealth();

                if (health1 <= 0 || health2 <= 0) {
                    stop();

                    String winner = (health1 > 0)
                            ? "Player1"
                            : (isMultiplayer ? "Player2" : "Bot");

                    System.out.println(winner + " wins!");
                }
            }
        };

        gameLoop.start();
    }

    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }
}
