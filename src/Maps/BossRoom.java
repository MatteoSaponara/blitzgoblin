package Maps;

import Enemies.FinalBoss;
import EnhancedMapTiles.EndLevelBox;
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
        enhancedMapTiles.add(new EndLevelBox(getMapTile(15, 9).getLocation()));
        enhancedMapTiles.add(new EndLevelBox(getMapTile(15, 10).getLocation()));
        enhancedMapTiles.add(new EndLevelBox(getMapTile(15, 11).getLocation()));
        return enhancedMapTiles;
    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        return new ArrayList<>();
    }
}
