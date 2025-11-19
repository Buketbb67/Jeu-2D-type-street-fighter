package com.game.main;

import java.io.File;
import java.net.URL;

import com.game.core.GameManager;
import com.game.core.ScreeenManager;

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
        
        StackPane root = new StackPane(); // racine de la scène
        Scene scene = new Scene(root, 1900, 1080); // scene unique pour tout le programme
        // initialiser les managers 
        GameManager gameManager = new GameManager(stage, scene, root); // pour gérer la logique du jeu
        ScreeenManager screenManager = new ScreeenManager(stage, scene, root, gameManager); // pour gérer les écrans et l'affichage
        
        // ECRAN ACCUEIL 
        
        // image de fond de l'accueil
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
        ivBtn.setFitWidth(400);

        startBtn.setGraphic(ivBtn); // image avec fond transparent
        startBtn.setStyle("-fx-background-color: transparent;");
        
        // Action du bouton Start
        startBtn.setOnAction(e -> {
            
            // Retirer l'écran d'accueil et le bouton start
            root.getChildren().remove(accueilIv);
            root.getChildren().remove(startBtn);
            
            // Afficher le background en plein écran
            Image bgImg = Main.loadImage("/image/Background.png");
            ImageView bgIv = new ImageView(bgImg);
            bgIv.setPreserveRatio(true);
            bgIv.setFitWidth(1900);
            bgIv.setFitHeight(1080);
            
            bgIv.setMouseTransparent(true); // permet de cliquer sur les boutons malgré l'image de fond
            
            // Ajouter en arrière-plan
            root.getChildren().add(0, bgIv);
            
            // Créer ScreenManager et afficher le menu
            ScreeenManager sm = new ScreeenManager(stage, scene, root, gameManager);
            sm.showMenu();
        });
        
        // Déplacer le bouton start 
        startBtn.setTranslateY(-100);
        startBtn.setTranslateX(-100);
        root.getChildren().add(startBtn);
        
        // Configurer et afficher la scène
        stage.setTitle("EPIBAGARRE");
        stage.setScene(scene);
        stage.show();
    }
    
    /**
     * Charge une image depuis le classpath ou en fallback depuis le dossier
     * "src/main/ressource".
     */

    public static Image loadImage(String resourcePath) {
        URL url = Main.class.getResource(resourcePath);
        if (url != null) {
            return new Image(url.toExternalForm());
        }

        // Fallback = solution de secours si la première manière de récup l'image ne marche pas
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