package com.game.core;

import com.game.main.Main;
import com.game.model.Name;
import com.game.sound.SoundManager;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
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
        SoundManager.getInstance().playMenuMusic(); // lancer la musique du menu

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

        // ----- BOUTON SETTINGS -----
        Button settingsBtn = new Button();
        Image settingsImg = Main.loadImage("/image/settings_Btn.png");
        if (settingsImg != null) {
            ImageView settingsIv = new ImageView(settingsImg);
            settingsIv.setPreserveRatio(true);
            settingsIv.setFitWidth(400);
            settingsBtn.setGraphic(settingsIv);
        } else {
            settingsBtn.setText("Settings");
        }
        settingsBtn.setStyle("-fx-background-color: transparent;");
        settingsBtn.setOnAction(e -> showSettings());

        // Assemblage
        menuBox.getChildren().addAll(soloBtn, twoPlayersBtn, rulesBtn, settingsBtn);
        root.getChildren().add(menuBox);

        System.out.println("Affichage du MENU principal (Solo, 2Players, Rules et Settings).");
    }

    // ----- Affiche le menu des paramètres -----
    public void showSettings() {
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
        VBox settingsBox = new VBox(40);
        settingsBox.setAlignment(Pos.CENTER);

        // ----- TITRE -----
        Label title = new Label("SETTINGS");
        title.setStyle("-fx-font-size: 50px; -fx-text-fill: black; -fx-font-weight: bold;");

        // ----- BOUTON MUTE -----
        Button muteBtn = new Button("Mute");
        muteBtn.setStyle("-fx-font-size: 30px;");
        muteBtn.setOnAction(e -> {
            SoundManager.getInstance().muteAll();
            System.out.println("Sons MUTE");
        });

        // ----- BOUTON DEMUTE -----
        Button deMuteBtn = new Button("Demute");
        deMuteBtn.setStyle("-fx-font-size: 30px;");
        deMuteBtn.setOnAction(e -> {
            SoundManager.getInstance().demuteAll();
            System.out.println("Sons DEMUTE");
        });

        // ----- BOUTON BACK -----
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-font-size: 30px;");
        backBtn.setOnAction(e -> showMenu());

        // ----- ASSEMBLAGE -----
        settingsBox.getChildren().addAll(title, muteBtn, deMuteBtn, backBtn);
        root.getChildren().add(settingsBox);

        System.out.println("Affichage du menu SETTINGS.");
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
    instructions.setStyle(
    "-fx-font-size: 34px;" + "-fx-font-family: 'Arial Black';" + "-fx-font-weight: bold;" + "-fx-text-fill: #052261ff;" + "-fx-effect: dropshadow(gaussian, black, 5, 0.5, 2, 2);");
    instructions.setPadding(new Insets(80, 0, 0, 0));  // top, right, bottom, left



    //  On passe en ENUM pour correspondre à Player(Object)
    Name[] characters = {Name.Aya, Name.Buket, Name.Dims, Name.Theo};

    //  Chemins correspondant aux personnages
    String[] paths = {
        "/Chunli/Chunli.png",  // Aya
        "/Sakura/Sakura.png",  // Buket
        "/Terry/Terry.png"  ,   // Dims 
        "/Ryu/Ryu.png"  // theo
    };

    final int[] currentIndex = {0};

    ImageView charView = new ImageView(Main.loadImage(paths[currentIndex[0]]));
    charView.setFitWidth(400);
    charView.setPreserveRatio(true);

    Label charName = new Label(characters[currentIndex[0]].name());
    charName.setStyle("-fx-font-size: 34px;" + "-fx-font-family: 'Arial Black';" + "-fx-font-weight: bold;" + "-fx-text-fill: #052261ff;" + "-fx-effect: dropshadow(gaussian, black, 5, 0.5, 2, 2);");

    Button leftBtn = new Button("<");
    leftBtn.setStyle("-fx-font-size: 50px; -fx-background-color: transparent;");

    Button rightBtn = new Button(">");
    rightBtn.setStyle("-fx-font-size: 50px; -fx-background-color: transparent;");

    leftBtn.setOnAction(e -> {
        currentIndex[0] = (currentIndex[0] - 1 + characters.length) % characters.length;
        charView.setImage(Main.loadImage(paths[currentIndex[0]]));
        charName.setText(characters[currentIndex[0]].name());
    });

    rightBtn.setOnAction(e -> {
        currentIndex[0] = (currentIndex[0] + 1) % characters.length;
        charView.setImage(Main.loadImage(paths[currentIndex[0]]));
        charName.setText(characters[currentIndex[0]].name());
    });

    javafx.scene.layout.HBox carouselBox = new javafx.scene.layout.HBox(20);
    carouselBox.setAlignment(Pos.CENTER);
    carouselBox.getChildren().addAll(leftBtn, charView, rightBtn);

    Button selectBtn = new Button("Select");
    selectBtn.setStyle( "-fx-font-family: 'VT323', 'Consolas', monospace;" + "-fx-font-size: 28px;" + "-fx-font-weight: light;" + "-fx-text-fill: #3a3a3a;" + "-fx-background-color: linear-gradient(#d0d8e8, #a0b0c0);" +   "-fx-background-radius: 4;" + "-fx-padding: 8 20 8 20;" + "-fx-effect: dropshadow(one-pass-box, #808080, 3, 0, 2, 2);" );                          
                           
    selectBtn.setOnAction(e -> {
        Name selected = characters[currentIndex[0]];

        System.out.println("Selected → " + selected + " | multi=" + multiplayer);

        // IMPORTANT : on envoie selected.name()
        startGame(selected.name(), multiplayer);
    });

    Button backBtn = new Button("Back to Menu");
    backBtn.setStyle( "-fx-font-family: 'VT323', 'Consolas', monospace;" + "-fx-font-size: 28px;" + "-fx-font-weight: bold;" + "-fx-text-fill: #3a3a3a;" + "-fx-background-color: linear-gradient(#d0d8e8, #a0b0c0);" +   "-fx-background-radius: 4;" + "-fx-padding: 8 20 8 20;" + "-fx-effect: dropshadow(one-pass-box, #808080, 3, 0, 2, 2);" );    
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
        SoundManager.getInstance().stopMenuMusic(); // arrêter la musique du menu
        gameManager.startGame(selectedCharacter, multiplayer);
    }


   
    // CLEAR
    
    protected void clearScreen() {
        root.getChildren().clear();
    }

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
