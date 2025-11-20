package com.game.menu;

import com.game.core.GameManager;
import com.game.model.Name;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class Menu {

    private final StackPane root;
    private final GameManager gameManager;

    public Menu(StackPane root, GameManager gameManager) {
        this.root = root;
        this.gameManager = gameManager;
    }

    /** Affiche le menu principal */
    public void showMenu() {
        root.getChildren().clear();

        VBox menuBox = new VBox(40);
        menuBox.setAlignment(Pos.CENTER);

        Button soloBtn = createImageButton("/image/Solo_Btn.png", 400);
        Button twoPlayersBtn = createImageButton("/image/2players_Btn.png", 400);
        Button rulesBtn = createImageButton("/image/Rules_Btn.png", 400);

        menuBox.getChildren().addAll(soloBtn, twoPlayersBtn, rulesBtn);
        root.getChildren().add(menuBox);

        // Actions
        soloBtn.setOnAction(e -> showCharacterSelection());
        twoPlayersBtn.setOnAction(e -> System.out.println("Mode 2 players pas encore disponible."));
        rulesBtn.setOnAction(e -> showRules());
    }

    /** Affiche les règles */
    private void showRules() {
        root.getChildren().clear();

        VBox rulesBox = new VBox(20);
        rulesBox.setAlignment(Pos.CENTER);

        String rulesText = """
            Left -> Q
            Right -> D
            Jump -> Z
            Punch -> A
            Kick -> E
            Speed Punch -> Left/Right + Punch
            Speed Kick -> Left/Right + Kick
            Height Punch -> Jump + Punch
            Height Kick -> Jump + Kick
            """;

        javafx.scene.control.Label rulesLabel = new javafx.scene.control.Label(rulesText);
        rulesLabel.setStyle("-fx-font-size: 28px; -fx-text-fill: black;");

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-font-size: 24px;");
        backBtn.setOnAction(e -> showMenu());

        rulesBox.getChildren().addAll(rulesLabel, backBtn);
        root.getChildren().add(rulesBox);
    }

    /** Carousel de sélection de personnage */
    private void showCharacterSelection() {
        root.getChildren().clear();

        VBox selectionBox = new VBox(20);
        selectionBox.setAlignment(Pos.CENTER);

        String[] characters = {"Ryu", "Chunli", "Terry"};
        String[] paths = {"/Ryu/Ryu.png", "/Chunli/chunli.png", "/Terry/terry.png"};
        final int[] currentIndex = {0};

        ImageView charView = new ImageView(new Image(getClass().getResourceAsStream(paths[currentIndex[0]])));
        charView.setFitWidth(400);
        charView.setPreserveRatio(true);

        javafx.scene.control.Label charName = new javafx.scene.control.Label(characters[currentIndex[0]]);
        charName.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: darkred;");

        Button leftBtn = new Button("<");
        leftBtn.setStyle("-fx-font-size: 50px; -fx-background-color: transparent;");
        Button rightBtn = new Button(">");
        rightBtn.setStyle("-fx-font-size: 50px; -fx-background-color: transparent;");

        leftBtn.setOnAction(e -> {
            currentIndex[0] = (currentIndex[0] - 1 + characters.length) % characters.length;
            charView.setImage(new Image(getClass().getResourceAsStream(paths[currentIndex[0]])));
            charName.setText(characters[currentIndex[0]]);
        });

        rightBtn.setOnAction(e -> {
            currentIndex[0] = (currentIndex[0] + 1) % characters.length;
            charView.setImage(new Image(getClass().getResourceAsStream(paths[currentIndex[0]])));
            charName.setText(characters[currentIndex[0]]);
        });

        HBox carouselBox = new HBox(20, leftBtn, charView, rightBtn);
        carouselBox.setAlignment(Pos.CENTER);

        Button selectBtn = new Button("Select");
        selectBtn.setStyle("-fx-font-size: 24px;");
        selectBtn.setOnAction(e -> {
            String character = characters[currentIndex[0]];
            Name selectedCharacter;
            switch (character.toLowerCase()) {
                case "ryu" -> selectedCharacter = Name.Aya;
                case "chunli" -> selectedCharacter = Name.Theo;
                case "terry" -> selectedCharacter = Name.Dims;
                default -> selectedCharacter = Name.Aya;
            }
            gameManager.startGame(selectedCharacter);
        });

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-font-size: 24px;");
        backBtn.setOnAction(e -> showMenu());

        selectionBox.getChildren().addAll(charName, carouselBox, selectBtn, backBtn);
        root.getChildren().add(selectionBox);
    }

    /** Crée un bouton avec image */
    private Button createImageButton(String path, double width) {
        Button btn = new Button();
        Image img = new Image(getClass().getResourceAsStream(path));
        ImageView iv = new ImageView(img);
        iv.setFitWidth(width);
        iv.setPreserveRatio(true);
        btn.setGraphic(iv);
        btn.setStyle("-fx-background-color: transparent;");
        return btn;
    }
}
