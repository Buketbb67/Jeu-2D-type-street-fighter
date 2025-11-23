package com.game.sound;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class Sound {

    // Musiques
    protected MediaPlayer musicMenu;
    protected MediaPlayer musicFight;

    // Bruitages
    protected AudioClip jumpSound;
    protected AudioClip kickSound;
    protected AudioClip punchSound;
    protected AudioClip winSound;

    // Musique en cours
    public MediaPlayer soundPlaying;

    // Volumes
    protected double musicVolume = 0.5;
    protected double effectVolume = 1.0;

    // Constructeur : charge tous les sons
    public Sound() {
        loadSounds();
    }

    // Chargement des sons
    public void loadSounds() {
        musicMenu = new MediaPlayer(new Media(getClass().getResource("/sound/musicMenu.mp3").toString()));
        musicFight = new MediaPlayer(new Media(getClass().getResource("/sound/musicFight.mp3").toString()));

        winSound = new AudioClip(getClass().getResource("/sound/winSound.mp3").toString());
        jumpSound = new AudioClip(getClass().getResource("/sound/jumpSound.wav").toString());
        kickSound = new AudioClip(getClass().getResource("/sound/kickSound.wav").toString());
        punchSound = new AudioClip(getClass().getResource("/sound/punchSound.wav").toString());
    }

    // Getter
    public double getMusicVolume() {
        return musicVolume;
    }

// Setter
public void setMusicVolume(double volume) {
    if (volume < 0) volume = 0;
    if (volume > 1) volume = 1;
    musicVolume = volume;

    // mettre à jour le volume de la musique en cours
    if (soundPlaying != null) {
        soundPlaying.setVolume(musicVolume);
    }
}

public void setEffectVolume(double volume) {
    if (volume < 0) volume = 0;
    if (volume > 1) volume = 1;
    effectVolume = volume;
}

public void stopMusic() {
        if (soundPlaying != null) {
            soundPlaying.stop();
            soundPlaying = null;
        }
    }


    // Jouer une musique (arrête l'ancienne si besoin)
    public void playMusic(MediaPlayer music) {
        if (soundPlaying != null) {
            soundPlaying.stop();
        }

        music.setVolume(musicVolume);
        music.setCycleCount(MediaPlayer.INDEFINITE); // boucle infinie
        music.play();

        soundPlaying = music;
    }

    // Jouer la musique du menu
    public void playMenuMusic() {
        playMusic(musicMenu);
    }

    // Jouer la musique de fight
    public void playFightMusic() {
        playMusic(musicFight);
    }

    // Jouer un bruitage
    public void playSoundEffect(AudioClip soundEffect) {
    if (SoundManager.getInstance().isMuted()) {
        return; // ne joue pas le son si mute
    }
    soundEffect.setVolume(effectVolume);
    soundEffect.play();
}

    // Méthodes pour chaque bruitage
    public void playJumpEffect() {
        playSoundEffect(jumpSound);
    }

    public void playKickEffect() {
        playSoundEffect(kickSound);
    }

    public void playPunchEffect() {
        playSoundEffect(punchSound);
    }

    public void playWinEffect() {
        playSoundEffect(winSound);
    }

    // getter 
    public MediaPlayer getSoundPlaying() {
        return soundPlaying;
    }

}