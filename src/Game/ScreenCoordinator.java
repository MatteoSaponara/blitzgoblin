
package Game;

import Engine.DefaultScreen;
import Engine.GraphicsHandler;
import Engine.Screen;
import Level.Player;
import Maps.BossRoom;
import Maps.GamblingRoom;
import Maps.TestMap;
import Maps.level1;
import Maps.level2;
import Maps.level3;
import Maps.level4;
import Maps.level5;
import Maps.level6;
import Maps.level7;
import Maps.level8;
import Screens.CreditsScreen;
import Screens.HowToPlayScreen;
import Screens.LevelSelectScreen;
import Screens.LevelSelectScreen2;
import Screens.LevelSelectScreen3;
import Screens.MenuScreen;
import Screens.PlayLevelScreen;

public class ScreenCoordinator extends Screen {
    protected Screen currentScreen = new DefaultScreen();

    protected GameState gameState;
    protected GameState previousGameState;
    protected int currentLevel = 0;
    protected int coinsCollected = 0;
    protected int bonusHearts = 0;
    protected int BonustemporaryHearts = 0;
    protected int singleAmmoDamage = 50;
    protected int twelveAmmoDamage = 10;
    protected int cannonAmmoDamage = 200;

    public GameState getGameState() {
        return gameState;
    }

    public int getCoinsCollected() {
        return coinsCollected;
    }

    public int getBonusHearts() {
        return bonusHearts;
    }

    public int getBonustemporaryHearts() {
        return BonustemporaryHearts;
    }

    public void resetTemporaryHearts() {
        BonustemporaryHearts = 0;
    }

    public int getSingleAmmoDamage() {
        return singleAmmoDamage;
    }

    public void setSingleAmmoDamage(int damage) {
        singleAmmoDamage = damage;
    }

    public int getTwelveAmmoDamage() {
        return twelveAmmoDamage;
    }

    public void setTwelveAmmoDamage(int damage) {
        twelveAmmoDamage = damage;
    }

    public int getCannonAmmoDamage() {
        return cannonAmmoDamage;
    }

    public void setCannonAmmoDamage(int damage) {
        cannonAmmoDamage = damage;
    }

    public void startNewGame(GameState gameState) {
        switch (gameState) {
            case LEVEL:
                currentLevel = -1;
                break;
            case LEVEL1:
                currentLevel = 1;
                break;
            case LEVEL2:
                currentLevel = 3;
                break;
            case LEVEL3:
                currentLevel = 5;
                break;
            case LEVEL4:
                currentLevel = 7;
                break;
            case LEVEL5:
                currentLevel = 9;
                break;
            case LEVEL6:
                currentLevel = 11;
                break;
            case LEVEL7:
                currentLevel = 13;
                break;
            case LEVEL8:
                currentLevel = 15;
                break;
            case GAMBLING_ROOM:
                currentLevel = 0;
                break;
            case BOSS_ROOM:
                currentLevel = 16;
                break;
            default:
                currentLevel = 0;
                break;
        }

        coinsCollected = 0;
        bonusHearts = 0;
        BonustemporaryHearts = 0;
        singleAmmoDamage = 50;
        twelveAmmoDamage = 10;
        cannonAmmoDamage = 200;
        setGameState(gameState);
    }

    public void advanceLevel(int coinsCollected, int playerMaxHealth, int playerTemporaryHearts) {
        this.coinsCollected = coinsCollected;
        bonusHearts = Math.max(0, playerMaxHealth - Player.DEFAULT_MAX_HEALTH);
        currentLevel++;

        BonustemporaryHearts = playerTemporaryHearts;

        switch (currentLevel) {
            case 0:
            case 2:
            case 4:
            case 6:
            case 8:
            case 10:
            case 12:
            case 14:
                setGameState(GameState.GAMBLING_ROOM);
                break;
            case 1:
                setGameState(GameState.LEVEL1);
                break;
            case 3:
                setGameState(GameState.LEVEL2);
                break;
            case 5:
                setGameState(GameState.LEVEL3);
                break;
            case 7:
                setGameState(GameState.LEVEL4);
                break;
            case 9:
                setGameState(GameState.LEVEL5);
                break;
            case 11:
                setGameState(GameState.LEVEL6);
                break;
            case 13:
                setGameState(GameState.LEVEL7);
                break;
            case 15:
                setGameState(GameState.LEVEL8);
                break;
            case 16:
                setGameState(GameState.BOSS_ROOM);
                break;
            default:
                currentLevel = 0;
                setGameState(GameState.MENU);
                break;
        }
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public Screen getCurrentScreen() {
        return currentScreen;
    }

    @Override
    public void initialize() {
        gameState = GameState.MENU;
    }

    @Override
    public void update() {
        do {
            if (previousGameState != gameState) {
                switch (gameState) {
                    case MENU:
                        currentScreen = new MenuScreen(this);
                        break;
                    case LEVEL:
                        currentScreen = new PlayLevelScreen(this, new TestMap());
                        break;
                    case LEVEL1:
                        currentScreen = new PlayLevelScreen(this, new level1());
                        break;
                    case LEVEL2:
                        currentScreen = new PlayLevelScreen(this, new level2());
                        break;
                    case LEVEL3:
                        currentScreen = new PlayLevelScreen(this, new level3());
                        break;
                    case LEVEL4:
                        currentScreen = new PlayLevelScreen(this, new level4());
                        break;
                    case LEVEL5:
                        currentScreen = new PlayLevelScreen(this, new level5());
                        break;
                    case LEVEL6:
                        currentScreen = new PlayLevelScreen(this, new level6());
                        break;
                    case LEVEL7:
                        currentScreen = new PlayLevelScreen(this, new level7());
                        break;
                    case LEVEL8:
                        currentScreen = new PlayLevelScreen(this, new level8());
                        break;
                    case GAMBLING_ROOM:
                        currentScreen = new PlayLevelScreen(this, new GamblingRoom());
                        break;
                    case BOSS_ROOM:
                        currentScreen = new PlayLevelScreen(this, new BossRoom());
                        break;
                    case HOW_TO_PLAY:
                        currentScreen = new HowToPlayScreen(this);
                        break;
                    case LEVEL_SELECT:
                        currentScreen = new LevelSelectScreen(this);
                        break;
                    case LEVEL_SELECT2:
                        currentScreen = new LevelSelectScreen2(this);
                        break;
                    case LEVEL_SELECT3:
                        currentScreen = new LevelSelectScreen3(this);
                        break;
                    case CREDITS:
                        currentScreen = new CreditsScreen(this);
                        break;
                }

                currentScreen.initialize();
            }

            previousGameState = gameState;
            currentScreen.update();

        } while (previousGameState != gameState);
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        currentScreen.draw(graphicsHandler);
    }
}
