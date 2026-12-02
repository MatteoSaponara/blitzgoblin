package Maps;

import Enemies.FinalBoss;
import Engine.AudioManager;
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
        return new ArrayList<>();
    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        return new ArrayList<>();
    }
}
