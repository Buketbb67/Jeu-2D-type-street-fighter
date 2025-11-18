package com.game.menu;

import com.game.main.Main;

import com.game.model.Player;
import com.game.model.Bot;
import com.game.model.Name;
import com.game.view.PlayerView;
import com.game.model.Fightview;
import com.game.model.Fight;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.HBox;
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
        soloBtn.setOnAction(ev -> {
            // Construire l'écran de sélection de personnage
            StackPane selectRoot = new StackPane();
            Scene selectScene = new Scene(selectRoot, mainScene.getWidth(), mainScene.getHeight());

            Image bg = Main.loadImage("/image/Background.png");
            if (bg != null) {
                ImageView bgIv = new ImageView(bg);
                bgIv.setPreserveRatio(true);
                bgIv.setFitWidth(1900);
                bgIv.setFitHeight(1080);
                bgIv.setMouseTransparent(true);
                selectRoot.getChildren().add(bgIv);
            }

            // Aperçu central avec flèches
            final int previewW = 700;
            final int previewH = 700;
            Canvas preview = new Canvas(previewW, previewH);
            GraphicsContext gc = preview.getGraphicsContext2D();

            Name[] names = Name.values();
            final int[] currentIndex = new int[] { 0 };

            Player[] playerHolder = new Player[] { new Player(names[currentIndex[0]], 100, 0, 0) };
            PlayerView[] pvHolder = new PlayerView[] { new PlayerView(playerHolder[0]) };

            HBox centerHBox = new HBox(10);
            centerHBox.setAlignment(Pos.CENTER);

            Button leftBtn = new Button("<");
            leftBtn.setStyle("-fx-font-size: 48px; -fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white;");
            leftBtn.setMinSize(100, 50);

            Button rightBtn = new Button(">");
            rightBtn.setStyle("-fx-font-size: 48px; -fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white;");
            rightBtn.setMinSize(100, 50);

            centerHBox.getChildren().addAll(leftBtn, preview, rightBtn);

            Label nameLabel = new Label(names[currentIndex[0]].toString());
            nameLabel.setStyle("-fx-font-size: 32px; -fx-text-fill: black; -fx-font-weight: bold;");

            VBox centerVBox = new VBox(-100, nameLabel, centerHBox);
            centerVBox.setAlignment(Pos.CENTER);
            selectRoot.getChildren().add(centerVBox);

            // Play / Back (empilés verticalement pour la scène Solo)
            VBox btnBox = new VBox(20);
            btnBox.setAlignment(Pos.BOTTOM_CENTER);
            btnBox.setTranslateY(-40);

            Button playBtn = new Button();
            Image playImg = Main.loadImage("/image/Start_Btn.png");
            if (playImg != null) {
                ImageView playIv = new ImageView(playImg);
                playIv.setPreserveRatio(true);
                playIv.setFitWidth(200);
                playBtn.setGraphic(playIv);
                playBtn.setStyle("-fx-background-color: transparent;");
            } else playBtn.setText("Play");

            Button backBtn = new Button();
            Image backImg = Main.loadImage("/image/Back_Btn.png");
            if (backImg != null) {
                ImageView backIv = new ImageView(backImg);
                backIv.setPreserveRatio(true);
                backIv.setFitWidth(150);
                backBtn.setGraphic(backIv);
                backBtn.setStyle("-fx-background-color: transparent;");
            } else backBtn.setText("Back");

            btnBox.getChildren().addAll(playBtn, backBtn);
            selectRoot.getChildren().add(btnBox);

            // Preview loop
            AnimationTimer previewLoop = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    pvHolder[0].update(now);
                    gc.clearRect(0, 0, preview.getWidth(), preview.getHeight());
                    double groundY = previewH * 0.78;
                    double scale = 5.0; // grosseur dans la sélection
                    double centerX = previewW / 2.0;
                    pvHolder[0].renderAt(gc, groundY, centerX, scale);
                }
            };
            previewLoop.start();

            backBtn.setOnAction(backEv -> {
                previewLoop.stop();
                stage.setScene(mainScene);
            });

            // navigation
            leftBtn.setOnAction(e2 -> {
                currentIndex[0] = (currentIndex[0] - 1 + names.length) % names.length;
                playerHolder[0] = new Player(names[currentIndex[0]], 100, 0, 0);
                pvHolder[0] = new PlayerView(playerHolder[0]);
                nameLabel.setText(names[currentIndex[0]].toString());
            });

            rightBtn.setOnAction(e2 -> {
                currentIndex[0] = (currentIndex[0] + 1) % names.length;
                playerHolder[0] = new Player(names[currentIndex[0]], 100, 0, 0);
                pvHolder[0] = new PlayerView(playerHolder[0]);
                nameLabel.setText(names[currentIndex[0]].toString());
            });

            playBtn.setOnAction(playEv -> {
                previewLoop.stop();
                Player selected = playerHolder[0];
                Bot bot = new Bot(Name.Buket, 100, 600, 0, selected);
                Fightview fightView = new Fightview(selected, bot);
                Fight fight = new Fight(selected, bot, fightView);
                fight.startfight();

                StackPane fightRoot = new StackPane();
                fightRoot.getChildren().add(fightView.getCanvas());
                Scene fightScene = new Scene(fightRoot, mainScene.getWidth(), mainScene.getHeight());
                stage.setScene(fightScene);
            });

            stage.setScene(selectScene);
        });
        twoPlayersBtn.setOnAction(ev -> {
            // Construire l'écran de sélection pour 2 joueurs (deux aperçus côte à côte)
            StackPane selectRoot = new StackPane();
            Scene selectScene = new Scene(selectRoot, mainScene.getWidth(), mainScene.getHeight());

            Image bg = Main.loadImage("/image/Background.png");
            if (bg != null) {
                ImageView bgIv = new ImageView(bg);
                bgIv.setPreserveRatio(true);
                bgIv.setFitWidth(1900);
                bgIv.setFitHeight(1080);
                bgIv.setMouseTransparent(true);
                selectRoot.getChildren().add(bgIv);
            }

            final int previewW = 500;
            final int previewH = 500;
            Canvas preview1 = new Canvas(previewW, previewH);
            Canvas preview2 = new Canvas(previewW, previewH);
            GraphicsContext gc1 = preview1.getGraphicsContext2D();
            GraphicsContext gc2 = preview2.getGraphicsContext2D();

            Name[] names = Name.values();
            final int[] idx1 = new int[] { 0 };
            final int[] idx2 = new int[] { 1 % names.length };

            Player[] player1Holder = new Player[] { new Player(names[idx1[0]], 100, 0, 0) };
            Player[] player2Holder = new Player[] { new Player(names[idx2[0]], 100, 0, 0) };

            PlayerView[] pv1Holder = new PlayerView[] { new PlayerView(player1Holder[0]) };
            PlayerView[] pv2Holder = new PlayerView[] { new PlayerView(player2Holder[0]) };

            // Controls for player 1
            Button left1 = new Button("<");
            left1.setStyle("-fx-font-size: 36px; -fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white;");
            left1.setMinSize(80, 40);
            Button right1 = new Button(">");
            right1.setStyle("-fx-font-size: 36px; -fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white;");
            right1.setMinSize(80, 40);

            Label name1 = new Label(names[idx1[0]].toString());
            name1.setStyle("-fx-font-size: 24px; -fx-text-fill: black; -fx-font-weight: bold;");

            HBox previewBox1 = new HBox(8, left1, preview1, right1);
            previewBox1.setAlignment(Pos.CENTER);
            VBox playerBox1 = new VBox(8, name1, previewBox1);
            playerBox1.setAlignment(Pos.CENTER);

            // Controls for player 2
            Button left2 = new Button("<");
            left2.setStyle("-fx-font-size: 36px; -fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white;");
            left2.setMinSize(80, 40);
            Button right2 = new Button(">");
            right2.setStyle("-fx-font-size: 36px; -fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white;");
            right2.setMinSize(80, 40);

            Label name2 = new Label(names[idx2[0]].toString());
            name2.setStyle("-fx-font-size: 24px; -fx-text-fill: black; -fx-font-weight: bold;");

            HBox previewBox2 = new HBox(8, left2, preview2, right2);
            previewBox2.setAlignment(Pos.CENTER);
            VBox playerBox2 = new VBox(8, name2, previewBox2);
            playerBox2.setAlignment(Pos.CENTER);

            HBox centerHBox = new HBox(40, playerBox1, playerBox2);
            centerHBox.setAlignment(Pos.CENTER);
            VBox centerVBox = new VBox(20, centerHBox);
            centerVBox.setAlignment(Pos.CENTER);
            selectRoot.getChildren().add(centerVBox);

            // Play / Back buttons
            VBox btnBox = new VBox(20);
            btnBox.setAlignment(Pos.BOTTOM_CENTER);
            btnBox.setTranslateY(-40);

            Button playBtn = new Button();
            Image playImg = Main.loadImage("/image/Start_Btn.png");
            if (playImg != null) {
                ImageView playIv = new ImageView(playImg);
                playIv.setPreserveRatio(true);
                playIv.setFitWidth(200);
                playBtn.setGraphic(playIv);
                playBtn.setStyle("-fx-background-color: transparent;");
            } else playBtn.setText("Play");

            Button backBtn = new Button();
            Image backImg = Main.loadImage("/image/Back_Btn.png");
            if (backImg != null) {
                ImageView backIv = new ImageView(backImg);
                backIv.setPreserveRatio(true);
                backIv.setFitWidth(150);
                backBtn.setGraphic(backIv);
                backBtn.setStyle("-fx-background-color: transparent;");
            } else backBtn.setText("Back");

            btnBox.getChildren().addAll(playBtn, backBtn);
            selectRoot.getChildren().add(btnBox);

            // Navigation actions
            left1.setOnAction(e -> {
                idx1[0] = (idx1[0] - 1 + names.length) % names.length;
                player1Holder[0] = new Player(names[idx1[0]], 100, 0, 0);
                pv1Holder[0] = new PlayerView(player1Holder[0]);
                name1.setText(names[idx1[0]].toString());
            });
            right1.setOnAction(e -> {
                idx1[0] = (idx1[0] + 1) % names.length;
                player1Holder[0] = new Player(names[idx1[0]], 100, 0, 0);
                pv1Holder[0] = new PlayerView(player1Holder[0]);
                name1.setText(names[idx1[0]].toString());
            });

            left2.setOnAction(e -> {
                idx2[0] = (idx2[0] - 1 + names.length) % names.length;
                player2Holder[0] = new Player(names[idx2[0]], 100, 0, 0);
                pv2Holder[0] = new PlayerView(player2Holder[0]);
                name2.setText(names[idx2[0]].toString());
            });
            right2.setOnAction(e -> {
                idx2[0] = (idx2[0] + 1) % names.length;
                player2Holder[0] = new Player(names[idx2[0]], 100, 0, 0);
                pv2Holder[0] = new PlayerView(player2Holder[0]);
                name2.setText(names[idx2[0]].toString());
            });

            // Preview loop: met à jour et rend les deux aperçus
            AnimationTimer previewLoop = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    pv1Holder[0].update(now);
                    pv2Holder[0].update(now);

                    gc1.clearRect(0, 0, preview1.getWidth(), preview1.getHeight());
                    gc2.clearRect(0, 0, preview2.getWidth(), preview2.getHeight());

                    double groundY = previewH * 0.78;
                    double scale = 4.0;
                    pv1Holder[0].renderAt(gc1, groundY, previewW / 2.0, scale);
                    pv2Holder[0].renderAt(gc2, groundY, previewW / 2.0, scale);
                }
            };
            previewLoop.start();

            backBtn.setOnAction(backEv -> {
                previewLoop.stop();
                stage.setScene(mainScene);
            });

            playBtn.setOnAction(playEv -> {
                // Lancer une scène PvP simple sans Bot : afficher les deux personnages sélectionnés
                previewLoop.stop();

                StackPane pvpRoot = new StackPane();
                Scene pvpScene = new Scene(pvpRoot, mainScene.getWidth(), mainScene.getHeight());

                Canvas fightCanvas = new Canvas(800, 600);
                GraphicsContext fgc = fightCanvas.getGraphicsContext2D();
                pvpRoot.getChildren().add(fightCanvas);

                // place players left and right
                Player p1 = player1Holder[0];
                Player p2 = player2Holder[0];
                PlayerView pv1 = new PlayerView(p1);
                PlayerView pv2 = new PlayerView(p2);

                // simple loop to animate both previews (no game logic / no AI)
                AnimationTimer pvpLoop = new AnimationTimer() {
                    @Override
                    public void handle(long now) {
                        pv1.update(now);
                        pv2.update(now);
                        fgc.clearRect(0, 0, fightCanvas.getWidth(), fightCanvas.getHeight());
                        // background optional
                        try {
                            Image bg = Main.loadImage("/image/Fightplace.png");
                            if (bg != null) fgc.drawImage(bg, 0, 0, fightCanvas.getWidth(), fightCanvas.getHeight());
                        } catch (Exception ignored) {}

                        double groundY = fightCanvas.getHeight() * 0.78;
                        // render player 1 at x=200, player 2 at x=600
                        pv1.renderAt(fgc, groundY, 200, 3.0);
                        pv2.renderAt(fgc, groundY, 600, 3.0);
                    }
                };
                pvpLoop.start();

                // Back button to return to selection
                Button pvpBack = new Button();
                Image backImg2 = Main.loadImage("/image/Back_Btn.png");
                if (backImg2 != null) {
                    ImageView backIv2 = new ImageView(backImg2);
                    backIv2.setPreserveRatio(true);
                    backIv2.setFitWidth(150);
                    pvpBack.setGraphic(backIv2);
                    pvpBack.setStyle("-fx-background-color: transparent;");
                } else pvpBack.setText("Back");

                pvpBack.setTranslateY(250);
                pvpBack.setOnAction(b -> {
                    pvpLoop.stop();
                    stage.setScene(selectScene);
                    // restart preview loop for selection
                    previewLoop.start();
                });
                pvpRoot.getChildren().add(pvpBack);

                stage.setScene(pvpScene);
            });

            stage.setScene(selectScene);
        });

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