package com.game;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.stage.Stage;

public class TestLoop extends Application {

    @Override
    public void start(Stage stage) {
        AnimationTimer loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                System.out.println("Tick : " + now);
            }
        };
        loop.start();
    }

    public static void main(String[] args) {
        launch();
    }
}

