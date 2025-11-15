package com.game.model;

import javafx.animation.AnimationTimer;

public class Fight {
    
    protected Fightview fightView; 
    protected Player player; 
    protected Bot bot; 

    protected boolean startedFight = false; 
    protected final long COUNTDOWN_DURATION = 3000; // 3 sec de compte à rebours
    protected long countdownStart;
    protected AnimationTimer gameLoop; 

// constructeur 

    public Fight(Player player, Bot bot){
        this.player = player;
        this.bot = bot; 
        this.fightView = fightView; 
    }

// compte à rebours pour lancer combat 
public void startfight(){

    countdownStart = System.currentTimeMillis();

    gameLoop = new AnimationTimer(){
        @Override
        public void handle(long now){
            runGameLoop();
        }
        gameLoop.start();
    }
}

// boucle de combat d'abord juste contre le bot 
private void runGameLoop() {

    long now = System.currentTimeMillis(); // on recup le tps actuel

    // le compte à rebours 
    if (!startedFight) {
        long elapsed = now - countdownStart; // tps écoulé = tps actuel - debut compte à rebours 

        if (elapsed < COUNTDOWN_DURATION) {
            int secondsLeft = 3 - (int)(elapsed / 1000); // cette formule permet de convertir les millisecondes en secondes 

            
            fightView.showCountdown(secondsLeft);
            return; // NE PAS CONTINUER TANT QUE LE COMBAT N'A PAS COMMENCÉ
        }

        // compte à rebours terminé donc le combat commence !
        startedFight = true;
        fightView.showFightStart(); 
        System.out.println("FIGHT !");
        return;
    }

    // boucle de combat 

if (player.getHealth() > 0 && bot.getHealth() > 0) {
    player.update();
    bot.update();
    fightView.render();
}

else {
    endFight();
}

}

// mettre fin au combat 

public void endFight(){
    gameLoop.stop();

    // pour montrer le gagnant du combat 
    if (player.getHealth() <= 0) { 
        fightView.showWinner("BOT"); 
    } else if (bot.getHealth() <= 0) {
        fightView.showWinner("PLAYER");
        }
}

    // le combat continu tant que les deux sont en vie

    // vérifier les collisions 

    // appliquer les dégats 

    // afficher la vie de chaque perso 
    


// maj des positions et des attaques 
public void update(){

}

// quand un joueur est mort 
public boolean fightIsOver() {
        return player.getHealth() <= 0 || bot.getHealth() <= 0;
}

// voulez-vous rejouer ?
public void replay(){

}


// retourner au menu 
public void goBackMenu(){

}

// quitter le jeu 
public void quitGame(){

}

}
