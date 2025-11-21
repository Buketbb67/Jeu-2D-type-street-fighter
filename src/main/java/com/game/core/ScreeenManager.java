package com.game.core;

import com.game.main.Main;

import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ScreeenManager {

    protected Stage stage;              // fenêtre principale
    protected Scene mainScence;         // scène unique à utiliser partout
    protected StackPane root;           // conteneur racine de la scène
    protected GameManager gameManager;  // gestionnaire logique du jeu


   
    // Constructeur

    public ScreeenManager(Stage stage, Scene scene, StackPane root, GameManager gameManager) {
        this.stage = stage;
        this.mainScence = scene;
        this.root = root;
        this.gameManager = gameManager;
    }


  
    // MENU PRINCIPAL
   
    public void showMenu() {
        clearScreen();

        // Fond
        Image bgMenuImg = Main.loadImage("/image/Background.png");
        if (bgMenuImg != null) {
            ImageView bgMenuIv = new ImageView(bgMenuImg);
            bgMenuIv.setPreserveRatio(true);
            bgMenuIv.setFitWidth(1900);
            bgMenuIv.setFitHeight(1080);
            bgMenuIv.setMouseTransparent(true);
            root.getChildren().add(bgMenuIv);
        }

        VBox menuBox = new VBox(40);
        menuBox.setAlignment(Pos.CENTER);

        // Bouton Solo
        Button soloBtn = new Button();
        Image soloImg = Main.loadImage("/image/Solo_Btn.png");
        if (soloImg != null) {
            ImageView soloIv = new ImageView(soloImg);
            soloIv.setPreserveRatio(true);
            soloIv.setFitWidth(400);
            soloBtn.setGraphic(soloIv);
        } else {
            soloBtn.setText("Solo");
        }
        soloBtn.setStyle("-fx-background-color: transparent;");
        soloBtn.setOnAction(e -> {
            System.out.println("Bouton Solo cliqué !");
            showCharacterSelection(false);
        });

        // Bouton 2 Players
        Button twoPlayersBtn = new Button();
        Image twoImg = Main.loadImage("/image/2players_Btn.png");
        if (twoImg != null) {
            ImageView twoIv = new ImageView(twoImg);
            twoIv.setPreserveRatio(true);
            twoIv.setFitWidth(400);
            twoPlayersBtn.setGraphic(twoIv);
        } else {
            twoPlayersBtn.setText("2 Players");
        }
        twoPlayersBtn.setStyle("-fx-background-color: transparent;");
        twoPlayersBtn.setOnAction(e -> showCharacterSelection(true));

        // Bouton Rules
        Button rulesBtn = new Button();
        Image rulesImg = Main.loadImage("/image/Rules_Btn.png");
        if (rulesImg != null) {
            ImageView rulesIv = new ImageView(rulesImg);
            rulesIv.setPreserveRatio(true);
            rulesIv.setFitWidth(400);
            rulesBtn.setGraphic(rulesIv);
        } else {
            rulesBtn.setText("Rules");
        }
        rulesBtn.setStyle("-fx-background-color: transparent;");
        rulesBtn.setOnAction(e -> showRules());

        // Bouton Settings
        Button settingsBtn = new Button();
        Image settingsImg = Main.loadImage("/image/Settings_Btn.png");
        if (settingsImg != null) {
            ImageView settingsIv = new ImageView(settingsImg);
            settingsIv.setPreserveRatio(true);
            settingsIv.setFitWidth(400);
            settingsBtn.setGraphic(settingsIv);
        } else {
            settingsBtn.setText("Settings");
        }
        settingsBtn.setStyle("-fx-background-color: transparent;");

        // Assemblage
        menuBox.getChildren().addAll(soloBtn, twoPlayersBtn, rulesBtn, settingsBtn);
        root.getChildren().add(menuBox);

        System.out.println("Affichage du MENU principal (Solo, 2Players, Rules et Settings).");
    }


  
    // RÈGLES
  
    public void showRules() {
        clearScreen();

        Image bgMenuImg = Main.loadImage("/image/Background.png");
        if (bgMenuImg != null) {
            ImageView bgMenuIv = new ImageView(bgMenuImg);
            bgMenuIv.setPreserveRatio(true);
            bgMenuIv.setFitWidth(1900);
            bgMenuIv.setFitHeight(1080);
            bgMenuIv.setMouseTransparent(true);
            root.getChildren().add(bgMenuIv);
        }

        VBox rulesBox = new VBox(30);
        rulesBox.setAlignment(Pos.CENTER);

        String rulesText = """
                Left -> Q
                Right -> D
                Jump -> Z
                Punch -> A
                Kick -> E
                Speed Punch -> Left or Right + Punch
                Speed Kick -> Left or Right + Kick
                Height Punch -> Jump + Punch
                Height Kick -> Jump + Kick
                """;

        Label rulesLabel = new Label(rulesText);
        rulesLabel.setStyle("-fx-font-size: 30px; -fx-text-fill: black;");

        Button backBtn = new Button("Back to Menu");
        backBtn.setStyle("-fx-font-size: 24px;");
        backBtn.setOnAction(e -> showMenu());

        rulesBox.getChildren().addAll(rulesLabel, backBtn);
        root.getChildren().add(rulesBox);

        System.out.println("Affichage des RÈGLES du jeu.");
    }


    // CAROUSEL DE SÉLECTION DES PERSONNAGES
    
    public void showCharacterSelection(boolean multiplayer) {
        clearScreen();

        Image bgMenuImg = Main.loadImage("/image/Background.png");
        if (bgMenuImg != null) {
            ImageView bgMenuIv = new ImageView(bgMenuImg);
            bgMenuIv.setPreserveRatio(true);
            bgMenuIv.setFitWidth(1900);
            bgMenuIv.setFitHeight(1080);
            bgMenuIv.setMouseTransparent(true);
            root.getChildren().add(bgMenuIv);
        }

        VBox selectionBox = new VBox(20);
        selectionBox.setAlignment(Pos.CENTER);

        Label instructions = new Label("Choose your character:");
        instructions.setStyle("-fx-font-size: 30px; -fx-text-fill: black;");

        String[] characters = {"Ryu", "Chunli", "Terry"};
        String[] paths = {"/Ryu/Ryu.png", "/Chunli/chunli.png", "/Terry/terry.png"};
        final int[] currentIndex = {0};

        ImageView charView = new ImageView(Main.loadImage(paths[currentIndex[0]]));
        charView.setFitWidth(400);
        charView.setPreserveRatio(true);

        Label charName = new Label(characters[currentIndex[0]]);
        charName.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: darkred;");

        Button leftBtn = new Button("<");
        leftBtn.setStyle("-fx-font-size: 50px; -fx-background-color: transparent;");

        Button rightBtn = new Button(">");
        rightBtn.setStyle("-fx-font-size: 50px; -fx-background-color: transparent;");

        leftBtn.setOnAction(e -> {
            currentIndex[0] = (currentIndex[0] - 1 + characters.length) % characters.length;
            charView.setImage(Main.loadImage(paths[currentIndex[0]]));
            charName.setText(characters[currentIndex[0]]);
        });

        rightBtn.setOnAction(e -> {
            currentIndex[0] = (currentIndex[0] + 1) % characters.length;
            charView.setImage(Main.loadImage(paths[currentIndex[0]]));
            charName.setText(characters[currentIndex[0]]);
        });

        javafx.scene.layout.HBox carouselBox = new javafx.scene.layout.HBox(20);
        carouselBox.setAlignment(Pos.CENTER);
        carouselBox.getChildren().addAll(leftBtn, charView, rightBtn);

        Button selectBtn = new Button("Select");
        selectBtn.setStyle("-fx-font-size: 24px;");
        selectBtn.setOnAction(e -> {
            System.out.println("Bouton Select cliqué avec personnage: "
                    + characters[currentIndex[0]] + ", multiplayer=" + multiplayer);
            startGame(characters[currentIndex[0]], multiplayer);
        });

        Button backBtn = new Button("Back to Menu");
        backBtn.setStyle("-fx-font-size: 24px;");
        backBtn.setOnAction(e -> showMenu());

        selectionBox.getChildren().addAll(instructions, carouselBox, charName, selectBtn, backBtn);
        root.getChildren().add(selectionBox);

        System.out.println("Affichage du carousel de sélection des personnages.");
    }


    // LANCEMENT DU JEU
   
    public void startGame(String selectedCharacter, boolean multiplayer) {
        clearScreen();
        System.out.println("DÉBUT DE LA PARTIE avec le personnage choisi : "
                + selectedCharacter + ", multiplayer=" + multiplayer);
        gameManager.startGame(selectedCharacter, multiplayer);
    }


   
    // CLEAR
    
    protected void clearScreen() {
        root.getChildren().clear();
    }


   
    // ÉCRAN DE VICTOIRE
    
    public void showWinnerScreen(String winner) {
      
        // --- Overlay semi-transparent ---

        StackPane overlay = new StackPane();
        overlay.setPrefSize(root.getWidth(), root.getHeight());
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.5);"); // semi-transparent

        // --- Background (optionnel si tu veux ton image) ---
        Image bgImg = Main.loadImage("/image/Background.png");
        if (bgImg != null) {
            ImageView bgIv = new ImageView(bgImg);
            bgIv.setPreserveRatio(true);
            bgIv.setFitWidth(1900);
            bgIv.setFitHeight(1080);
            bgIv.setMouseTransparent(true);
            overlay.getChildren().add(bgIv);
        }

        // --- Label du gagnant ---
        Label winnerLabel = new Label(winner + " WINS!");
        winnerLabel.setFont(new Font("Arial", 80));
        winnerLabel.setTextFill(Color.WHITE);
        overlay.getChildren().add(winnerLabel);
        StackPane.setAlignment(winnerLabel, Pos.CENTER);

        // --- Ajouter overlay sur le root ---
        root.getChildren().add(overlay);

        // --- Pause de 3 secondes avant retour au menu ---
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> {
            root.getChildren().remove(overlay); // enlever l'overlay
            showMenu(); // retourner au menu
        });
        pause.play();
}

}
