package com.game.main;

import java.io.File;
import java.net.URL;

import com.game.menu.Menu;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        Scene scene = new Scene(root, 1900, 1080);

        // Charger l'image d'accueil
        Image img = loadImage("/image/Accueil_Epibagarre.png");

            ImageView accueilIv = new ImageView(img);
            accueilIv.setPreserveRatio(true);
            accueilIv.setFitWidth(1900);
            accueilIv.setFitHeight(1080);
            root.getChildren().add(accueilIv);

        // Bouton Start
        Button startBtn = new Button();
        Image startImg = loadImage("/image/Start_Btn.png");

            ImageView ivBtn = new ImageView(startImg);
            ivBtn.setPreserveRatio(true);
            ivBtn.setFitWidth(400); // taille du bouton, ajuste si nécessaire
            startBtn.setGraphic(ivBtn);
            startBtn.setStyle("-fx-background-color: transparent;");

        startBtn.setOnAction(e -> {
            // masquer l'écran d'accueil et le bouton start
            root.getChildren().remove(accueilIv);
            root.getChildren().remove(startBtn);

            // afficher le Background.png en plein écran (même scene)
            Image bgImg = Main.loadImage("/image/Background.png");
                ImageView bgIv = new ImageView(bgImg);
                bgIv.setPreserveRatio(true);
                bgIv.setFitWidth(1900);
                bgIv.setFitHeight(1080);
                // ajouter en première position (arrière-plan)
                root.getChildren().add(0, bgIv);

            // Déléger la création et la gestion du menu à la classe Menu
            Menu.showMenu(stage, root, scene);
        });

        // Déplacer le bouton start et l'ajouter à la racine
        startBtn.setTranslateY(-100);
        startBtn.setTranslateX(-100);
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
    public static Image loadImage(String resourcePath) {
        URL url = Main.class.getResource(resourcePath);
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