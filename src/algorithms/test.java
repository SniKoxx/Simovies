package algorithms;

import robotsimulator.Brain;
import characteristics.Parameters;
import characteristics.IFrontSensorResult;
import characteristics.IRadarResult;
import java.util.ArrayList;

public class test extends Brain {
  // --- VARIABLES ---
  private int state;
  private static final int EXPLORE = 1;
  private static final int AVOID_WALL = 2;
  
  // Variables d'odométrie (comme le prof)
  private double myX, myY;
  private boolean isMoving;
  
  // Système de tir
  private int cooldown;

  public test() { super(); }

  public void activate() {
    // Initialisation basique
    state = EXPLORE;
    isMoving = false;
    cooldown = 0;
    
    // Position de départ arbitraire (le prof utilise souvent le radar pour s'orienter au début)
    myX = Parameters.teamAMainBot1InitX;
    myY = Parameters.teamAMainBot1InitY;
  }

  public void step() {
    // 1. MISE À JOUR DE L'ODOMÉTRIE
    if (isMoving){
      myX += Parameters.teamAMainBotSpeed * Math.cos(getHeading());
      myY += Parameters.teamAMainBotSpeed * Math.sin(getHeading());
      isMoving = false;
    }

    // 2. LECTURE DES MESSAGES (Communication d'équipe)
    ArrayList<String> messages = fetchAllMessages();
    for (String m : messages) {
        // Ici on pourrait traiter les messages des alliés
    }

    // 3. RADAR ET TIR
    if (cooldown > 0) cooldown--;
    boolean enemySpotted = false;

    for (IRadarResult o : detectRadar()) {
      if (o.getObjectType() == IRadarResult.Types.OpponentMainBot || o.getObjectType() == IRadarResult.Types.OpponentSecondaryBot) {
        enemySpotted = true;
        
        // Si on voit un ennemi, on prévient l'équipe avec un format de message basique
        broadcast("ENNEMI_VUE:" + o.getObjectDirection());

        if (cooldown == 0) {
          fire(o.getObjectDirection());
          cooldown = Parameters.bulletFiringLatency;
        }
      }
    }

    // Si on a vu un ennemi, on s'arrête pour tirer (on coupe le reste du tour)
    if (enemySpotted) return;

    // 4. AUTOMATE (GRAFCET)
    if (state == EXPLORE) {
      if (detectFront().getObjectType() == IFrontSensorResult.Types.WALL) {
        state = AVOID_WALL;
        stepTurn(Parameters.Direction.RIGHT);
      } else {
        myMove();
      }
    } 
    else if (state == AVOID_WALL) {
      if (detectFront().getObjectType() != IFrontSensorResult.Types.WALL) {
        state = EXPLORE;
        myMove();
      } else {
        stepTurn(Parameters.Direction.RIGHT);
      }
    }
  }

  // Méthode maison pour tracker le mouvement (comme dans les TME du prof)
  private void myMove(){
    isMoving = true;
    move();
  }
}