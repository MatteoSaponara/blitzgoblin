package Maps;

import Enemies.FinalBoss;
import Engine.AudioManager;
import EnhancedMapTiles.InvisWall;
import Level.Enemy;
import Level.EnhancedMapTile;
import Level.Map;
import Level.NPC;
import Tilesets.GamblingTileset;
import Utils.Point;

import java.util.ArrayList;


public class BossRoom extends Map {

    public BossRoom() {
        super("BossRoom.txt", new GamblingTileset());
        playerStartPosition = getMapTile(2, 10).getLocation();
        AudioManager.getInstance().stopMusic();
        AudioManager.getInstance().playMusic("doubleTap.wav");
    }

    @Override
    public ArrayList<Enemy> loadEnemies() {
        ArrayList<Enemy> enemies = new ArrayList<>();
        Point floorLocation = getMapTile(7, 11).getLocation();
        enemies.add(new FinalBoss(floorLocation.subtractY(FinalBoss.getDisplayHeight())));
        return enemies;
    }

    @Override
    public ArrayList<EnhancedMapTile> loadEnhancedMapTiles() {
		    ArrayList<EnhancedMapTile> enhancedMapTiles = new ArrayList<>();
        InvisWall invisWall = new InvisWall(getMapTile(0, 1).getLocation());
		enhancedMapTiles.add(invisWall);
		InvisWall invisWall2 = new InvisWall(getMapTile(0, 2).getLocation());
		enhancedMapTiles.add(invisWall2);
		InvisWall invisWall3 = new InvisWall(getMapTile(0, 3).getLocation());
		enhancedMapTiles.add(invisWall3);
		InvisWall invisWall4 = new InvisWall(getMapTile(0, 4).getLocation());
		enhancedMapTiles.add(invisWall4);
		InvisWall invisWall5 = new InvisWall(getMapTile(0, 5).getLocation());
		enhancedMapTiles.add(invisWall5);
		InvisWall invisWall6 = new InvisWall(getMapTile(0, 6).getLocation());
		enhancedMapTiles.add(invisWall6);
		InvisWall invisWall7 = new InvisWall(getMapTile(0, 7).getLocation());
		enhancedMapTiles.add(invisWall7);
		InvisWall invisWall8 = new InvisWall(getMapTile(0, 8).getLocation());
		enhancedMapTiles.add(invisWall8);
		InvisWall invisWall9 = new InvisWall(getMapTile(0, 9).getLocation());
		enhancedMapTiles.add(invisWall9);
		InvisWall invisWall10 = new InvisWall(getMapTile(0, 10).getLocation());
		enhancedMapTiles.add(invisWall10);
		InvisWall invisWall11 = new InvisWall(getMapTile(16, 1).getLocation());
		enhancedMapTiles.add(invisWall11);
		InvisWall invisWall12 = new InvisWall(getMapTile(16, 2).getLocation());
		enhancedMapTiles.add(invisWall12);
		InvisWall invisWall13 = new InvisWall(getMapTile(16, 4).getLocation());
		enhancedMapTiles.add(invisWall13);
		InvisWall invisWall14 = new InvisWall(getMapTile(16, 5).getLocation());
		enhancedMapTiles.add(invisWall14);
		InvisWall invisWall15 = new InvisWall(getMapTile(16, 6).getLocation());
		enhancedMapTiles.add(invisWall15);
		InvisWall invisWall16 = new InvisWall(getMapTile(16, 7).getLocation());
		enhancedMapTiles.add(invisWall16);
		InvisWall invisWall17 = new InvisWall(getMapTile(16, 8).getLocation());
		enhancedMapTiles.add(invisWall17);
		InvisWall invisWall18 = new InvisWall(getMapTile(16, 9).getLocation());
		enhancedMapTiles.add(invisWall18);
		InvisWall invisWall19 = new InvisWall(getMapTile(16, 3).getLocation());
		enhancedMapTiles.add(invisWall19);
		InvisWall invisWall20 = new InvisWall(getMapTile(16, 10).getLocation());
		enhancedMapTiles.add(invisWall20);
		        return enhancedMapTiles;

    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        return new ArrayList<>();
    }
}
