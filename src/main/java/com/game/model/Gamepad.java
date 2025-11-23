package com.game.model;

import javafx.scene.input.KeyCode;

// Configuration des touches pour un joueur
public class Gamepad {
    public final KeyCode left;
    public final KeyCode right;
    public final KeyCode jump;
    public final KeyCode punch;
    public final KeyCode kick;

    // Constructeur
    public Gamepad(KeyCode left, KeyCode right, KeyCode jump, KeyCode punch, KeyCode kick) {
        this.left = left;
        this.right = right;
        this.jump = jump;
        this.punch = punch;
        this.kick = kick;
    }

    //  CONFIGURATIONS CLAVIER 
    
    // Config clavier pour P1 (QZDE + AE)
    public static Gamepad PLAYER1_KEYBOARD() {
        return new Gamepad(KeyCode.Q, KeyCode.D, KeyCode.Z, KeyCode.A, KeyCode.E);
    }

    // Config clavier pour P2 (Flèches + I/O)
    public static Gamepad PLAYER2_KEYBOARD() {
        return new Gamepad(KeyCode.LEFT, KeyCode.RIGHT, KeyCode.UP, KeyCode.I, KeyCode.O);
    }
    
    // Vérifie si une touche appartient à ce gamepad
    public boolean contains(KeyCode code) {
        return code == left || code == right || code == jump || code == punch || code == kick;
    }
}