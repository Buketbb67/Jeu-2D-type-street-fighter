package com.game.sound;

import java.applet.AudioClip;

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

    // on charge les sons ici 
    public void loadSounds(){
        
        musicMenu = new MediaPlayer(new Media(getClass().getResource("/sound/musicMenu.mp3").toString()));
        musicFight = new MediaPlayer(new Media(getClass().getResource("/sound/musicFight.mp3").toString()));
        
        gameOver = new AudioClip(getClass().getResource("/sound/gameOver.mp3").toString());
        winSound = new AudioClip(getClass().getResource("/sound/winSound.mp3").toString());
        fightSound = new AudioClip(getClass().getResource("/sound/fightSound.mp3").toString());
        jumpSound = new AudioClip(getClass().getResource("/sound/jumpSound.mp3").toString());
        kickSound = new AudioClip(getClass().getResource("/sound/kickSound.mp3").toString());
        punchSound = new AudioClip(getClass().getResource("/sound/punchSound.mp3").toString());

    }

    // méthode pour charger tous les sons
    public Sound(){
        loadSounds(); 
    }

    // methode pour arrêter une musique et lancer l'autre  
    public void playMusic(MediaPlayer music){
        // si le son existe, on le stop 
        if (soundPlaying != null) {
        soundPlaying.stop();

        music.setVolume(musicVolume); // config du volume 
        music.setCycleCount(MediaPlayer.INDEFINITE); // boucle infinie
        music.play(); 

    soundPlaying = music;
    }


    }

    // methode pour jouer musique menu 
    public void playMenuMusic(){
        playMusic(musicMenu);
    }

    // methode pour joueur musique de fight
    public void playFightMusic(){
        playMusic(musicFight); 
    }

    

}