package Enemies;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Interfaces.IDamagable;
import Level.Enemy;
import Level.MapEntity;
import Level.MapEntityStatus;
import Level.Player;
import Utils.AirGroundState;
import Utils.Direction;
import Utils.Point;

import java.util.HashMap;

public class GhostWalrus extends Enemy implements IDamagable {
    private static final int FRAME_WIDTH = 50;
    private static final int FRAME_HEIGHT = 42;
    private static final int FRAME_DELAY = 24;
    private float flySpeed = 3.5f;
    private Direction startFacingDirection;
    private Direction facingDirection;
    private float aggroRadius = 315f; // 35 x 35 pixels is the size of a tile, so 280 pixels is about 8 tiles away from the player
    private boolean chasing = false;
    private int health = 30;

    public GhostWalrus(Point location, Direction facingDirection) {
        super(location.x, location.y,
                new SpriteSheet(ImageLoader.load("ghostWalrusNew.png"), FRAME_WIDTH, FRAME_HEIGHT),
                facingDirection == Direction.RIGHT ? "IDLE_RIGHT" : "IDLE_LEFT");
        this.startFacingDirection = facingDirection;
        this.initialize();
    }

    public GhostWalrus(Point location, int numLayer, int gameplayLayer, Direction facingDirection) {
        super(location.x, location.y, numLayer, gameplayLayer,
                new SpriteSheet(ImageLoader.load("ghostWalrusNew.png"), FRAME_WIDTH, FRAME_HEIGHT),
                facingDirection == Direction.RIGHT ? "IDLE_RIGHT" : "IDLE_LEFT");
        this.startFacingDirection = facingDirection;
        this.initialize();
    }

    @Override
    public void initialize() {
        super.initialize();
        facingDirection = startFacingDirection;
        currentAnimationName = getIdleAnimationName();
    }

    @Override
    public void update(Player player) {
        float moveAmountX = 0;
        float moveAmountY = 0;

        if (inRange(player)) {
            chasing = true;
            if (player.getX() > this.getX()) {
                facingDirection = Direction.RIGHT;
            }
            else if (player.getX() <= this.getX()) {
                facingDirection = Direction.LEFT;
            }
        }

        currentAnimationName = getIdleAnimationName();

        if (chasing) {
            if (facingDirection == Direction.RIGHT) {
                moveAmountX += flySpeed;
            } else if (facingDirection == Direction.LEFT) {
                moveAmountX -= flySpeed;
            }
            if (player.getY() > this.getY()) {
                moveAmountY += flySpeed;
            } else if (player.getY() < this.getY()) {
                moveAmountY -= flySpeed;
            }
        }

        //moveYHandleCollision(moveAmountY);
        //moveXHandleCollision(moveAmountX);
        moveX(moveAmountX);
        moveY(moveAmountY);

        super.update(player);
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("IDLE_RIGHT", new Frame[] {
                    new FrameBuilder(spriteSheet.getImage().getSubimage(0, 0, FRAME_WIDTH, FRAME_HEIGHT), FRAME_DELAY)
                            .withScale(1.4f)
                            .build(),
                    new FrameBuilder(spriteSheet.getImage().getSubimage(FRAME_WIDTH, 0, FRAME_WIDTH, FRAME_HEIGHT), FRAME_DELAY)
                            .withScale(1.4f)
                            .build()
            });
            put("IDLE_LEFT", new Frame[] {
                    new FrameBuilder(spriteSheet.getImage().getSubimage(0, 0, FRAME_WIDTH, FRAME_HEIGHT), FRAME_DELAY)
                            .withScale(1.4f)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
                    new FrameBuilder(spriteSheet.getImage().getSubimage(FRAME_WIDTH, 0, FRAME_WIDTH, FRAME_HEIGHT), FRAME_DELAY)
                            .withScale(1.4f)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build()
            });
        }};
    }

    private String getIdleAnimationName() {
        return facingDirection == Direction.RIGHT ? "IDLE_RIGHT" : "IDLE_LEFT";
    }

    public int getHealth() {
        return health;
    }
    
    public void takeDamage(int damage) {
        if (damage > 0) {
            startDamageFlash();
        }
        health -= damage;
        if (health < 1) {
            die();
        }
    }

    public void die() {
        playDeathSound();
        spawnDeathParticles();
        this.mapEntityStatus = MapEntityStatus.REMOVED;
        getMap().addEnemy(new DeathAnimEnemies(new Point(getX(), getY()), "DeathAnimationEnemies.png", 32, 32, 4, 8, 1.4f));
    }

    private boolean inRange(Player player) {
        float pX = player.getX();
        float pY = player.getY();
        if (Math.pow((pX - this.getX()),2) + Math.pow((pY - this.getY()),2) <= Math.pow(aggroRadius,2)) {
            return true;
        }
        return false;
    }
}
