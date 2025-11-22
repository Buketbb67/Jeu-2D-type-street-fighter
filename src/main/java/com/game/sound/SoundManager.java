package com.game.sound;

import java.net.URL;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class SoundManager {

    private static SoundManager instance;

    private final Sound sound;
    private MediaPlayer menuMusic;

    private boolean muted = false; 

    private SoundManager() {
        sound = new Sound();
    }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    public Sound getSound() {
        return sound;
    }

    // Accès direct aux effets
    public void playPunchEffect() {
        sound.playPunchEffect();
    }

    public void playKickEffect() {
        sound.playKickEffect();
    }

    public void playJumpEffect() {
        sound.playJumpEffect();
    }

    // --- Musique du menu ---
public void playMenuMusic() {
    try {
        if (menuMusic == null) {
            String path = "/sound/musicMenu.mp3"; 
            URL url = getClass().getResource(path);
            if (url == null) {
                System.err.println("ERREUR : musique du menu introuvable → " + path);
                return;
            }
            Media media = new Media(url.toString());
            menuMusic = new MediaPlayer(media);
            menuMusic.setCycleCount(MediaPlayer.INDEFINITE); // boucle
        }
        menuMusic.play();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

public void stopMenuMusic() {
    if (menuMusic != null) {
        menuMusic.stop();
    }
}

// ---- NOUVELLES METHODES POUR MUTE ET DEMUTE ----
    public void muteAll() {
        muted = true;
        sound.setMusicVolume(0);
        // Si tu veux muter les effets, tu peux faire :
        sound.setEffectVolume(0);
        if (menuMusic != null) menuMusic.setVolume(0);
        if (sound.getSoundPlaying() != null) sound.getSoundPlaying().setVolume(0);
    }

    public void demuteAll() {
        muted = false;
        sound.setMusicVolume(0.5); // ou garder l’ancienne valeur si tu veux la mémoriser
        sound.setEffectVolume(1.0);
        if (menuMusic != null) menuMusic.setVolume(sound.getMusicVolume());
        if (sound.getSoundPlaying() != null) sound.getSoundPlaying().setVolume(sound.getMusicVolume());
    }

    public boolean isMuted() {
        return muted;
    }

    // Exemple d’utilisation avec les boutons
    public void toggleMute() {
        if (muted) demuteAll();
        else muteAll();
    }
}


