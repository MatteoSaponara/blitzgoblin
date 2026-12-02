package Screens;

import Engine.*;
import Game.GameState;
import Game.ScreenCoordinator;
import Level.Map;
import Maps.TitleScreenMapNewVersion;
import SpriteFont.SpriteFont;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ThreadLocalRandom;
import Engine.AudioManager;


// This is the class for the main menu screen
public class MenuScreen extends Screen {
    private static final String[] SPLASH_TEXT_OPTIONS = {
            "This text is a mimic.",
            "Get over it!",
            "Okay vs. Not Okay",
            "Counting or not counting goblin violence?",
            "Skill Issue",
            "Try Harder",
    };

    protected ScreenCoordinator screenCoordinator;
    protected int currentMenuItemHovered = 0; // current menu item being "hovered" over
    protected SpriteFont playGame;
    protected SpriteFont credits;
    protected SpriteFont howToPlay;
	protected SpriteFont levelSelect;
    protected SpriteFont settings;
    protected SpriteFont settingsTitle;
    protected SpriteFont debugCountersOption;
    protected SpriteFont showHitboxesOption;
    protected SpriteFont backOption;
    protected SpriteFont splashText;
    protected SpriteFont warning;
    protected Map background;
    protected boolean downNavigationKeyLocked;
    protected boolean upNavigationKeyLocked;
    protected int splashTextRotationFrame;
    protected int pointerLocationX, pointerLocationY;
    protected int settingsMenuItemHovered;
    protected boolean settingsMenuOpen;
    protected KeyLocker keyLocker = new KeyLocker();

    public MenuScreen(ScreenCoordinator screenCoordinator) {
        this.screenCoordinator = screenCoordinator;
        this.background = new TitleScreenMapNewVersion();
    }
    private static Font customFont;


    public static void loadCustomFont() {
        try (InputStream fontStream = ResourceLoader.open(
                Config.RESOURCES_PATH + Config.DEFAULT_FONT_FILENAME)) {
            customFont = Font.createFont(Font.TRUETYPE_FONT, fontStream);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(customFont);
            
        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
            // Fallback font if loading fails
            customFont = new Font("SansSerif", Font.PLAIN, 12);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(customFont);
        }
    }

    @Override
    public void initialize() {
		AudioManager.getInstance().stopMusic();
        loadCustomFont();
		playGame = new SpriteFont("Play Game", 200, 375, Config.DEFAULT_FONT, 30, new Color(255, 255, 255)); //new Color(49, 207, 240));
        playGame.setOutlineColor(Color.black);
        playGame.setOutlineThickness(3);
        howToPlay = new SpriteFont("How To Play", 200, 415, Config.DEFAULT_FONT, 30, Color.white);
		howToPlay.setOutlineColor(Color.black);
		howToPlay.setOutlineThickness(3);
		levelSelect = new SpriteFont("Level Select", 200, 455, Config.DEFAULT_FONT, 30, Color.white);
		levelSelect.setOutlineColor(Color.black);
		levelSelect.setOutlineThickness(3);
        credits = new SpriteFont("Credits", 200, 495, Config.DEFAULT_FONT, 30, new Color(255, 255, 255));     // new Color(49, 207, 240));
		settings = new SpriteFont("Settings", 200, 535, Config.DEFAULT_FONT, 30, Color.white);
		settings.setOutlineColor(Color.black);
		settings.setOutlineThickness(3);
		settingsTitle = new SpriteFont("Settings", 200, 350, Config.DEFAULT_FONT, 30, Color.white);
		settingsTitle.setOutlineColor(Color.black);
		settingsTitle.setOutlineThickness(3);
		debugCountersOption = new SpriteFont("", 200, 395, Config.DEFAULT_FONT, 30, Color.white);
		debugCountersOption.setOutlineColor(Color.black);
		debugCountersOption.setOutlineThickness(3);
		showHitboxesOption = new SpriteFont("", 200, 440, Config.DEFAULT_FONT, 30, Color.white);
		showHitboxesOption.setOutlineColor(Color.black);
		showHitboxesOption.setOutlineThickness(3);
		backOption = new SpriteFont("Back", 200, 485, Config.DEFAULT_FONT, 30, Color.white);
		backOption.setOutlineColor(Color.black);
		backOption.setOutlineThickness(3);
		String splashTextValue = SPLASH_TEXT_OPTIONS[
		        ThreadLocalRandom.current().nextInt(SPLASH_TEXT_OPTIONS.length)];
		splashText = new SpriteFont(splashTextValue, 0, 330,
		        Config.DEFAULT_FONT, 28, new Color(255, 220, 80));

		background = new TitleScreenMapNewVersion();
		background.setAdjustCamera(false);
        downNavigationKeyLocked = false;
        upNavigationKeyLocked = false;
		splashTextRotationFrame = 0;

        settingsMenuItemHovered = 0;
        settingsMenuOpen = false;
        keyLocker.lockKey(Key.SPACE);
    }

    public void update() {
        // update background map (to play tile animations)
        background.update(null);
        
        splashTextRotationFrame++;


        if (settingsMenuOpen) {
            debugCountersOption.setText("Debug Counters: "
                    + (GamePanel.isDebugCountersEnabled() ? "On" : "Off"));
            showHitboxesOption.setText("Show Hitboxes: "
                    + (GamePanel.isHitboxesEnabled() ? "On" : "Off"));
        }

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
            moveSelection(1);
        } else if (upPressed && !downPressed && !upNavigationKeyLocked) {
            upNavigationKeyLocked = true;
            moveSelection(-1);
        }

        if (Keyboard.isKeyUp(Key.SPACE)) {
            keyLocker.unlockKey(Key.SPACE);
        }
        if (Keyboard.isKeyUp(Key.ESC)) {
            keyLocker.unlockKey(Key.ESC);
        }

        if (!keyLocker.isKeyLocked(Key.SPACE) && Keyboard.isKeyDown(Key.SPACE)) {
            keyLocker.lockKey(Key.SPACE);
            selectMenuItem();
        }

        if (settingsMenuOpen && Keyboard.isKeyDown(Key.ESC)
                && !keyLocker.isKeyLocked(Key.ESC)) {
            keyLocker.lockKey(Key.ESC);
            settingsMenuOpen = false;
        }

        updatePointerLocation();
    }

    private void moveSelection(int direction) {
        if (settingsMenuOpen) {
            settingsMenuItemHovered = (settingsMenuItemHovered + direction + 3) % 3;
        } else {
            currentMenuItemHovered = (currentMenuItemHovered + direction + 5) % 5;
        }
    }

    private void selectMenuItem() {
        if (settingsMenuOpen) {
            if (settingsMenuItemHovered == 0) {
                GamePanel.setDebugCountersEnabled(!GamePanel.isDebugCountersEnabled());
                debugCountersOption.setText("Debug Counters: "
                        + (GamePanel.isDebugCountersEnabled() ? "On" : "Off"));
            } else if (settingsMenuItemHovered == 1) {
                GamePanel.setHitboxesEnabled(!GamePanel.isHitboxesEnabled());
                showHitboxesOption.setText("Show Hitboxes: "
                        + (GamePanel.isHitboxesEnabled() ? "On" : "Off"));
            } else {
                settingsMenuOpen = false;
            }
            return;
        }

        if (currentMenuItemHovered == 0) {
            screenCoordinator.startNewGame(GameState.LEVEL);
        } else if (currentMenuItemHovered == 1) {
            screenCoordinator.setGameState(GameState.HOW_TO_PLAY);
        } else if (currentMenuItemHovered == 2) {
            screenCoordinator.setGameState(GameState.LEVEL_SELECT);
        } else if (currentMenuItemHovered == 3) {
            screenCoordinator.setGameState(GameState.CREDITS);
        } else {
            settingsMenuOpen = true;
            settingsMenuItemHovered = 0;
        }
    }

    private void updatePointerLocation() {
        pointerLocationX = 170;
        if (settingsMenuOpen) {
            pointerLocationY = 402 + settingsMenuItemHovered * 45;
        } else {
            pointerLocationY = 382 + currentMenuItemHovered * 40;
        }
    }
    
    public void draw(GraphicsHandler graphicsHandler) {
        background.draw(graphicsHandler);
        int splashTextWidth = graphicsHandler.getGraphics().getFontMetrics(splashText.getFont())
                .stringWidth(splashText.getText());
        splashText.setX((Config.GAME_WINDOW_WIDTH - splashTextWidth) / 2f + 155);
        float rotationDegrees = (float) (Math.sin(splashTextRotationFrame * 0.05) * 5);
        splashText.drawRotated(graphicsHandler, rotationDegrees);
        if (settingsMenuOpen) {
            settingsTitle.draw(graphicsHandler);
            debugCountersOption.draw(graphicsHandler);
            showHitboxesOption.draw(graphicsHandler);
            backOption.draw(graphicsHandler);
        } else {
            playGame.draw(graphicsHandler);
            howToPlay.draw(graphicsHandler);
            levelSelect.draw(graphicsHandler);
            credits.draw(graphicsHandler);
            settings.draw(graphicsHandler);
        }

        graphicsHandler.drawFilledRectangleWithBorder(pointerLocationX, pointerLocationY, 20, 20, new Color(255, 255, 255), Color.black, 2); //new Color(49, 207, 240), Color.black, 2);
    }
    @Override public Level.Map hasMap(){
        return this.background;
    }
}
