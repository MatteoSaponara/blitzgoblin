package Enemies;

import Builders.FrameBuilder;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import EnhancedMapTiles.SlotMachineDisplay;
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
    private static final int SLOT_MACHINE_FRAME_WIDTH = 134;
    private static final int SLOT_MACHINE_FRAME_HEIGHT = 150;
    private static final int SLOT_MACHINE_IDLE_FRAME_DELAY = 12;
    private static final float FLOATING_GAP = 16f;
    private static final int IDLE_FRAME_DELAY = 10;
    private static final int TRANSITION_DELAY = 8;
    private static final float LEFT_HAND_EXTRA_OFFSET = 12f;
    private static final float SLOT_MACHINE_BOUNDS_X = 100;
    private static final float SLOT_MACHINE_BOUNDS_Y = 104;
    private static final int SLOT_MACHINE_BOUNDS_WIDTH = 34;
    private static final int SLOT_MACHINE_BOUNDS_HEIGHT = 34;

    private int movementSpeed = 2;
    private Direction movementDirection;
    private int health = 100;
    private float aggroRadius = 210f;
    private float changeDirectionChance = 0.1f;
    private float attackChance = 0.05f;
    protected FinalBossState finalBossState;
    private int transitionTimer;
    private FinalBossHand[] hands = new FinalBossHand[2];
    private final SlotMachineDisplay spawnDisplay = SlotMachineDisplay.forEnemyPreviews();

    public FinalBoss(Point location) {
        super(location.x, location.y,
                new SpriteSheet(ImageLoader.load("Resources/slotboss.png"), FRAME_WIDTH, FRAME_HEIGHT), "IDLE");
        startPositionY += getDisplayHeight() - getSlotMachineDisplayHeight();
        movementDirection = Direction.LEFT;
        initialize();
    }

    @Override
    public void initialize() {
        super.initialize();
        finalBossState = FinalBossState.IDLE;
        currentAnimationName = "IDLE";
        movementSpeed = 2;
        movementDirection = Direction.LEFT;
        transitionTimer = 0;
        spawnDisplay.reset();
    }

    @Override
    public void update(Player player) {
        if (finalBossState == FinalBossState.DEAD) {
            return;
        }

        if (finalBossState == FinalBossState.IDLE) {
            if (inRange(player)) {
                startTransformation();
            }
            super.update(player);
            return;
        }

        if (finalBossState == FinalBossState.TRANSFORMING) {
            transitionTimer--;
            if (transitionTimer <= 0) {
                finalBossState = FinalBossState.MOVING;
                currentAnimationName = getMovementAnimationName();
                hands[0] = new FinalBossHand(new Point(getX(), getY()), ImageEffect.NONE);
                hands[1] = new FinalBossHand(new Point(getX(), getY()), ImageEffect.FLIP_HORIZONTAL);
                float handOverlap = 24f;
                float handY = getY() + (getHeight() - hands[0].getHeight()) / 2f;
                hands[0].setLocation(
                        getX() - hands[0].getWidth() + handOverlap - LEFT_HAND_EXTRA_OFFSET, handY);
                hands[1].setLocation(getX() + getWidth() - handOverlap, handY);
                getMap().addEnemy(hands[0]);
                getMap().addEnemy(hands[1]);
            }
            super.update(player);
            return;
        }

        SlotMachineDisplay.Outcome rolledOutcome = spawnDisplay.update();
        if (rolledOutcome != null) {
            spawnMinion(rolledOutcome);
        }
        if (finalBossState == FinalBossState.SPAWNING && !spawnDisplay.hasOutcomeDisplay()) {
            beginSpawnExit();
        }

        floatAbovePlayer(player);

        if (finalBossState == FinalBossState.SPAWN_ENTERING) {
            transitionTimer--;
            if (transitionTimer <= 0) {
                finalBossState = FinalBossState.SPAWNING;
                currentAnimationName = "SPAWN";
                spawnDisplay.startSpin();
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
        }

        if (finalBossState == FinalBossState.MOVING) {
            float moveAmountX = movementDirection == Direction.LEFT ? -movementSpeed : movementSpeed;
            moveXHandleCollision(moveAmountX);
            for (FinalBossHand hand : hands) {
                if (hand != null) {
                    hand.move(moveAmountX);
                }
            }
        }

        super.update(player);
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        HashMap<String, Frame[]> animations = new HashMap<>();
        animations.put("IDLE", createSlotMachineIdleFrames());
        animations.put("MOVE_LEFT", createFrames(spriteSheet, 0, 3, IDLE_FRAME_DELAY, ImageEffect.NONE));
        animations.put("MOVE_RIGHT", createFrames(spriteSheet, 0, 3, IDLE_FRAME_DELAY, ImageEffect.NONE));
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

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
        if (!spawnDisplay.hasOutcomeDisplay()) {
            return;
        }

        float cameraX = map == null ? 0 : map.getCamera().getX();
        float cameraY = map == null ? 0 : map.getCamera().getY();
        int screenX;
        int screenY;
        if (graphicsHandler.isPixelGridEnabled() && map != null) {
            screenX = GraphicsHandler.toPixelGrid(getX())
                    - GraphicsHandler.toPixelGrid(cameraX);
            screenY = GraphicsHandler.toPixelGrid(getY())
                    - GraphicsHandler.toPixelGrid(cameraY);
        } else {
            screenX = GraphicsHandler.toPixelGrid(Math.round(getX() - cameraX));
            screenY = GraphicsHandler.toPixelGrid(Math.round(getY() - cameraY));
        }
        spawnDisplay.draw(graphicsHandler, screenX, screenY);
    }

    public int getHealth() {
        return health;
    }

    public static int getDisplayHeight() {
        return Math.round(FRAME_HEIGHT * SPRITE_SCALE);
    }

    public void takeDamage(int damage) {
        if (damage > 0) {
            startTransformation();
        }
        health -= damage;
        if (health <= 0) {
            die();
        }
    }

    @Override
    public void PushObjectX(float xValue) {
    }

    @Override
    public void PushObjectY(float yValue) {
    }

    public void die() {
        System.out.println("Final Boss has been defeated!");
        for (FinalBossHand hand : hands) {
            if (hand != null) {
                hand.die();
            }
        }
        finalBossState = FinalBossState.DEAD;
        setCurrentAnimationName("DEAD");
    }

    private boolean inRange(Player player) {
        float pX = player.getX();
        float pY = player.getY();
        return Math.pow(pX - getX(), 2) + Math.pow(pY - getY(), 2) <= Math.pow(aggroRadius, 2);
    }

    private void startTransformation() {
        if (finalBossState != FinalBossState.IDLE) {
            return;
        }

        finalBossState = FinalBossState.TRANSFORMING;
        currentAnimationName = "TRANSFORM";
        transitionTimer = TRANSITION_DELAY;
        setY(getY() - (getDisplayHeight() - getSlotMachineDisplayHeight()));
    }

    private Frame[] createSlotMachineIdleFrames() {
        SpriteSheet spriteSheet = new SpriteSheet(
                ImageLoader.load("Resources/slotMachine.png"), SLOT_MACHINE_FRAME_WIDTH, SLOT_MACHINE_FRAME_HEIGHT);
        Frame[] frames = new Frame[3];
        for (int i = 0; i < frames.length; i++) {
            frames[i] = new FrameBuilder(
                    spriteSheet.getImage().getSubimage(
                            i * SLOT_MACHINE_FRAME_WIDTH, 0, SLOT_MACHINE_FRAME_WIDTH, SLOT_MACHINE_FRAME_HEIGHT),
                    SLOT_MACHINE_IDLE_FRAME_DELAY)
                    .withScale(SPRITE_SCALE)
                    .withBounds(SLOT_MACHINE_BOUNDS_X, SLOT_MACHINE_BOUNDS_Y,
                            SLOT_MACHINE_BOUNDS_WIDTH, SLOT_MACHINE_BOUNDS_HEIGHT)
                    .build();
        }
        return frames;
    }

    private static int getSlotMachineDisplayHeight() {
        return Math.round(SLOT_MACHINE_FRAME_HEIGHT * SPRITE_SCALE);
    }

    private void floatAbovePlayer(Player player) {
        float targetY = player.getY() - getHeight() - FLOATING_GAP;
        float distanceY = targetY - getY();
        if (Math.abs(distanceY) < 0.01f) {
            return;
        }

        float previousY = getY();
        float moveAmountY = Math.signum(distanceY) * Math.min(movementSpeed, Math.abs(distanceY));
        moveYHandleCollision(moveAmountY);
        float actualMoveAmountY = getY() - previousY;
        for (FinalBossHand hand : hands) {
            if (hand != null) {
                hand.moveY(actualMoveAmountY);
            }
        }
    }

    private void beginSpawnExit() {
        finalBossState = FinalBossState.SPAWN_EXITING;
        currentAnimationName = "SPAWN_TRANSITION";
        transitionTimer = TRANSITION_DELAY;
    }

    private void spawnMinion(SlotMachineDisplay.Outcome outcome) {
        Point spawnLocation = new Point(getX(), getY());
        switch (outcome) {
            case GOBLIN:
                getMap().addEnemy(new GoblinEnemy(spawnLocation, Direction.LEFT));
                break;
            case GARGOYLE:
                getMap().addEnemy(new GargoyleEnemy(spawnLocation, Direction.LEFT));
                break;
            case ARMORED:
                getMap().addEnemy(new ArmoredEnemy(spawnLocation, Direction.LEFT));
                break;
            case COIN_MIMIC:
                getMap().addEnemy(new CoinMimicEnemy(spawnLocation, Direction.LEFT));
                break;
            default:
                throw new IllegalStateException("Unsupported boss roll outcome: " + outcome);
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
