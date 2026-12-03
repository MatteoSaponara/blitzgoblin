package EnhancedMapTiles;

import Engine.Config;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import GameObject.ImageEffect;
import Level.Player;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class SlotMachineDisplay {
    private static final int COIN_FRAME_SIZE = 26;
    private static final int COIN_FRAME_HEIGHT = 30;
    private static final int SPIN_DURATION = Config.TARGET_FPS;
    private static final int BOSS_SPIN_DURATION = Math.max(1, Config.TARGET_FPS / 2);
    private static final int RESULT_DISPLAY_DURATION = Config.TARGET_FPS * 2;
    private static final int BOSS_RESULT_DISPLAY_DURATION = Config.TARGET_FPS * 3 / 2;
    private static final int FLICKER_INTERVAL = 3;
    private static final int COIN_FRAME_DURATION = 12;
    private static final int COIN_X = 31;
    private static final int COIN_Y = 31;
    private static final int HEART_X = 42;
    private static final int HEART_Y = 33;
    private static final int HEART_SIZE = 28;
    private static final int TEXT_X = 60;
    private static final int TEXT_Y = 53;
    private static final int BOSS_PREVIEW_X = 40;
    private static final int BOSS_PREVIEW_Y = 87;
    private static final int BOSS_PREVIEW_WIDTH = 49;
    private static final int BOSS_PREVIEW_HEIGHT = 35;
    private static final BufferedImage[] COIN_FRAMES = loadCoinFrames();
    private static final BufferedImage HEART_ICON =
            ImageLoader.loadSubImage("heart.png", 0, 0, 30, 30);

    private static final BufferedImage HEARTT_ICON =
            ImageLoader.loadSubImage("heartG2.png", 0, 0, 30, 30);
    private static final BufferedImage GPOne_ICON =
            ImageLoader.loadSubImage("ammoSingleShot.png", 0, 0, 28, 24);
    private static final BufferedImage GPTW_ICON =
            ImageLoader.loadSubImage("ammo12shot.png", 0, 0, 28, 24);
    private static final BufferedImage GPC_ICON =
            ImageLoader.loadSubImage("ammocannon.png", 0, 0, 28, 24);
    private static final BufferedImage COIN_ICON =
			ImageLoader.loadSubImage("hudcoin.png", 0, 0, 26, 30);
 
    private static final BufferedImage GOBLIN_ICON =
            ImageLoader.loadSubImage("enemygoblin.png", 0, 0, 48, 52);
    private static final BufferedImage ARMORED_GOBLIN_ICON =
            ImageLoader.loadSubImage("armoredgoblin.png", 0, 0, 48, 52);
    private static final BufferedImage GHOST_WALRUS_ICON =
            ImageLoader.loadSubImage("ghostWalrusNew.png", 0, 0, 50, 42);
    private static final BufferedImage COIN_MIMIC_ICON =
            ImageLoader.loadSubImage("fakecoin.png", 0, 0, 38, 43);


    public enum Outcome {
        NOTHING(null, 9) {
            @Override
            void award(Player player) {
            }
		},
		SINGLE_DAMAGE(GPOne_ICON, 2) {
			@Override
			void award(Player player) {
			player.increaseSingleAmmoDamage(5);
			}
		},
		TWELVE_DAMAGE(GPTW_ICON, 2) {
			@Override
			void award(Player player) {
			player.increaseTwelveAmmoDamage(2);
			}
		},
		CANNON_DAMAGE(GPC_ICON, 2) {
			@Override
			void award(Player player) {
			player.increaseCannonAmmoDamage(5);
			}
		},
        EXTRA_HEART(HEART_ICON, 1) {
            @Override
            void award(Player player) {
                player.setMaxHealth(player.getMaxHealth() + 1);
                player.setPlayerHealth(player.getHealth() + 1);
            }
        },
        
         TEMPORARY_HEART(HEARTT_ICON, 4) {
            @Override
            void award(Player player) {
                player.addTemporaryHeart();
            }
        },
        
        COINS(COIN_ICON, 2) {
			@Override
			void award(Player player) {
				player.setCoins(player.getCoins() + 2);
			}
		},

        GOBLIN(GOBLIN_ICON, 33),
        GHOST_WALRUS(GHOST_WALRUS_ICON, 33),
        ARMORED(ARMORED_GOBLIN_ICON, 24),
        COIN_MIMIC(COIN_MIMIC_ICON, 10);


        private final BufferedImage icon;
        private final int weight;

        Outcome(BufferedImage icon, int weight) {
            this.icon = icon;
            this.weight = weight;
        }

        void award(Player player) {
        }
    }
    private static final Outcome[] SLOT_MACHINE_OUTCOMES = {
		Outcome.NOTHING,
        Outcome.EXTRA_HEART,
        Outcome.SINGLE_DAMAGE,
        Outcome.TWELVE_DAMAGE,
        Outcome.CANNON_DAMAGE,
        Outcome.TEMPORARY_HEART,
        Outcome.COINS
	};

	private static final Outcome[] ENEMY_OUTCOMES = {
        Outcome.GOBLIN,
        Outcome.GHOST_WALRUS,
        Outcome.ARMORED,
        Outcome.COIN_MIMIC
	};


    private enum State {
        COST,
        SPINNING,
        RESULT
    }

    private State state = State.COST;
    private int coinAnimationTicks;
    private int spinTicks;
    private int resultTicks;
    private boolean resultFramePending;
    private Outcome selectedOutcome;
    private final Outcome[] outcomes;
    private final boolean showCost;
    private final int spinDuration;
    private final int resultDisplayDuration;
    private final int outcomeX;
    private final int outcomeY;
    private final int outcomeWidth;
    private final int outcomeHeight;

    public SlotMachineDisplay() {
        this(SLOT_MACHINE_OUTCOMES, true, SPIN_DURATION, RESULT_DISPLAY_DURATION,
                HEART_X, HEART_Y, HEART_SIZE, HEART_SIZE);
    }

    private SlotMachineDisplay(Outcome[] outcomes, boolean showCost,
                               int spinDuration, int resultDisplayDuration,
                               int outcomeX, int outcomeY,
                               int outcomeWidth, int outcomeHeight) {
        this.outcomes = outcomes;
        this.showCost = showCost;
        this.spinDuration = spinDuration;
        this.resultDisplayDuration = resultDisplayDuration;
        this.outcomeX = outcomeX;
        this.outcomeY = outcomeY;
        this.outcomeWidth = outcomeWidth;
        this.outcomeHeight = outcomeHeight;
    }

    public static SlotMachineDisplay forEnemyPreviews() {
        return new SlotMachineDisplay(ENEMY_OUTCOMES, false, BOSS_SPIN_DURATION,
                BOSS_RESULT_DISPLAY_DURATION,
                BOSS_PREVIEW_X, BOSS_PREVIEW_Y, BOSS_PREVIEW_WIDTH, BOSS_PREVIEW_HEIGHT);
    }

    public void startSpin() {
        startSpinExcluding(Collections.emptySet());
    }

    public void startSpinExcluding(Set<Outcome> excludedOutcomes) {
        beginSpin(chooseOutcome(excludedOutcomes));
    }

    public boolean canGamble() {
        return state != State.SPINNING && !resultFramePending;
    }

    public boolean hasOutcomeDisplay() {
        return state != State.COST;
    }

    public void reset() {
        state = State.COST;
        coinAnimationTicks = 0;
        spinTicks = 0;
        resultTicks = 0;
        resultFramePending = false;
        selectedOutcome = null;
    }

    private void beginSpin(Outcome outcome) {
        selectedOutcome = outcome;
        this.spinTicks = 0;
        this.resultTicks = 0;
        this.state = State.SPINNING;
    }

    public Outcome update() {
        coinAnimationTicks++;
        if (state == State.SPINNING && ++spinTicks >= spinDuration) {
            state = State.RESULT;
            resultFramePending = true;
            return selectedOutcome;
        }
        if (state == State.RESULT) {
            if (resultFramePending) {
                resultFramePending = false;
            }
            if (++resultTicks >= resultDisplayDuration) {
                state = State.COST;
            }
        }
        return null;
    }

    public void draw(GraphicsHandler graphicsHandler, int machineX, int machineY) {
        switch (state) {
            case COST:
                if (showCost) {
                    drawCost(graphicsHandler, machineX, machineY);
                }
                break;
            case SPINNING:
                drawOutcome(graphicsHandler, machineX, machineY,
                        outcomes[(spinTicks / FLICKER_INTERVAL) % outcomes.length]);
                break;
            case RESULT:
                drawOutcome(graphicsHandler, machineX, machineY, selectedOutcome);
                break;
            default:
                throw new IllegalStateException("Unknown slot machine display state: " + state);
        }
    }

    private void drawCost(GraphicsHandler graphicsHandler, int machineX, int machineY) {
        BufferedImage coin = COIN_FRAMES[(coinAnimationTicks / COIN_FRAME_DURATION) % COIN_FRAMES.length];
        drawImage(graphicsHandler, coin, machineX + COIN_X, machineY + COIN_Y,
                COIN_FRAME_SIZE, COIN_FRAME_HEIGHT);
        graphicsHandler.drawString("x1", toWorld(machineX + TEXT_X), toWorld(machineY + TEXT_Y),
                new Font(Config.DEFAULT_FONT, Font.PLAIN, 24), Color.BLACK);
    }

    private void drawOutcome(GraphicsHandler graphicsHandler, int machineX, int machineY, Outcome outcome) {
        if (outcome.icon == null) {
            return;
        }

        float iconScale = Math.min(
                (float) outcomeWidth / outcome.icon.getWidth(),
                (float) outcomeHeight / outcome.icon.getHeight());
        int iconWidth = Math.max(1, Math.round(outcome.icon.getWidth() * iconScale));
        int iconHeight = Math.max(1, Math.round(outcome.icon.getHeight() * iconScale));
        int iconX = machineX + outcomeX + (outcomeWidth - iconWidth) / 2;
        int iconY = machineY + outcomeY + (outcomeHeight - iconHeight) / 2;
        drawImage(graphicsHandler, outcome.icon, iconX, iconY, iconWidth, iconHeight);
    }

    private void drawImage(GraphicsHandler graphicsHandler, BufferedImage image,
                           int x, int y, int width, int height) {
        if (graphicsHandler.isPixelGridEnabled()) {
            graphicsHandler.drawPixelImage(image, x, y, x + width, y + height,
                    ImageEffect.NONE);
        } else {
            graphicsHandler.drawImage(image,
                    toWorld(x), toWorld(y), toWorld(width), toWorld(height));
        }
    }

    private int toWorld(int pixelGridCoordinate) {
        return Math.round(pixelGridCoordinate * Config.PIXEL_SCALE);
    }

    private Outcome chooseOutcome(Set<Outcome> excludedOutcomes) {
        int totalWeight = 0;
        for (Outcome outcome : outcomes) {
            if (outcome != null && !excludedOutcomes.contains(outcome)) {
                totalWeight += outcome.weight;
            }
        }
        if (totalWeight <= 0) {
            throw new IllegalStateException("No available slot machine outcome selected");
        }

        int roll = ThreadLocalRandom.current().nextInt(totalWeight);
        for (Outcome outcome : outcomes) {
            if (outcome == null || excludedOutcomes.contains(outcome)) {
                continue;
            }
            if (roll < outcome.weight) {
                return outcome;
            }
            roll -= outcome.weight;
        }
        throw new IllegalStateException("No slot machine outcome selected");
    }

    private static BufferedImage[] loadCoinFrames() {
        BufferedImage[] frames = new BufferedImage[8];
        for (int frame = 0; frame < frames.length; frame++) {
            frames[frame] = ImageLoader.loadSubImage("hudcoin.png",
                    frame * (COIN_FRAME_SIZE + 1), 0, COIN_FRAME_SIZE, COIN_FRAME_HEIGHT);
        }
        return frames;
    }
}
