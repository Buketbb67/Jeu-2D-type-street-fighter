package com.game.core;

import com.game.model.Bot;
import com.game.model.Fight;
import com.game.model.Name;
import com.game.model.Player;
import com.game.view.Fightview;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;


public class GameManager {
    private Stage stage;
    private Scene mainScene;
    private StackPane root;
    private ScreeenManager screenManager; // AJOUTER CETTE LIGNE
    
    private boolean isMultiplayer = false;
    private Player player1;
    private Player player2;
    private Bot bot;
    private Fight fight;
    private Fightview fightView;

    // MODIFIER LE CONSTRUCTEUR
    public GameManager(Stage stage, Scene mainScene, StackPane root, ScreeenManager screenManager) {
        this.stage = stage;
        this.mainScene = mainScene;
        this.root = root;
        this.screenManager = screenManager; // AJOUTER CETTE LIGNE
    }

    public void setScreenManager(ScreeenManager screenManager) {
        this.screenManager = screenManager;
    }


    public void startGame(String selectedCharacter, boolean multiplayer) {
        System.out.println("StartGame → perso=" + selectedCharacter + " | multi=" + multiplayer);
        this.isMultiplayer = multiplayer;
        root.getChildren().clear();

        Name playerName;
        try {
            playerName = Name.valueOf(selectedCharacter);
        } catch (IllegalArgumentException e) {
            playerName = Name.Aya;
        }

        if (!isMultiplayer) {
            // SOLO
            player1 = new Player(playerName);
            bot = new Bot(Name.Buket, 100, 1700, 0, player1);
            fightView = new Fightview(player1, bot);
            fight = new Fight(player1, bot, fightView, stage, root, mainScene);
        } else {
            // MULTI
            player1 = new Player(playerName);
            player2 = new Player(Name.Buket);
            fightView = new Fightview(player1, player2);
            fight = new Fight(player1, player2, fightView, stage, root, mainScene);
        }

        // AJOUTER LE SCREEN MANAGER AU FIGHT
        fight.setScreenManager(screenManager);

        root.getChildren().add(fightView.getCanvas());
        attachInput();
        fight.startfight();
    }

    // AJOUTER CETTE MÉTHODE (optionnelle, mais utile)
    public void returnToMenu() {
        screenManager.showMenu();
    }

    private void attachInput() {
        mainScene.setOnKeyPressed(this::handleKeyPressed);
        mainScene.setOnKeyReleased(this::handleKeyReleased);
    }

    private void handleKeyPressed(KeyEvent e) {
        KeyCode c = e.getCode();
        // PLAYER1
        switch (c) {
            case Q, D, Z, A, E -> player1.handleOnClick(e);
        }
        // PLAYER2
        if (isMultiplayer && player2 != null) {
            switch (c) {
                case LEFT, RIGHT, UP, DOWN, NUMPAD1, NUMPAD2 -> player2.handleOnClick(e);
            }
        }
    }

    private void handleKeyReleased(KeyEvent e) {
        KeyCode c = e.getCode();
        // PLAYER1
        switch (c) {
            case Q, D, Z, A, E -> player1.onKeyReleased(e);
        }
        // PLAYER2
        if (isMultiplayer && player2 != null) {
            switch (c) {
                case LEFT, RIGHT, UP, DOWN, NUMPAD1, NUMPAD2 -> player2.onKeyReleased(e);
            }
        }
    }
}