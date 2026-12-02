package Level;

import Engine.GraphicsHandler;
import Engine.Key;
import Engine.Keyboard;
import GameObject.Frame;
import GameObject.SpriteSheet;
import SpriteFont.SpriteFont;
import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

// This class is a base class for all npcs in the game -- all npcs should extend from it
public class NPC extends MapEntity {
    private static final Font INTERACTION_PROMPT_FONT =
            new Font(Engine.Config.DEFAULT_FONT, Font.BOLD, 20);

    protected boolean isInteractable = false;
    protected boolean playerInInteractionRange = false;
    protected boolean talkedTo = false;
    protected SpriteFont message;
    protected int talkedToTime; // how long after talking to NPC will textbox stay open -- use negative number to have it be infinite time
    protected int timer;
    protected Textbox textbox = new Textbox("");
    protected int textboxOffsetX = 0;
    protected int textboxOffsetY = 0;

    public NPC(float x, float y, SpriteSheet spriteSheet, String startingAnimation) {
        super(x, y, spriteSheet, startingAnimation);
        this.message = createMessage();
    }

    public NPC(float x, float y, HashMap<String, Frame[]> animations, String startingAnimation) {
        super(x, y, animations, startingAnimation);
        this.message = createMessage();
    }

    public NPC(float x, float y, Frame[] frames) {
        super(x, y, frames);
        this.message = createMessage();
    }

    public NPC(float x, float y, Frame frame) {
        super(x, y, frame);
        this.message = createMessage();
    }

    public NPC(float x, float y) {
        super(x, y);
        this.message = createMessage();
    }

    protected SpriteFont createMessage() {
        return null;
    }

    public void update(Player player) {
        super.update();
        numLayer = map.getCurrentGameplayLayer();
        checkTalkedTo(player);
        textbox.setLocation((int)getCalibratedXLocation() + textboxOffsetX, (int)getCalibratedYLocation() + textboxOffsetY);
    }

    public void checkTalkedTo(Player player) {
        playerInInteractionRange = isInteractable && intersects(player);
        if (playerInInteractionRange && Keyboard.isKeyDown(Key.E)) {
            talkedTo = true;
            if (talkedToTime >= 0) {
                timer = talkedToTime;
            }
        }

        if (talkedTo && talkedToTime >= 0 && timer == 0) {
            talkedTo = false;
        }

        if (timer > 0) {
            timer--;
        }
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
        if (playerInInteractionRange && !talkedTo) {
            String prompt = "E";
            int promptWidth = graphicsHandler.getGraphics()
                    .getFontMetrics(INTERACTION_PROMPT_FONT)
                    .stringWidth(prompt);
            int promptX = Math.round(getCalibratedXLocation() + (getWidth() - promptWidth) / 2f);
            int promptY = Math.round(getCalibratedYLocation()) - 4;
            graphicsHandler.drawString(prompt, promptX, promptY, INTERACTION_PROMPT_FONT, Color.WHITE);
        }
        if (talkedTo) {
            textbox.draw(graphicsHandler);
        }
    }
}
