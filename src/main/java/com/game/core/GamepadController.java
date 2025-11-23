package com.game.core;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import org.lwjgl.glfw.GLFW;

import javafx.application.Platform;
import javafx.scene.input.KeyCode;

/**
 * Gere la lecture des entrees d'une manette et les convertit en evenements clavier.
 * Supporte les configurations pour P1 et P2 avec des touches differentes.
 */
public class GamepadController {
    private int joystickId = -1;
    private boolean isConnected = false;
    private Thread pollThread;
    private boolean running = false;

    // Callbacks pour les evenements de boutons
    private Consumer<GamepadEvent> onButtonPress;
    private Consumer<GamepadEvent> onButtonRelease;

    // Memorisation des etats precedents pour detecter les changements
    private Map<Integer, Boolean> previousButtonStates = new HashMap<>();
    private Map<String, Boolean> previousComboStates = new HashMap<>();
    private boolean wasLeftPressed = false;
    private boolean wasRightPressed = false;

    // Seuil de detection pour les axes analogiques
    private static final float AXIS_THRESHOLD = 0.5f;
    private static boolean glfwInitialized = false;

    // Index des boutons pour DualSense (adapte a ta manette)
    private static final int BTN_CROSS = 0;      // Croix X
    private static final int BTN_CIRCLE = 1;     // Cercle O - PUNCH
    private static final int BTN_SQUARE = 3;     // Carre - KICK 
    private static final int BTN_TRIANGLE = 2;   // Triangle - JUMP 
    private static final int BTN_L1 = 4;         // L1
    private static final int BTN_R1 = 5;         // R1

    // Index des axes
    private static final int AXIS_LEFT_X = 0;    // Stick gauche horizontal
    private static final int AXIS_L2 = 4;        // Gachette L2
    private static final int AXIS_R2 = 5;        // Gachette R2

    // Touches a envoyer selon la configuration
    private volatile KeyCode keyLeft = KeyCode.Q;
    private volatile KeyCode keyRight = KeyCode.D;
    private volatile KeyCode keyJump = KeyCode.Z;
    private volatile KeyCode keyPunch = KeyCode.A;
    private volatile KeyCode keyKick = KeyCode.E;

    /**
     * Initialise GLFW une seule fois pour toute l'application.
     */
    static {
        if (!glfwInitialized) {
            if (!GLFW.glfwInit()) {
                throw new IllegalStateException("Impossible d'initialiser GLFW");
            }
            glfwInitialized = true;
            System.out.println("[GamepadController] GLFW initialise");
        }
    }

    /**
     * Constructeur par defaut, cherche la premiere manette disponible.
     */
    public GamepadController() {
        detectGamepad(GLFW.GLFW_JOYSTICK_1);
    }

    /**
     * Constructeur avec ID de depart pour la recherche.
     */
    public GamepadController(int startFromJoystickId) {
        detectGamepad(startFromJoystickId);
    }
    
    /**
     * Constructeur avec configuration immediate pour eviter les conflits.
     */
    public GamepadController(int startFromJoystickId, boolean isPlayer2) {
        detectGamepad(startFromJoystickId);
        if (isPlayer2) {
            configureAsPlayer2();
        } else {
            configureAsPlayer1();
        }
    }

    /**
     * Detecte la premiere manette disponible a partir d'un ID donne.
     */
    private void detectGamepad(int startFrom) {
        for (int jid = startFrom; jid <= GLFW.GLFW_JOYSTICK_LAST; jid++) {
            if (GLFW.glfwJoystickPresent(jid)) {
                joystickId = jid;
                isConnected = true;
                String name = GLFW.glfwGetJoystickName(jid);
                System.out.println("[GamepadController] Manette detectee [ID=" + jid + "]: " + name);

                if (GLFW.glfwJoystickIsGamepad(jid)) {
                    System.out.println("[GamepadController] Gamepad standard reconnu");
                }
                return;
            }
        }
        System.out.println("[GamepadController] Aucune manette detectee a partir de l'ID " + startFrom);
    }

    /**
     * Configure le controleur pour Player 1.
     * Envoie les touches: Q/D/Z/A/E
     */
    public void configureAsPlayer1() {
        previousButtonStates.clear();
        previousComboStates.clear();
        wasLeftPressed = false;
        wasRightPressed = false;
        
        this.keyLeft = KeyCode.Q;
        this.keyRight = KeyCode.D;
        this.keyJump = KeyCode.Z;
        this.keyPunch = KeyCode.A;
        this.keyKick = KeyCode.E;
    }

    /**
     * Configure le controleur pour Player 2.
     * Envoie les touches: LEFT/RIGHT/UP/I/O
     */
    public void configureAsPlayer2() {
        previousButtonStates.clear();
        previousComboStates.clear();
        wasLeftPressed = false;
        wasRightPressed = false;
        
        this.keyLeft = KeyCode.LEFT;
        this.keyRight = KeyCode.RIGHT;
        this.keyJump = KeyCode.UP;
        this.keyPunch = KeyCode.I;
        this.keyKick = KeyCode.O;
    }

    /**
     * Demarre la lecture continue de la manette dans un thread separe.
     */
    public void startPolling() {
        if (!isConnected || running) return;

        running = true;
        pollThread = new Thread(() -> {
            System.out.println("[GamepadController] Thread de lecture demarre");
            while (running) {
                pollGamepad();
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    break;
                }
            }
            System.out.println("[GamepadController] Thread de lecture termine");
        });
        pollThread.setDaemon(true);
        pollThread.start();
    }

    /**
     * Arrete la lecture de la manette et nettoie tous les etats.
     */
    public void stopPolling() {
        running = false;
        if (pollThread != null) {
            pollThread.interrupt();
            try {
                pollThread.join(100);
            } catch (InterruptedException e) {
                // Ignore
            }
            pollThread = null;
        }
        
        previousButtonStates.clear();
        previousComboStates.clear();
        wasLeftPressed = false;
        wasRightPressed = false;
        
        System.out.println("[GamepadController] Polling arrete et etats nettoyes");
    }

    /**
     * Lit l'etat actuel de la manette et envoie les evenements.
     */
    private void pollGamepad() {
        if (!GLFW.glfwJoystickPresent(joystickId)) {
            isConnected = false;
            System.out.println("[GamepadController] Manette deconnectee");
            return;
        }

        ByteBuffer buttons = GLFW.glfwGetJoystickButtons(joystickId);
        if (buttons == null) return;

        FloatBuffer axes = GLFW.glfwGetJoystickAxes(joystickId);
        if (axes == null || axes.limit() < 6) return;

        // Lecture du stick gauche pour les deplacements
        float leftStickX = axes.get(AXIS_LEFT_X);
        boolean leftPressed = leftStickX < -AXIS_THRESHOLD;
        boolean rightPressed = leftStickX > AXIS_THRESHOLD;

        if (leftPressed && !wasLeftPressed) {
            sendKeyPress(keyLeft);
            System.out.println("[GamepadController] Deplacement gauche");
        } else if (!leftPressed && wasLeftPressed) {
            sendKeyRelease(keyLeft);
        }

        if (rightPressed && !wasRightPressed) {
            sendKeyPress(keyRight);
            System.out.println("[GamepadController] Deplacement droite");
        } else if (!rightPressed && wasRightPressed) {
            sendKeyRelease(keyRight);
        }

        wasLeftPressed = leftPressed;
        wasRightPressed = rightPressed;

        // Lecture des boutons - Configuration finale correcte
        boolean circlePressed = getButton(buttons, BTN_CIRCLE);     // Punch (index 1)
        boolean trianglePressed = getButton(buttons, BTN_TRIANGLE); // Kick (index 3 - TRIANGLE)
        boolean squarePressed = getButton(buttons, BTN_SQUARE);     // Jump (index 2 - CARRE)
        boolean l1Pressed = getButton(buttons, BTN_L1);
        boolean r1Pressed = getButton(buttons, BTN_R1);

        // L1 ou R1 est presse (modificateur pour attaques en l'air)
        boolean shoulderPressed = l1Pressed || r1Pressed;

        // COMBOS: L1/R1 + Cercle = heightpunch
        boolean heightPunchCombo = circlePressed && shoulderPressed;
        Boolean prevHeightPunch = previousComboStates.get("heightpunch");

        if (heightPunchCombo && (prevHeightPunch == null || !prevHeightPunch)) {
            sendKeyPress(keyPunch);
            sendKeyPress(keyJump);
            previousComboStates.put("heightpunch", true);
            System.out.println("[GamepadController] COMBO heightpunch active (L1/R1 + Cercle)");
        } else if (!heightPunchCombo && prevHeightPunch != null && prevHeightPunch) {
            sendKeyRelease(keyPunch);
            sendKeyRelease(keyJump);
            previousComboStates.put("heightpunch", false);
        }

        // COMBOS: L1/R1 + Triangle = heightkick
        boolean heightKickCombo = trianglePressed && shoulderPressed;
        Boolean prevHeightKick = previousComboStates.get("heightkick");

        if (heightKickCombo && (prevHeightKick == null || !prevHeightKick)) {
            sendKeyPress(keyKick);
            sendKeyPress(keyJump);
            previousComboStates.put("heightkick", true);
            System.out.println("[GamepadController] COMBO heightkick active (L1/R1 + Triangle)");
        } else if (!heightKickCombo && prevHeightKick != null && prevHeightKick) {
            sendKeyRelease(keyKick);
            sendKeyRelease(keyJump);
            previousComboStates.put("heightkick", false);
        }

        // BOUTONS SIMPLES (si pas en combo)
        // Cercle = Punch simple (si L1/R1 pas presse)
        if (!shoulderPressed) {
            handleButton(BTN_CIRCLE, circlePressed, keyPunch);
        }

        // Triangle = Kick simple (si L1/R1 pas presse)
        if (!shoulderPressed) {
            handleButton(BTN_TRIANGLE, trianglePressed, keyKick);
        }

        // Carre ou L1/R1 (seul) = Jump
        boolean jumpAction = squarePressed || (shoulderPressed && !circlePressed && !trianglePressed);
        handleButton(BTN_SQUARE, jumpAction, keyJump);
    }

    /**
     * Lit l'etat d'un bouton depuis le buffer.
     */
    private boolean getButton(ByteBuffer buttons, int index) {
        if (index >= buttons.limit()) return false;
        return buttons.get(index) == GLFW.GLFW_PRESS;
    }

    /**
     * Gere le changement d'etat d'un bouton et envoie les evenements.
     */
    private void handleButton(int buttonIndex, boolean currentState, KeyCode keyCode) {
        Boolean prevState = previousButtonStates.get(buttonIndex);

        if (currentState && (prevState == null || !prevState)) {
            sendKeyPress(keyCode);
            System.out.println("[GamepadController] Bouton presse: " + keyCode);
        }
        else if (!currentState && prevState != null && prevState) {
            sendKeyRelease(keyCode);
        }

        previousButtonStates.put(buttonIndex, currentState);
    }

    /**
     * Envoie un evenement de pression de touche.
     */
    private void sendKeyPress(KeyCode key) {
        if (onButtonPress != null) {
            Platform.runLater(() -> 
                onButtonPress.accept(new GamepadEvent(key, true))
            );
        }
    }

    /**
     * Envoie un evenement de relachement de touche.
     */
    private void sendKeyRelease(KeyCode key) {
        if (onButtonRelease != null) {
            Platform.runLater(() -> 
                onButtonRelease.accept(new GamepadEvent(key, false))
            );
        }
    }

    public void setOnButtonPress(Consumer<GamepadEvent> callback) {
        this.onButtonPress = callback;
    }

    public void setOnButtonRelease(Consumer<GamepadEvent> callback) {
        this.onButtonRelease = callback;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public int getJoystickId() {
        return joystickId;
    }

    public String getGamepadName() {
        if (!isConnected) return "Aucune manette";
        return GLFW.glfwGetJoystickName(joystickId);
    }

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