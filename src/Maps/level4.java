package Maps;

import Enemies.ArmoredEnemy;
import Enemies.BlockMimicEnemy;
import Enemies.CoinMimicEnemy;
import Enemies.GhostWalrus;
import Enemies.GoblinEnemy;
import Enemies.Lever;
import Enemies.Statlactite;
import Enemies.Turret;
import Engine.AudioManager;
import EnhancedMapTiles.CannonAmmo;
import EnhancedMapTiles.Coin;
import EnhancedMapTiles.DoorBlock;
import EnhancedMapTiles.EndLevelBox;
import EnhancedMapTiles.SingleAmmo;
import EnhancedMapTiles.TwelveAmmo;
import Level.Enemy;
import Level.EnhancedMapTile;
import Level.Map;
import Level.NPC;
import Level.TileType;
import Tilesets.DungeonTileset;
import Utils.Direction;
import java.util.ArrayList;

public class level4 extends Map {
    public static int startingGameplayLayer = 0; //set to layer you want gameplay to start in on load
    private ArrayList<Lever> leversList;

    public level4() {
        super("level4.txt", new DungeonTileset());
        this.playerStartPosition = getMapTile(2, 26).getLocation();
        AudioManager.getInstance().stopMusic();
        AudioManager.getInstance().playMusic("Dungeon Theme 1.wav");
    }

    @Override
    public ArrayList<Enemy> loadEnemies() {
        ArrayList<Enemy> enemies = new ArrayList<>();
        leversList = new ArrayList<>();

        Turret turretEnemy = new Turret(getMapTile(8, 12).getLocation().addY(2), Direction.RIGHT);
        enemies.add(turretEnemy);
        Turret turretEnemy2 = new Turret(getMapTile(8, 13).getLocation().addY(2), Direction.RIGHT);
        enemies.add(turretEnemy2);
        Turret turretEnemy3 = new Turret(getMapTile(8, 14).getLocation().addY(2), Direction.RIGHT);
        enemies.add(turretEnemy3);
        Turret turretEnemy4 = new Turret(getMapTile(16, 17).getLocation().addY(2), Direction.LEFT);
        enemies.add(turretEnemy4);

        enemies.add(new GoblinEnemy(getMapTile(9, 27).getLocation().addY(2),startingGameplayLayer, startingGameplayLayer, Direction.LEFT));
        enemies.add(new GoblinEnemy(getMapTile(22, 9).getLocation().addY(2),startingGameplayLayer, startingGameplayLayer, Direction.LEFT));

        enemies.add(new ArmoredEnemy(getMapTile(15, 27).getLocation().addY(2), Direction.LEFT));

        enemies.add(new GhostWalrus(getMapTile(54, 9).getLocation().addY(2), Direction.LEFT));

        enemies.add(new CoinMimicEnemy(getMapTile(9, 20).getLocation(), Direction.LEFT));

        enemies.add(new BlockMimicEnemy(getMapTile(7, 4).getLocation(), Direction.LEFT));
        enemies.add(new BlockMimicEnemy(getMapTile(29, 3).getLocation(), Direction.LEFT));
        enemies.add(new BlockMimicEnemy(getMapTile(33, 8).getLocation(), Direction.LEFT));

        enemies.add(new CoinMimicEnemy(getMapTile(62, 24).getLocation(), Direction.LEFT));
        enemies.add(new CoinMimicEnemy(getMapTile(38, 23).getLocation(), Direction.LEFT));

        enemies.add(new Statlactite(getMapTile(24, 2).getLocation()));
        enemies.add(new Statlactite(getMapTile(16, 2).getLocation()));
        enemies.add(new Statlactite(getMapTile(38, 4).getLocation()));

        Lever lever = new Lever(getMapTile(36, 17).getLocation());
        //DoorBlock passableDoor1 = new DoorBlock(getMapTile(6, 26).getLocation());
        //passableDoor1.setTileType(TileType.PASSABLE);
        //DoorBlock passableDoor2 = new DoorBlock(getMapTile(7, 26).getLocation());
        //passableDoor2.setTileType(TileType.PASSABLE);
        DoorBlock impassableDoor1 = new DoorBlock(getMapTile(57, 9).getLocation());
        lever.addDoorBlock(impassableDoor1);
        DoorBlock impassableDoor2 = new DoorBlock(getMapTile(57, 10).getLocation());
        lever.addDoorBlock(impassableDoor2);
        DoorBlock impassableDoor5 = new DoorBlock(getMapTile(57, 11).getLocation());
        lever.addDoorBlock(impassableDoor5);
        DoorBlock passableDoor3 = new DoorBlock(getMapTile(31, 12).getLocation());
        passableDoor3.setTileType(TileType.PASSABLE);
        lever.addDoorBlock(passableDoor3);
        DoorBlock passableDoor4 = new DoorBlock(getMapTile(32, 12).getLocation());
        passableDoor4.setTileType(TileType.PASSABLE);
        lever.addDoorBlock(passableDoor4);
        DoorBlock impassableDoor11 = new DoorBlock(getMapTile(31, 8).getLocation());
        lever.addDoorBlock(impassableDoor11);
        DoorBlock impassableDoor12 = new DoorBlock(getMapTile(32, 8).getLocation());
        lever.addDoorBlock(impassableDoor12);
        DoorBlock passableDoor6 = new DoorBlock(getMapTile(63, 26).getLocation());
        passableDoor6.setTileType(TileType.PASSABLE);
        DoorBlock passableDoor7 = new DoorBlock(getMapTile(64, 26).getLocation());
        passableDoor7.setTileType(TileType.PASSABLE);
        DoorBlock passableDoor8 = new DoorBlock(getMapTile(65, 26).getLocation());
        passableDoor8.setTileType(TileType.PASSABLE);
        DoorBlock passableDoor9 = new DoorBlock(getMapTile(66, 26).getLocation());
        passableDoor9.setTileType(TileType.PASSABLE);
        DoorBlock passableDoor10 = new DoorBlock(getMapTile(67, 26).getLocation());
        passableDoor10.setTileType(TileType.PASSABLE);
        DoorBlock passableDoor13 = new DoorBlock(getMapTile(68, 26).getLocation());
        passableDoor13.setTileType(TileType.PASSABLE);
        DoorBlock passableDoor14 = new DoorBlock(getMapTile(69, 26).getLocation());
        passableDoor14.setTileType(TileType.PASSABLE);
        //lever.addDoorBlock(passableDoor1);
        //lever.addDoorBlock(passableDoor2);
        
        enemies.add(lever);
        leversList.add(lever);

        Lever lever2 = new Lever(getMapTile(68, 19).getLocation());
        lever2.addDoorBlock(passableDoor6);
        lever2.addDoorBlock(passableDoor7);
        lever2.addDoorBlock(passableDoor8);
        lever2.addDoorBlock(passableDoor9);
        lever2.addDoorBlock(passableDoor10);
        lever2.addDoorBlock(passableDoor13);
        lever2.addDoorBlock(passableDoor14);
        enemies.add(lever2);
        leversList.add(lever2);
        
        return enemies;
    }

    @Override
    public ArrayList<EnhancedMapTile> loadEnhancedMapTiles() {
        ArrayList<EnhancedMapTile> enhancedMapTiles = new ArrayList<>();

        SingleAmmo singleAmmo = new SingleAmmo(getMapTile(2, 26).getLocation());
        enhancedMapTiles.add(singleAmmo);
        TwelveAmmo twelveAmmo = new TwelveAmmo(getMapTile(2, 26).getLocation());
        enhancedMapTiles.add(twelveAmmo);
        CannonAmmo cannonAmmo = new CannonAmmo(getMapTile(2, 26).getLocation());
        enhancedMapTiles.add(cannonAmmo);

        enhancedMapTiles.add(new EndLevelBox(getMapTile(69, 23).getLocation()));
        enhancedMapTiles.add(new EndLevelBox(getMapTile(69, 24).getLocation()));
        enhancedMapTiles.add(new EndLevelBox(getMapTile(69, 25).getLocation()));

		enhancedMapTiles.add(new Coin(getMapTile(14, 17).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(8, 7).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(20, 13).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(52, 14).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(52, 17).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(35, 21).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(41, 24).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(30, 6).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(33, 6).getLocation()));
        enhancedMapTiles.add(new Coin(getMapTile(68, 24).getLocation()));

        for (Lever lever : leversList) {
            for (EnhancedMapTile tile : lever.getEnhancedMapTiles()) {
                if (tile instanceof DoorBlock) {
                    enhancedMapTiles.add(tile);
                }
            }
        }

        return enhancedMapTiles;
    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        return new ArrayList<>();
    }
}
