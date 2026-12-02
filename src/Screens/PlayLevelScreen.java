package Screens;

import Enemies.FinalBoss;
import Engine.AudioManager;
import Engine.GamePanel;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import Engine.Key;
import Engine.KeyLocker;
import Engine.Keyboard;
import Engine.Screen;
import Engine.ScreenManager;
import Game.GameState;
import Game.ScreenCoordinator;
import Level.Enemy;
import Level.Map;
import Level.Player;
import Level.PlayerListener;
import Maps.BossRoom;
import Maps.GamblingRoom;
import Maps.level4;
import Players.Cat;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.image.BufferedImage;


// This class is for when the platformer game is actually being played
public class PlayLevelScreen extends Screen implements PlayerListener {
    private static final int HEART_FRAME_SIZE = 30;
    private static final int HEART_FRAME_COUNT = 3;
    private static final float HEART_SCALE = 1.4f;
    private static final int HEART_DISPLAY_SIZE = Math.round(HEART_FRAME_SIZE * HEART_SCALE);
    private static final int HEART_FRAME_DURATION = 8;
    private static final int HEART_LAST_FRAME_PAUSE = 30;
    private static final int HEART_STAGGER_DELAY = 4;
    private static final int COIN_FRAME_SIZE = 26;
    private static final int COIN_FRAME_HEIGHT = 30;
    private static final int COIN_FRAME_COUNT = 8;
    private static final int COIN_FRAME_DURATION = 11;
    private static final int COIN_DISPLAY_WIDTH = Math.round(COIN_FRAME_SIZE * HEART_SCALE);
    private static final int COIN_DISPLAY_HEIGHT = Math.round(COIN_FRAME_HEIGHT * HEART_SCALE);
    private static final int BOSS_BAR_WIDTH = 600;
    private static final int BOSS_BAR_HEIGHT = 22;
    private static final int BOSS_BAR_BOTTOM_MARGIN = 24;
    private static final int BOSS_BAR_SLIDE_TICKS = 30;
    private static final int BOSS_BAR_PADDING = 3;
    private static final Color BOSS_BAR_COLOR = new Color(255, 190, 20);
    private static final Color BOSS_BAR_BORDER_COLOR = new Color(255, 220, 100);
    private static final Color BOSS_BAR_BACKGROUND_COLOR = new Color(74, 46, 12);
    private static final int BOSS_DEATH_FADE_TICKS = 300;
    private static final int END_SCREEN_FRAME_WIDTH = 572;
    private static final int END_SCREEN_FRAME_HEIGHT = 433;
    private static final int END_SCREEN_FRAME_COUNT = 6;
    private static final int END_SCREEN_FRAME_DELAY = 8;
    private static final int END_SCREEN_FADE_TICKS = 60;
    private static final int END_PROMPT_DELAY_TICKS = 180;
    private static final int END_PROMPT_FADE_TICKS = 30;
    private static final int END_PROMPT_X = 20;
    private static final int END_PROMPT_Y = 580;
    private static final String END_PROMPT_TEXT = "Press Enter to finish";
    private static final Font END_PROMPT_FONT = new Font(Engine.Config.DEFAULT_FONT, Font.PLAIN, 24);
    private static final Font AMMO_UNLOCK_FONT = new Font(Engine.Config.DEFAULT_FONT, Font.BOLD, 18);

    protected ScreenCoordinator screenCoordinator;
    protected Map map;
    protected Player player;
    protected BufferedImage[] heartFrames;
    private BufferedImage [] temporaryHeartFrames;
    private BufferedImage[] coinFrames;
    private long heartAnimationTicks;
    private long coinAnimationTicks;
    private FinalBoss finalBoss;
    private int bossBarSlideTicks;
    private final KeyLocker endingKeyLocker = new KeyLocker();
    private BufferedImage[] endScreenFrames;
    private int endScreenFrameIndex;
    private int endScreenFrameTicks;
    private int endingTransitionTicks;
    private int endScreenTicks;
    private int endPromptFadeTicks;
    protected BufferedImage testImage;
    protected PlayLevelScreenState playLevelScreenState;
    protected int screenTimer;
    protected LevelClearedScreen levelClearedScreen;
    protected boolean levelCompletedStateChangeStart;

   public PlayLevelScreen(ScreenCoordinator screenCoordinator, Map map) {
	   this.screenCoordinator = screenCoordinator;
	   this.map = map;
	   }

    public void initialize() {
        // define/setup map
        //this.map = new TestMap();

        // setup player
        this.heartFrames = new BufferedImage[HEART_FRAME_COUNT];
        for (int frame = 0; frame < HEART_FRAME_COUNT; frame++) {
            this.heartFrames[frame] = ImageLoader.loadSubImage(
                    "heart.png", frame * (HEART_FRAME_SIZE + 1), 0, HEART_FRAME_SIZE, HEART_FRAME_SIZE);
        }
        this.temporaryHeartFrames = new BufferedImage[HEART_FRAME_COUNT];
        for (int frame = 0; frame < HEART_FRAME_COUNT; frame++) {
            this.temporaryHeartFrames[frame] = ImageLoader.loadSubImage(
                    "heartG2.png", frame * (HEART_FRAME_SIZE + 1), 0, HEART_FRAME_SIZE, HEART_FRAME_SIZE);
        }
        
        this.coinFrames = new BufferedImage[COIN_FRAME_COUNT];
        for (int frame = 0; frame < COIN_FRAME_COUNT; frame++) {
            this.coinFrames[frame] = ImageLoader.loadSubImage(
                    "hudcoin.png", frame * (COIN_FRAME_SIZE + 1), 0, COIN_FRAME_SIZE, COIN_FRAME_HEIGHT);
        }
        this.heartAnimationTicks = 0;
        this.coinAnimationTicks = 0;
        this.bossBarSlideTicks = 0;
        this.finalBoss = findFinalBoss();
        this.endScreenFrames = finalBoss == null ? null : loadEndScreenFrames();
        this.endScreenFrameIndex = 0;
        this.endScreenFrameTicks = 0;
        this.endingTransitionTicks = 0;
        this.endScreenTicks = 0;
        this.endPromptFadeTicks = 0;
        this.endingKeyLocker.lockKey(Key.ENTER);
        this.player = new Cat(map.getPlayerStartPosition().x, map.getPlayerStartPosition().y, false);
        int maxHealth = Player.DEFAULT_MAX_HEALTH + screenCoordinator.getBonusHearts();
        player.setMaxHealth(maxHealth);
        player.setPlayerHealth(maxHealth);
        player.setTemporaryHearts(screenCoordinator.getBonustemporaryHearts());
        player.increaseSingleAmmoDamage(screenCoordinator.getSingleAmmoDamage() - player.getSingleAmmoDamage());
		player.increaseTwelveAmmoDamage(screenCoordinator.getTwelveAmmoDamage() - player.getTwelveAmmoDamage());
		player.increaseCannonAmmoDamage(screenCoordinator.getCannonAmmoDamage() - player.getCannonAmmoDamage());
   
        if (map instanceof GamblingRoom || map instanceof BossRoom || map instanceof level4) {
            player.pickupShotgun();
            player.unlockSingleAmmo();
        }
        if (map instanceof BossRoom) {
            player.unlockTwelveAmmo();
            player.unlockCannonAmmo();
        }
        this.player.setCoins(screenCoordinator.getCoinsCollected());
        this.player.setMap(map);
        map.centerCameraOnPlayer(player);
        this.player.addListener(this);

        levelClearedScreen = new LevelClearedScreen();

        this.playLevelScreenState = PlayLevelScreenState.RUNNING;
    }

    public void update() {
        // based on screen state, perform specific actions
        switch (playLevelScreenState) {
            // if level is "running" update player and map to keep game logic for the platformer level going
            case RUNNING:
                updateHudAnimations();
                player.update();
                map.update(player);
                if(player.hasShotgun())
                    if (player.getShotgun() != null) {
                        player.getShotgun().update();
                    }
                if (finalBoss != null && finalBoss.getHealth() <= 0) {
                    player.setInvincible(true);
                    finalBoss.removeSpawnedMinions();
                    playLevelScreenState = PlayLevelScreenState.BOSS_DEATH_FADE_OUT;
                    endingTransitionTicks = 0;
                }
                break;
            case BOSS_DEATH_FADE_OUT:
                endingTransitionTicks++;
                if (endingTransitionTicks >= BOSS_DEATH_FADE_TICKS) {
                    playLevelScreenState = PlayLevelScreenState.END_SCREEN_FADE_IN;
                    endingTransitionTicks = 0;
                }
                break;
            case END_SCREEN_FADE_IN:
                updateEndScreenAnimation();
                endingTransitionTicks++;
                if (endingTransitionTicks >= END_SCREEN_FADE_TICKS) {
                    playLevelScreenState = PlayLevelScreenState.END_SCREEN;
                    endScreenTicks = 0;
                }
                break;
            case END_SCREEN:
                updateEndScreenAnimation();
                updateEndScreenPrompt();
                break;
            // if level has been completed, bring up the level cleared screen
            case LEVEL_COMPLETED:
                if (levelCompletedStateChangeStart) {
                    screenTimer = 130;
                    levelCompletedStateChangeStart = false;
                } else {
                    levelClearedScreen.update();
                    screenTimer--;
                    if (screenTimer <= 0) {
						screenCoordinator.setSingleAmmoDamage(player.getSingleAmmoDamage());
						screenCoordinator.setTwelveAmmoDamage(player.getTwelveAmmoDamage());
						screenCoordinator.setCannonAmmoDamage(player.getCannonAmmoDamage());
                        screenCoordinator.advanceLevel(player.getCoins(), player.getMaxHealth(), player.getTemporaryHearts());
					}
				}
                break;
        }
    }

    private BufferedImage[] loadEndScreenFrames() {
        BufferedImage[] frames = new BufferedImage[END_SCREEN_FRAME_COUNT];
        for (int frame = 0; frame < frames.length; frame++) {
            frames[frame] = ImageLoader.loadSubImage(
                    "ENDSCREEN.png", frame * END_SCREEN_FRAME_WIDTH, 0,
                    END_SCREEN_FRAME_WIDTH, END_SCREEN_FRAME_HEIGHT);
        }
        return frames;
    }

    private void updateEndScreenAnimation() {
        endScreenFrameTicks++;
        if (endScreenFrameTicks >= END_SCREEN_FRAME_DELAY) {
            endScreenFrameTicks = 0;
            endScreenFrameIndex = (endScreenFrameIndex + 1) % END_SCREEN_FRAME_COUNT;
        }
    }

    private void updateEndScreenPrompt() {
        endScreenTicks++;
        if (endScreenTicks >= END_PROMPT_DELAY_TICKS) {
            endPromptFadeTicks = Math.min(END_PROMPT_FADE_TICKS, endPromptFadeTicks + 1);
        }

        if (Keyboard.isKeyUp(Key.ENTER)) {
            endingKeyLocker.unlockKey(Key.ENTER);
        }
        if (endPromptFadeTicks >= END_PROMPT_FADE_TICKS
                && !endingKeyLocker.isKeyLocked(Key.ENTER)
                && Keyboard.isKeyDown(Key.ENTER)) {
            screenCoordinator.setGameState(GameState.MENU);
        }
    }

    private void updateHudAnimations() {
        heartAnimationTicks++;
        coinAnimationTicks++;
        if (finalBoss != null && finalBoss.hasTransformed() && finalBoss.getHealth() > 0) {
            bossBarSlideTicks = Math.min(BOSS_BAR_SLIDE_TICKS, bossBarSlideTicks + 1);
        }
    }

    private FinalBoss findFinalBoss() {
        for (Enemy enemy : map.getEnemies()) {
            if (enemy instanceof FinalBoss) {
                return (FinalBoss) enemy;
            }
        }
        return null;
    }

    private int getHeartAnimationFrame(int heartIndex) {
        long heartAge = Math.max(0L, heartAnimationTicks - (long) heartIndex * HEART_STAGGER_DELAY);
        int cycleDuration = HEART_FRAME_DURATION * (HEART_FRAME_COUNT - 1) + HEART_LAST_FRAME_PAUSE
                + HEART_FRAME_DURATION;
        int cyclePosition = (int) (heartAge % cycleDuration);

        if (cyclePosition < HEART_FRAME_DURATION) {
            return 0;
        }
        if (cyclePosition < HEART_FRAME_DURATION * 2) {
            return 1;
        }
        return HEART_FRAME_COUNT - 1;
    }

    private int getCoinAnimationFrame() {
        return (int) ((coinAnimationTicks / COIN_FRAME_DURATION) % COIN_FRAME_COUNT);
    }


    public void draw(GraphicsHandler graphicsHandler) {
        // based on screen state, draw appropriate graphics
        switch (playLevelScreenState) {
            case RUNNING:
                drawGameplay(graphicsHandler);
                break;
            case BOSS_DEATH_FADE_OUT:
                drawGameplay(graphicsHandler);
                drawWhiteOverlay(graphicsHandler, getBossDeathFadeAlpha());
                break;
            case END_SCREEN_FADE_IN:
                drawEndScreen(graphicsHandler);
                drawWhiteOverlay(graphicsHandler,
                        255 - 255 * endingTransitionTicks / END_SCREEN_FADE_TICKS);
                break;
            case END_SCREEN:
                drawEndScreen(graphicsHandler);
                drawEndPrompt(graphicsHandler);
                break;
            case LEVEL_COMPLETED:
                levelClearedScreen.draw(graphicsHandler);
                break;
        }
    }

    @Override public Level.Map hasMap(){
        return this.map;
    }
    private void drawGameplay(GraphicsHandler graphicsHandler) {
        map.draw(graphicsHandler);
        player.draw(graphicsHandler);
        if (player.getShotgun() != null && !player.isDeathGibsSpawned()) {
            player.getShotgun().draw(graphicsHandler);
            if (player.playerCanShootShotgun()) {
                graphicsHandler.drawImage(ImageLoader.load("gunui.png"), 27, 100, 55, 25);
            } else {
                graphicsHandler.drawImage(ImageLoader.load("gunuireload.png"), 27, 100, 55, 25);
            }
            String ammoMode = player.getAmmoMode();
            if (ammoMode.equals("single")) {
                graphicsHandler.drawString("Single", 90, 120,
                        new Font(Engine.Config.DEFAULT_FONT, Font.PLAIN, 20), Color.RED);
            } else if (ammoMode.equals("twelve")) {
                graphicsHandler.drawString("Twelve", 90, 120,
                        new Font(Engine.Config.DEFAULT_FONT, Font.PLAIN, 20), Color.GREEN);
            } else if (ammoMode.equals("cannon")) {
                graphicsHandler.drawString("Cannon", 90, 120,
                        new Font(Engine.Config.DEFAULT_FONT, Font.PLAIN, 20), Color.BLUE);
            }
            drawAmmoUnlockIndicators(graphicsHandler);
        }

        if (GamePanel.isHitboxesEnabled()) {
            map.drawDebugHitboxes(graphicsHandler, player);
        }

        for (int i = 0; i < player.getHealth(); i++) {
            graphicsHandler.drawImage(heartFrames[getHeartAnimationFrame(i)], 10 + (i * 40), 10,
                    HEART_DISPLAY_SIZE, HEART_DISPLAY_SIZE);
        }
        for (int i = 0; i < player.getTemporaryHearts(); i++) {
            graphicsHandler.drawImage(temporaryHeartFrames[getHeartAnimationFrame(i)], 10 + (i * 40), 10,
                    HEART_DISPLAY_SIZE, HEART_DISPLAY_SIZE);
        }

        graphicsHandler.drawImage(coinFrames[getCoinAnimationFrame()], 10, 56,
                COIN_DISPLAY_WIDTH, COIN_DISPLAY_HEIGHT);
        graphicsHandler.drawString(Integer.toString(player.getCoins()), 52, 83,
                new Font(Engine.Config.DEFAULT_FONT, Font.PLAIN, 32), Color.WHITE);
        drawBossHealthBar(graphicsHandler);
    }

    private void drawAmmoUnlockIndicators(GraphicsHandler graphicsHandler) {
        FontMetrics fontMetrics = graphicsHandler.getGraphics().getFontMetrics(AMMO_UNLOCK_FONT);
        int y = 145;
        if (player.isSingleAmmoUnlocked()) {
            String number = "1";
            graphicsHandler.drawString(number, 36 - fontMetrics.stringWidth(number) / 2, y,
                    AMMO_UNLOCK_FONT, Color.RED);
        }
        if (player.isTwelveAmmoUnlocked()) {
            String number = "2";
            graphicsHandler.drawString(number, 55 - fontMetrics.stringWidth(number) / 2, y,
                    AMMO_UNLOCK_FONT, Color.GREEN);
        }
        if (player.isCannonAmmoUnlocked()) {
            String number = "3";
            graphicsHandler.drawString(number, 73 - fontMetrics.stringWidth(number) / 2, y,
                    AMMO_UNLOCK_FONT, Color.BLUE);
        }
    }

    private void drawEndScreen(GraphicsHandler graphicsHandler) {
        graphicsHandler.drawImage(endScreenFrames[endScreenFrameIndex], 0, 0,
                ScreenManager.getScreenWidth(), ScreenManager.getScreenHeight());
    }

    private void drawWhiteOverlay(GraphicsHandler graphicsHandler, int alpha) {
        if (alpha <= 0) {
            return;
        }
        graphicsHandler.drawFilledRectangle(
                0, 0, ScreenManager.getScreenWidth(), ScreenManager.getScreenHeight(),
                new Color(255, 255, 255, Math.min(255, alpha)));
    }

    private int getBossDeathFadeAlpha() {
        float progress = Math.min(1f, endingTransitionTicks / (float) BOSS_DEATH_FADE_TICKS);
        float easedProgress = progress * progress * (3f - 2f * progress);
        return (int) (255f * easedProgress);
    }

    private void drawEndPrompt(GraphicsHandler graphicsHandler) {
        if (endPromptFadeTicks <= 0) {
            return;
        }
        int alpha = 255 * endPromptFadeTicks / END_PROMPT_FADE_TICKS;
        graphicsHandler.drawString(
                END_PROMPT_TEXT, END_PROMPT_X, END_PROMPT_Y,
                END_PROMPT_FONT, new Color(255, 255, 255, alpha));
    }

    private void drawBossHealthBar(GraphicsHandler graphicsHandler) {
        if (finalBoss == null || !finalBoss.hasTransformed() || finalBoss.getHealth() <= 0) {
            return;
        }

        int screenWidth = ScreenManager.getScreenWidth();
        int screenHeight = ScreenManager.getScreenHeight();
        int x = (screenWidth - BOSS_BAR_WIDTH) / 2;
        int targetY = screenHeight - BOSS_BAR_HEIGHT - BOSS_BAR_BOTTOM_MARGIN;
        int y = targetY + (screenHeight - targetY)
                * (BOSS_BAR_SLIDE_TICKS - bossBarSlideTicks) / BOSS_BAR_SLIDE_TICKS;
        graphicsHandler.drawFilledRectangleWithBorder(
                x, y, BOSS_BAR_WIDTH, BOSS_BAR_HEIGHT,
                BOSS_BAR_BACKGROUND_COLOR, BOSS_BAR_BORDER_COLOR, 2);

        int innerWidth = BOSS_BAR_WIDTH - BOSS_BAR_PADDING * 2;
        int displayedHealth = Math.min(finalBoss.getMaxHealth(), Math.max(0, finalBoss.getHealth()));
        int healthWidth = innerWidth * displayedHealth / finalBoss.getMaxHealth();
        if (healthWidth > 0) {
            graphicsHandler.drawFilledRectangle(
                    x + BOSS_BAR_PADDING, y + BOSS_BAR_PADDING,
                    healthWidth, BOSS_BAR_HEIGHT - BOSS_BAR_PADDING * 2, BOSS_BAR_COLOR);
        }
    }



    public PlayLevelScreenState getPlayLevelScreenState() {
        return playLevelScreenState;
    }

    @Override
    public void onLevelCompleted() {
        if (playLevelScreenState != PlayLevelScreenState.LEVEL_COMPLETED) {
            playLevelScreenState = PlayLevelScreenState.LEVEL_COMPLETED;
            levelCompletedStateChangeStart = true;
        }
    }

    @Override
    public void onDeath() {
		screenCoordinator.resetTemporaryHearts();
        resetLevel();
    }

    public void resetLevel() {
		map.reset();
        if (map instanceof BossRoom) {
            AudioManager.getInstance().playMusic("doubleTap.wav");
        }
        initialize();
    }


    public void goBackToMenu() {
        screenCoordinator.setGameState(GameState.MENU);
    }

    // This enum represents the different states this screen can be in
    private enum PlayLevelScreenState {
        RUNNING,
        BOSS_DEATH_FADE_OUT,
        END_SCREEN_FADE_IN,
        END_SCREEN,
        LEVEL_COMPLETED
    }
}
