package Screens;

import Engine.*;
import Game.GameState;
import Game.ScreenCoordinator;
import SpriteFont.SpriteFont;

import java.awt.*;


public class LevelSelectScreen2 extends Screen {
    protected ScreenCoordinator screenCoordinator;
    protected int currentMenuItemHovered = 0; // current menu item being "hovered" over
    protected int menuItemSelected = -1;
    protected SpriteFont Title;
	protected SpriteFont Back;
	protected SpriteFont Level4;
	protected SpriteFont Level5;
	protected SpriteFont Level6;
	protected SpriteFont Level7;
	protected SpriteFont NextPage;
    protected SpriteFont ReturnMenu;
    protected SpriteFont returnInstructionsLabel;
    protected TitleScreenBackground background;
    protected boolean downNavigationKeyLocked;
    protected boolean upNavigationKeyLocked;
    protected int pointerLocationX, pointerLocationY;
    protected KeyLocker keyLocker = new KeyLocker();

    public LevelSelectScreen2(ScreenCoordinator screenCoordinator) {
        this.screenCoordinator = screenCoordinator;
    }

    @Override
    public void initialize() {
		Title = new SpriteFont("Level Select", 200, 305, Config.DEFAULT_FONT, 45, new Color(255, 255, 255)); //new Color(49, 207, 240));
        Title.setOutlineColor(Color.black);
        Title.setOutlineThickness(3);
        returnInstructionsLabel = new SpriteFont("Return to Menu", 200, 342, Config.DEFAULT_FONT, 30, new Color(255, 255, 255));
        returnInstructionsLabel.setOutlineColor(Color.black);
        returnInstructionsLabel.setOutlineThickness(3);
        Back = new SpriteFont("Back", 200, 380, Config.DEFAULT_FONT, 30, new Color(255, 255, 255)); //new Color(49, 207, 240));
        Back.setOutlineColor(Color.black);
        Back.setOutlineThickness(3);
        Level4 = new SpriteFont("Level 4", 200, 418, Config.DEFAULT_FONT, 30, Color.white);
		Level4.setOutlineColor(Color.black);
		Level4.setOutlineThickness(3);
		Level5 = new SpriteFont("Level 5", 200, 456, Config.DEFAULT_FONT, 30, Color.white);
		Level5.setOutlineColor(Color.black);
		Level5.setOutlineThickness(3);
		Level6 = new SpriteFont("Level 6", 200, 494, Config.DEFAULT_FONT, 30, Color.white);
		Level6.setOutlineColor(Color.black);
		Level6.setOutlineThickness(3);
		Level7 = new SpriteFont("Level 7", 200, 532, Config.DEFAULT_FONT, 30, Color.white);
		Level7.setOutlineColor(Color.black);
		Level7.setOutlineThickness(3);
		NextPage = new SpriteFont("Next Page", 200, 570, Config.DEFAULT_FONT, 30, Color.white);
		NextPage.setOutlineColor(Color.black);
		NextPage.setOutlineThickness(3);
        background = new TitleScreenBackground();
        downNavigationKeyLocked = false;
        upNavigationKeyLocked = false;
        menuItemSelected = -1;
        keyLocker.lockKey(Key.SPACE);
    }

    public void update() {
        boolean downPressed = Keyboard.isKeyDown(Key.DOWN, Key.S);
        boolean upPressed = Keyboard.isKeyDown(Key.UP, Key.W);
        if (!downPressed) {
            downNavigationKeyLocked = false;
        }
        if (!upPressed) {
            upNavigationKeyLocked = false;
        }

        if (downPressed && !upPressed && !downNavigationKeyLocked) {
            downNavigationKeyLocked = true;
            currentMenuItemHovered++;
        } else if (upPressed && !downPressed && !upNavigationKeyLocked) {
            upNavigationKeyLocked = true;
            currentMenuItemHovered--;
        }

        // if down is pressed on last menu item or up is pressed on first menu item, "loop" the selection back around to the beginning/end
        if (currentMenuItemHovered > 6) {
            currentMenuItemHovered = 0;
        } else if (currentMenuItemHovered < 0) {
            currentMenuItemHovered = 6;
        }

        // sets location for blue square in front of text (pointerLocation) and also sets color of spritefont text based on which menu item is being hovered
        if (currentMenuItemHovered == 0) {
			pointerLocationX = 170;
			pointerLocationY = 349;
		} else if (currentMenuItemHovered == 1) {
			pointerLocationX = 170;
			pointerLocationY = 387;
		} else if (currentMenuItemHovered == 2) {
			pointerLocationX = 170;
			pointerLocationY = 425;
		} else if (currentMenuItemHovered == 3) {
			pointerLocationX = 170;
			pointerLocationY = 463;
		} else if (currentMenuItemHovered == 4) {
			pointerLocationX = 170;
			pointerLocationY = 501;
		} else if (currentMenuItemHovered == 5) {
			pointerLocationX = 170;
			pointerLocationY = 539;
		} else if (currentMenuItemHovered == 6) {
			pointerLocationX = 170;
			pointerLocationY = 577;
		}

        // if space is pressed on menu item, change to appropriate screen based on which menu item was chosen
        if (Keyboard.isKeyUp(Key.SPACE)) {
            keyLocker.unlockKey(Key.SPACE);
        }
        if (!keyLocker.isKeyLocked(Key.SPACE) && Keyboard.isKeyDown(Key.SPACE)) {
            menuItemSelected = currentMenuItemHovered;
            if (menuItemSelected == 0) {
                screenCoordinator.setGameState(GameState.MENU);
            } else if (menuItemSelected == 1) {
                screenCoordinator.startNewGame(GameState.LEVEL_SELECT);
			} else if (menuItemSelected == 2) {
                screenCoordinator.startNewGame(GameState.LEVEL4);
			} else if (menuItemSelected == 3) {
				screenCoordinator.startNewGame(GameState.LEVEL5);
			} else if (menuItemSelected == 4) {
				screenCoordinator.startNewGame(GameState.LEVEL6);
			} else if (menuItemSelected == 5) {
				screenCoordinator.startNewGame(GameState.LEVEL7);
			} else if (menuItemSelected == 6) {
				screenCoordinator.startNewGame(GameState.LEVEL_SELECT3);
			}
		}
                
     }

    public void draw(GraphicsHandler graphicsHandler) {
         boolean pixelGridEnabled = graphicsHandler.isPixelGridEnabled();
         graphicsHandler.setPixelGridEnabled(false);
         try {
             background.draw(graphicsHandler);
             Title.draw(graphicsHandler);
             Back.draw(graphicsHandler);
             Level4.draw(graphicsHandler);
             Level5.draw(graphicsHandler);
             Level6.draw(graphicsHandler);
             Level7.draw(graphicsHandler);
             NextPage.draw(graphicsHandler);
             returnInstructionsLabel.draw(graphicsHandler);
             graphicsHandler.drawFilledRectangleWithBorder(pointerLocationX, pointerLocationY, 20, 20, new Color(255, 255, 255), Color.black, 2); //new Color(49, 207, 240), Color.black, 2);
         } finally {
             graphicsHandler.setPixelGridEnabled(pixelGridEnabled);
         }
    }
}
