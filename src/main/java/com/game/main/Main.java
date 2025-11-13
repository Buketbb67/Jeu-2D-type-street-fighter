package com.game.main;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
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
            ivBtn.setFitWidth(1000); // taille du bouton, ajuste si nécessaire
            startBtn.setGraphic(ivBtn);
            startBtn.setStyle("-fx-background-color: transparent;");

        startBtn.setOnAction(e -> {
            // masquer l'écran d'accueil et le bouton start
            root.getChildren().remove(accueilIv);
            root.getChildren().remove(startBtn);

            // afficher le Background.png en plein écran (même scene)
            Image bgImg = loadImage("/image/Background.png");
                ImageView bgIv = new ImageView(bgImg);
                bgIv.setPreserveRatio(true);
                bgIv.setFitWidth(1900);
                bgIv.setFitHeight(1080);
                // ajouter en première position (arrière-plan)
                root.getChildren().add(0, bgIv);

            // Créer une nouvelle page (VBox) avec 3 boutons verticalement : Solo, 2players, Rules
            VBox menuBox = new VBox(100); // espacement entre boutons
            menuBox.setAlignment(Pos.CENTER);

            // Créer les boutons en utilisant des images stockées dans /image
            Button soloBtn = new Button();
            Button twoPlayersBtn = new Button();
            Button rulesBtn = new Button();

            Image soloImg = loadImage("/image/Solo_Btn.png");
            Image twoImg = loadImage("/image/2players_Btn.png");
            Image rulesImg = loadImage("/image/Rules_Btn.png");

            ImageView soloIv = soloImg != null ? new ImageView(soloImg) : null;
            ImageView twoIv = twoImg != null ? new ImageView(twoImg) : null;
            ImageView rulesIv = rulesImg != null ? new ImageView(rulesImg) : null;

            if (soloIv != null) {
                soloIv.setPreserveRatio(true);
                soloIv.setFitWidth(400);
                soloBtn.setGraphic(soloIv);
            } else {
                soloBtn.setText("Solo");
            }

            if (twoIv != null) {
                twoIv.setPreserveRatio(true);
                twoIv.setFitWidth(400);
                twoPlayersBtn.setGraphic(twoIv);
            } else {
                twoPlayersBtn.setText("2players");
            }

            if (rulesIv != null) {
                rulesIv.setPreserveRatio(true);
                rulesIv.setFitWidth(400);
                rulesBtn.setGraphic(rulesIv);
            } else {
                rulesBtn.setText("Rules");
            }

            // Boutons transparents pour ne pas afficher de fond autour des images
            String imgBtnStyle = "-fx-background-color: transparent;";
            soloBtn.setStyle(imgBtnStyle);
            twoPlayersBtn.setStyle(imgBtnStyle);
            rulesBtn.setStyle(imgBtnStyle);

            menuBox.getChildren().addAll(soloBtn, twoPlayersBtn, rulesBtn);

            // Ajouter la boîte de menu au-dessus du background
            root.getChildren().add(menuBox);

            // Actions temporaires pour les boutons (à adapter)
            soloBtn.setOnAction(ev -> System.out.println("Solo sélectionné"));
            twoPlayersBtn.setOnAction(ev -> System.out.println("2players sélectionné"));
            rulesBtn.setOnAction(ev -> System.out.println("Rules sélectionné"));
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