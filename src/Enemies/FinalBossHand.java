package Enemies;

import Builders.FrameBuilder;
import Engine.Config;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Level.Enemy;
import Level.MapEntityStatus;
import Level.Player;
import Utils.Direction;
import Utils.Point;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;

public class FinalBossHand extends Enemy {
    private static final int FRAME_WIDTH = 103;
    private static final int FRAME_HEIGHT = 65;
    private static final int IDLE_FRAME_DELAY = 10;
    private static final int WALK_STEP_DURATION = Config.TARGET_FPS * 2;
    private static final float WALK_STEP_RADIUS = 150f;
    private static final float WALK_HORIZONTAL_SPEED = 3f;
    private static final float RISE_PHASE_END = 0.4f;
    private static final float FLOOR_CONTACT_PHASE_START = 0.85f;
    private Direction walkingDirection;
    private int walkingStepTimer;
    private float walkingX;

    public FinalBossHand(Point location, ImageEffect imageEffect) {
        super(location.x, location.y,0,
                createAnimations(imageEffect), "IDLE");
        initialize();
    }

    @Override
    public void update(Player player) {
        super.update(player);
    }

    public void startWalking(Direction initialDirection) {
        walkingDirection = initialDirection;
        walkingStepTimer = ThreadLocalRandom.current().nextInt(WALK_STEP_DURATION);
        walkingX = getX();
    }

    public void beginWalkingFromCurrentPosition() {
        walkingX = getX();
    }

    public void walk(float floorY) {
        float moveAmountX = walkingDirection == Direction.LEFT
                ? -WALK_HORIZONTAL_SPEED : WALK_HORIZONTAL_SPEED;
        float maxX = Math.max(0, map.getEndBoundX() - getWidth());
        float targetX = walkingX + moveAmountX;
        walkingX = Math.max(0, Math.min(targetX, maxX));
        setX(walkingX);
        if (targetX <= 0 || targetX >= maxX) {
            walkingDirection = walkingDirection == Direction.LEFT ? Direction.RIGHT : Direction.LEFT;
        }

        float progress = walkingStepTimer / (float) WALK_STEP_DURATION;
        float arcHeight;
        if (progress < RISE_PHASE_END) {
            float riseProgress = progress / RISE_PHASE_END;
            float easedRise = riseProgress * riseProgress * (3f - 2f * riseProgress);
            arcHeight = WALK_STEP_RADIUS * easedRise;
        } else if (progress < FLOOR_CONTACT_PHASE_START) {
            float fallProgress = (progress - RISE_PHASE_END)
                    / (FLOOR_CONTACT_PHASE_START - RISE_PHASE_END);
            arcHeight = WALK_STEP_RADIUS * (1f - fallProgress * fallProgress);
        } else {
            arcHeight = 0;
        }
        float floorTop = floorY - getHeight();
        setY(floorTop - arcHeight);
        walkingStepTimer = (walkingStepTimer + 1) % WALK_STEP_DURATION;
    }

    void flashOnBossDamage() {
        startDamageFlash();
    }

    public void die() {
        mapEntityStatus = MapEntityStatus.REMOVED;
    }

    private static HashMap<String, Frame[]> createAnimations(ImageEffect imageEffect) {
        SpriteSheet spriteSheet = new SpriteSheet(
                ImageLoader.load("bossHand.png"), FRAME_WIDTH, FRAME_HEIGHT);
        Frame[] idleFrames = new Frame[3];
        for (int i = 0; i < idleFrames.length; i++) {
            BufferedImage image = spriteSheet.getImage()
                    .getSubimage(i * FRAME_WIDTH, 0, FRAME_WIDTH, FRAME_HEIGHT);
            idleFrames[i] = new FrameBuilder(image, IDLE_FRAME_DELAY)
                    .withScale(1.4f)
                    .withImageEffect(imageEffect)
                    .build();
        }

        HashMap<String, Frame[]> animations = new HashMap<>();
        animations.put("IDLE", idleFrames);
        return animations;
    }
}
