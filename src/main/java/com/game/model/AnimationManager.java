package com.game.model;

public class AnimationManager {

    public Animation idle;
    public Animation jump;
    public Animation punch;
    public Animation kick;
    public Animation speedPunch;
    public Animation speedKick;
    public Animation heightPunch;
    public Animation heightKick;

    public Animation move;
    public Animation hurt;
    public Animation block;
    public Animation ko;
    public Animation win;


    public AnimationManager() {
        idle = new Animation("/idle.png", 96/3, 86/2, 3, 2, 300_000_000);
        jump = new Animation("/jump1.png", 42, 138 , 5, 2, 990_000_000);
        punch = new Animation("/punch.png", 189/2, 47, 2, 1, 150_000_000);
        kick = null;
        speedPunch = null;
        speedKick = null;
        heightPunch = new Animation("/heightpunch.png", 243/3, 69, 3, 1, 180_000_000);
        heightKick = new Animation("/heightkick.png", 77, 69, 8, 1, 190_000_000);
    }
}
