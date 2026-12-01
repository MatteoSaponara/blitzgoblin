package Enemies;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Interfaces.IDamagable;
import Level.Enemy;
import Level.Player;
import Utils.Direction;
import Utils.Point;
import java.awt.image.BufferedImage;
import java.util.HashMap;

public class FinalBoss extends Enemy implements IDamagable {
    private static final int FRAME_WIDTH = 141;
    private static final int FRAME_HEIGHT = 206;
    private static final float SPRITE_SCALE = 1.4f;
    private static final int IDLE_FRAME_DELAY = 10;
    private static final int TRANSITION_DELAY = 8;
    private static final int ROLLING_DURATION = 100;

    private int movementSpeed = 2;
    private Direction movementDirection;
    private int health = 100;
    private float aggroRadius = 210f;
    private float changeDirectionChance = 0.1f;
    private float attackChance = 0.05f;
    protected FinalBossState finalBossState;
    private int transitionTimer;
    private int spawnMinionTimer;
    // private FinalBossHand[] hands = new FinalBossHand[2];

    public FinalBoss(Point location) {
        super(location.x, location.y,
                new SpriteSheet(ImageLoader.load("slotboss.png"), FRAME_WIDTH, FRAME_HEIGHT), "IDLE_LEFT");
        movementDirection = Direction.LEFT;
        initialize();
    }

    @Override
    public void initialize() {
        super.initialize();
        finalBossState = FinalBossState.IDLE;
        movementSpeed = 2;
        movementDirection = Direction.LEFT;
        transitionTimer = 0;
        spawnMinionTimer = ROLLING_DURATION;
    }

    @Override
    public void update(Player player) {
        if (finalBossState == FinalBossState.DEAD) {
            return;
        }

        if (finalBossState == FinalBossState.IDLE) {
            if (inRange(player)) {
                finalBossState = FinalBossState.TRANSFORMING;
                currentAnimationName = "TRANSFORM";
                transitionTimer = TRANSITION_DELAY;
            }
            super.update(player);
            return;
        }

        if (finalBossState == FinalBossState.TRANSFORMING) {
            transitionTimer--;
            if (transitionTimer <= 0) {
                finalBossState = FinalBossState.MOVING;
                currentAnimationName = getMovementAnimationName();
                /*
                hands[0] = new FinalBossHand(new Point(getX() - 64, getY() - 32));
                hands[1] = new FinalBossHand(new Point(getX() + 64, getY() - 32));
                getMap().addEnemy(hands[0]);
                getMap().addEnemy(hands[1]);
                */
            }
            super.update(player);
            return;
        }

        if (finalBossState == FinalBossState.SPAWN_ENTERING) {
            transitionTimer--;
            if (transitionTimer <= 0) {
                finalBossState = FinalBossState.SPAWNING;
                currentAnimationName = "SPAWN";
            }
            super.update(player);
            return;
        }

        if (finalBossState == FinalBossState.SPAWN_EXITING) {
            transitionTimer--;
            if (transitionTimer <= 0) {
                finalBossState = FinalBossState.MOVING;
                currentAnimationName = getMovementAnimationName();
            }
            super.update(player);
            return;
        }

        float distanceX = (player.getX1() + player.getX2()) / 2f - (getX1() + getX2()) / 2f;
        Direction playerDirection = distanceX > 0 ? Direction.RIGHT : Direction.LEFT;
        float directionChance = changeDirectionChance;
        if (playerDirection != movementDirection) {
            directionChance += 0.2f;
        }
        if (Math.random() < directionChance) {
            movementDirection = playerDirection;
            if (finalBossState == FinalBossState.MOVING) {
                currentAnimationName = getMovementAnimationName();
            }
        }

        if (finalBossState == FinalBossState.MOVING && Math.random() < attackChance) {
            finalBossState = FinalBossState.SPAWN_ENTERING;
            currentAnimationName = "SPAWN_TRANSITION";
            transitionTimer = TRANSITION_DELAY;
            spawnMinionTimer = ROLLING_DURATION;
        }

        if (finalBossState == FinalBossState.MOVING) {
            float moveAmountX = movementDirection == Direction.LEFT ? -movementSpeed : movementSpeed;
            moveXHandleCollision(moveAmountX);
            /*
            for (FinalBossHand hand : hands) {
                if (hand != null) {
                    hand.move(moveAmountX);
                }
            }
            */
        } else if (finalBossState == FinalBossState.SPAWNING) {
            spawnMinionTimer--;
            if (spawnMinionTimer <= 0) {
                spawnMinions();
                finalBossState = FinalBossState.SPAWN_EXITING;
                currentAnimationName = "SPAWN_TRANSITION";
                transitionTimer = TRANSITION_DELAY;
            }
        }

        super.update(player);
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        HashMap<String, Frame[]> animations = new HashMap<>();
        animations.put("IDLE_LEFT", createFrames(spriteSheet, 0, 3, IDLE_FRAME_DELAY, ImageEffect.NONE));
        animations.put("MOVE_LEFT", createFrames(spriteSheet, 0, 3, IDLE_FRAME_DELAY, ImageEffect.NONE));
        animations.put("MOVE_RIGHT", createFrames(spriteSheet, 0, 3, IDLE_FRAME_DELAY, ImageEffect.FLIP_HORIZONTAL));
        animations.put("TRANSFORM", createFrames(spriteSheet, 3, 1, TRANSITION_DELAY, ImageEffect.NONE));
        animations.put("SPAWN_TRANSITION", createFrames(spriteSheet, 3, 1, TRANSITION_DELAY, ImageEffect.NONE));
        animations.put("SPAWN", createFrames(spriteSheet, 4, 3, IDLE_FRAME_DELAY, ImageEffect.NONE));
        animations.put("DEAD", createFrames(spriteSheet, 3, 1, 0, ImageEffect.NONE));
        return animations;
    }

    private Frame[] createFrames(SpriteSheet spriteSheet, int firstFrame, int frameCount,
                                 int delay, ImageEffect imageEffect) {
        Frame[] frames = new Frame[frameCount];
        for (int i = 0; i < frameCount; i++) {
            BufferedImage image = spriteSheet.getImage()
                    .getSubimage((firstFrame + i) * FRAME_WIDTH, 0, FRAME_WIDTH, FRAME_HEIGHT);
            frames[i] = new FrameBuilder(image, delay)
                    .withScale(SPRITE_SCALE)
                    .withImageEffect(imageEffect)
                    .build();
        }
        return frames;
    }

    public int getHealth() {
        return health;
    }

    public static int getDisplayHeight() {
        return Math.round(FRAME_HEIGHT * SPRITE_SCALE);
    }

    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            die();
        }
    }

    public void die() {
        System.out.println("Final Boss has been defeated!");
        /*
        for (FinalBossHand hand : hands) {
            if (hand != null) {
                hand.die();
            }
        }
        */
        finalBossState = FinalBossState.DEAD;
        setCurrentAnimationName("DEAD");
    }

    private boolean inRange(Player player) {
        float pX = player.getX();
        float pY = player.getY();
        return Math.pow(pX - getX(), 2) + Math.pow(pY - getY(), 2) <= Math.pow(aggroRadius, 2);
    }

    private void spawnMinions() {
        double spawnRoll = Math.random();
        if (spawnRoll < 0.33) {
            getMap().addEnemy(new GoblinEnemy(new Point(getX(), getY()), Direction.LEFT));
        } else if (spawnRoll < 0.66) {
            getMap().addEnemy(new GargoyleEnemy(new Point(getX(), getY()), Direction.LEFT));
        } else if (spawnRoll < 0.9) {
            getMap().addEnemy(new ArmoredEnemy(new Point(getX(), getY()), Direction.LEFT));
        } else {
            getMap().addEnemy(new CoinMimicEnemy(new Point(getX(), getY()), Direction.LEFT));
        }
    }

    private String getMovementAnimationName() {
        return movementDirection == Direction.LEFT ? "MOVE_LEFT" : "MOVE_RIGHT";
    }

    public enum FinalBossState {
        IDLE,
        TRANSFORMING,
        MOVING,
        SPAWN_ENTERING,
        SPAWNING,
        SPAWN_EXITING,
        DEAD
    }
}
