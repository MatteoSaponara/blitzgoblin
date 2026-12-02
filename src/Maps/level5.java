package Maps;

import Enemies.BugEnemy;
import Enemies.GoblinEnemy;
import Enemies.HeroEnemy;
import Enemies.Turret;
import Enemies.CoinMimicEnemy;
import Enemies.BlockMimicEnemy;
import Enemies.GargoyleEnemy;
import Enemies.GhostWalrus;
import Enemies.ArmoredEnemy;
import Enemies.Statlactite;
import Engine.ImageLoader;
import EnhancedMapTiles.Coin;
import EnhancedMapTiles.EndLevelBox;
import EnhancedMapTiles.HorizontalMovingPlatform;
// Ammo pickup imports
import EnhancedMapTiles.SingleAmmo;
import EnhancedMapTiles.TwelveAmmo;
import EnhancedMapTiles.CannonAmmo;
import GameObject.Rectangle;
import Level.*;
import NPCs.Walrus;
import Tilesets.DungeonTileset;
import Utils.Direction;
import java.util.ArrayList;
import Engine.AudioManager;
import EnhancedMapTiles.InvisWall;




public class level5 extends Map {

    public level5() {
        super("level5.txt", new DungeonTileset());
        this.playerStartPosition = getMapTile(2, 6).getLocation();
        AudioManager.getInstance().playMusic("8BitCave.wav");

        //this.playerStartPosition = getMapTile(40, 24).getLocation(); //test spawn
    }

    @Override
    public ArrayList<Enemy> loadEnemies() {
        ArrayList<Enemy> enemies = new ArrayList<>();

    GhostWalrus ghostWalrus = new GhostWalrus(getMapTile(12, 5).getLocation().addY(2), Direction.RIGHT);
    enemies.add(ghostWalrus);

    GhostWalrus ghostWalrus2 = new GhostWalrus(getMapTile(25, 5).getLocation().addY(2), Direction.LEFT);
    enemies.add(ghostWalrus2);

    GhostWalrus ghostWalrus3 = new GhostWalrus(getMapTile(38, 5).getLocation().addY(2), Direction.RIGHT);
    enemies.add(ghostWalrus3);

    GhostWalrus ghostWalrus4 = new GhostWalrus(getMapTile(50, 5).getLocation().addY(2), Direction.LEFT);
    enemies.add(ghostWalrus4);

    GhostWalrus ghostWalrus5 = new GhostWalrus(getMapTile(18, 6).getLocation().addY(2), Direction.RIGHT);
    enemies.add(ghostWalrus5);

    GhostWalrus ghostWalrus6 = new GhostWalrus(getMapTile(29, 6).getLocation().addY(2), Direction.LEFT);
    enemies.add(ghostWalrus6);

    GhostWalrus ghostWalrus7 = new GhostWalrus(getMapTile(40, 6).getLocation().addY(2), Direction.RIGHT);
    enemies.add(ghostWalrus7);

    GhostWalrus ghostWalrus8 = new GhostWalrus(getMapTile(52, 6).getLocation().addY(2), Direction.LEFT);
    enemies.add(ghostWalrus8);

    GhostWalrus ghostWalrus9 = new GhostWalrus(getMapTile(12, 9).getLocation().addY(2), Direction.RIGHT);
    enemies.add(ghostWalrus9);

    GhostWalrus ghostWalrus10 = new GhostWalrus(getMapTile(23, 9).getLocation().addY(2), Direction.LEFT);
    enemies.add(ghostWalrus10);

    GhostWalrus ghostWalrus11 = new GhostWalrus(getMapTile(35, 9).getLocation().addY(2), Direction.RIGHT);
    enemies.add(ghostWalrus11);

    GhostWalrus ghostWalrus12 = new GhostWalrus(getMapTile(48, 9).getLocation().addY(2), Direction.LEFT);
    enemies.add(ghostWalrus12);
    

	GhostWalrus ghostWalrus13 = new GhostWalrus(getMapTile(5, 15).getLocation().addY(2), Direction.RIGHT);
	enemies.add(ghostWalrus13);

	GhostWalrus ghostWalrus14 = new GhostWalrus(getMapTile(65, 15).getLocation().addY(2), Direction.LEFT);
	enemies.add(ghostWalrus14);

	GhostWalrus ghostWalrus15 = new GhostWalrus(getMapTile(15, 22).getLocation().addY(2), Direction.RIGHT);
	enemies.add(ghostWalrus15);

	GhostWalrus ghostWalrus16 = new GhostWalrus(getMapTile(65, 22).getLocation().addY(2), Direction.LEFT);
	enemies.add(ghostWalrus16);

	GhostWalrus ghostWalrus17 = new GhostWalrus(getMapTile(4, 27).getLocation().addY(2), Direction.RIGHT);
	enemies.add(ghostWalrus17);

	GhostWalrus ghostWalrus18 = new GhostWalrus(getMapTile(65, 27).getLocation().addY(2), Direction.LEFT);
	enemies.add(ghostWalrus18);

	GhostWalrus ghostWalrus19 = new GhostWalrus(getMapTile(40, 15).getLocation().addY(2), Direction.RIGHT);
	enemies.add(ghostWalrus19);

	GhostWalrus ghostWalrus20 = new GhostWalrus(getMapTile(40, 27).getLocation().addY(2), Direction.LEFT);
	enemies.add(ghostWalrus20);

        return enemies;
    }

    @Override
    public ArrayList<EnhancedMapTile> loadEnhancedMapTiles() {
        ArrayList<EnhancedMapTile> enhancedMapTiles = new ArrayList<>();
//        HorizontalMovingPlatform hmp3 = new HorizontalMovingPlatform(
//                ImageLoader.load("GreenPlatform.png"),
//                getMapTile(42, 9).getLocation(),
//                getMapTile(47, 9).getLocation(),
//                2f,
//                TileType.JUMP_THROUGH_PLATFORM,
//                3,
//                new Rectangle(0, 6,16,4),
//                Direction.RIGHT
//        );
//        HorizontalMovingPlatform hmp4 = new HorizontalMovingPlatform(
//                ImageLoader.load("GreenPlatform.png"),
//                getMapTile(49, 20).getLocation(),
//                getMapTile(54, 20).getLocation(),
//                TileType.JUMP_THROUGH_PLATFORM,
//                3,
//                new Rectangle(0, 6,16,4),
//                Direction.RIGHT
//        );
//
//        HorizontalMovingPlatform hmp5 = new HorizontalMovingPlatform(
//                ImageLoader.load("GreenPlatform.png"),
//                getMapTile(49, 17).getLocation(),
//                getMapTile(54, 17).getLocation(),
//                TileType.JUMP_THROUGH_PLATFORM,
//                3,
//                new Rectangle(0, 6,16,4),
//                Direction.LEFT
//        );

        //enhancedMapTiles.add(hmp3);
        //enhancedMapTiles.add(hmp4);
        //enhancedMapTiles.add(hmp5);
        //EndLevelBox endLevelBox = new EndLevelBox(getMapTile(66, 26).getLocation());
       // enhancedMapTiles.add(endLevelBox);
        //EndLevelBox endLevelBox1 = new EndLevelBox(getMapTile(65, 27).getLocation());
        //enhancedMapTiles.add(endLevelBox1);
       // EndLevelBox endLevelBox2 = new EndLevelBox(getMapTile(64, 28).getLocation());
       // enhancedMapTiles.add(endLevelBox2);

        //ammo boxes
        SingleAmmo singleAmmo = new SingleAmmo(getMapTile(3, 7).getLocation());
        enhancedMapTiles.add(singleAmmo);
        TwelveAmmo twelveAmmo = new TwelveAmmo(getMapTile(3, 7).getLocation());
        enhancedMapTiles.add(twelveAmmo);
       // CannonAmmo cannonAmmo = new CannonAmmo(getMapTile(63, 9).getLocation());
       // enhancedMapTiles.add(cannonAmmo);
        
        //>>>>DELETE THIS<<<<
        CannonAmmo cannonAmmo2 = new CannonAmmo(getMapTile(3, 7).getLocation());
        enhancedMapTiles.add(cannonAmmo2);

       // Coin coin1 = new Coin(getMapTile(18, 23).getLocation());
      //  enhancedMapTiles.add(coin1);
      
      // Coins
	Coin coin1 = new Coin(getMapTile(2, 5).getLocation());
	enhancedMapTiles.add(coin1);

	Coin coin2 = new Coin(getMapTile(15, 5).getLocation());
	enhancedMapTiles.add(coin2);
	
	Coin coin3 = new Coin(getMapTile(28, 5).getLocation());
	enhancedMapTiles.add(coin3);
	
	Coin coin4 = new Coin(getMapTile(41, 5).getLocation());
	enhancedMapTiles.add(coin4);
		
	Coin coin5 = new Coin(getMapTile(54, 5).getLocation());
	enhancedMapTiles.add(coin5);
	
	Coin coin6 = new Coin(getMapTile(18, 8).getLocation());
	enhancedMapTiles.add(coin6);

	Coin coin7 = new Coin(getMapTile(35, 10).getLocation());
	enhancedMapTiles.add(coin7);

	Coin coin8 = new Coin(getMapTile(30, 18).getLocation());
	enhancedMapTiles.add(coin8);

	Coin coin9 = new Coin(getMapTile(4, 20).getLocation());
	enhancedMapTiles.add(coin9);
	
	Coin coin10 = new Coin(getMapTile(10, 23).getLocation());
	enhancedMapTiles.add(coin10);
	
	Coin coin11 = new Coin(getMapTile(35, 23).getLocation());
	enhancedMapTiles.add(coin11);

	Coin coin12 = new Coin(getMapTile(55, 23).getLocation());
	enhancedMapTiles.add(coin12);
	
	Coin coin13 = new Coin(getMapTile(20, 24).getLocation());
	enhancedMapTiles.add(coin13);
	

        
        
        InvisWall invisWall = new InvisWall(getMapTile(0, 6).getLocation());
		enhancedMapTiles.add(invisWall);
		InvisWall invisWall2 = new InvisWall(getMapTile(0, 5).getLocation());
		enhancedMapTiles.add(invisWall2);
		InvisWall invisWall3 = new InvisWall(getMapTile(0, 4).getLocation());
		enhancedMapTiles.add(invisWall3);
		InvisWall invisWall4 = new InvisWall(getMapTile(0, 7).getLocation());
		enhancedMapTiles.add(invisWall4);
		
		EndLevelBox endLevelBox = new EndLevelBox(getMapTile(69, 22).getLocation());
        enhancedMapTiles.add(endLevelBox);
        EndLevelBox endLevelBox1 = new EndLevelBox(getMapTile(69, 25).getLocation());
        enhancedMapTiles.add(endLevelBox1);
        EndLevelBox endLevelBox2 = new EndLevelBox(getMapTile(69, 24).getLocation());
        enhancedMapTiles.add(endLevelBox2);
        EndLevelBox endLevelBox3 = new EndLevelBox(getMapTile(69, 23).getLocation());
        enhancedMapTiles.add(endLevelBox3);
        
        return enhancedMapTiles;
    }


    @Override
    public ArrayList<NPC> loadNPCs() {
        ArrayList<NPC> npcs = new ArrayList<>();

        //Walrus walrus = new Walrus(getMapTile(23, 14).getLocation().subtractY(13));
        //npcs.add(walrus);

        return npcs;
    }
}
