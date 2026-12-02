package NPCs;

import Builders.FrameBuilder;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Level.NPC;
import Level.Player;
import Utils.Point;

import java.util.HashMap;

// This class is for the walrus NPC
public class Walrus extends NPC {
    private static final int FRAME_WIDTH = 50;
    private static final int FRAME_HEIGHT = 42;

    public Walrus(Point location) {
        super(location.x, location.y,
                new SpriteSheet(ImageLoader.load("walrusNew.png"), FRAME_WIDTH, FRAME_HEIGHT), "TAIL_DOWN");
        isInteractable = true;
        talkedToTime = 200;
        textbox.setText("uh");
        textboxOffsetX = -4;
        textboxOffsetY = -34;
    }

    public void update(Player player) {
        // while npc is being talked to, it raises its tail up (in excitement?)
        if (talkedTo) {
            currentAnimationName = "TAIL_UP";
        } else {
            currentAnimationName = "TAIL_DOWN";
        }

        super.update(player);
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("TAIL_DOWN", new Frame[] {
                    new FrameBuilder(spriteSheet.getImage().getSubimage(0, 0, FRAME_WIDTH, FRAME_HEIGHT))
                            .withScale(1.4f)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build()
            });
            put("TAIL_UP", new Frame[] {
                    new FrameBuilder(spriteSheet.getImage().getSubimage(FRAME_WIDTH, 0, FRAME_WIDTH, FRAME_HEIGHT))
                            .withScale(1.4f)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build()
            });
        }};
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
    }
}
