package com.game.main;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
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

                soloIv.setPreserveRatio(true);
                soloIv.setFitWidth(400);
                soloBtn.setGraphic(soloIv);

                twoIv.setPreserveRatio(true);
                twoIv.setFitWidth(400);
                twoPlayersBtn.setGraphic(twoIv);

                rulesIv.setPreserveRatio(true);
                rulesIv.setFitWidth(400);
                rulesBtn.setGraphic(rulesIv);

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

            // Ouvrir une scène séparée pour afficher les touches du jeu
            rulesBtn.setOnAction(ev -> {

                VBox rulesBox = new VBox(18);
                rulesBox.setAlignment(Pos.CENTER);

                Label title = new Label("Rules");
                title.setStyle("-fx-text-fill: black; -fx-font-size: 28px; -fx-font-weight: bold;");

                Label l1 = new Label("Left -> Q");
                Label l2 = new Label("Right -> D");
                Label l3 = new Label("Jump -> Z or Space");
                Label l4 = new Label("Punch -> A");
                Label l5 = new Label("Kick -> E");
                Label l6 = new Label("Speed Punch -> Left or Right + A");
                Label l7 = new Label("Speed Kick -> Left or Right + E");
                Label l8 = new Label("Height Punch -> Jump + A");
                Label l9 = new Label("Height Kick -> Jump + E");

                String lblStyle = "-fx-text-fill: black; -fx-font-size: 20px;";
                l1.setStyle(lblStyle);
                l2.setStyle(lblStyle);
                l3.setStyle(lblStyle);
                l4.setStyle(lblStyle);
                l5.setStyle(lblStyle);
                l6.setStyle(lblStyle);
                l7.setStyle(lblStyle);
                l8.setStyle(lblStyle);
                l9.setStyle(lblStyle);

                Button backBtn = new Button();
                // Utiliser l'image Back_Btn.png si elle existe
                Image backImg = loadImage("/image/Back_Btn.png");
                    ImageView backIv = new ImageView(backImg);
                    backIv.setPreserveRatio(true);
                    backIv.setFitWidth(100);
                    // laisser le bouton gérer les clics
                    backIv.setMouseTransparent(true);
                    backBtn.setPickOnBounds(false);
                    backBtn.setGraphic(backIv);
                    backBtn.setStyle("-fx-background-color: transparent;");

                // Construire la scène des règles et permettre de revenir à la scène principale
                StackPane rulesRoot = new StackPane();
                rulesBox.getChildren().addAll(title, l1, l2, l3, l4, l5, l6, l7, l8, l9, backBtn);

                // Créer la scène des règles
                Scene rulesScene = new Scene(rulesRoot, scene.getWidth(), scene.getHeight());

                // Charger et ajouter l'image de background pour la scène des règles (si disponible)
                Image rulesBg = loadImage("/image/Background.png");
                    ImageView rulesBgIv = new ImageView(rulesBg);
                    rulesBgIv.setPreserveRatio(true);
                    rulesBgIv.setFitWidth(1900);
                    rulesBgIv.setFitHeight(1080);
                    rulesBgIv.setMouseTransparent(true);
                    rulesRoot.getChildren().add(rulesBgIv);

                // Ajouter le panneau de règles par-dessus
                rulesRoot.getChildren().add(rulesBox);

                // Au clic sur back, revenir à la scene principale
                backBtn.setOnAction(backEv -> {
                    stage.setScene(scene);
                });

                stage.setScene(rulesScene);
            });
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