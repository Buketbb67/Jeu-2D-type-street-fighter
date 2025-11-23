package com.game.core;

import org.lwjgl.glfw.GLFW;

import com.game.model.Bot;
import com.game.model.Fight;
import com.game.model.Gamepad;
import com.game.model.Name;
import com.game.model.Player;
import com.game.view.Fightview;

import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Gere le demarrage et l'arret des parties.
 * MODE SOLO: P1 utilise clavier + manette
 * MODE MULTI: P1 utilise clavier, P2 utilise manette
 */
public class GameManager {
    private Stage stage;
    private Scene mainScene;
    private StackPane root;
    private ScreeenManager screenManager;
    private boolean isMultiplayer = false;
    
    // Entites de jeu
    private Player player1;
    private Player player2;
    private Bot bot;
    private Fight fight;
    private Fightview fightView;
    
    // Controleurs de manettes
    private GamepadController gamepadController1;
    private GamepadController gamepadController2;
    
    public GameManager(Stage stage, Scene mainScene, StackPane root, ScreeenManager screenManager) {
        this.stage = stage;
        this.mainScene = mainScene;
        this.root = root;
        this.screenManager = screenManager;
        System.out.println("[GameManager] Initialisation complete");
    }
    
    public void setScreenManager(ScreeenManager screenManager) {
        this.screenManager = screenManager;
    }
    
    /**
     * Demarre une nouvelle partie avec les personnages choisis.
     * @param p1Character Nom du personnage du joueur 1
     * @param p2Character Nom du personnage du joueur 2 ou du bot
     * @param multiplayer true pour mode 2 joueurs, false pour solo contre bot
     */
    public void startGame(String p1Character, String p2Character, boolean multiplayer) {
        System.out.println("[GameManager] Demarrage partie: P1=" + p1Character + ", P2=" + p2Character + ", Multi=" + multiplayer);
        
        // Nettoie toutes les manettes avant de commencer
        cleanupGamepads();
        
        this.isMultiplayer = multiplayer;
        root.getChildren().clear();
        
        // Conversion des noms de personnages
        Name p1Name = convertToName(p1Character);
        Name p2Name = convertToName(p2Character);
        
        if (!isMultiplayer) {
            // MODE SOLO: P1 contre Bot
            System.out.println("[GameManager] Mode SOLO: P1 clavier + manette vs Bot");
            player1 = new Player(p1Name);
            player1.setGamepad(Gamepad.PLAYER1_KEYBOARD());
            
            bot = new Bot(p2Name, 100, 20, 0, player1);
            fightView = new Fightview(player1, bot);
            fight = new Fight(player1, bot, fightView, stage, root, mainScene);
            
        } else {
            // MODE MULTIJOUEUR: P1 clavier vs P2 manette
            System.out.println("[GameManager] Mode MULTI: P1 clavier vs P2 manette");
            player1 = new Player(p1Name);
            player1.setGamepad(Gamepad.PLAYER1_KEYBOARD());
            
            player2 = new Player(p2Name);
            player2.setGamepad(Gamepad.PLAYER2_KEYBOARD());
            
            fightView = new Fightview(player1, player2);
            fight = new Fight(player1, player2, fightView, stage, root, mainScene);
        }
        
        fight.setScreenManager(screenManager);
        root.getChildren().add(fightView.getCanvas());
        attachInput();
        
        // Configure les manettes selon le mode
        if (!isMultiplayer) {
            // Solo: manette pour P1
            setupGamepadForPlayer1();
        } else {
            // Multi: manette uniquement pour P2
            setupGamepadForPlayer2();
        }
        
        fight.startfight();
        System.out.println("[GameManager] Combat demarre");
    }
    
    /**
     * Version simplifiee pour compatibilite avec ancien code.
     */
    public void startGame(String selectedCharacter, boolean multiplayer) {
        startGame(selectedCharacter, "Buket", multiplayer);
    }
    
    /**
     * Convertit un nom de personnage String en enum Name.
     */
    private Name convertToName(String characterName) {
        try {
            return Name.valueOf(characterName);
        } catch (IllegalArgumentException e) {
            System.err.println("[GameManager] Personnage inconnu: " + characterName + ", utilisation de Aya par defaut");
            return Name.Aya;
        }
    }
    
    /**
     * Configure la manette pour le joueur 1 en mode SOLO uniquement.
     * Cherche la premiere manette disponible.
     */
    private void setupGamepadForPlayer1() {
        System.out.println("[GameManager] Configuration manette pour P1 (mode SOLO)...");
        
        try {
            gamepadController1 = new GamepadController(GLFW.GLFW_JOYSTICK_1);
            
            if (gamepadController1.isConnected()) {
                gamepadController1.configureAsPlayer1();
                
                // Envoie les pressions de boutons a player1
                gamepadController1.setOnButtonPress(event -> {
                    KeyEvent keyEvent = new KeyEvent(
                        KeyEvent.KEY_PRESSED, "", "",
                        event.getKeyCode(),
                        false, false, false, false
                    );
                    player1.handleOnClick(keyEvent);
                });
                
                // Envoie les relachements de boutons a player1
                gamepadController1.setOnButtonRelease(event -> {
                    KeyEvent keyEvent = new KeyEvent(
                        KeyEvent.KEY_RELEASED, "", "",
                        event.getKeyCode(),
                        false, false, false, false
                    );
                    player1.onKeyReleased(keyEvent);
                });
                
                gamepadController1.startPolling();
                System.out.println("[GameManager] P1 utilise la manette: " + gamepadController1.getGamepadName());
            } else {
                System.out.println("[GameManager] P1 utilise le clavier uniquement: QZDE + AE");
            }
        } catch (Exception e) {
            System.err.println("[GameManager] ERREUR initialisation manette P1: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Configure la manette pour le joueur 2 en mode MULTI uniquement.
     * Cherche la premiere manette disponible pour P2.
     */
    private void setupGamepadForPlayer2() {
        System.out.println("[GameManager] Configuration manette pour P2 (mode MULTI)...");
        
        try {
            // Cherche la premiere manette disponible
            gamepadController2 = new GamepadController(GLFW.GLFW_JOYSTICK_1);
            
            if (gamepadController2.isConnected()) {
                gamepadController2.configureAsPlayer2();
                
                // La manette controle UNIQUEMENT player2
                gamepadController2.setOnButtonPress(event -> {
                    System.out.println("[GameManager] P2 manette PRESS: " + event.getKeyCode());
                    KeyEvent keyEvent = new KeyEvent(
                        KeyEvent.KEY_PRESSED, "", "",
                        event.getKeyCode(),
                        false, false, false, false
                    );
                    
                    // Verifie si P2 reconnait cette touche
                    if (player2.getGamepad().contains(event.getKeyCode())) {
                        System.out.println("[GameManager] P2 RECONNAIT la touche " + event.getKeyCode());
                    } else {
                        System.out.println("[GameManager] ATTENTION: P2 NE RECONNAIT PAS la touche " + event.getKeyCode());
                    }
                    
                    player2.handleOnClick(keyEvent);
                });
                
                gamepadController2.setOnButtonRelease(event -> {
                    System.out.println("[GameManager] P2 manette RELEASE: " + event.getKeyCode());
                    KeyEvent keyEvent = new KeyEvent(
                        KeyEvent.KEY_RELEASED, "", "",
                        event.getKeyCode(),
                        false, false, false, false
                    );
                    player2.onKeyReleased(keyEvent);
                });
                
                gamepadController2.startPolling();
                System.out.println("[GameManager] P2 utilise la manette: " + gamepadController2.getGamepadName());
            } else {
                System.out.println("[GameManager] P2 utilise le clavier: Fleches + I/O");
            }
        } catch (Exception e) {
            System.err.println("[GameManager] ERREUR initialisation manette P2: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Retourne au menu principal et nettoie les ressources.
     */
    public void returnToMenu() {
        System.out.println("[GameManager] Retour au menu");
        cleanupGamepads();
        screenManager.showMenu();
    }
    
    /**
     * Nettoie completement les manettes et leurs etats.
     */
    private void cleanupGamepads() {
        if (gamepadController1 != null) {
            gamepadController1.stopPolling();
            gamepadController1 = null;
            System.out.println("[GameManager] Manette P1 nettoyee");
        }
        if (gamepadController2 != null) {
            gamepadController2.stopPolling();
            gamepadController2 = null;
            System.out.println("[GameManager] Manette P2 nettoyee");
        }
    }
    
    /**
     * Attache les evenements clavier a la scene.
     */
    private void attachInput() {
        mainScene.setOnKeyPressed(this::handleKeyPressed);
        mainScene.setOnKeyReleased(this::handleKeyReleased);
        System.out.println("[GameManager] Entrees clavier attachees");
    }
    
    /**
     * Gere les pressions de touches clavier.
     */
    private void handleKeyPressed(KeyEvent e) {
        System.out.println("[GameManager] Clavier PRESS: " + e.getCode());
        
        // P1 reagit toujours au clavier
        player1.handleOnClick(e);
        
        // P2 reagit au clavier en mode multijoueur
        if (isMultiplayer && player2 != null) {
            System.out.println("[GameManager] Transmission clavier a P2");
            
            // Verifie si P2 reconnait cette touche
            if (player2.getGamepad().contains(e.getCode())) {
                System.out.println("[GameManager] P2 RECONNAIT la touche clavier " + e.getCode());
            } else {
                System.out.println("[GameManager] P2 NE RECONNAIT PAS la touche clavier " + e.getCode());
            }
            
            player2.handleOnClick(e);
        }
    }
    
    /**
     * Gere les relachements de touches clavier.
     */
    private void handleKeyReleased(KeyEvent e) {
        // P1 reagit toujours au clavier
        player1.onKeyReleased(e);
        
        // P2 reagit au clavier en mode multijoueur
        if (isMultiplayer && player2 != null) {
            player2.onKeyReleased(e);
        }
    }
}