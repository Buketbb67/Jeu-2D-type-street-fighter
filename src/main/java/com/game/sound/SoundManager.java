package com.game.sound;

public class SoundManager {

    private static SoundManager instance;

    private final Sound sound;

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
}

