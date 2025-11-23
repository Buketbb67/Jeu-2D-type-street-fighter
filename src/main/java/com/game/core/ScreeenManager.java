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
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Gère l'affichage des différents écrans du jeu
 * (menu principal, sélection des personnages, règles, paramètres, écran de fin)
 */
public class ScreeenManager {

    // Attributs JavaFX
    protected Stage stage;
    protected Scene mainScence;
    protected StackPane root;
    protected GameManager gameManager;

    // Styles réutilisables
    private static final String PIXEL_FONT = "'Pixelify Sans', 'Press Start 2P', 'VT323', monospace";
    private static final String EPITECH_BLUE = "#052261";
    private static final String BTN_STYLE = "-fx-font-family: " + PIXEL_FONT + "; -fx-font-size: 26px; -fx-text-fill: white; -fx-background-color: " + EPITECH_BLUE + "; -fx-padding: 12 35; -fx-border-color: white; -fx-border-width: 2px; -fx-cursor: hand;";
    private static final String BTN_HOVER_STYLE = "-fx-font-family: " + PIXEL_FONT + "; -fx-font-size: 26px; -fx-text-fill: " + EPITECH_BLUE + "; -fx-background-color: white; -fx-padding: 12 35; -fx-border-color: " + EPITECH_BLUE + "; -fx-border-width: 2px; -fx-cursor: hand;";

    // ==================== CONSTRUCTEUR ====================

    public ScreeenManager(Stage stage, Scene scene, StackPane root, GameManager gameManager) {
        this.stage = stage;
        this.mainScence = scene;
        this.root = root;
        this.gameManager = gameManager;
    }

    // ==================== MENU PRINCIPAL ====================

    /**
     * Affiche le menu principal avec 4 boutons (Solo, 2 Players, Rules, Settings)
     */
    public void showMenu() {
        clearScreen();
        SoundManager.getInstance().playMenuMusic();
        addBackground();

        VBox menuBox = new VBox(40);
        menuBox.setAlignment(Pos.CENTER);

        // Boutons avec images
        Button soloBtn = createImageButton("/image/Solo_Btn.png", "Solo", 400);
        soloBtn.setOnAction(e -> showCharacterSelection(false));

        Button twoPlayersBtn = createImageButton("/image/2players_Btn.png", "2 Players", 400);
        twoPlayersBtn.setOnAction(e -> showCharacterSelection(true));

        Button rulesBtn = createImageButton("/image/Rules_Btn.png", "Rules", 400);
        rulesBtn.setOnAction(e -> showRules());

        Button settingsBtn = createImageButton("/image/settings_Btn.png", "Settings", 400);
        settingsBtn.setOnAction(e -> showSettings());

        menuBox.getChildren().addAll(soloBtn, twoPlayersBtn, rulesBtn, settingsBtn);
        root.getChildren().add(menuBox);
    }

    // ==================== RÈGLES ====================

    /**
     * Affiche l'écran des contrôles et combos
     */
    public void showRules() {
        clearScreen();
        addBackground();

        VBox rulesBox = new VBox(30);
        rulesBox.setAlignment(Pos.CENTER);

        // Titre
        Label titleLabel = new Label("CONTROLS & COMBOS");
        titleLabel.setStyle("-fx-font-family: " + PIXEL_FONT + "; -fx-font-size: 50px; -fx-font-weight: bold; -fx-text-fill: " + EPITECH_BLUE + "; -fx-effect: dropshadow(gaussian, white, 2, 0.8, 1, 1);");

        // Bloc de règles
        String rulesText = 
            "       Keyboard \n" +
            "Q/D = Move   Z = Jump   A = Punch   E = Kick\n\n" +
            "       Controller\n" +
            "Stick/Arrows = Move    ◻/L1/L2/ = Jump\n" +
            "○ = Punch   🛆= Kick\n\n" +
            "       SPECIAL COMBOS\n" +
            "Jump + Kick = heightkick\n" +
            "Jump + punch = heightpunch";

        Label rulesLabel = new Label(rulesText);
        rulesLabel.setStyle("-fx-font-family: " + PIXEL_FONT + "; -fx-font-size: 22px; -fx-text-fill: " + EPITECH_BLUE + "; -fx-background-color: rgba(255,255,255,0.75); -fx-padding: 30; -fx-border-color: " + EPITECH_BLUE + "; -fx-border-width: 3px; -fx-line-spacing: 5px; -fx-effect: dropshadow(gaussian, rgba(5,34,97,0.4), 12, 0.5, 0, 5);");

        // Bouton retour
        Button backBtn = createStyledButton("BACK TO MENU");
        backBtn.setOnAction(e -> showMenu());

        rulesBox.getChildren().addAll(titleLabel, rulesLabel, backBtn);
        root.getChildren().add(rulesBox);
    }

    // ==================== PARAMÈTRES ====================

    /**
     * Affiche l'écran des paramètres (mute/demute)
     */
    public void showSettings() {
        clearScreen();
        addBackground();

        VBox settingsBox = new VBox(30);
        settingsBox.setAlignment(Pos.CENTER);

        // Titre
        Label titleLabel = new Label("SETTINGS");
        titleLabel.setStyle("-fx-font-family: " + PIXEL_FONT + "; -fx-font-size: 50px; -fx-font-weight: bold; -fx-text-fill: " + EPITECH_BLUE + "; -fx-effect: dropshadow(gaussian, white, 2, 0.8, 1, 1);");

        // Boutons mute/demute
        Button muteBtn = createStyledButton("MUTE SOUNDS");
        muteBtn.setOnAction(e -> SoundManager.getInstance().muteAll());

        Button deMuteBtn = createStyledButton("UNMUTE SOUNDS");
        deMuteBtn.setOnAction(e -> SoundManager.getInstance().demuteAll());

        // Bouton retour
        Button backBtn = createStyledButton("BACK TO MENU");
        backBtn.setOnAction(e -> showMenu());

        settingsBox.getChildren().addAll(titleLabel, muteBtn, deMuteBtn, backBtn);
        root.getChildren().add(settingsBox);
    }

    // ==================== SÉLECTION DES PERSONNAGES ====================

    /**
     * Affiche l'écran de sélection des personnages 
     */
    public void showCharacterSelection(boolean multiplayer) {
        clearScreen();
        addBackground();

        // Liste des personnages
        Name[] characters = {Name.Aya, Name.Buket, Name.Dims, Name.Theo};
        String[] paths = {"/Chunli/Chunli.png", "/Sakura/Sakura.png", "/Terry/Terry.png", "/Ryu/Ryu.png"};

        // Styles
        String labelStyle = "-fx-font-size: 34px; -fx-font-family: 'Arial Black'; -fx-font-weight: bold; -fx-text-fill: " + EPITECH_BLUE + "; -fx-effect: dropshadow(gaussian, black, 5, 0.5, 2, 2);";
        String btnStyle = "-fx-font-size: 50px; -fx-background-color: transparent;";

        // Index des persos sélectionnés
        final int[] p1Index = {0};
        final int[] p2Index = {1};

        // Carousel P1
        VBox p1Box = new VBox(10);
        p1Box.setAlignment(Pos.CENTER);
        Label p1Title = new Label("Choose your character : ");
        p1Title.setStyle(labelStyle);
        ImageView p1View = new ImageView(Main.loadImage(paths[p1Index[0]]));
        p1View.setFitWidth(300);
        p1View.setPreserveRatio(true);
        Label p1Name = new Label(characters[p1Index[0]].name());
        p1Name.setStyle(labelStyle);

        Button p1Left = new Button("<");
        p1Left.setStyle(btnStyle);
        p1Left.setOnAction(e -> {
            p1Index[0] = (p1Index[0] - 1 + characters.length) % characters.length;
            p1View.setImage(Main.loadImage(paths[p1Index[0]]));
            p1Name.setText(characters[p1Index[0]].name());
        });

        Button p1Right = new Button(">");
        p1Right.setStyle(btnStyle);
        p1Right.setOnAction(e -> {
            p1Index[0] = (p1Index[0] + 1) % characters.length;
            p1View.setImage(Main.loadImage(paths[p1Index[0]]));
            p1Name.setText(characters[p1Index[0]].name());
        });

        HBox p1Carousel = new HBox(20);
        p1Carousel.setAlignment(Pos.CENTER);
        p1Carousel.getChildren().addAll(p1Left, p1View, p1Right);
        p1Box.getChildren().addAll(p1Title, p1Carousel, p1Name);

        // Carousel P2
        VBox p2Box = new VBox(10);
        p2Box.setAlignment(Pos.CENTER);
        String p2TitleText = multiplayer ? "Choose your character (manette)" : "Choose your opponent ";
        Label p2Title = new Label(p2TitleText);
        p2Title.setStyle(labelStyle);
        ImageView p2View = new ImageView(Main.loadImage(paths[p2Index[0]]));
        p2View.setFitWidth(300);
        p2View.setPreserveRatio(true);
        Label p2Name = new Label(characters[p2Index[0]].name());
        p2Name.setStyle(labelStyle);

        Button p2Left = new Button("<");
        p2Left.setStyle(btnStyle);
        p2Left.setOnAction(e -> {
            p2Index[0] = (p2Index[0] - 1 + characters.length) % characters.length;
            p2View.setImage(Main.loadImage(paths[p2Index[0]]));
            p2Name.setText(characters[p2Index[0]].name());
        });

        Button p2Right = new Button(">");
        p2Right.setStyle(btnStyle);
        p2Right.setOnAction(e -> {
            p2Index[0] = (p2Index[0] + 1) % characters.length;
            p2View.setImage(Main.loadImage(paths[p2Index[0]]));
            p2Name.setText(characters[p2Index[0]].name());
        });

        HBox p2Carousel = new HBox(20);
        p2Carousel.setAlignment(Pos.CENTER);
        p2Carousel.getChildren().addAll(p2Left, p2View, p2Right);
        p2Box.getChildren().addAll(p2Title, p2Carousel, p2Name);

        // Container des 2 carousels
        HBox playersBox = new HBox(100);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.getChildren().addAll(p1Box, p2Box);

        // Boutons FIGHT et BACK
        Button selectBtn = createStyledButton("FIGHT!");
        selectBtn.setOnAction(e -> {
            String p1Char = characters[p1Index[0]].name();
            String p2Char = characters[p2Index[0]].name();
            startGame(p1Char, p2Char, multiplayer);
        });

        Button backBtn = createStyledButton("BACK TO MENU");
        backBtn.setOnAction(e -> showMenu());

        HBox buttonsBox = new HBox(30);
        buttonsBox.setAlignment(Pos.CENTER);
        buttonsBox.getChildren().addAll(selectBtn, backBtn);

        // Assemblage final
        VBox mainBox = new VBox(40);
        mainBox.setAlignment(Pos.CENTER);
        mainBox.setPadding(new Insets(50, 0, 0, 0));
        mainBox.getChildren().addAll(playersBox, buttonsBox);

        root.getChildren().add(mainBox);
    }

    // ==================== LANCEMENT DU JEU ====================

    /**
     * Démarre une partie avec les 2 personnages choisis
     */
    public void startGame(String p1Character, String p2Character, boolean multiplayer) {
        clearScreen();
        System.out.println("Début partie : P1=" + p1Character + ", P2=" + p2Character + ", multi=" + multiplayer);
        SoundManager.getInstance().stopMenuMusic();
        gameManager.startGame(p1Character, p2Character, multiplayer);
    }

    public void startGame(String selectedCharacter, boolean multiplayer) {
        startGame(selectedCharacter, "Buket", multiplayer);
    }

    // ==================== ÉCRAN DE FIN ====================

    /**
     * Affiche l'écran du gagnant puis retour au menu après 3 secondes
     */
    public void showWinnerScreen(String winnerName) {
        clearScreen();
        addBackground();

        String displayName = getDisplayName(winnerName);

        Label winnerLabel = new Label(displayName + " IS THE GOAT !!");
        winnerLabel.setFont(new Font("Arial", 80));
        winnerLabel.setTextFill(Color.BLACK);

        root.getChildren().add(winnerLabel);
        StackPane.setAlignment(winnerLabel, Pos.CENTER);

        // Retour au menu après 3 secondes
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> showMenu());
        pause.play();
    }

    // MÉTHODES UTILITAIRES

    /**
     * Convertit le nom enum  en nom de personnage 
     */
    private String getDisplayName(String enumName) {
        return switch (enumName) {
            case "Aya" -> "CHUNLI";
            case "Buket" -> "SAKURA";
            case "Dims" -> "TERRY";
            case "Theo" -> "RYU";
            default -> enumName.toUpperCase();
        };
    }

    /**
     * Ajoute le fond d'écran
     */
    private void addBackground() {
        Image bgMenuImg = Main.loadImage("/image/Background.png");
        if (bgMenuImg != null) {
            ImageView bgMenuIv = new ImageView(bgMenuImg);
            bgMenuIv.setPreserveRatio(true);
            bgMenuIv.setFitWidth(1900);
            bgMenuIv.setFitHeight(1080);
            bgMenuIv.setMouseTransparent(true);
            root.getChildren().add(bgMenuIv);
        }
    }

    /**
     * Crée un bouton avec image ou texte par défaut
     */
    private Button createImageButton(String imagePath, String defaultText, int width) {
        Button btn = new Button();
        Image img = Main.loadImage(imagePath);
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(width);
            btn.setGraphic(iv);
        } else {
            btn.setText(defaultText);
        }
        btn.setStyle("-fx-background-color: transparent;");
        return btn;
    }

    private Button createStyledButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(BTN_STYLE);
        btn.setOnMouseEntered(e -> btn.setStyle(BTN_HOVER_STYLE));
        btn.setOnMouseExited(e -> btn.setStyle(BTN_STYLE));
        return btn;
    }

    /**
     * Efface tous les éléments de l'écran
     */
    protected void clearScreen() {
        root.getChildren().clear();
    }
}