package Enemies;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import Engine.GamePanel;
import GameObject.Frame;
import GameObject.SpriteSheet;
import Interfaces.IDamagable;
import Level.Enemy;
import Level.Map;
import Level.MapEntityStatus;
import Level.MapTile;
import Level.Player;
import Level.TileType;
import Tilesets.DungeonTileset;
import Tilesets.HellTileset;
import Utils.Direction;
import Utils.Point;
import Engine.AudioManager;

import java.awt.image.BufferedImage;
import java.util.HashMap;

public class BlockMimicEnemy extends Enemy implements IDamagable {
    private static final float SPRITE_SCALE = 1.4f;
    private static final int FRAME_WIDTH = 43;
    private static final int FRAME_HEIGHT = 43;
    private static final int IDLE_ART_INSET = 4;
    private static final int[] MIMIC_BOUNDS = {8, 8, 18, 18};
    private static final String COMMON_TEXTURE = "MimicBlockTest14.png";
    private float flySpeed = 6.66f;
    private float aggroRadius = 250;
    private int health = 1;
    protected int transformTimer;
    protected BlockMimicState blockMimicState;
    private String textureFileName = COMMON_TEXTURE;
    
    public BlockMimicEnemy(Point location, int numLayerIN, int gamePlayLayerIN, Direction facingDirection) {
        super(location.x, location.y, numLayerIN, gamePlayLayerIN, new SpriteSheet(ImageLoader.load("MimicBlockTest14.png"), 59, 59), "IDLE");
        this.initialize();
    }
    public BlockMimicEnemy(Point location, Direction facingDirection) {
        super(location.x, location.y, new SpriteSheet(ImageLoader.load(COMMON_TEXTURE), FRAME_WIDTH, FRAME_HEIGHT), "IDLE");
        this.initialize();
    }

    @Override
    public void setMap(Map map) {
        super.setMap(map);
        if (map == null) {
            return;
        }

        String mapTextureFileName = COMMON_TEXTURE;
        if (map.getTileset() instanceof HellTileset) {
            mapTextureFileName = "mimicBlockHell.png";
        } else if (map.getTileset() instanceof DungeonTileset) {
            mapTextureFileName = "mimicBlockDungeon.png";
        }

        if (textureFileName.equals(mapTextureFileName)) {
            return;
        }

        textureFileName = mapTextureFileName;
        animations = loadAnimations(new SpriteSheet(ImageLoader.load(textureFileName), FRAME_WIDTH, FRAME_HEIGHT));
        currentAnimationName = "IDLE";
        previousAnimationName = "";
        currentFrameIndex = 0;
        updateCurrentFrame();

        transformTimer = 0;
        for (Frame frame : animations.get("TRANSFORM")) {
            transformTimer += frame.getDelay();
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        blockMimicState = BlockMimicState.IDLE;
        currentAnimationName = "IDLE";
        transformTimer = 0;
        for (Frame frame : animations.get("TRANSFORM")) {
            transformTimer += frame.getDelay();
        }
    }

    @Override
    public void update(Player player) {
        float moveAmountX = 0;
        float moveAmountY = 0;

        if (transformTimer == 0 && blockMimicState == BlockMimicState.TRANSFORM) {
            blockMimicState = BlockMimicState.CHASE;
            currentAnimationName = "CHASE";
        }

        if (inRange(player) && blockMimicState == BlockMimicState.IDLE) {
            blockMimicState = BlockMimicState.TRANSFORM;
            currentAnimationName = "TRANSFORM";
        }

        if (blockMimicState == BlockMimicState.TRANSFORM) {
            transformTimer--;
        }

        if (blockMimicState == BlockMimicState.CHASE) {
            float distanceX = (player.getX1() + player.getX2()) / 2f - (getX1() + getX2()) / 2f;
            float distanceY = (player.getY1() + player.getY2()) / 2f - (getY1() + getY2()) / 2f;
            moveAmountX = Math.signum(distanceX) * Math.min(flySpeed, Math.abs(distanceX));
            moveAmountY = Math.signum(distanceY) * Math.min(flySpeed, Math.abs(distanceY));
        }

        boolean escapingSolid = blockMimicState != BlockMimicState.IDLE && escapeSolidTiles(player);
        if (!escapingSolid) {
            if (moveAmountY != 0) {
                moveYHandleCollision(moveAmountY);
            }
            if (moveAmountX != 0) {
                moveXHandleCollision(moveAmountX);
            }
        }

        super.update(player);
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        BufferedImage idleImage = spriteSheet.getImage()
                .getSubimage(
                        IDLE_ART_INSET,
                        IDLE_ART_INSET,
                        FRAME_WIDTH - 2 * IDLE_ART_INSET,
                        FRAME_HEIGHT - 2 * IDLE_ART_INSET);

        Frame[] idle = new Frame[] {
            new FrameBuilder(idleImage)
                    .withScale(SPRITE_SCALE)
                    .withBounds(MIMIC_BOUNDS[0], MIMIC_BOUNDS[1], MIMIC_BOUNDS[2], MIMIC_BOUNDS[3])
                    .build()
        };

        Frame[] transform = new Frame[4];
        for (int i = 0; i < 4; i++) {
            BufferedImage frameImage = spriteSheet.getImage()
                    .getSubimage((i + 1) * FRAME_WIDTH, 0, FRAME_WIDTH, FRAME_HEIGHT);
            transform[i] = new FrameBuilder(frameImage, 8)
                    .withScale(SPRITE_SCALE)
                    .withBounds(MIMIC_BOUNDS[0], MIMIC_BOUNDS[1], MIMIC_BOUNDS[2], MIMIC_BOUNDS[3])
                    .build();
        }

        BufferedImage chaseImage = spriteSheet.getImage()
                .getSubimage(5 * FRAME_WIDTH, 0, FRAME_WIDTH, FRAME_HEIGHT);

        Frame[] chase = new Frame[] {
            new FrameBuilder(chaseImage, 10)
                    .withScale(SPRITE_SCALE)
                    .withBounds(MIMIC_BOUNDS[0], MIMIC_BOUNDS[1], MIMIC_BOUNDS[2], MIMIC_BOUNDS[3])
                    .build()
        };

        return new HashMap<String, Frame[]>() {{
            put("IDLE", idle);
            put("TRANSFORM", transform);
            put("CHASE", chase);
        }};
    }

    public int getHealth() { return health; }

    public void takeDamage(int damage) {
        if (damage > 0) {
            startDamageFlash();
            playHurtSound();
        }
        health -= damage;
        if (health < 1) die();
    }

    public void die() {
        playDeathSound();
        spawnDeathParticles();
        this.mapEntityStatus = MapEntityStatus.REMOVED;
        getMap().addEnemy(new DeathAnimEnemies(new Point(getX(), getY()), "DeathAnimationEnemies.png", 32, 32, 4, 8, 1.4f));
    }

    private boolean escapeSolidTiles(Player player) {
        float playerCenterY = (player.getY1() + player.getY2()) / 2f;
        float mimicCenterY = (getY1() + getY2()) / 2f;
        int preferredDirection = playerCenterY >= mimicCenterY ? 1 : -1;
        int escapeDirection = getSolidTileEscapeDirection(preferredDirection);
        if (escapeDirection == 0) {
            return false;
        }

        for (int i = 0; i < 2 && getSolidTileEscapeDirection(preferredDirection) != 0; i++) {
            moveY(escapeDirection);
        }
        return true;
    }

    private int getSolidTileEscapeDirection(int preferredDirection) {
        if (map == null) {
            return 0;
        }

        GameObject.Rectangle box = getBounds();
        int tileWidth = map.getTileset().getScaledSpriteWidth();
        int tileHeight = map.getTileset().getScaledSpriteHeight();
        Point first = map.getTileIndexByPosition(box.getX1(), box.getY1());
        int columns = (int) Math.ceil(box.getWidth() / (float) tileWidth) + 1;
        int rows = (int) Math.ceil(box.getHeight() / (float) tileHeight) + 1;
        float distanceUp = 0;
        float distanceDown = 0;
        boolean overlapsSolidTile = false;
        for (int row = 0; row <= rows; row++) {
            for (int column = 0; column <= columns; column++) {
                MapTile tile = map.getMapTile(Math.round(first.x) + column, Math.round(first.y) + row);
                if (tile != null && tile.getTileType() == TileType.NOT_PASSABLE && box.intersects(tile)) {
                    GameObject.Rectangle tileBounds = tile.getBounds();
                    distanceUp = Math.max(distanceUp, box.getY2() - tileBounds.getY1() + 1);
                    distanceDown = Math.max(distanceDown, tileBounds.getY2() - box.getY1() + 1);
                    overlapsSolidTile = true;
                }
            }
        }
        if (!overlapsSolidTile) {
            return 0;
        }
        if (Math.abs(distanceUp - distanceDown) <= tileHeight) {
            return preferredDirection;
        }
        return distanceUp < distanceDown ? -1 : 1;
    }

    private boolean inRange(Player player) {
        float pX = player.getX1();
        float pY = player.getY1();
        return Math.pow((pX - this.getX()), 2) + Math.pow((pY - this.getY()), 2) <= Math.pow(aggroRadius, 2);
    }

    public void setAggroRadius(float inputValue) {aggroRadius = inputValue;}
    
    @Override
    public void touchedPlayer(Player player) {
		AudioManager.getInstance().playSoundEffect("wega-jumpscare.wav");
		String jumpscareFileName = "MimicBlockJumpScare.png";
		if (map.getTileset() instanceof DungeonTileset) {
			jumpscareFileName = "MimicBlockJumpScare2.png";
		} else if (map.getTileset() instanceof HellTileset) {
			jumpscareFileName = "MimicBlockJumpScare3.png";
		}

		GamePanel.triggerBlockMimicJumpscare(jumpscareFileName);

        player.killPlayer();
        this.mapEntityStatus = MapEntityStatus.REMOVED;
    }
    
    public enum BlockMimicState { IDLE, TRANSFORM, CHASE }
}
