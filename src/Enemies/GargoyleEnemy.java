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

public class GargoyleEnemy extends Enemy implements IDamagable {
    private static final float MAX_RECOIL_VELOCITY = 10f;
    private float flySpeed = 2f; //Speed of the Gargoyle when the player is in its aggro range
    private Direction startFacingDirection;
    private Direction facingDirection;
    private float aggroRadius = 315f; // 35 x 35 pixels is the size of a tile, so 280 pixels is about 8 tiles away from the player
    private boolean chasing = false;
    private int health = 100;

    public GargoyleEnemy(Point location, int numLayerIN, int gamePlayLayerIN, Direction facingDirection) {
        super(location.x, location.y, numLayerIN, gamePlayLayerIN, new SpriteSheet(ImageLoader.load("Walrus.png"), 24, 24), "FLY_LEFT");
        this.startFacingDirection = facingDirection;
        this.initialize();
    }
    public GargoyleEnemy(Point location, Direction facingDirection) {
        super(location.x, location.y, new SpriteSheet(ImageLoader.load("Walrus.png"), 24, 24), "FLY_LEFT");
        this.startFacingDirection = facingDirection;
        this.initialize();
    }
    @Override
    public void initialize() {
        super.initialize();
        facingDirection = startFacingDirection;
        if (facingDirection == Direction.RIGHT) {
            currentAnimationName = "FLY_RIGHT";
        } else if (facingDirection == Direction.LEFT) {
            currentAnimationName = "FLY_LEFT";
        }
    }

    @Override
    public void update(Player player) {
        float moveAmountX = 0;
        float moveAmountY = 0;

        if (inRange(player)) {
            chasing = true;
            if (player.getX() > this.getX()) {
                facingDirection = Direction.RIGHT;
                currentAnimationName = "FLY_RIGHT";
            }
            else if (player.getX() <= this.getX()) {
                facingDirection = Direction.LEFT;
                currentAnimationName = "FLY_LEFT";
            }
        }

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

        moveYHandleCollision(moveAmountY);
        moveXHandleCollision(moveAmountX);

        super.update(player);
    }

    @Override
    public void PushObjectX(float xValue) {
        currentVelocity[0] = Math.max(-MAX_RECOIL_VELOCITY,
                Math.min(MAX_RECOIL_VELOCITY, currentVelocity[0] + xValue));
    }

    @Override
    public void PushObjectY(float yValue) {
        currentVelocity[1] = Math.max(-MAX_RECOIL_VELOCITY,
                Math.min(MAX_RECOIL_VELOCITY, currentVelocity[1] + yValue));
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("FLY_RIGHT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(0, 0))
                           .withScale(3)
                           .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                           .build()
            });

            put("FLY_LEFT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(0, 0))
                           .withScale(3)
                           .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                           .build()
            });
        }};
    }

    public int getHealth() {
        return health;
    }
    
    public void takeDamage(int damage) {
        if (damage > 0) {
            startDamageFlash();
            playHurtSound();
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
