package com.game.menu;

import com.game.main.Main;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Classe responsable de la construction et de la gestion du menu principal.
 */
public class Menu {

    /**
     * Construit et affiche le menu (ajoute les nodes nécessaires dans le root).
     *
     * @param stage la Stage principale
     * @param root  le StackPane racine de la scène principale
     * @param mainScene la Scene principale (pour revenir depuis Rules)
     */
    public static void showMenu(Stage stage, StackPane root, Scene mainScene) {

        // Créer une nouvelle page (VBox) avec 3 boutons verticalement : Solo, 2players, Rules
        
        VBox menuBox = new VBox(100);
        menuBox.setAlignment(Pos.CENTER);

        // Créer les boutons en utilisant des images stockées dans /image
        Button soloBtn = new Button();
        Button twoPlayersBtn = new Button();
        Button rulesBtn = new Button();

        Image soloImg = Main.loadImage("/image/Solo_Btn.png");
        Image twoImg = Main.loadImage("/image/2players_Btn.png");
        Image rulesImg = Main.loadImage("/image/Rules_Btn.png");

            ImageView soloIv = new ImageView(soloImg);
            soloIv.setPreserveRatio(true);
            soloIv.setFitWidth(400);
            soloIv.setMouseTransparent(true);
            soloIv.setPickOnBounds(false);
            soloBtn.setGraphic(soloIv);
            soloBtn.setPickOnBounds(false);

            ImageView twoIv = new ImageView(twoImg);
            twoIv.setPreserveRatio(true);
            twoIv.setFitWidth(400);
            twoIv.setMouseTransparent(true);
            twoIv.setPickOnBounds(false);
            twoPlayersBtn.setGraphic(twoIv);
            twoPlayersBtn.setPickOnBounds(false);

            ImageView rulesIv = new ImageView(rulesImg);
            rulesIv.setPreserveRatio(true);
            rulesIv.setFitWidth(400);
            rulesIv.setMouseTransparent(true);
            rulesIv.setPickOnBounds(false);
            rulesBtn.setGraphic(rulesIv);
            rulesBtn.setPickOnBounds(false);

        String imgBtnStyle = "-fx-background-color: transparent;";
        soloBtn.setStyle(imgBtnStyle);
        twoPlayersBtn.setStyle(imgBtnStyle);
        rulesBtn.setStyle(imgBtnStyle);

        menuBox.getChildren().addAll(soloBtn, twoPlayersBtn, rulesBtn);

        // Ajouter la boîte de menu au-dessus du background
        root.getChildren().add(menuBox);

        // Actions
        soloBtn.setOnAction(ev -> System.out.println("Solo sélectionné"));
        twoPlayersBtn.setOnAction(ev -> System.out.println("2players sélectionné"));

        rulesBtn.setOnAction(ev -> {

            // Construire la scène des règles
            VBox rulesBox = new VBox(20);
            rulesBox.setAlignment(Pos.CENTER);
            rulesBox.setStyle("-fx-padding: 40; -fx-background-color: transparent;");

            Label title = new Label("Rules");
            title.setStyle("-fx-text-fill: black; -fx-font-size: 28px; -fx-font-weight: bold;");

            Label l1 = new Label("Left -> Q");
            Label l2 = new Label("Right -> D");
            Label l3 = new Label("Jump -> Z or Space");
            Label l4 = new Label("Punch -> A");
            Label l5 = new Label("Kick -> E");
            Label l6 = new Label("Speed Punch -> Left or Right + Punch");
            Label l7 = new Label("Speed Kick -> Left or Right + Kick");
            Label l8 = new Label("Height Punch -> Jump + Punch");
            Label l9 = new Label("Height Kick -> Jump + Kick");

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
            Image backImg = Main.loadImage("/image/Back_Btn.png");
            if (backImg != null) {
                ImageView backIv = new ImageView(backImg);
                backIv.setPreserveRatio(true);
                backIv.setFitWidth(150);
                backIv.setMouseTransparent(true);
                backBtn.setPickOnBounds(false);
                backBtn.setGraphic(backIv);
                backBtn.setStyle("-fx-background-color: transparent;");
            } else {
                backBtn.setText("Back");
                backBtn.setStyle("-fx-font-size: 18px; -fx-padding: 8 16;");
            }

            rulesBox.getChildren().addAll(title, l1, l2, l3, l4, l5, l6, l7, l8, l9, backBtn);

            StackPane rulesRoot = new StackPane();
            Scene rulesScene = new Scene(rulesRoot, mainScene.getWidth(), mainScene.getHeight());

            Image rulesBg = Main.loadImage("/image/Background.png");
                ImageView rulesBgIv = new ImageView(rulesBg);
                rulesBgIv.setPreserveRatio(true);
                rulesBgIv.setFitWidth(1900);
                rulesBgIv.setFitHeight(1080);
                rulesBgIv.setMouseTransparent(true);
                rulesRoot.getChildren().add(rulesBgIv);

            rulesRoot.getChildren().add(rulesBox);

            backBtn.setOnAction(backEv -> {
                stage.setScene(mainScene);
                if (root.getChildren().contains(menuBox)) {
                }
            });

            stage.setScene(rulesScene);
        });
    }

}