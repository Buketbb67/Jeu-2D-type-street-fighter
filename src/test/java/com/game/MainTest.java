package com.game;

import com.game.core.GameManager;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainTest extends Application {

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        Scene scene = new Scene(root, 800, 600);

        GameManager gameManager = new GameManager(stage, scene, root);

        // Sélection d’un personnage pour le test
        Object selectedCharacter = "Chunkli";
        gameManager.startGame(selectedCharacter);

        stage.setScene(scene);
        stage.setTitle("Test Fight");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
