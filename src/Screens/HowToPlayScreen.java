package Screens;

import Engine.*;
import Game.GameState;
import Game.ScreenCoordinator;
import SpriteFont.SpriteFont;

import java.awt.*;

// This class is for the credits screen
public class HowToPlayScreen extends Screen {
    protected ScreenCoordinator screenCoordinator;
    protected TitleScreenBackground background;
    protected KeyLocker keyLocker = new KeyLocker();
    protected SpriteFont HTPLabel;
    protected SpriteFont ControlsLabel;
    protected SpriteFont WControlsLabel;
    protected SpriteFont AControlsLabel;
    protected SpriteFont SControlsLabel;
    protected SpriteFont DControlsLabel;
    protected SpriteFont SPControlsLabel;
    protected SpriteFont ATControlsLabel;
    protected SpriteFont XControlsLabel;
   protected SpriteFont TyControlsLabel;
    protected SpriteFont OneControlsLabel;
    protected SpriteFont TwoControlsLabel;
    protected SpriteFont ThreeControlsLabel;
    protected SpriteFont fullscreenControlsLabel;
    protected SpriteFont returnInstructionsLabel;
    

    public HowToPlayScreen(ScreenCoordinator screenCoordinator) {
        this.screenCoordinator = screenCoordinator;
    }

    @Override
    public void initialize() {
        // setup graphics on screen (background image, spritefont text)
        background = new TitleScreenBackground();
        HTPLabel = new SpriteFont("How to Play", 200, 305, Config.DEFAULT_FONT, 40, Color.white);
        ControlsLabel = new SpriteFont("Controls:", 100, 344, Config.DEFAULT_FONT, 30, Color.white);
        WControlsLabel = new SpriteFont("Jump: W or Space", 100, 374, Config.DEFAULT_FONT, 25, Color.white);
        AControlsLabel = new SpriteFont("MoveLeft: A", 100, 402, Config.DEFAULT_FONT, 25, Color.white);
        DControlsLabel = new SpriteFont("MoveRight: D", 100, 430, Config.DEFAULT_FONT, 25, Color.white);
        SControlsLabel = new SpriteFont("Crouch: S", 100, 458, Config.DEFAULT_FONT, 25, Color.white);
        SPControlsLabel = new SpriteFont("Interact: E", 100, 486, Config.DEFAULT_FONT, 25, Color.white);
        ATControlsLabel = new SpriteFont("Attack: Mouse Click", 100, 514, Config.DEFAULT_FONT, 25, Color.white);
        XControlsLabel = new SpriteFont("Injure/Reset: X", 350, 374, Config.DEFAULT_FONT, 25, Color.white);
        TyControlsLabel = new SpriteFont("Gun types: ", 350, 402, Config.DEFAULT_FONT, 25, Color.white);
        OneControlsLabel = new SpriteFont("One Shot: 1", 350, 430, Config.DEFAULT_FONT, 25, Color.white);
        TwoControlsLabel = new SpriteFont("Twelve Shot: 2", 350, 458, Config.DEFAULT_FONT, 25, Color.white);
        ThreeControlsLabel = new SpriteFont("Cannon Shot: 3", 350, 486, Config.DEFAULT_FONT, 25, Color.white);
        fullscreenControlsLabel = new SpriteFont("Fullscreen: F11", 350, 514, Config.DEFAULT_FONT, 25, Color.white);
        
        
        returnInstructionsLabel = new SpriteFont("Press Space to return to the menu", 20, 558, Config.DEFAULT_FONT, 30, Color.white);
        keyLocker.lockKey(Key.SPACE);
    }

    public void update() {
        if (Keyboard.isKeyUp(Key.SPACE)) {
            keyLocker.unlockKey(Key.SPACE);
        }

        // if space is pressed, go back to main menu
        if (!keyLocker.isKeyLocked(Key.SPACE) && Keyboard.isKeyDown(Key.SPACE)) {
            screenCoordinator.setGameState(GameState.MENU);
        }
    }

    public void draw(GraphicsHandler graphicsHandler) {
        boolean pixelGridEnabled = graphicsHandler.isPixelGridEnabled();
        graphicsHandler.setPixelGridEnabled(false);
        try {
            background.draw(graphicsHandler);
            HTPLabel.draw(graphicsHandler);
            ControlsLabel.draw(graphicsHandler);
            WControlsLabel.draw(graphicsHandler);
            AControlsLabel.draw(graphicsHandler);
            SControlsLabel.draw(graphicsHandler);
            DControlsLabel.draw(graphicsHandler);
            SPControlsLabel.draw(graphicsHandler);
            ATControlsLabel.draw(graphicsHandler);
            XControlsLabel.draw(graphicsHandler);
            OneControlsLabel.draw(graphicsHandler);
            TyControlsLabel.draw(graphicsHandler);
            TwoControlsLabel.draw(graphicsHandler);
            ThreeControlsLabel.draw(graphicsHandler);
            fullscreenControlsLabel.draw(graphicsHandler);
            returnInstructionsLabel.draw(graphicsHandler);
        } finally {
            graphicsHandler.setPixelGridEnabled(pixelGridEnabled);
        }
    }
}
