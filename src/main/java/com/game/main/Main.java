package com.game.main;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        Scene scene = new Scene(root, 1900, 1080);

        // Charger l'image d'accueil
        Image img = loadImage("/image/Accueil_Epibagarre.png");

            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(1900);
            iv.setFitHeight(1080);
            root.getChildren().add(iv);

        // Bouton Start
        Button startBtn = new Button();
        Image startImg = loadImage("/image/Start_Btn.png");

            ImageView ivBtn = new ImageView(startImg);
            ivBtn.setPreserveRatio(true);
            ivBtn.setFitWidth(1000); // taille du bouton, ajuste si nécessaire
            startBtn.setGraphic(ivBtn);
            startBtn.setStyle("-fx-background-color: transparent;");

        startBtn.setOnAction(e -> {
            StackPane gameRoot = new StackPane();
            gameRoot.getChildren().add(new Label("Jeu démarré"));
            Scene gameScene = new Scene(gameRoot, 1900, 1080);
            stage.setScene(gameScene);
        });

    // Déplacer le bouton
    startBtn.setTranslateY(-100); // valeur négative = monte, positive = descend
    startBtn.setTranslateX(-100); // valeur négative = gauche, positive = droite
    root.getChildren().add(startBtn);

        stage.setTitle("EPIBAGARRE");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Charge une image en essayant d'abord le classpath puis un fallback vers
     * le dossier de développement `src/main/ressource` (utile en dev avant
     * d'avoir déplacé les ressources dans `src/main/resources`).
     *
     * @param resourcePath chemin commençant par '/' relatif à la racine du classpath, ex: "/image/foo.png"
     * @return Image ou null si introuvable
     */
    private Image loadImage(String resourcePath) {
        URL url = getClass().getResource(resourcePath);
        if (url != null) {
            return new Image(url.toExternalForm());
        }

        File f = new File("src/main/ressource" + resourcePath);
        if (f.exists()) {
            return new Image(f.toURI().toString());
        }

        System.err.println("Image non trouvée: " + resourcePath);
        return null;
    }

    public static void main(String[] args) {
        launch(args);
    }
}