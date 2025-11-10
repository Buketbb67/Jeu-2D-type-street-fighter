package com.game.main;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Button button = new Button("Démarrer le jeu");
        button.setOnAction(e -> System.out.println("Bouton cliqué !"));

        StackPane root = new StackPane(button);

        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
        stage.setTitle("Jeu JavaFX - Ecran Menu");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
