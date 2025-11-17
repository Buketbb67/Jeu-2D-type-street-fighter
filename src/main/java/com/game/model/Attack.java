package com.game.model;

public class Attack {
   private boolean punch;
   private boolean kick;
   private boolean heightkick;
   private boolean heightpunch;
   private boolean speedpunch;
   private boolean speedkick;
   private String currentType = "";

   protected float punchDamage = 10.0f;
   protected float kickDamage = 15.0f;
   protected float heightkickDamage = 20.0f;
   protected float heightpunchDamage = 12.0f;
   protected float speedkickDamage = 18.0f;
   protected float speedpunchDamage = 14.0f;

    private long attackStartTime;
    private final long attackDuration = 250;
   
   public Attack() {
       this.punch = false;
       this.kick = false;
       this.heightkick = false;
       this.heightpunch = false;
       this.speedkick = false;
       this.speedpunch = false;
   }

   public boolean goKick() {
       resetattack();
       this.kick = true;
       currentType = "kick";
       startTimer();
       return true;
   }

   public boolean goPunch() {
       resetattack();
       this.punch = true;
       currentType = "punch";
       startTimer();
       return punch;
   }  

   public boolean goHeightKick() {
      resetattack();
       this.heightkick = true;
       currentType = "heightkick";
       startTimer();
       return heightkick;
   }  

   public boolean goHeightPunch() {
      resetattack();
       this.heightpunch= true;
       currentType = "heightpunch";
       startTimer();
       return heightpunch;
   }

   public boolean goSpeedKick() {
       resetattack();
       this.speedkick = true;
       currentType = "speedkick";
       startTimer();
       return speedkick;
   }

   public boolean goSpeedPunch() {
       resetattack();
       this.speedpunch = true;
       currentType = "speedpunch";
       startTimer();
       return speedpunch;
   }
   public String getType() {
        return currentType;
}   


   private void startTimer() { //demarre le minuteur quand l'attaque commence
       this.attackStartTime = System.currentTimeMillis();
   }

   private boolean isAnyAttackActive() { //verifier si une attaque est active
        return punch || kick || heightkick || heightpunch || speedpunch || speedkick;
    }

   public void update() {
        if (isAnyAttackActive()) { //on commence par verifier si ya une attaque active
           
            long now = System.currentTimeMillis(); //sioui on recupere le temps actuel
            if (now - attackStartTime > attackDuration) { //on verifie si la duree d'attaque est depassee
                resetattack();
            }
        }
    }

   public float getDamage() {
       if (punch) {
           return punchDamage;

       } else if (kick) {
           return kickDamage;

       } else if (heightkick) {
           return heightkickDamage;

       } else if (heightpunch) {
           return heightpunchDamage;

       } else if (speedkick) {
           return speedkickDamage;

       } else if (speedpunch) {
           return speedpunchDamage;

       } else {
           return 0.0f; 
       }
   }

   public void resetattack(){
         this.punch = false;
         this.kick = false;
         this.heightkick = false;
         this.heightpunch = false;
         this.speedkick = false;
         this.speedpunch = false;
         currentType = "";
   }

}
