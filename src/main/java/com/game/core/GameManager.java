package com.game.core;

import com.game.model.Bot;
import com.game.model.Name;
import com.game.model.Player;
import com.game.view.Fightview;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GameManager {

    protected StackPane root; // Conteneur principal (servira a afficher la vue du combat)
    protected Object selectedCharacter; // personnage sélectionné par le joueur
    
    protected Fight currentFight; // instance pour logique de combat 
    protected Stage stage; 
    protected Scene mainScene; 

    protected Player player; 
    protected Bot bot;
    protected Fightview fightview;


    // constructeur 
    public GameManager(Stage stage, Scene mainScene, StackPane root) {
    this.stage = stage;
    this.mainScene = mainScene;
    this.root = root;

    // --- Exemple de loop simple après l'initialisation ---
    AnimationTimer gameLoop = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (player != null && bot != null && fightview != null) {
                player.update();
                bot.update();
                fightview.render();

                if (player.getHealth() <= 0 || bot.getHealth() <= 0) {
                    stop();
                    fightview.showWinner(player.getHealth() > 0 ? "Player" : "Bot");
                }
            }
        }
    };
    gameLoop.start();
    }

    /**
     * Démarre une partie avec le personnage sélectionné.
     * 
     * @param selectedCharacter le personnage choisi
     */
    public void startGame(Object selectedCharacter) {
    
        this.selectedCharacter = selectedCharacter;
        System.out.println("GameManager : démarrage de la partie avec le personnage : " + selectedCharacter);
        
        // création player et bot 
        player = new Player(selectedCharacter);
        bot = new Bot(Name.Buket, 100, 1000, 0, player); // bot par défaut pour l'instant

        
         // Créer Fightview
        fightview = new Fightview(player, bot); // root est le StackPane où afficher le combat
        
        // initialiser la logique de combat 
        currentFight = new Fight(player, bot, fightview, stage, root, mainScene);
            
        // Vider le root et afficher FightView
        root.getChildren().clear();
        root.getChildren().add(fightview.getCanvas()); // ou directement fightView s’il est un Node

        // Démarrer le combat
        currentFight.startfight();
    }
    
        // Ici, plus tard : afficher la vraie FightView
        // fightView = new FightView(root, fight);
        // fightView.show();


    public void handle(long now) {
        fightview.update(now);  // met à jour les frames
        fightview.render();     // redessine
    }


    }