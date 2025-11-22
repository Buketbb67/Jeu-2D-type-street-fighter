package com.game.core;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import net.java.games.input.Component;
import net.java.games.input.Controller;
import net.java.games.input.ControllerEnvironment;

public class GamepadController {
    private Controller gamepad;
    private boolean isConnected = false;
    private Thread pollThread;
    private boolean running = false;
    
    // Callbacks pour envoyer les événements
    private Consumer<GamepadEvent> onButtonPress;
    private Consumer<GamepadEvent> onButtonRelease;
    
    // Mapping des boutons vers KeyCode
    private Map<Component.Identifier, KeyCode> buttonMapping = new HashMap<>();
    
    // États précédents
    private Map<Component.Identifier, Boolean> previousButtonStates = new HashMap<>();
    private Map<Component.Identifier, Float> previousAxisValues = new HashMap<>();
    private Map<String, Boolean> previousComboStates = new HashMap<>();
    
    // Seuil pour les axes (joysticks)
    private static final float AXIS_THRESHOLD = 0.5f;
    
    public GamepadController() {
        detectGamepad();
    }
    
    /**
     * Détecte automatiquement la première manette connectée
     */
    private void detectGamepad() {
        Controller[] controllers = ControllerEnvironment.getDefaultEnvironment().getControllers();
        
        for (Controller controller : controllers) {
            if (controller.getType() == Controller.Type.GAMEPAD || 
                controller.getType() == Controller.Type.STICK) {
                gamepad = controller;
                isConnected = true;
                System.out.println("Manette détectée : " + controller.getName());
                return;
            }
        }
        
        System.out.println("Aucune manette détectée");
    }
    
    /**
     * Configure le mapping des boutons pour Player 1 (manette PlayStation)
     * Triangle / L1 / R1 = Jump
     * O = Punch
     * Carré = Kick
     * Stick/D-Pad = Déplacement
     * O + R2 = Height Punch
     * Carré + L2 = Height Kick
     */
    public void configureAsPlayer1() {
        // Attaques de base
        buttonMapping.put(Component.Identifier.Button._1, KeyCode.A);      // Cercle (O) = Punch
        buttonMapping.put(Component.Identifier.Button._0, KeyCode.E);      // Carré = Kick
        
        // Sauts (Triangle, L1, R1)
        buttonMapping.put(Component.Identifier.Button._3, KeyCode.Z);      // Triangle = Jump
        buttonMapping.put(Component.Identifier.Button._4, KeyCode.Z);      // L1 = Jump
        buttonMapping.put(Component.Identifier.Button._5, KeyCode.Z);      // R1 = Jump
        
        System.out.println(" Manette P1 configurée : O=Punch, Carré=Kick, Triangle/L1/R1=Jump");
    }
    
    /**
     * Configure le mapping des boutons pour Player 2
     */
    public void configureAsPlayer2() {
        buttonMapping.put(Component.Identifier.Button._1, KeyCode.NUMPAD1);  // O = Punch
        buttonMapping.put(Component.Identifier.Button._0, KeyCode.NUMPAD2);  // Carré = Kick
        
        buttonMapping.put(Component.Identifier.Button._3, KeyCode.UP);       // Triangle = Jump
        buttonMapping.put(Component.Identifier.Button._4, KeyCode.UP);       // L1 = Jump
        buttonMapping.put(Component.Identifier.Button._5, KeyCode.UP);       // R1 = Jump
        
        System.out.println("🎮 Manette P2 configurée");
    }
    
    /**
     * Démarre le polling de la manette dans un thread séparé
     */
    public void startPolling() {
        if (!isConnected || running) return;
        
        running = true;
        pollThread = new Thread(() -> {
            while (running) {
                pollGamepad();
                try {
                    Thread.sleep(10); // Poll toutes les 10ms (100Hz)
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        pollThread.setDaemon(true);
        pollThread.start();
        System.out.println("Polling de la manette démarré");
    }
    
    /**
     * Arrête le polling
     */
    public void stopPolling() {
        running = false;
        if (pollThread != null) {
            pollThread.interrupt();
        }
        System.out.println("Polling de la manette arrêté");
    }
    
    /**
     * Poll la manette et génère des événements
     */
    private void pollGamepad() {
        if (!gamepad.poll()) {
            isConnected = false;
            System.out.println("⚠️ Manette déconnectée");
            return;
        }
        
        // Lire l'état actuel de tous les composants
        Map<Component.Identifier, Boolean> currentButtons = new HashMap<>();
        Map<Component.Identifier, Float> currentAxes = new HashMap<>();
        
        Component[] components = gamepad.getComponents();
        for (Component component : components) {
            Component.Identifier id = component.getIdentifier();
            float value = component.getPollData();
            
            if (!component.isAnalog()) {
                currentButtons.put(id, value > 0.5f);
            } else {
                currentAxes.put(id, value);
            }
        }
        
        // Gestion des axes (stick et D-pad) pour le déplacement
        for (Map.Entry<Component.Identifier, Float> entry : currentAxes.entrySet()) {
            handleAxis(entry.getKey(), entry.getValue());
        }
        
        // Récupérer l'état des boutons pour les combos
        boolean oPressed = currentButtons.getOrDefault(Component.Identifier.Button._1, false);
        boolean carrePressed = currentButtons.getOrDefault(Component.Identifier.Button._0, false);
        boolean r2Pressed = currentButtons.getOrDefault(Component.Identifier.Button._7, false);
        boolean l2Pressed = currentButtons.getOrDefault(Component.Identifier.Button._6, false);
        
        // COMBO 1 : O + R2 = heightpunch
        boolean heightPunchCombo = oPressed && r2Pressed;
        Boolean prevHeightPunch = previousComboStates.get("heightpunch");
        
        if (heightPunchCombo && (prevHeightPunch == null || !prevHeightPunch)) {
            sendKeyPress(KeyCode.A);  // Punch
            sendKeyPress(KeyCode.Z);  // Jump (pour heightpunch)
            previousComboStates.put("heightpunch", true);
        } else if (!heightPunchCombo && prevHeightPunch != null && prevHeightPunch) {
            sendKeyRelease(KeyCode.A);
            sendKeyRelease(KeyCode.Z);
            previousComboStates.put("heightpunch", false);
        }
        
        // COMBO 2 : Carré + L2 = heightkick
        boolean heightKickCombo = carrePressed && l2Pressed;
        Boolean prevHeightKick = previousComboStates.get("heightkick");
        
        if (heightKickCombo && (prevHeightKick == null || !prevHeightKick)) {
            sendKeyPress(KeyCode.E);  // Kick
            sendKeyPress(KeyCode.Z);  // Jump (pour heightkick)
            previousComboStates.put("heightkick", true);
        } else if (!heightKickCombo && prevHeightKick != null && prevHeightKick) {
            sendKeyRelease(KeyCode.E);
            sendKeyRelease(KeyCode.Z);
            previousComboStates.put("heightkick", false);
        }
        
        // Gestion des boutons simples (SEULEMENT si pas en combo)
        if (!heightPunchCombo && !heightKickCombo) {
            for (Map.Entry<Component.Identifier, Boolean> entry : currentButtons.entrySet()) {
                Component.Identifier id = entry.getKey();
                boolean pressed = entry.getValue();
                Boolean prevState = previousButtonStates.get(id);
                
                // Ignorer L2 et R2 en mode solo
                if (id == Component.Identifier.Button._6 || id == Component.Identifier.Button._7) {
                    continue;
                }
                
                if (pressed && (prevState == null || !prevState)) {
                    handleButtonPress(id);
                } else if (!pressed && prevState != null && prevState) {
                    handleButtonRelease(id);
                }
                
                previousButtonStates.put(id, pressed);
            }
        }
    }
    
    /**
     * Gère un événement de pression de bouton
     */
    private void handleButtonPress(Component.Identifier id) {
        KeyCode mappedKey = buttonMapping.get(id);
        
        if (mappedKey != null) {
            sendKeyPress(mappedKey);
        }
    }
    
    /**
     * Gère un événement de relâchement de bouton
     */
    private void handleButtonRelease(Component.Identifier id) {
        KeyCode mappedKey = buttonMapping.get(id);
        
        if (mappedKey != null) {
            sendKeyRelease(mappedKey);
        }
    }
    
    /**
     * Envoie un événement de pression de touche
     */
    private void sendKeyPress(KeyCode key) {
        if (onButtonPress != null) {
            Platform.runLater(() -> 
                onButtonPress.accept(new GamepadEvent(key, true))
            );
        }
    }
    
    /**
     * Envoie un événement de relâchement de touche
     */
    private void sendKeyRelease(KeyCode key) {
        if (onButtonRelease != null) {
            Platform.runLater(() -> 
                onButtonRelease.accept(new GamepadEvent(key, false))
            );
        }
    }
    
    /**
     * Gère les axes (joysticks et D-pad)
     */
    private void handleAxis(Component.Identifier id, float value) {
        Float previousValue = previousAxisValues.getOrDefault(id, 0f);
        
        // Stick gauche horizontal (gauche/droite)
        if (id == Component.Identifier.Axis.X) {
            handleHorizontalAxis(value, previousValue, KeyCode.Q, KeyCode.D);
        }
        // D-Pad
        else if (id == Component.Identifier.Axis.POV) {
            handleDPad(value, previousValue);
        }
        
        previousAxisValues.put(id, value);
    }
    
    /**
     * Gère l'axe horizontal (gauche/droite)
     */
    private void handleHorizontalAxis(float value, float previousValue, KeyCode leftKey, KeyCode rightKey) {
        // Mouvement vers la gauche
        if (value < -AXIS_THRESHOLD && previousValue >= -AXIS_THRESHOLD) {
            sendKeyPress(leftKey);
        } else if (value >= -AXIS_THRESHOLD && previousValue < -AXIS_THRESHOLD) {
            sendKeyRelease(leftKey);
        }
        
        // Mouvement vers la droite
        if (value > AXIS_THRESHOLD && previousValue <= AXIS_THRESHOLD) {
            sendKeyPress(rightKey);
        } else if (value <= AXIS_THRESHOLD && previousValue > AXIS_THRESHOLD) {
            sendKeyRelease(rightKey);
        }
    }
    
    /**
     * Gère le D-Pad (croix directionnelle)
     */
    private void handleDPad(float value, float previousValue) {
        // Le D-pad retourne des valeurs spécifiques selon la direction
        // 0.25 = Haut, 0.5 = Droite, 0.75 = Bas, 1.0 = Gauche, 0.0 = Centré
        
        // Relâchement du D-Pad
        if (value == 0.0f && previousValue != 0.0f) {
            sendKeyRelease(KeyCode.Q);
            sendKeyRelease(KeyCode.D);
        }
        // D-Pad Droite
        else if (value == 0.5f && previousValue != 0.5f) {
            sendKeyRelease(KeyCode.Q);
            sendKeyPress(KeyCode.D);
        }
        // D-Pad Gauche
        else if (value == 1.0f && previousValue != 1.0f) {
            sendKeyRelease(KeyCode.D);
            sendKeyPress(KeyCode.Q);
        }
    }
    
    /**
     * Définit le callback pour les pressions de boutons
     */
    public void setOnButtonPress(Consumer<GamepadEvent> callback) {
        this.onButtonPress = callback;
    }
    
    /**
     * Définit le callback pour les relâchements de boutons
     */
    public void setOnButtonRelease(Consumer<GamepadEvent> callback) {
        this.onButtonRelease = callback;
    }
    
    /**
     * Vérifie si une manette est connectée
     */
    public boolean isConnected() {
        return isConnected;
    }
    
    /**
     * Retourne le nom de la manette
     */
    public String getGamepadName() {
        return isConnected ? gamepad.getName() : "Aucune manette";
    }
    
    /**
     * Fonction de debug pour afficher les boutons pressés
     */
    public void debugButtons() {
        if (!isConnected) return;
        
        Component[] components = gamepad.getComponents();
        for (int i = 0; i < components.length; i++) {
            Component c = components[i];
            float value = c.getPollData();
            if (Math.abs(value) > 0.1f) {
                System.out.println("Component " + i + " (" + c.getName() + "): " + value);
            }
        }
    }
    
    /**
     * Classe interne pour représenter un événement de gamepad
     */
    public static class GamepadEvent {
        private final KeyCode keyCode;
        private final boolean pressed;
        
        public GamepadEvent(KeyCode keyCode, boolean pressed) {
            this.keyCode = keyCode;
            this.pressed = pressed;
        }
        
        public KeyCode getKeyCode() {
            return keyCode;
        }
        
        public boolean isPressed() {
            return pressed;
        }
    }
}