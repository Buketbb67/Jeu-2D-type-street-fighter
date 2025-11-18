# EPIBAGARRE

Jeu de combat 2D Java/JavaFX.

<img width="1856" height="1011" alt="Capture d’écran du 2025-11-18 14-36-34" src="https://github.com/user-attachments/assets/5688474e-0f16-415c-84fc-553ed325ef5a" />

## Aperçu
Application JavaFX minimaliste avec écran d'accueil, sélection de personnage et écran de combat. Le point d'entrée est la classe [`com.game.main.Main`](src/main/java/com/game/main/Main.java).

## Structure importante
- Entrée / UI
  - [`com.game.main.Main`](src/main/java/com/game/main/Main.java)
  - [`com.game.menu.Menu`](src/main/java/com/game/menu/Menu.java)
- Logique de jeu
  - [`com.game.model.Fight`](src/main/java/com/game/model/Fight.java)
  - [`com.game.model.Fightview`](src/main/java/com/game/model/Fightview.java)
  - [`com.game.model.Player`](src/main/java/com/game/model/Player.java)
  - [`com.game.view.PlayerView`](src/main/java/com/game/view/PlayerView.java)
- Tests
  - [`com.game.AppTest`](src/test/java/com/game/AppTest.java)
- Build
  - [pom.xml](pom.xml)

## Prérequis
- JDK 21
- SDK 21
- Maven.

## Compiler et exécuter
- Compiler :
    mvn clean compile
- Executer :
    Lancer depuis l'IDE : exécuter la classe com.game.main.Main.

## Contrôles (Menu -> Rules)
  - Gauche : Q
  - Droite : D
  - Saut : Z ou Space
  - Punch : A
  - Kick : E

## Remarques
  - Projet simple pour démonstration/jeu étudiant.
  - Vérifier la configuration JavaFX dans pom.xml.
  - Fichiers de build dans target.

## Crédit
 - Aya TAZI
 - Buket BAGCI
 - Théo MATHIEU
