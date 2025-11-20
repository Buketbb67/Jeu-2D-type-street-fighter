package com.game.main;

import com.game.core.GameManager;
import com.game.menu.Menu;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        // Root et Scene
        StackPane root = new StackPane();
        Scene scene = new Scene(root, 1900, 1080);

        // GameManager unique
        GameManager gameManager = new GameManager(stage, scene, root);

        // Menu logique
        Menu menu = new Menu(root, gameManager);

        // Écran d'accueil
        Image accueilImg = loadImage("/image/Accueil_Epibagarre.png");
        ImageView accueilIv = new ImageView(accueilImg);
        accueilIv.setPreserveRatio(true);
        accueilIv.setFitWidth(1900);
        accueilIv.setFitHeight(1080);
        root.getChildren().add(accueilIv);

        // Bouton Start
        javafx.scene.control.Button startBtn = new javafx.scene.control.Button();
        Image startImg = loadImage("/image/Start_Btn.png");
        ImageView ivBtn = new ImageView(startImg);
        ivBtn.setPreserveRatio(true);
        ivBtn.setFitWidth(400);
        startBtn.setGraphic(ivBtn);
        startBtn.setStyle("-fx-background-color: transparent;");

        // Action Start
        startBtn.setOnAction(e -> {
            root.getChildren().clear();
            menu.showMenu();  // affiche le menu
        });

        startBtn.setTranslateY(-100);
        root.getChildren().add(startBtn);

        // Stage
        stage.setTitle("EPIBAGARRE");
        stage.setScene(scene);
        stage.show();
    }

    /** Charge une image depuis le classpath */
    public static Image loadImage(String path) {
        try {
            return new Image(Main.class.getResourceAsStream(path));
        } catch (Exception e) {
            System.err.println("Image non trouvée : " + path);
            return null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
