package Enemies;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Level.Enemy;
import Level.MapEntityStatus;
import Level.Player;
import Utils.Point;
import java.awt.image.BufferedImage;
import java.util.HashMap;

public class FinalBossHand extends Enemy {
    private static final int FRAME_WIDTH = 103;
    private static final int FRAME_HEIGHT = 65;
    private static final int IDLE_FRAME_DELAY = 10;

    public FinalBossHand(Point location, ImageEffect imageEffect) {
        super(location.x, location.y,0,
                createAnimations(imageEffect), "IDLE");
        initialize();
    }

    @Override
    public void update(Player player) {
        super.update(player);
    }

    public void move(float moveAmountX) {
        moveXHandleCollision(moveAmountX);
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
