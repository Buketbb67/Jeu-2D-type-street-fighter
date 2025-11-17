package com.game.model;

import com.game.menu.Menu;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;

public class Fight {
    
    protected Fightview fightView; 
    protected Player player; 
    protected Bot bot; 

    protected Attack attack; 

    protected Stage stage;
    protected StackPane root;
    protected Scene mainScene;


    protected boolean startedFight = false; 
    protected final long COUNTDOWN_DURATION = 3000; // 3 sec de compte à rebours
    protected long countdownStart;
    protected AnimationTimer gameLoop; 

    // pour dire qu'une attack a déjà touché 
    protected boolean playerAttackApplied = false; 
    protected boolean botAttackApplied = false ; 

// constructeur 

    public Fight(Player player, Bot bot, Fightview fightView, Stage stage, StackPane root, Scene mainScene){
        this.player = player;
        this.bot = bot; 
        this.fightView = fightView; 

        this.stage = stage;
        this.root = root;
        this.mainScene = mainScene;
    }

// compte à rebours pour lancer combat 
public void startfight(){

    countdownStart = System.currentTimeMillis();
    startedFight = false; 

    gameLoop = new AnimationTimer(){
        @Override
        public void handle(long now){
            runGameLoop();
        }
    };
        gameLoop.start();
    }

// boucle de combat  
private void runGameLoop() {

    if (!startedFight) {
            handleCountdown();
            return;
        }

        if (!fightIsOver()) {
            update();            // logique du combat
            fightView.render();  // affichage
        } 
        else {
            endFight();
        }
    }

// compte à rebours avant de lancer le combat 
private void handleCountdown() {

        long now = System.currentTimeMillis();
        long elapsed = now - countdownStart;

        if (elapsed < COUNTDOWN_DURATION) {
            int secondsLeft = 3 - (int)(elapsed / 1000);
            fightView.showCountdown(secondsLeft);
        } 
        else {
            startedFight = true;
            fightView.showFightStart();
            System.out.println("FIGHT !");
        }
    }

// maj des positions et des attaques 
public void update() {

    // update des personnages
    player.update();
    bot.update();

    // verifier les collisions pour attack du joueur 
    Rectangle2D pHit = player.getHitbox();
    Rectangle2D pHurt = bot.getHurtbox(); 

    // vérifier les collisions pour attack du bot 
    Rectangle2D bHit = bot.getHitbox();
    Rectangle2D pHurt = player.getHurtbox();

    // si le player frappe le bot 
    if (playerHitbox != null && botHurtbox != null) {
        if (playerHitbox.intersects(botHurtbox)) {

            // empêcher de toucher plusieurs fois pendant la même attaque
            if (!player.hasAlreadyHit) {
                bot.damage((int) player.attack.getDamage());
                player.hasAlreadyHit = true;

                System.out.println("BOT prend un coup ! Il reste : " + bot.getHealth());
            }
        }
    }

    // si le bot frappe le joueur 
    if (botHitbox != null && playerHurtbox != null) {
        if (botHitbox.intersects(playerHurtbox)) {

            if (!bot.hasAlreadyHit) {
                player.damage((int) bot.attack.getDamage());
                bot.hasAlreadyHit = true;

                System.out.println("PLAYER prend un coup ! Il reste : " + player.getHealth());
            }
        }
    }

    // reset après attaque 
    if (!player.attackIsActive()) player.hasAlreadyHit = false;
    if (!bot.attackIsActive()) bot.hasAlreadyHit = false;

    // affichage des pv dans la console
    player.displayHealth();
    bot.displayHealth();

    // mise à jour de la vue
    fightView.render();
}



// mettre fin au combat stop la game loop 

public void endFight(){
    
    gameLoop.stop();

    // pour montrer le gagnant du combat 
    if (player.getHealth() <= 0) { 
        fightView.showWinner("BOT"); 
    } else if (bot.getHealth() <= 0) {
        fightView.showWinner("PLAYER");
        }
}
    
// verif un des deux joueurs est mort  
public boolean fightIsOver() {
        return player.getHealth() <= 0 || bot.getHealth() <= 0;
}

// voulez-vous rejouer ? 
public void replay() {
    player.health = 100;   // reset de la vie 
    bot.health = 100;

    player.positionX = 100; // reset position 
    bot.positionX = 600;

    startedFight = false;

    startfight();
}


// retourner au menu 
public void goBackMenu(){
    Menu.showMenu(stage, root, mainScene);
    stage.setScene(mainScene); // remplacer l'écran actuel par le menu 
}

// quitter le jeu 
public void quitGame(){
    System.exit(0);
}

}
