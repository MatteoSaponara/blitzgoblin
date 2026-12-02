# SER225 Platformer Game

## What is this?
This is a game created for Quinnipiac's SER225 Agile Development class.
It is a difficult platformer where you play as a goblin who goes on rampage with a shotgun.

## How to run this project?
Clone this repo as it is and run it with Java 21 or newer.
I recommend using a tool such as Visual Studio Code or IntelliJ to run this game.

The main method for the game is in the `Game` package > `Game.java` file.<br>
The main method for the map editor is in the `MapEditor` package > `MapEditor.java` file.

## Building a JAR with IntelliJ IDEA

The project uses the JDK directly and does not require Maven or Gradle. In IntelliJ, set the Project SDK and language level to Java 21 or newer, mark `src` as the Sources Root, then create a JAR artifact from the module output with `Game.Game` as its main class. Include the `Resources` and `MapFiles` directories at the JAR root, preserving those directory names, and use **Build > Build Artifacts** to produce the JAR.

The game loads bundled images, audio, fonts, and default maps from the classpath. The map editor writes edits to the project `MapFiles` folder when it is writable; otherwise, it writes to `.blitzgoblin/MapFiles` under the user's home directory.

## Credits
**Aggro Range**
Declan Angle: Programming
Aiden Buckley: Programming
Sawyer Enchura: Programming and Art
Liam Rua: Programming
Matteo Saponara: Programming

Isais Barreto: Scrum Master
Luke Petrocelli: Scrum Master

Alex Thimineur: Programmed the game engine.

