package Enemies;
import Builders.FrameBuilder;
import Engine.AudioManager;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Level.MapEntity;
import Level.MapEntityStatus;
import Level.Player;
import Utils.Direction;
import Utils.Point;
import Level.Enemy;
import java.util.ArrayList;
import java.util.HashMap;
import EnhancedMapTiles.DoorBlock;

import Level.EnhancedMapTile;
import Interfaces.IDamagable;

public class Lever extends Enemy implements IDamagable{
    protected Point startLocation;
    protected float leverCooldown = 0.5f;
    protected float leverCooldownTimer = 0;

    //private int health;

    private ArrayList<EnhancedMapTile> enhancedMapTiles;
    public ArrayList<EnhancedMapTile> getEnhancedMapTiles() {return enhancedMapTiles;}

    public Lever(Point startLocation) {
        // sprite is a single row of 2 frames, each 31x33 with 1px of padding between them
        // the art faces left by default, so the right-facing animations flip it
        super(startLocation.x, startLocation.y, new SpriteSheet(ImageLoader.load("LeverWC6.png"), 35, 20), "DEFAULT");
        this.startLocation = startLocation;
        this.setIsUpdateOffScreen(true);
        this.initialize();
    }

    @Override
    public void initialize() {
        super.initialize();
        lastTime = System.nanoTime();
        currentTime = System.nanoTime();
        enhancedMapTiles = new ArrayList<EnhancedMapTile>();
    }
    long lastTime, currentTime;
    

    public void addDoorBlock(EnhancedMapTile tile) {
        if (tile instanceof DoorBlock) {
            enhancedMapTiles.add(tile);
        }
    }

    public int getHealth() {
        return 0;
    }
    private boolean isLeverOnCooldown() {
        return ((currentTime-lastTime)/1000000000.0) < leverCooldown;
    }
    public void takeDamage(int damage) {
        System.out.println("Lever has been hit");
        currentTime = System.nanoTime();
        if(isLeverOnCooldown())
            return;
        else lastTime = currentTime;
        
        if (this.currentAnimationName.equals("DEFAULT")) {
			this.currentAnimationName = "OPEN";
		} else {
			this.currentAnimationName = "DEFAULT";
		}
        AudioManager.getInstance().playSoundEffect("lever.wav");
        
        System.out.println("flipping door");
        for (EnhancedMapTile tile : enhancedMapTiles) {
            if (tile instanceof DoorBlock) {
                ((DoorBlock) tile).switchDoorState();
            }
        }
    }

    public void die() {
        //Fuck you
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("DEFAULT", new Frame[]{
                    new FrameBuilder(spriteSheet.getSprite(0, 0))
                            .withScale(1.5f)
                            .withBounds(5, 0, 20, 20)
                            .build()
            });
            
            put("OPEN", new Frame[]{
                    new FrameBuilder(spriteSheet.getSprite(0, 1))
                            .withScale(1.5f)
                            .withBounds(1, 1, 27, 27)
                            .build()
            });
        }};
    }
    
}
