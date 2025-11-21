package com.game.model;

import javafx.scene.input.KeyCode;

public class Gamepad {

    public final KeyCode left;
    public final KeyCode right;
    public final KeyCode jump;
    public final KeyCode punch;
    public final KeyCode kick;

    // Constructeur simple
    public Gamepad(KeyCode left, KeyCode right, KeyCode jump, KeyCode punch, KeyCode kick) {
        this.left = left;
        this.right = right;
        this.jump = jump;
        this.punch = punch;
        this.kick = kick;
    }
}
