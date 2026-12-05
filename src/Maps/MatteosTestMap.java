package Maps;

import Enemies.GoblinEnemy;
import Enemies.Turret;
import Engine.ImageLoader;
import EnhancedMapTiles.EndLevelBox;
import EnhancedMapTiles.HorizontalMovingPlatform;
import GameObject.Rectangle;
import Level.*;
import NPCs.Walrus;
import Tilesets.CommonTileset;
import Utils.Direction;

import java.util.ArrayList;

public class MatteosTestMap extends Map{
    public static int startingGameplayLayer = 0; //set to layer you want gameplay to start in on load
    public MatteosTestMap() {
        super("matteos_test_map.txt", new CommonTileset(), startingGameplayLayer);
        this.playerStartPosition = getMapTile(2, 11).getLocation();
    }

    @Override
    public ArrayList<Enemy> loadEnemies() {
        ArrayList<Enemy> enemies = new ArrayList<>();
        for (Enemy enem: enemyQueue) {
            enemies.add(enem);
        }

        //BugEnemy bugEnemy = new BugEnemy(getMapTile(16, 10).getLocation().subtractY(25), Direction.LEFT);
        //enemies.add(bugEnemy);

        GoblinEnemy goblinEnemy = new GoblinEnemy(
                getMapTile(16, 10).getLocation().subtractY(25),
                this.getCurrentGameplayLayer(),
                this.getCurrentGameplayLayer(),
                Direction.LEFT);
        enemies.add(goblinEnemy);

        //DinosaurEnemy dinosaurEnemy = new DinosaurEnemy(getMapTile(19, 1).getLocation().addY(2), getMapTile(22, 1).getLocation().addY(2), Direction.RIGHT);
        //enemies.add(dinosaurEnemy);
        Turret turret = new Turret(getMapTile(19,1).getLocation().addY(2), Direction.LEFT);
        enemies.add(turret);

        return enemies;
    }

    @Override
    public ArrayList<EnhancedMapTile> loadEnhancedMapTiles() {
        ArrayList<EnhancedMapTile> enhancedMapTiles = new ArrayList<>();

        HorizontalMovingPlatform hmp = new HorizontalMovingPlatform(
                ImageLoader.load("GreenPlatform.png"),
                getMapTile(24, 6).getLocation(),
                getMapTile(27, 6).getLocation(),
                TileType.JUMP_THROUGH_PLATFORM,
                1.4f,
                new Rectangle(0, 6,32,4),
                Direction.RIGHT
        );
        enhancedMapTiles.add(hmp);

        EndLevelBox endLevelBox = new EndLevelBox(getMapTile(32, 7).getLocation());
        enhancedMapTiles.add(endLevelBox);

        return enhancedMapTiles;
    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        ArrayList<NPC> npcs = new ArrayList<>();

        Walrus walrus = new Walrus(getMapTile(30, 10).getLocation().subtractY(13));
        npcs.add(walrus);

        return npcs;
    }
}
