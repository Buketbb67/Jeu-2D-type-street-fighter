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
    
    protected Stage stage; // fenêtre principale 
    protected Scene mainScence; // scène unique à utiliser partout 
    protected StackPane root; // conteneur racine de la scène 
    protected GameManager gameManager; // gestionnaire logique du jeu 
    
    /** 
     * Constructeur
     * @param stage la fenêtre principale
     * @param scene la scène principale (unique)
     * @param root le conteneur de base où les écrans seront placés
     * @param gameManager la logique principale du jeu
     */
    public ScreeenManager(Stage stage, Scene scene, StackPane root, GameManager gameManager) {
        this.stage = stage;
        this.mainScence = scene;
        this.root = root;
        this.gameManager = gameManager;
    }

    // Affiche le menu principal
    public void showMenu() {
        clearScreen(); 
        
        // ----- FOND D'ÉCRAN -----
        Image bgMenuImg = Main.loadImage("/image/Background.png"); 
        if (bgMenuImg != null) {
            ImageView bgMenuIv = new ImageView(bgMenuImg);
            bgMenuIv.setPreserveRatio(true);
            bgMenuIv.setFitWidth(1900);
            bgMenuIv.setFitHeight(1080);
            bgMenuIv.setMouseTransparent(true);
            root.getChildren().add(bgMenuIv);
        }

        // ----- CONTENEUR PRINCIPAL -----
        VBox menuBox = new VBox(40);
        menuBox.setAlignment(Pos.CENTER);

        // ----- BOUTON SOLO -----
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

        // ----- BOUTON 2 PLAYERS -----
        Button twoPlayersBtn = new Button();
        Image twoImg = Main.loadImage("/image/2players_Btn.png");
        if (twoImg != null) {
            ImageView twoIv = new ImageView(twoImg);
            twoIv.setPreserveRatio(true);
            twoIv.setFitWidth(400);
            twoPlayersBtn.setGraphic(twoIv);
        } else {
            twoPlayersBtn.setText("2 Players (WIP)");
        }
        twoPlayersBtn.setStyle("-fx-background-color: transparent;");
        twoPlayersBtn.setOnAction(e -> System.out.println("Mode 2 Players pas encore disponible."));

        // ----- BOUTON RULES -----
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

        // ----- BOUTON SETTINGS -----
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

        // ----- ACTIONS -----
        soloBtn.setOnAction(e -> showCharacterSelection());
        rulesBtn.setOnAction(e -> showRules());


        // ----- ASSEMBLAGE -----
        menuBox.getChildren().addAll(soloBtn, twoPlayersBtn, rulesBtn, settingsBtn);
        root.getChildren().add(menuBox);

        System.out.println("Affichage du MENU principal (Solo, 2Players, Rules et Settings).");
    }

    // Affiche les règles
    public void showRules(){
        clearScreen();

        // ----- FOND D'ÉCRAN -----
        Image bgMenuImg = Main.loadImage("/image/Background.png"); 
        if (bgMenuImg != null) {
            ImageView bgMenuIv = new ImageView(bgMenuImg);
            bgMenuIv.setPreserveRatio(true);
            bgMenuIv.setFitWidth(1900);
            bgMenuIv.setFitHeight(1080);
            bgMenuIv.setMouseTransparent(true);
            root.getChildren().add(bgMenuIv);
        }

        // ----- CONTENEUR PRINCIPAL -----
        VBox rulesBox = new VBox(30);
        rulesBox.setAlignment(Pos.CENTER);

        // ----- TEXTE DES RÈGLES -----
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
        javafx.scene.control.Label rulesLabel = new javafx.scene.control.Label(rulesText);
        rulesLabel.setStyle("-fx-font-size: 30px; -fx-text-fill: black;");

        // ----- BOUTON RETOUR -----
        Button backBtn = new Button("Back to Menu");
        backBtn.setStyle("-fx-font-size: 24px;");
        backBtn.setOnAction(e -> showMenu());

        // ----- ASSEMBLAGE -----
        rulesBox.getChildren().addAll(rulesLabel, backBtn);
        root.getChildren().add(rulesBox);

        System.out.println("Affichage des RÈGLES du jeu.");
    }

    // Affiche la sélection des personnages avec images
    public void showCharacterSelection() {
        clearScreen();

        // ----- FOND D'ÉCRAN -----
        Image bgMenuImg = Main.loadImage("/image/Background.png"); 
        if (bgMenuImg != null) {
            ImageView bgMenuIv = new ImageView(bgMenuImg);
            bgMenuIv.setPreserveRatio(true);
            bgMenuIv.setFitWidth(1900);
            bgMenuIv.setFitHeight(1080);
            bgMenuIv.setMouseTransparent(true);
            root.getChildren().add(bgMenuIv);
        }

        // ----- CONTENEUR PRINCIPAL -----
        VBox selectionBox = new VBox(20);
        selectionBox.setAlignment(Pos.CENTER);

        // ----- TEXTE D'INSTRUCTIONS -----
        javafx.scene.control.Label instructions = new javafx.scene.control.Label("Choose your character:");
        instructions.setStyle("-fx-font-size: 30px; -fx-text-fill: black;");

        // ----- TABLEAU DES IMAGES ET NOMS DES PERSOS -----
        String[] characters = {"Ryu", "Chunli", "Terry"};
        String[] paths = {"/Ryu/Ryu.png", "/Chunli/chunli.png", "/Terry/terry.png"};
        final int[] currentIndex = {0};

        // Image du personnage
        ImageView charView = new ImageView(Main.loadImage(paths[currentIndex[0]]));
        charView.setFitWidth(400);
        charView.setPreserveRatio(true);

        // Nom du personnage
        javafx.scene.control.Label charName = new javafx.scene.control.Label(characters[currentIndex[0]]);
        charName.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: darkred;");

        // ----- BOUTONS FLECHES -----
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

        // ----- HBOX POUR LE CAROUSEL -----
        javafx.scene.layout.HBox carouselBox = new javafx.scene.layout.HBox(20);
        carouselBox.setAlignment(Pos.CENTER);
        carouselBox.getChildren().addAll(leftBtn, charView, rightBtn);

        // ----- BOUTON CHOISIR -----
        Button selectBtn = new Button("Select");
        selectBtn.setStyle("-fx-font-size: 24px;");
        selectBtn.setOnAction(e -> startGame(characters[currentIndex[0]]));

        // ----- BOUTON RETOUR -----
        Button backBtn = new Button("Back to Menu");
        backBtn.setStyle("-fx-font-size: 24px;");
        backBtn.setOnAction(e -> showMenu());

        // ----- ASSEMBLAGE FINAL -----
        selectionBox.getChildren().addAll(instructions, carouselBox, charName, selectBtn, backBtn);

        root.getChildren().add(selectionBox);

        System.out.println("Affichage du carousel de sélection des personnages.");
}

    /**
     * Lance la partie une fois le personnage choisi.
     */
    public void startGame(Object selectedCharacter) {
        clearScreen();
        System.out.println("DÉBUT DE LA PARTIE avec le personnage choisi : " + selectedCharacter);
        gameManager.startGame(selectedCharacter); 
    }

    // ----- Efface le contenu du root -----
    protected void clearScreen() {
        root.getChildren().clear();
    }

    // afficher le nom du gagnant 
    public void showWinnerScreen(String winner) {
        clearScreen();

        // ----- FOND D'ÉCRAN -----
        Image bgImg = Main.loadImage("/image/Background.png"); // remplace par le chemin de ton image
        if (bgImg != null) {
            ImageView bgIv = new ImageView(bgImg);
            bgIv.setPreserveRatio(true);
            bgIv.setFitWidth(1900); // largeur de la scène
            bgIv.setFitHeight(1080); // hauteur de la scène
            bgIv.setMouseTransparent(true); // permet de cliquer à travers si nécessaire
            root.getChildren().add(bgIv); // ajouter le fond en premier
        }
        
        // Label central
        Label winnerLabel = new Label(winner + " WINS!");
        winnerLabel.setFont(new Font("Arial", 80));
        winnerLabel.setTextFill(Color.BLACK);

        root.getChildren().add(winnerLabel);

        // Centrer le texte
        StackPane.setAlignment(winnerLabel, javafx.geometry.Pos.CENTER);

        // Après 5 secondes, revenir au menu
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> showMenu());
        pause.play();
}

}