package com.game.model;

import javafx.scene.media.AudioClip; 
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer; 

public class Sound {
    
    // musiques
    protected MediaPlayer musicMenu;
    protected MediaPlayer musicFight; 

    // bruitages 
    protected AudioClip fightSound; // "FIGHT"
    protected AudioClip jumpSound; 
    protected AudioClip kickSound;
    protected AudioClip punchSound; 
    protected AudioClip gameOver; 
    protected AudioClip winSound; 

    // musique en cours 
    protected MediaPlayer soundPlaying; 

    // volumes 
    protected double musicVolume = 0.5;
    protected double effectVolume = 1.0; 

}
