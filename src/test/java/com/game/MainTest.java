package com.game;

import com.game.menu.Menu;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainTest extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        StackPane root = new StackPane();
        Scene scene = new Scene(root, 800, 600);

        Menu.showMenu(stage, root, scene);

        stage.setTitle("Mon Jeu de Combat");
        stage.setScene(scene);
        stage.show();
    }
}
