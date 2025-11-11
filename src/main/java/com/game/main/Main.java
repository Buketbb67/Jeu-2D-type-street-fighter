package com.game.main;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    private Scene scene;
    private Stage primaryStage;

    public static void main(String[] args) {
        launch(args); 
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
 
        
        StackPane root = new StackPane();
        scene = new Scene(root, 900, 500);

        primaryStage.setTitle("EPI-BAGARRE");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
