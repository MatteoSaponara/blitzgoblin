package Enemies;

import Builders.FrameBuilder;
import Engine.AudioManager;
import Engine.Config;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import EnhancedMapTiles.SlotMachineDisplay;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.IntersectableRectangle;
import GameObject.Rectangle;
import GameObject.SpriteSheet;
import Interfaces.IDamagable;
import Level.Enemy;
import Level.MapEntityStatus;
import Level.Player;
import Utils.Direction;
import Utils.Point;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;

public class FinalBoss extends Enemy implements IDamagable {
    public static final int MAX_HEALTH = 1200;
    private static final int EXPLOSION_COLUMNS = 6;
    private static final int EXPLOSION_FRAME_WIDTH = 72;
    private static final int EXPLOSION_FRAME_HEIGHT = 106;
    private static final int EXPLOSION_FRAME_COUNT = 18;
    private static final int EXPLOSION_FRAME_DELAY = 3;
    private static final int EXPLOSION_SPAWN_INTERVAL = 10;
    private static final int FRAME_WIDTH = 141;
    private static final int FRAME_HEIGHT = 206;
    private static final float SPRITE_SCALE = 1.4f;
    private static final int SLOT_MACHINE_FRAME_WIDTH = 134;
    private static final int SLOT_MACHINE_FRAME_HEIGHT = 150;
    private static final int SLOT_MACHINE_IDLE_FRAME_DELAY = 12;
    private static final float WALKING_BOSS_SCREEN_HEIGHT = 0.05f;
    private static final float WALKING_BOSS_RISE_SPEED = 4f;
    private static final float SPAWNING_BOSS_FALL_SPEED = 8f;
    private static final int IDLE_FRAME_DELAY = 10;
    private static final int TRANSITION_DELAY = 8;
    private static final int HAND_SLIDE_DURATION = 30;
    private static final int WALKING_PHASE_DURATION = Config.TARGET_FPS * 4;
    private static final int SPAWN_ROLL_COUNT = 3;
    private static final float MINION_SPAWN_HEIGHT_ABOVE_FLOOR = 100f;
    private static final float HAND_OVERLAP = 24f;
    private static final float LEFT_HAND_EXTRA_OFFSET = 24f;
    private static final float SLOT_MACHINE_BOUNDS_X = 100;
    private static final float SLOT_MACHINE_BOUNDS_Y = 104;
    private static final int SLOT_MACHINE_BOUNDS_WIDTH = 34;
    private static final int SLOT_MACHINE_BOUNDS_HEIGHT = 34;
    private static final float BOSS_EYEBALL_BOUNDS_X = 107;
    private static final float BOSS_EYEBALL_BOUNDS_Y = 159;
    private static final int BOSS_EYEBALL_BOUNDS_WIDTH = 34;
    private static final int BOSS_EYEBALL_BOUNDS_HEIGHT = 34;

    private int movementSpeed = 2;
    private Direction movementDirection;
    private int health = MAX_HEALTH;
    private float aggroRadius = 210f;
    protected FinalBossState finalBossState;
    private final float floorY;
    private int transitionTimer;
    private int handSlideTimer;
    private int walkingHandTransitionTimer;
    private int walkingPhaseTimer;
    private int spawnRollsRemaining;
    private int deathShakeFrame;
    private int deathExplosionSpawnTimer;
    private boolean pendingHandDamageFlash;
    private final BufferedImage[] deathExplosionFrames;
    private final ArrayList<DeathExplosion> deathExplosions = new ArrayList<>();
    private final ArrayList<Enemy> spawnedMinions = new ArrayList<>();
    private final HashSet<SlotMachineDisplay.Outcome> spawnOutcomesThisPhase = new HashSet<>();
    private FinalBossHand[] hands = new FinalBossHand[2];
    private final float[] handTransitionStartX = new float[2];
    private final float[] handTransitionStartY = new float[2];
    private final SlotMachineDisplay spawnDisplay = SlotMachineDisplay.forEnemyPreviews();
    private Player currentPlayer;

    public FinalBoss(Point location) {
        super(location.x, location.y,
                new SpriteSheet(ImageLoader.load("slotboss.png"), FRAME_WIDTH, FRAME_HEIGHT), "IDLE");
        floorY = location.y + getDisplayHeight();
        startPositionY += getDisplayHeight() - getSlotMachineDisplayHeight();
        movementDirection = Direction.LEFT;
        deathExplosionFrames = loadDeathExplosionFrames();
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
        handSlideTimer = 0;
        walkingHandTransitionTimer = 0;
        walkingPhaseTimer = 0;
        spawnRollsRemaining = 0;
        deathShakeFrame = 0;
        deathExplosionSpawnTimer = 0;
        pendingHandDamageFlash = false;
        deathExplosions.clear();
        spawnedMinions.clear();
        spawnOutcomesThisPhase.clear();
        currentPlayer = null;
        spawnDisplay.reset();
    }

    @Override
    public void update(Player player) {
        currentPlayer = player;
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
                finalBossState = FinalBossState.HANDS_SLIDING;
                AudioManager.getInstance().playMusic("bossTheme.wav");
                currentAnimationName = getMovementAnimationName();
                hands[0] = new FinalBossHand(new Point(getX(), getY()), ImageEffect.NONE);
                hands[1] = new FinalBossHand(new Point(getX(), getY()), ImageEffect.FLIP_HORIZONTAL);
                hands[0].startWalking(Direction.LEFT);
                hands[1].startWalking(Direction.RIGHT);
                float centerX = getX() + (getWidth() - hands[0].getWidth()) / 2f;
                float centerY = getY() + (getHeight() - hands[0].getHeight()) / 2f;
                hands[0].setLocation(centerX, centerY);
                hands[1].setLocation(centerX, centerY);
                if (pendingHandDamageFlash) {
                    hands[0].flashOnBossDamage();
                    hands[1].flashOnBossDamage();
                    pendingHandDamageFlash = false;
                }
                handSlideTimer = HAND_SLIDE_DURATION;
                getMap().addEnemy(hands[0]);
                getMap().addEnemy(hands[1]);
            }
            super.update(player);
            return;
        }

        if (finalBossState == FinalBossState.HANDS_SLIDING) {
            moveBossToWalkingHeight();
            updateHandSlide();
            if (finalBossState == FinalBossState.MOVING) {
                walkingPhaseTimer = WALKING_PHASE_DURATION;
                beginWalkingHandTransition();
            }
            super.update(player);
            return;
        }

        if (finalBossState == FinalBossState.SPAWN_ENTERING) {
            moveBossToFloor();
            transitionTimer--;
            updateHandsToSides(1f - transitionTimer / (float) HAND_SLIDE_DURATION);
            if (transitionTimer <= 0) {
                finalBossState = FinalBossState.SPAWNING;
                currentAnimationName = "SPAWN";
                startNextSpawnRoll();
            }
            super.update(player);
            return;
        }

        if (finalBossState == FinalBossState.SPAWNING) {
            moveBossToFloor();
            positionHandsBesideBoss(1f);
            SlotMachineDisplay.Outcome rolledOutcome = spawnDisplay.update();
            if (rolledOutcome != null) {
                spawnOutcomesThisPhase.add(rolledOutcome);
                spawnMinion(rolledOutcome, player);
            }
            if (!spawnDisplay.hasOutcomeDisplay()) {
                if (spawnRollsRemaining > 0) {
                    startNextSpawnRoll();
                } else {
                    beginSpawnExit();
                }
            }
            super.update(player);
            return;
        }

        if (finalBossState == FinalBossState.SPAWN_EXITING) {
            moveBossToWalkingHeight();
            transitionTimer--;
            updateWalkingHands(1f - transitionTimer / (float) HAND_SLIDE_DURATION);
            if (transitionTimer <= 0) {
                finalBossState = FinalBossState.MOVING;
                currentAnimationName = getMovementAnimationName();
                walkingPhaseTimer = WALKING_PHASE_DURATION;
            }
            super.update(player);
            return;
        }

        moveBossToWalkingHeight();
        if (--walkingPhaseTimer <= 0) {
            beginSpawnEntry();
            super.update(player);
            return;
        }

        float moveAmountX = movementDirection == Direction.LEFT ? -movementSpeed : movementSpeed;
        float actualMoveAmountX = moveBossHorizontally(moveAmountX);
        if (Math.abs(actualMoveAmountX - moveAmountX) > 0.01f) {
            movementDirection = movementDirection == Direction.LEFT ? Direction.RIGHT : Direction.LEFT;
            currentAnimationName = getMovementAnimationName();
        }
        if (walkingHandTransitionTimer > 0) {
            walkingHandTransitionTimer--;
            updateWalkingHands(
                    1f - walkingHandTransitionTimer / (float) HAND_SLIDE_DURATION);
        } else {
            updateWalkingHands();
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
        if (finalBossState == FinalBossState.DEAD) {
            drawShakingBoss(graphicsHandler);
        } else {
            super.draw(graphicsHandler);
        }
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

    private void drawShakingBoss(GraphicsHandler graphicsHandler) {
        float originalX = getX();
        float originalY = getY();
        int shakePhase = deathShakeFrame++ % 4;
        float offsetX = shakePhase % 2 == 0 ? -4f : 4f;
        float offsetY = shakePhase < 2 ? -2f : 2f;
        setLocation(originalX + offsetX, originalY + offsetY);
        try {
            super.draw(graphicsHandler);
            drawDeathExplosions(graphicsHandler);
        } finally {
            setLocation(originalX, originalY);
        }
    }

    private BufferedImage[] loadDeathExplosionFrames() {
        BufferedImage sheet = ImageLoader.load("explosion.png", Color.BLACK);
        BufferedImage[] frames = new BufferedImage[EXPLOSION_FRAME_COUNT];
        for (int frame = 0; frame < frames.length; frame++) {
            int column = frame % EXPLOSION_COLUMNS;
            int row = frame / EXPLOSION_COLUMNS;
            frames[frame] = sheet.getSubimage(
                    column * EXPLOSION_FRAME_WIDTH,
                    row * EXPLOSION_FRAME_HEIGHT,
                    EXPLOSION_FRAME_WIDTH,
                    EXPLOSION_FRAME_HEIGHT);
        }
        return frames;
    }

    private void drawDeathExplosions(GraphicsHandler graphicsHandler) {
        if (deathExplosionSpawnTimer++ % EXPLOSION_SPAWN_INTERVAL == 0) {
            spawnDeathExplosion();
        }

        int cameraPixelX = map == null ? 0 : GraphicsHandler.toPixelGrid(map.getCamera().getX());
        int cameraPixelY = map == null ? 0 : GraphicsHandler.toPixelGrid(map.getCamera().getY());
        for (int i = deathExplosions.size() - 1; i >= 0; i--) {
            DeathExplosion explosion = deathExplosions.get(i);
            int frame = explosion.age / EXPLOSION_FRAME_DELAY;
            if (frame >= deathExplosionFrames.length) {
                deathExplosions.remove(i);
                continue;
            }

            int x = GraphicsHandler.toPixelGrid(explosion.x) - cameraPixelX;
            int y = GraphicsHandler.toPixelGrid(explosion.y) - cameraPixelY;
            graphicsHandler.drawPixelImage(
                    deathExplosionFrames[frame], x, y,
                    x + EXPLOSION_FRAME_WIDTH, y + EXPLOSION_FRAME_HEIGHT, ImageEffect.NONE);
            explosion.age++;
        }
    }

    private void spawnDeathExplosion() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        float maxX = Math.max(0, getWidth() - EXPLOSION_FRAME_WIDTH * Config.PIXEL_SCALE);
        float maxY = Math.max(0, getHeight() - EXPLOSION_FRAME_HEIGHT * Config.PIXEL_SCALE);
        float x = getX() + random.nextFloat() * maxX;
        float y = getY() + random.nextFloat() * maxY;
        deathExplosions.add(new DeathExplosion(x, y));
        AudioManager.getInstance().playSoundEffect("explosion.wav");
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return MAX_HEALTH;
    }

    public boolean isDamageTargetHitBy(IntersectableRectangle attack) {
        boolean transformed = finalBossState != FinalBossState.IDLE;
        float targetX = transformed ? BOSS_EYEBALL_BOUNDS_X : SLOT_MACHINE_BOUNDS_X;
        float targetY = transformed ? BOSS_EYEBALL_BOUNDS_Y : SLOT_MACHINE_BOUNDS_Y;
        int targetWidth = transformed ? BOSS_EYEBALL_BOUNDS_WIDTH : SLOT_MACHINE_BOUNDS_WIDTH;
        int targetHeight = transformed ? BOSS_EYEBALL_BOUNDS_HEIGHT : SLOT_MACHINE_BOUNDS_HEIGHT;
        Rectangle targetBounds = new Rectangle(
                getX() + targetX * SPRITE_SCALE,
                getY() + targetY * SPRITE_SCALE,
                targetWidth,
                targetHeight,
                SPRITE_SCALE);
        return targetBounds.intersects(attack);
    }

    public boolean hasTransformed() {
        return finalBossState != FinalBossState.IDLE;
    }

    public static int getDisplayHeight() {
        return Math.round(FRAME_HEIGHT * SPRITE_SCALE);
    }

    public void takeDamage(int damage) {
        if (damage > 0) {
            AudioManager.getInstance().playSoundEffect("target.wav");
            playHurtSound();
            startDamageFlash();
            if (hands[0] == null) {
                pendingHandDamageFlash = true;
            } else {
                hands[0].flashOnBossDamage();
                hands[1].flashOnBossDamage();
            }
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
        if (finalBossState == FinalBossState.DEAD) {
            return;
        }
        AudioManager.getInstance().stopMusic();
        System.out.println("Final Boss has been defeated!");
        if (currentPlayer != null) {
            currentPlayer.setInvincible(true);
        }
        for (Enemy minion : spawnedMinions) {
            minion.setMapEntityStatus(MapEntityStatus.REMOVED);
        }
        for (FinalBossHand hand : hands) {
            if (hand != null) {
                hand.die();
            }
        }
        finalBossState = FinalBossState.DEAD;
        deathExplosionSpawnTimer = 0;
        deathExplosions.clear();
        setCurrentAnimationName("DEAD");
    }

    public void removeSpawnedMinions() {
        if (map != null) {
            map.getEnemies().removeAll(spawnedMinions);
            map.getActiveEnemies().removeAll(spawnedMinions);
        }
        spawnedMinions.clear();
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

        AudioManager.getInstance().stopMusic();
        finalBossState = FinalBossState.TRANSFORMING;
        currentAnimationName = "TRANSFORM";
        transitionTimer = TRANSITION_DELAY;
        setY(getY() - (getDisplayHeight() - getSlotMachineDisplayHeight()));
    }

    private Frame[] createSlotMachineIdleFrames() {
        SpriteSheet spriteSheet = new SpriteSheet(
                ImageLoader.load("slotMachine.png"), SLOT_MACHINE_FRAME_WIDTH, SLOT_MACHINE_FRAME_HEIGHT);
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

    private void moveBossToFloor() {
        moveBossTowardsY(floorY - getHeight(), SPAWNING_BOSS_FALL_SPEED);
    }

    private float moveBossHorizontally(float moveAmountX) {
        float boundedX = clampXToMap(getX() + moveAmountX, getWidth());
        float actualMoveAmountX = moveXHandleCollision(boundedX - getX());
        setX(clampXToMap(getX(), getWidth()));
        return actualMoveAmountX;
    }

    private float clampXToMap(float x, float width) {
        float maxX = Math.max(0, map.getEndBoundX() - width);
        return Math.max(0, Math.min(x, maxX));
    }

    private void moveBossToWalkingHeight() {
        float targetY = map.getCamera().getY()
                + Config.GAME_WINDOW_HEIGHT * WALKING_BOSS_SCREEN_HEIGHT;
        moveBossTowardsY(targetY, WALKING_BOSS_RISE_SPEED);
    }

    private void moveBossTowardsY(float targetY, float speed) {
        float distanceY = targetY - getY();
        if (Math.abs(distanceY) < 0.01f) {
            return;
        }
        float moveAmountY = Math.signum(distanceY) * Math.min(speed, Math.abs(distanceY));
        setY(getY() + moveAmountY);
    }

    private void beginSpawnEntry() {
        finalBossState = FinalBossState.SPAWN_ENTERING;
        currentAnimationName = "SPAWN_TRANSITION";
        transitionTimer = HAND_SLIDE_DURATION;
        captureHandTransitionStart();
        spawnRollsRemaining = SPAWN_ROLL_COUNT;
        spawnOutcomesThisPhase.clear();
        spawnDisplay.reset();
    }

    private void startNextSpawnRoll() {
        if (spawnRollsRemaining <= 0) {
            throw new IllegalStateException("No boss spawn rolls remain");
        }
        spawnDisplay.startSpinExcluding(spawnOutcomesThisPhase);
        spawnRollsRemaining--;
    }

    private void beginSpawnExit() {
        finalBossState = FinalBossState.SPAWN_EXITING;
        currentAnimationName = "SPAWN_TRANSITION";
        transitionTimer = HAND_SLIDE_DURATION;
        captureHandTransitionStart();
        prepareHandsForWalkingTransition();
    }

    private void updateHandSlide() {
        handSlideTimer--;
        float progress = 1f - Math.max(0, handSlideTimer) / (float) HAND_SLIDE_DURATION;
        float easedProgress = progress * progress * (3f - 2f * progress);
        positionHandsBesideBoss(easedProgress);
        if (handSlideTimer <= 0) {
            finalBossState = FinalBossState.MOVING;
        }
    }

    private void positionHandsBesideBoss(float progress) {
        if (hands[0] == null || hands[1] == null) {
            return;
        }
        float centerX = getX() + (getWidth() - hands[0].getWidth()) / 2f;
        float centerY = getY() + (getHeight() - hands[0].getHeight()) / 2f;
        float leftTargetX = getX() - hands[0].getWidth() + HAND_OVERLAP - LEFT_HAND_EXTRA_OFFSET;
        float rightTargetX = getX() + getWidth() - HAND_OVERLAP;

        hands[0].setLocation(
                clampXToMap(centerX + (leftTargetX - centerX) * progress, hands[0].getWidth()),
                centerY);
        hands[1].setLocation(
                clampXToMap(centerX + (rightTargetX - centerX) * progress, hands[1].getWidth()),
                centerY);
    }

    private void updateHandsToSides(float progress) {
        if (hands[0] == null || hands[1] == null) {
            return;
        }
        float easedProgress = easeTransition(progress);
        float centerY = getY() + (getHeight() - hands[0].getHeight()) / 2f;
        float leftTargetX = clampXToMap(
                getX() - hands[0].getWidth() + HAND_OVERLAP - LEFT_HAND_EXTRA_OFFSET,
                hands[0].getWidth());
        float rightTargetX = clampXToMap(
                getX() + getWidth() - HAND_OVERLAP, hands[1].getWidth());
        hands[0].setLocation(
                handTransitionStartX[0]
                        + (leftTargetX - handTransitionStartX[0]) * easedProgress,
                handTransitionStartY[0]
                        + (centerY - handTransitionStartY[0]) * easedProgress);
        hands[1].setLocation(
                handTransitionStartX[1]
                        + (rightTargetX - handTransitionStartX[1]) * easedProgress,
                handTransitionStartY[1]
                        + (centerY - handTransitionStartY[1]) * easedProgress);
    }

    private void updateWalkingHands() {
        updateWalkingHands(1f);
    }

    private void updateWalkingHands(float progress) {
        if (hands[0] == null || hands[1] == null) {
            return;
        }
        float easedProgress = easeTransition(progress);
        for (int i = 0; i < hands.length; i++) {
            FinalBossHand hand = hands[i];
            hand.walk(floorY);
            float walkingX = hand.getX();
            float walkingY = hand.getY();
            hand.setLocation(
                    handTransitionStartX[i]
                            + (walkingX - handTransitionStartX[i]) * easedProgress,
                    handTransitionStartY[i]
                            + (walkingY - handTransitionStartY[i]) * easedProgress);
        }
    }

    private void beginWalkingHandTransition() {
        captureHandTransitionStart();
        prepareHandsForWalkingTransition();
        walkingHandTransitionTimer = HAND_SLIDE_DURATION;
    }

    private void prepareHandsForWalkingTransition() {
        for (FinalBossHand hand : hands) {
            if (hand != null) {
                hand.beginWalkingFromCurrentPosition();
            }
        }
    }

    private void captureHandTransitionStart() {
        for (int i = 0; i < hands.length; i++) {
            if (hands[i] != null) {
                handTransitionStartX[i] = hands[i].getX();
                handTransitionStartY[i] = hands[i].getY();
            }
        }
    }

    private float easeTransition(float progress) {
        float clampedProgress = Math.max(0f, Math.min(1f, progress));
        return clampedProgress * clampedProgress * (3f - 2f * clampedProgress);
    }

    private void spawnMinion(SlotMachineDisplay.Outcome outcome, Player player) {
        Point spawnLocation = new Point(getX(), floorY - MINION_SPAWN_HEIGHT_ABOVE_FLOOR);
        float playerCenterX = (player.getX1() + player.getX2()) / 2f;
        float bossCenterX = getX() + getWidth() / 2f;
        Direction facingDirection = playerCenterX >= bossCenterX ? Direction.RIGHT : Direction.LEFT;
        switch (outcome) {
            case GOBLIN:
                addSpawnedMinion(new GoblinEnemy(spawnLocation, map.getCurrentGameplayLayer(), map.getCurrentGameplayLayer(), facingDirection));
                break;
            case GHOST_WALRUS:
                addSpawnedMinion(new GhostWalrus(spawnLocation, facingDirection));
                break;
            case ARMORED:
                addSpawnedMinion(new ArmoredEnemy(spawnLocation, facingDirection));
                break;
            case COIN_MIMIC: {
                CoinMimicEnemy coinMimic = new CoinMimicEnemy(spawnLocation, facingDirection);
                coinMimic.startTransforming();
                addSpawnedMinion(coinMimic);
                break;
            }
            default:
                throw new IllegalStateException("Unsupported boss roll outcome: " + outcome);
        }
    }

    private void addSpawnedMinion(Enemy minion) {
        spawnedMinions.add(minion);
        getMap().addEnemyAtFrontOfDrawOrder(minion);
    }

    private String getMovementAnimationName() {
        return movementDirection == Direction.LEFT ? "MOVE_LEFT" : "MOVE_RIGHT";
    }

    public enum FinalBossState {
        IDLE,
        TRANSFORMING,
        HANDS_SLIDING,
        MOVING,
        SPAWN_ENTERING,
        SPAWNING,
        SPAWN_EXITING,
        DEAD
    }

    private static class DeathExplosion {
        private final float x;
        private final float y;
        private int age;

        private DeathExplosion(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }
}
