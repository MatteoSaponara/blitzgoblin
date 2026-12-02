package Level;

import Enemies.FinalBoss;
import Enemies.GunPCannonBall;
import Enemies.GunPOne;
import Enemies.GunPTwelveShot;
import Enemies.Turret;
import Engine.AudioManager;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import Engine.Key;
import Engine.KeyLocker;
import Engine.Keyboard;
import Engine.Mouse;
import GameObject.GameObject;
import GameObject.PhysicsParticle;
import GameObject.Rectangle;
import GameObject.SpriteSheet;
import Interfaces.IDamagable;
import Tilesets.HellTileset;
import Utils.AirGroundState;
import Utils.Direction;
import Utils.Point;
import java.awt.Color;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public abstract class Player extends GameObject
{
    public static final int DEFAULT_MAX_HEALTH = 3;
    private static final int LAVA_DAMAGE = 6;
    private static final Color JUMP_DUST_COLOR = new Color(218, 207, 183, 235);
    private static final Color BLOOD_COLOR = new Color(190, 24, 42);
    private static final int DEATH_GIB_LIFETIME = 90;
    private static final float WATER_MOVEMENT_MULTIPLIER = 0.7f;
    private static final float WATER_JUMP_SPEED_MULTIPLIER = 0.8f;
    private static final float WATER_JUMP_DEGRADE_MULTIPLIER = 0.63f;
    private static final String DEATH_GUN_GIB_IMAGE = "gibs/goblin/gibGun.png";
    private static final String[] DEATH_GIB_IMAGES = {
            "gibs/goblin/gibArm1.png",
            "gibs/goblin/gibArm2.png",
            "gibs/goblin/gibHead.png",
            "gibs/goblin/gibLeg1.png",
            "gibs/goblin/gibLeg2.png",
            "gibs/goblin/gibTorso.png"
    };

    // values that affect player movement
    // these should be set in a subclass
    protected float walkSpeed = 0;
    protected float gravity = 0;
    protected float jumpHeight = 0;
    protected float jumpDegrade = 0;
    protected float terminalVelocityY = 0;
    protected float momentumYIncrease = 0;
    protected float acceleration = 0;
    protected float drag = 0;

    // values used to handle player movement
    protected float jumpForce = 0;

    // variable jump height: releasing the jump key while rising caps the upward force at this value (0 = disabled)
    protected float jumpCutForce = 0;
    protected boolean jumpControlled = false; // true while a rise was started by the jump key (recoil boosts don't count)
    private boolean waterJump;

    // holding the crouch key lets the player fall through jump-through platforms (plus a few ticks after release)
    private static final int PLATFORM_DROP_TICKS = 5;
    private int platformDropTimer = 0;
    protected float momentumY = 0;
    protected float moveAmountX, moveAmountY;
    protected float lastAmountMovedX, lastAmountMovedY;
    protected float velocityX = 0;
    protected float velocityY = 0;
    protected float recoilX;
    protected float recoilY;

    // values used to keep track of player's current state
    protected PlayerState playerState;
    protected PlayerState previousPlayerState;
    protected Direction facingDirection;
    protected AirGroundState airGroundState;
    protected AirGroundState previousAirGroundState;
    protected LevelState levelState;
    private boolean landingDustPending;
    private boolean touchingWater;
    private float fallApexY;
    private boolean deathGibsSpawned;
    private int deathGibFramesRemaining;
    private boolean deathNotified;
    private boolean deathSoundPlayed;

    // classes that listen to player events can be added to this list
    protected ArrayList<PlayerListener> listeners = new ArrayList<>();

    // define keys
    protected KeyLocker keyLocker = new KeyLocker();
    protected Key[] JUMP_KEYS = {Key.W, Key.SPACE};
    protected boolean jumpKeyLocked = false;
    protected Key MOVE_LEFT_KEY = Key.A;
    protected Key MOVE_RIGHT_KEY = Key.D;
    protected Key CROUCH_KEY = Key.S;
    protected Key DAMAGE_KEY = Key.X;
    protected final Key DEBUG_COIN_KEY = Key.C;
    protected final Key INVINCIBILITY_KEY = Key.I;
    protected final Key NOCLIP_KEY = Key.V;
    private static final float NOCLIP_SPEED_MULTIPLIER = 2f;

    // flags
    protected boolean isInvincible = false; // if true, player cannot be hurt by enemies (good for testing)
    protected boolean isNoclipEnabled = false;
    protected final int INVINCIBILITY_DURATION = 120;
	protected int invincibilityTimer = 0;
    protected int health = 3;
    protected int maxHealth = DEFAULT_MAX_HEALTH;
    protected int temporaryHearts = 0;
    protected int coins = 0;

    // melee attack values
    protected boolean isAttacking = false;
    protected boolean attackButtonLocked = false;
    protected boolean HasHitEnemy = false;
    protected int attackTimer = 0;

    protected int shotgunAttackTimer = 0;

    private boolean shotgunPumpPending;
    //protected final int SHOTGUN_ATTACK_COOLDOWN = 25;
    protected final int SINGLE_AMMO_COOLDOWN = 25;
	protected final int TWELVE_AMMO_COOLDOWN = 60;
	protected final int CANNON_AMMO_COOLDOWN = 90;
	
	protected int singleAmmoDamage = 50;
	protected int twelveAmmoDamage = 10;
	protected int cannonAmmoDamage = 200;
    
    protected final int ATTACK_DURATION = 15;
    protected final int ATTACK_WIDTH = 15;
    protected final int ATTACK_OVERLAP = 6; // how far the attack box pushes into the player's sprite bounds
    protected final float ATTACK_PUSHBACK_FORCE = 8.0f; // how far the melee attack pushes back an enemy/game object
    protected Rectangle attackBox;

    // shotgun values
    private boolean hasShotgun = false; // Set to false
    private Shotgun playerShotgun;

    // Aiming system variables
    protected double aimAngle = 0;
    protected double mousePosX = 0;
    protected double mousePosY = 0;

    // Ammo Unlocks
    protected boolean hasSingleAmmo = false;
    protected boolean hasTwelveAmmo = false;
    protected boolean hasCannonAmmo = false;

    // Recoil Forces By Ammo
    protected float singleAmmoRecoil = 12f;
    protected float twelveAmmoRecoil = 30.0f;
    protected float cannonAmmoRecoil = 60.0f;

    public float getCurrentAmmoRecoil(){return singleAmmoRecoil;}

    // Ammo Mode
    String ammoMode = "single"; // Default ammo mode is single

    public Player(SpriteSheet spriteSheet, float x, float y, String startingAnimationName, boolean hasShotgun)
    {
        super(spriteSheet, 0, 0, x, y, startingAnimationName);
        this.hasShotgun = hasShotgun;
        facingDirection = Direction.RIGHT;
        airGroundState = AirGroundState.AIR;
        previousAirGroundState = airGroundState;
        playerState = PlayerState.STANDING;
        previousPlayerState = playerState;
        levelState = LevelState.RUNNING;
        jumpKeyLocked = Keyboard.isKeyDown(JUMP_KEYS);
        if(hasShotgun)
        {
            playerShotgun = new Shotgun(x, y, this);
        }
    }

    public void update()
    {
        moveAmountX = 0;
        moveAmountY = 0;

        // if player is currently playing through level (has not won or lost)
        if (levelState == LevelState.RUNNING)
        {
            handleNoclipToggle();

			if (invincibilityTimer > 0)
			{
				invincibilityTimer--;
			}
			
            if (!isNoclipEnabled)
            {
                if (Keyboard.isKeyDown(CROUCH_KEY))
                {
                    platformDropTimer = PLATFORM_DROP_TICKS;
                }
                else if (platformDropTimer > 0)
                {
                    platformDropTimer--;
                }
            }

            updateFacingFromMouse();

            if (!isNoclipEnabled)
            {
                // Recoil must be applied before velocity is integrated for this frame.
                updateAttack();
            }

            if (isNoclipEnabled)
            {
                handleNoclipMovement();
            }
            else
            {
                applyGravity();

                // Adds horizontal AND vertical recoil/velocity to frame movement
                moveAmountX += velocityX;
                moveAmountY += velocityY;

                // Apply drag to both axes consistently
                velocityX *= drag;
                velocityY *= drag;

                // Prevents infinite sub-pixel slides when velocity nears zero
                if (Math.abs(velocityX) < 0.01f)
                {
                    velocityX = 0;
                }

                // update player's state and current actions, which includes things like determining how much it should move each frame and if its walking or jumping
                do
                {
                    previousPlayerState = playerState;
                    handlePlayerState();
                } while (previousPlayerState != playerState);
            }

            previousAirGroundState = airGroundState;

            if (isNoclipEnabled)
            {
                updateAttack();
            }

            if (isNoclipEnabled)
            {
                moveX(moveAmountX);
                moveY(moveAmountY);
                lastAmountMovedX = moveAmountX;
                lastAmountMovedY = moveAmountY;
            }
            else
            {
                // move player with respect to map collisions based on how much player needs to move this frame
                lastAmountMovedX = super.moveXHandleCollision(moveAmountX);
                lastAmountMovedY = super.moveYHandleCollision(moveAmountY);
            }

            if (!isNoclipEnabled && airGroundState == AirGroundState.AIR && moveAmountY > 0)
            {
                increaseMomentum();
            }

            updateWaterSplash();

            // Updates mouse aim angle and curser position coordinates.
            updateAiming();

            handlePlayerAnimation();

            updateLockedKeys();
            handleDebugDamage();
            handleDebugCoin();
            handleInvincibility();

            // update player's animation
            super.update();
        }

        // if player has beaten level
        else if (levelState == LevelState.LEVEL_COMPLETED)
        {
            updateLevelCompleted();
        }

        // if player has lost level
        else if (levelState == LevelState.PLAYER_DEAD)
        {
            updatePlayerDead();
        }
    }

    private void handleNoclipToggle()
    {
        if (Keyboard.isKeyDown(NOCLIP_KEY) && !keyLocker.isKeyLocked(NOCLIP_KEY))
        {
            keyLocker.lockKey(NOCLIP_KEY);
            isNoclipEnabled = !isNoclipEnabled;
            velocityX = 0;
            velocityY = 0;
            momentumY = 0;
            jumpForce = 0;
            jumpControlled = false;
            waterJump = false;
            airGroundState = AirGroundState.AIR;
            previousAirGroundState = AirGroundState.AIR;
            landingDustPending = false;
            playerState = isNoclipEnabled ? PlayerState.STANDING : PlayerState.JUMPING;
            if (isNoclipEnabled)
            {
                platformDropTimer = 0;
            }
        }
    }

    private void handleNoclipMovement()
    {
        float horizontal = (Keyboard.isKeyDown(MOVE_RIGHT_KEY, Key.RIGHT) ? 1 : 0)
                - (Keyboard.isKeyDown(MOVE_LEFT_KEY, Key.LEFT) ? 1 : 0);
        float vertical = (Keyboard.isKeyDown(CROUCH_KEY, Key.DOWN) ? 1 : 0)
                - (Keyboard.isKeyDown(JUMP_KEYS) || Keyboard.isKeyDown(Key.UP) ? 1 : 0);
        float speed = walkSpeed * NOCLIP_SPEED_MULTIPLIER;

        if (horizontal != 0 && vertical != 0)
        {
            speed *= (float) (1 / Math.sqrt(2));
        }

        moveAmountX = horizontal * speed;
        moveAmountY = vertical * speed;
        velocityX = 0;
        velocityY = 0;
        momentumY = 0;
        airGroundState = AirGroundState.AIR;

        if (vertical != 0)
        {
            playerState = PlayerState.JUMPING;
        }
        else if (horizontal != 0)
        {
            playerState = PlayerState.WALKING;
        }
        else
        {
            playerState = PlayerState.STANDING;
        }
    }

    // add gravity to player, which is a downward force
    protected void applyGravity()
    {
        float effectiveGravity = touchingWater ? gravity * 0.35f : gravity;
        float effectiveMomentum = touchingWater ? momentumY * 0.4f : momentumY;
        moveAmountY += effectiveGravity + effectiveMomentum;
    }

    // based on player's current state, call appropriate player state handling method
    protected void handlePlayerState()
    {
        switch (playerState)
        {
            case STANDING:
                playerStanding();
                break;
            case WALKING:
                playerWalking();
                break;
            case CROUCHING:
                playerCrouching();
                break;
            case JUMPING:
                playerJumping();
                break;
        }
    }

    // player STANDING state logic
    protected void playerStanding()
    {
        // if walk left or walk right key is pressed, player enters WALKING state
        if (Keyboard.isKeyDown(MOVE_LEFT_KEY) || Keyboard.isKeyDown(MOVE_RIGHT_KEY))
        {
            playerState = PlayerState.WALKING;
        }

        // if jump key is pressed, player enters JUMPING state
        else if (Keyboard.isKeyDown(JUMP_KEYS) && !jumpKeyLocked)
        {
            startJump();
        }

        // if crouch key is pressed, player enters CROUCHING state
        else if (Keyboard.isKeyDown(CROUCH_KEY))
        {
            playerState = PlayerState.CROUCHING;
        }
    }

    // velocity is moved by before drag shrinks it, so the cap is raised by 1/drag to make walkSpeed the real top speed
    protected float getMaxVelocityX()
    {
        float baseMax = drag > 0 ? walkSpeed / drag : walkSpeed;
        return touchingWater ? baseMax * WATER_MOVEMENT_MULTIPLIER : baseMax;
    }

    // player WALKING state logic
    protected void playerWalking()
    {
        float effectiveAcceleration = touchingWater ? acceleration * WATER_MOVEMENT_MULTIPLIER : acceleration;
        // if walk left key is pressed, move player to the left
        if (Keyboard.isKeyDown(MOVE_LEFT_KEY))
        {
            velocityX -= effectiveAcceleration;
            if (velocityX < -getMaxVelocityX())
            {
                velocityX = -getMaxVelocityX();
            }
        }

        // if walk right key is pressed, move player to the right
        else if (Keyboard.isKeyDown(MOVE_RIGHT_KEY))
        {
            velocityX += effectiveAcceleration;
            if (velocityX > getMaxVelocityX())
            {
                velocityX = getMaxVelocityX();
            }
        }

        if (Keyboard.isKeyUp(MOVE_LEFT_KEY) && Keyboard.isKeyUp(MOVE_RIGHT_KEY) && Math.abs(velocityX) < 0.01f)
        {
            playerState = PlayerState.STANDING;
        }

        // if jump key is pressed, player enters JUMPING state
        if (Keyboard.isKeyDown(JUMP_KEYS) && !jumpKeyLocked)
        {
            startJump();
        }

        // if crouch key is pressed,
        else if (Keyboard.isKeyDown(CROUCH_KEY))
        {
            playerState = PlayerState.CROUCHING;
        }
    }

    // player CROUCHING state logic
    protected void playerCrouching()
    {
        // if crouch key is released, player enters STANDING state
        if (Keyboard.isKeyUp(CROUCH_KEY))
        {
            playerState = PlayerState.STANDING;
        }

        // if jump key is pressed, player enters JUMPING state
        if (Keyboard.isKeyDown(JUMP_KEYS) && !jumpKeyLocked)
        {
            startJump();
        }
    }

    private void startJump()
    {
        jumpKeyLocked = true;
        playerState = PlayerState.JUMPING;
        AudioManager.getInstance().playSoundEffect("jump.wav");
        waterJump = touchingWater;

        if (touchingWater)
        {
            jumpControlled = true;
            jumpForce = jumpHeight * WATER_JUMP_SPEED_MULTIPLIER;
            momentumY = 0;
            velocityY = 0;
            landingDustPending = false;
        }
    }

    private float getCurrentJumpDegrade()
    {
        // A slower rise needs a longer-lasting force to preserve the jump's height.
        return waterJump
                ? jumpDegrade * WATER_JUMP_DEGRADE_MULTIPLIER
                : jumpDegrade;
    }

    // player JUMPING state logic
    protected void playerJumping()
    {
        float effectiveAcceleration = touchingWater ? acceleration * WATER_MOVEMENT_MULTIPLIER : acceleration;
        // if last frame player was on ground and this frame player is still on ground, the jump needs to be setup
        if (previousAirGroundState == AirGroundState.GROUND && airGroundState == AirGroundState.GROUND)
        {

            // sets animation to a JUMP animation based on which way player is facing
            currentAnimationName = facingDirection == Direction.RIGHT ? "JUMP_RIGHT" : "JUMP_LEFT";

            // player is set to be in air and then player is sent into the air
            airGroundState = AirGroundState.AIR;
            landingDustPending = true;
            fallApexY = getY();
            spawnJumpDust(false);
            jumpControlled = true;
            waterJump = touchingWater;
            jumpForce = jumpHeight * (waterJump ? WATER_JUMP_SPEED_MULTIPLIER : 1f);
            if (jumpForce > 0)
            {
                moveAmountY -= jumpForce;
                jumpForce -= getCurrentJumpDegrade();
                if (jumpForce < 0)
                {
                    jumpForce = 0;
                }
            }
        }

        // if player is in air (currently in a jump) and has more jumpForce, continue sending player upwards
        else if (airGroundState == AirGroundState.AIR)
        {
            if (touchingWater && Keyboard.isKeyDown(JUMP_KEYS) && !jumpKeyLocked)
            {
                startJump();
            }

            if (jumpControlled)
            {
                // jump key released while still rising: cut the upward force so a short press gives a short hop
                if (jumpControlled && jumpCutForce > 0 && !Keyboard.isKeyDown(JUMP_KEYS) && jumpForce > jumpCutForce)
                {
                    jumpForce = jumpCutForce;
                }

                if (jumpForce > 0)
                {
                    moveAmountY -= jumpForce;
                    jumpForce -= getCurrentJumpDegrade();
                    if (jumpForce < 0)
                    {
                        jumpForce = 0;
                    }
                }
            }

            // allows you to move left and right while in the air
            if (Keyboard.isKeyDown(MOVE_LEFT_KEY))
            {
                velocityX -= effectiveAcceleration;
                if (velocityX < -getMaxVelocityX())
                {
                    velocityX = -getMaxVelocityX();
                }
            }

            else if (Keyboard.isKeyDown(MOVE_RIGHT_KEY))
            {
                velocityX += effectiveAcceleration;
                if (velocityX > getMaxVelocityX())
                {
                    velocityX = getMaxVelocityX();
                }
            }

        }

        // if player last frame was in air and this frame is now on ground, player enters STANDING state
        else if (previousAirGroundState == AirGroundState.AIR && airGroundState == AirGroundState.GROUND)
        {
            playerState = PlayerState.STANDING;
        }
    }

    private void spawnJumpDust(boolean landing)
    {
        if (map == null)
        {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        int particleCount = landing ? random.nextInt(9, 13) : random.nextInt(5, 8);
        float centerX = getX() + getWidth() / 2f;
        float feetY = getY() + getHeight();
        for (int i = 0; i < particleCount; i++)
        {
            PhysicsParticle particle = new PhysicsParticle(
                    centerX + (float) random.nextDouble(-getWidth() * 0.18f, getWidth() * 0.18f),
                    feetY + (float) random.nextDouble(-0.75, 0.25),
                    (float) random.nextDouble(5.5, 8.5),
                    JUMP_DUST_COLOR);
            particle.setVelocity(
                    (float) random.nextDouble(-0.9, 0.9),
                    (float) -random.nextDouble(landing ? 0.9 : 0.45, landing ? 1.8 : 1.1));
            particle.setGravity(0, 0.08f);
            particle.setDrag(0.08f);
            particle.setLifetimeFrames(random.nextInt(16, 23));
            particle.setFadesOut(true);
            particle.setShrinksToNothing(true);
            map.addParticle(particle);
        }
    }

    private void updateWaterSplash()
    {
        if (map == null)
        {
            return;
        }

        Rectangle bounds = getBounds();
        int tileWidth = map.getTileset().getScaledSpriteWidth();
        int tileHeight = map.getTileset().getScaledSpriteHeight();
        int firstTileX = (int) Math.floor(bounds.getX1() / tileWidth);
        int lastTileX = (int) Math.floor(bounds.getX2() / tileWidth);
        int firstTileY = (int) Math.floor(bounds.getY1() / tileHeight);
        int lastTileY = (int) Math.floor(bounds.getY2() / tileHeight);
        boolean currentlyTouchingWater = false;

        for (int tileY = firstTileY; tileY <= lastTileY && !currentlyTouchingWater; tileY++)
        {
            for (int tileX = firstTileX; tileX <= lastTileX; tileX++)
            {
                MapTile tile = map.getMapTile(tileX, tileY);
                if (tile != null && tile.getTileType() == TileType.WATER && bounds.intersects(tile.getBounds()))
                {
                    currentlyTouchingWater = true;
                    break;
                }
            }
        }

        if (currentlyTouchingWater && map.getTileset() instanceof HellTileset)
        {
            hurtPlayer(LAVA_DAMAGE);
        }

        if (currentlyTouchingWater && !touchingWater)
        {
            spawnWaterSplash();
            landingDustPending = false;
            if (moveAmountY > 0)
            {
                enterWaterWhileFalling();
            }
        }
        touchingWater = currentlyTouchingWater;
    }

    private void enterWaterWhileFalling()
    {
        if (playerState == PlayerState.JUMPING)
        {
            playerState = PlayerState.STANDING;
            jumpForce = 0;
            jumpControlled = false;
            waterJump = false;
        }
    }

    public boolean isTouchingWater()
    {
        return touchingWater;
    }

    private void spawnWaterSplash()
    {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        float centerX = getX() + getWidth() / 2f;
        float splashY = getY() + getHeight() * 0.68f;

        for (int i = 0; i < 6; i++)
        {
            PhysicsParticle particle = new PhysicsParticle(
                    centerX + (float) random.nextDouble(-8, 8),
                    splashY,
                    (float) random.nextDouble(12, 18),
                    Color.WHITE);
            particle.setVelocity(
                    (float) random.nextDouble(-2.5, 2.5),
                    (float) -random.nextDouble(2.5, 5.0));
            particle.setGravity(0, 0.24f);
            particle.setDrag(0.04f);
            particle.setLifetimeFrames(random.nextInt(30, 43));
            particle.setFadesOut(true);
            particle.setShrinksToNothing(true);
            map.addParticle(particle);
        }
    }

    // while player is in air, this is called, and will increase momentumY by a set amount until player reaches terminal velocity
    protected void increaseMomentum()
    {
        momentumY += momentumYIncrease;
        if (momentumY > terminalVelocityY)
        {
            momentumY = terminalVelocityY;
        }
    }

    protected void updateLockedKeys()
    {
        // unlock jump once none of the jump keys are still being held down
        if (!Keyboard.isKeyDown(JUMP_KEYS))
        {
            jumpKeyLocked = false;
        }

        if (Keyboard.isKeyUp(DAMAGE_KEY))
        {
            keyLocker.unlockKey(DAMAGE_KEY);
        }

        if (Keyboard.isKeyUp(DEBUG_COIN_KEY))
        {
            keyLocker.unlockKey(DEBUG_COIN_KEY);
        }
        
        if (Keyboard.isKeyUp(INVINCIBILITY_KEY))
		{
			
		keyLocker.unlockKey(INVINCIBILITY_KEY);
		}

        if (Keyboard.isKeyUp(NOCLIP_KEY))
        {
            keyLocker.unlockKey(NOCLIP_KEY);
        }
        
    }

    protected void handleDebugDamage()
    {
        if (Keyboard.isKeyDown(DAMAGE_KEY) && !keyLocker.isKeyLocked(DAMAGE_KEY))
        {
            keyLocker.lockKey(DAMAGE_KEY);
            health--;
            playHurtSound();

            if (health <= 0)
            {
                health = 0;
                temporaryHearts = 0;
                levelState = LevelState.PLAYER_DEAD;
            }
        }
    }

    protected void handleDebugCoin()
    {
        if (Keyboard.isKeyDown(DEBUG_COIN_KEY) && !keyLocker.isKeyLocked(DEBUG_COIN_KEY))
        {
            keyLocker.lockKey(DEBUG_COIN_KEY);
            coins++;
        }
    }

	protected void handleInvincibility()
	{
		if (Keyboard.isKeyDown(INVINCIBILITY_KEY) && !keyLocker.isKeyLocked(INVINCIBILITY_KEY))
		{
			keyLocker.lockKey(INVINCIBILITY_KEY);
			isInvincible = !isInvincible;
		}
	}

    // handles starting/updating/ending the melee attack based on left mouse button input
    protected void updateAttack()
    {
		 updateShotgunOwnership();
		
        if (Mouse.isLeftButtonDown() && !attackButtonLocked && !isAttacking)
        {
            attackButtonLocked = true;
            isAttacking = true;
            attackTimer = ATTACK_DURATION;
            HasHitEnemy = false;
            
            float cameraX = map.getCamera().getX();
		    float cameraY = map.getCamera().getY();

			float mouseX = Mouse.getGameMouseX()  + cameraX;
			float mouseY = Mouse.getGameMouseY() + cameraY;
	
			float spawnX;
			boolean shotFired = false;

			if (facingDirection == Direction.RIGHT)
			{
			spawnX = getX() + getWidth() + 70;
			} else {
			spawnX = getX() - 70;
		    }
            if(playerCanShootShotgun()) {
                getShotgun().updateLastFiredGunAimAngle();
                switch (ammoMode) {
                    case "single":
                        if (hasSingleAmmo) {
                            AudioManager.getInstance().playSoundEffect("shotgun.wav");
                            shootSingleShot(mouseX, mouseY);
                            shotFired = true;
                        }
                        
                        break;
                    case "twelve":
                        if (hasTwelveAmmo) {
                            AudioManager.getInstance().playSoundEffect("shotgun.wav");
                            System.out.println("Firing twelve ammo");
                        for (Enemy bullet : getShotgun().shootTwelveShot()) {
                            map.addEnemy(bullet);
                        }
                        shotFired = true;
                        // Applies recoil to the character
                        applyRecoil(twelveAmmoRecoil, mouseX, mouseY);
                        }
                        break;
                    case "cannon":
                        if (hasCannonAmmo) {
                            AudioManager.getInstance().playSoundEffect("shotgun.wav");
                            shootCannonBall(mouseX, mouseY);
                            shotFired = true;
                        }
                        break;
                }
            if (shotFired) {
                getShotgun().spawnShotSmoke();
                shotgunPumpPending = true;
            }
            //shotgunAttackTimer = SHOTGUN_ATTACK_COOLDOWN;
            switch (ammoMode) {
				case "single":
				shotgunAttackTimer = SINGLE_AMMO_COOLDOWN;
				break;
				case "twelve":
				shotgunAttackTimer = TWELVE_AMMO_COOLDOWN;
				break;
				case "cannon":
				shotgunAttackTimer = CANNON_AMMO_COOLDOWN;
				break;
				}
           
            getShotgun().playShootAnimation();
            }    
        }


        if (Mouse.isLeftButtonUp())
        {
            attackButtonLocked = false;
        }

        if (isAttacking)
        {
            updateAttackBoxLocation();
            if  (!hasShotgun) {
                checkAttackCollisions(); // Does melee attack when the player doesn't have the shotgun
            }
            attackTimer--;
            if (attackTimer <= 0)
            {
                isAttacking = false;
                attackBox = null;
            }
        }
        if(!playerCanShootShotgun()) {
            shotgunAttackTimer--;
            if (shotgunAttackTimer == 0 && shotgunPumpPending) {
                AudioManager.getInstance().playSoundEffect("shotgunpump.wav");
                shotgunPumpPending = false;
            }
        }
    }

    protected void ChangeAmmoMode() {
        if (Keyboard.isKeyDown(Key.ONE)) {
            ammoMode = "single";
        } else if (Keyboard.isKeyDown(Key.TWO)) {
            ammoMode = "twelve";
        } else if (Keyboard.isKeyDown(Key.THREE)) {
            ammoMode = "cannon";
        }
    }
    public float getCurrentAmmoModeRecoilValue() {
        switch (ammoMode) {
            case "single":
                if (hasSingleAmmo) {
                    return singleAmmoRecoil;
                }
                break;
            case "twelve":
                if (hasTwelveAmmo) {
                    return twelveAmmoRecoil;
                }
                break;
            case "cannon":
                if (hasCannonAmmo) {
                    return cannonAmmoRecoil;
                }
                break;
        }
        return 0;
    }

    public boolean playerCanShootShotgun() {
        return (hasShotgun && getShotgun() != null && shotgunAttackTimer <= 0);
    }

    // positions the attack hitbox right in front of the player based on which way it's facing
    protected void updateAttackBoxLocation()
    {
        Rectangle bounds = getBounds();

        // anchor off the full sprite frame (getX()/getWidth()) rather than the narrower hurtbox (bounds).
        // the hurtbox isn't re-centered when the sprite is flipped for facing left, so using it here would put
        // the attack box a different distance from the player depending on facing direction. the full sprite
        // frame is always the same size and position on both sides, so this keeps the overlap symmetrical.
        float attackX = facingDirection == Direction.RIGHT
                ? getX() + getWidth() - ATTACK_OVERLAP
                : getX() + ATTACK_OVERLAP - ATTACK_WIDTH;
        float attackY = bounds.getY1();

        if (attackBox == null)
        {
            attackBox = new Rectangle(attackX, attackY, ATTACK_WIDTH, Math.round(bounds.getHeight()));
        } else
        {
            attackBox.setLocation(attackX, attackY);
        }
    }

    // MELEE ATTACK kills any enemy currently touching the attack hitbox
    protected void checkAttackCollisions()
    {
        if (map == null || attackBox == null || HasHitEnemy)
        {
            return;
        }

        for (Enemy enemy : map.getActiveEnemies())
        {
            if (enemy.getMapEntityStatus() == MapEntityStatus.ACTIVE 
            && !(enemy instanceof GunPOne)
            && !(enemy instanceof GunPTwelveShot)
            && attackBox.intersects(enemy)
            && (!(enemy instanceof FinalBoss) || ((FinalBoss) enemy).isDamageTargetHitBy(attackBox)))
            {
                //enemy.setMapEntityStatus(MapEntityStatus.REMOVED);
                if (enemy instanceof IDamagable) {
					((IDamagable) enemy).takeDamage(30);
					HasHitEnemy = true;
                    if(!(enemy instanceof Turret)){
                        float amountMovedXIN = (this.getFacingDirection() == Direction.RIGHT) ? ATTACK_PUSHBACK_FORCE : -ATTACK_PUSHBACK_FORCE;
                        enemy.PushObjectX(amountMovedXIN);
                    }
					return;
					}
            }
        }
        
    }

    // anything extra the player should do based on interactions can be handled here
    protected void handlePlayerAnimation()
    {
        // if player is currently doing a mouse-triggered melee attack, the attack animation takes priority over
        // whatever movement animation would otherwise play (standing, walking, etc.)
        if (isAttacking)
        {
            this.currentAnimationName = facingDirection == Direction.RIGHT ? "ATTACK_RIGHT" : "ATTACK_LEFT";
        } else if (playerState == PlayerState.STANDING)
        {
            // sets animation to a STAND animation based on which way player is facing
            this.currentAnimationName = facingDirection == Direction.RIGHT ? "STAND_RIGHT" : "STAND_LEFT";

            // handles putting goggles on when standing in water
            // checks if the center of the player is currently touching a water tile
            int centerX = Math.round(getBounds().getX1()) + Math.round(getBounds().getWidth() / 2f);
            int centerY = Math.round(getBounds().getY1()) + Math.round(getBounds().getHeight() / 2f);
            MapTile currentMapTile = map.getTileByPosition(centerX, centerY);
            if (currentMapTile != null && currentMapTile.getTileType() == TileType.WATER)
            {
                this.currentAnimationName = facingDirection == Direction.RIGHT ? "SWIM_STAND_RIGHT" : "SWIM_STAND_LEFT";
            }
        } else if (playerState == PlayerState.WALKING)
        {
            // sets animation to a WALK animation based on which way player is facing
            this.currentAnimationName = facingDirection == Direction.RIGHT ? "WALK_RIGHT" : "WALK_LEFT";
        } else if (playerState == PlayerState.CROUCHING)
        {
            // sets animation to a CROUCH animation based on which way player is facing
            this.currentAnimationName = facingDirection == Direction.RIGHT ? "CROUCH_RIGHT" : "CROUCH_LEFT";
        } else if (playerState == PlayerState.JUMPING)
        {
            // if player is moving upwards, set player's animation to jump. if player moving downwards, set animation to fall
            if (lastAmountMovedY <= 0)
            {
                this.currentAnimationName = facingDirection == Direction.RIGHT ? "JUMP_RIGHT" : "JUMP_LEFT";
            } else if (touchingWater)
            {
                this.currentAnimationName = facingDirection == Direction.RIGHT ? "SWIM_STAND_RIGHT" : "SWIM_STAND_LEFT";
            } else
            {
                this.currentAnimationName = facingDirection == Direction.RIGHT ? "FALL_RIGHT" : "FALL_LEFT";
            }
        }
    }

    @Override
    public void onEndCollisionCheckX(boolean hasCollided, Direction direction, MapEntity entityCollidedWith)
    {
        if (hasCollided)
        {
            velocityX = 0;
        }

        if (levelState == LevelState.RUNNING && map != null)
        {
            float maxX = Math.max(0, map.getEndBoundX() - getWidth());
            if (getX() < 0 || getX() > maxX)
            {
                setX(Math.max(0, Math.min(getX(), maxX)));
                velocityX = 0;
            }
        }
    }

    @Override
    public void onEndCollisionCheckY(boolean hasCollided, Direction direction, MapEntity entityCollidedWith)
    {
        // if player collides with a map tile below it, it is now on the ground
        // if player does not collide with a map tile below, it is in air
        if (direction == Direction.DOWN)
        {
            if (hasCollided)
            {
                if (previousAirGroundState == AirGroundState.AIR && landingDustPending)
                {
                    if (!touchingWater)
                    {
                        spawnJumpDust(true);
                        float fallDistance = Math.max(0, getY() - fallApexY);
                        float landingGainDb = -40 + Math.min(fallDistance / 160f, 1f) * 20f;
                        AudioManager.getInstance().playSoundEffect("land.wav", landingGainDb);
                    }
                    landingDustPending = false;
                }
                momentumY = 0;
                velocityY = 0;
                airGroundState = AirGroundState.GROUND;
                recoilY = 0;
                jumpForce = 0;
                jumpControlled = false;
                waterJump = false;
            } else
            {
                if (!touchingWater && previousAirGroundState == AirGroundState.GROUND && !landingDustPending)
                {
                    landingDustPending = true;
                    fallApexY = getY();
                }
                if (!touchingWater && landingDustPending)
                {
                    fallApexY = Math.min(fallApexY, getY());
                }
                if (touchingWater)
                {
                    landingDustPending = false;
                    enterWaterWhileFalling();
                } else
                {
                    playerState = PlayerState.JUMPING;
                }
                airGroundState = AirGroundState.AIR;
            }
        }

        // if player collides with map tile upwards, it means it was jumping and then hit into a ceiling -- immediately stop upwards jump velocity
        else if (direction == Direction.UP)
        {
            if (hasCollided)
            {
                jumpForce = 0;
                jumpControlled = false;
                recoilY = 0;
                momentumY = 0;
                velocityY = 0;
                waterJump = false;
            }
        }
    }

    // used by tile collision: while true, jump-through platforms don't stop the player from falling
    public boolean isDroppingThroughPlatforms()
    {
        return platformDropTimer > 0;
    }

    public void setPlayerHealth(int playerHealth){ this.health = playerHealth; }
    public int getHealth(){ return health; }

    public int getMaxHealth(){ return maxHealth; }
    
    public void setInvincible(boolean invincible) { isInvincible = invincible; }

    public void addTemporaryHeart() {
		temporaryHearts++;
	}
	
	public int getTemporaryHearts() {
		return temporaryHearts;
	}
	public void setTemporaryHearts(int temporaryHearts) {
		this.temporaryHearts = temporaryHearts;
	}
    
    public void setMaxHealth(int newMaxHealth) {maxHealth = newMaxHealth;}
    public void hurtPlayer(int damage)
    {
        if (!isInvincible && invincibilityTimer <= 0)
        {
            if (damage > 0 && temporaryHearts > 0) {
				temporaryHearts = Math.max(0, temporaryHearts - damage);			} else {
				health = Math.max(0, health - damage);
			}
			
            invincibilityTimer = INVINCIBILITY_DURATION;
            
            if (damage > 0)
            {
                playHurtSound();
                spawnDamageParticles();
            }
            if (health == 0)
            {
				temporaryHearts = 0;
                levelState = LevelState.PLAYER_DEAD;
            }
        }
    }

    // other entities can call this method to hurt the player
    public void hurtPlayer(MapEntity mapEntity)
    {
        if (!isInvincible && invincibilityTimer <= 0)
        {
            // if map entity is an enemy, remove one health
            if (mapEntity instanceof Enemy)
            {
                if (temporaryHearts > 0) {
					temporaryHearts--;
					} else {
						health--;
					}
                
                invincibilityTimer = INVINCIBILITY_DURATION;
                playHurtSound();
                spawnDamageParticles();
                float playerCenterX = getX() + getWidth() / 2f;
                float playerCenterY = getY() + getHeight() / 2f;
                float sourceCenterX = mapEntity.getX() + mapEntity.getWidth() / 2f;
                float sourceCenterY = mapEntity.getY() + mapEntity.getHeight() / 2f;
                applyRecoilVector(
                        playerCenterX - sourceCenterX,
                        playerCenterY - sourceCenterY,
                        ATTACK_PUSHBACK_FORCE);

                if (health <= 0)
                {
                    health = 0;
                    temporaryHearts = 0;
                    levelState = LevelState.PLAYER_DEAD;
                }
            }
        }
    }

    private void spawnDamageParticles()
    {
        if (map == null)
        {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        PhysicsParticle particle = new PhysicsParticle(
                getX() + getWidth() / 2f + (float) random.nextDouble(-2, 2),
                getY() + getHeight() / 2f + (float) random.nextDouble(-2, 2),
                (float) random.nextDouble(3, 5),
                BLOOD_COLOR);
        particle.setVelocity((float) random.nextDouble(-3.2, 3.2), (float) random.nextDouble(-5.8, -2.6));
        particle.setGravity(0, 0.18f);
        particle.setLifetimeFrames(60);
        map.addParticle(particle);
    }

    public void killPlayer() {
        if (!isInvincible) {
			temporaryHearts = 0;
            levelState = LevelState.PLAYER_DEAD;
        }
    }

    // other entities can call this to tell the player they beat a level
    public void completeLevel()
    {
        levelState = LevelState.LEVEL_COMPLETED;
    }

    // if player has beaten level, this will be the update cycle
    public void updateLevelCompleted()
    {
        // if player is not on ground, player should fall until it touches the ground
        if (airGroundState != AirGroundState.GROUND && map.getCamera().containsDraw(this))
        {
            currentAnimationName = "FALL_RIGHT";
            applyGravity();
            increaseMomentum();
            super.update();
            moveYHandleCollision(moveAmountY);
        }
        // move player to the right until it walks off screen
        else if (map.getCamera().containsDraw(this))
        {
            currentAnimationName = "WALK_RIGHT";
            super.update();
            moveXHandleCollision(walkSpeed);
        } else
        {
            // tell all player listeners that the player has finished the level
            for (PlayerListener listener : listeners)
            {
                listener.onLevelCompleted();
            }
        }
    }

    private void playHurtSound()
    {
        int soundNumber = ThreadLocalRandom.current().nextInt(1, 4);
        AudioManager.getInstance().playSoundEffect("hurt" + soundNumber + ".wav");
    }

    // if player has died, this will be the update cycle
    public void updatePlayerDead()
    {
        if (!deathSoundPlayed)
        {
            int soundNumber = ThreadLocalRandom.current().nextInt(1, 3);
            AudioManager.getInstance().playSoundEffect("bustflesh" + soundNumber + ".wav");
            deathSoundPlayed = true;
        }

        if (deathGibsSpawned)
        {
            if (deathGibFramesRemaining > 0)
            {
                deathGibFramesRemaining--;
            } else if (!deathNotified)
            {
                deathNotified = true;
                for (PlayerListener listener : listeners)
                {
                    listener.onDeath();
                }
            }
            return;
        }

        // change player animation to DEATH
        if (!currentAnimationName.startsWith("DEATH"))
        {
            if (facingDirection == Direction.RIGHT)
            {
                currentAnimationName = "DEATH_RIGHT";
            } else
            {
                currentAnimationName = "DEATH_LEFT";
            }
            super.update();
        }
        // if death animation not on last frame yet, continue to play out death animation
        else if (currentFrameIndex != getCurrentAnimation().length - 1)
        {
            super.update();
        }
        // Spawn the gib effect after the death pose has finished.
        else if (currentFrameIndex == getCurrentAnimation().length - 1)
        {
            spawnDeathGibs();
            deathGibsSpawned = true;
            deathGibFramesRemaining = DEATH_GIB_LIFETIME;
        }
    }

    private void spawnDeathGibs()
    {
        if (map == null)
        {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        float centerX = getX() + getWidth() / 2f;
        float centerY = getY() + getHeight() / 2f;
        for (String imagePath : DEATH_GIB_IMAGES)
        {
            spawnDeathGib(imagePath, centerX, centerY, random);
        }
        if (hasShotgun)
        {
            spawnDeathGib(DEATH_GUN_GIB_IMAGE, centerX, centerY, random);
        }
    }

    private void spawnDeathGib(String imagePath, float centerX, float centerY, ThreadLocalRandom random)
    {
        PhysicsParticle particle = new PhysicsParticle(centerX, centerY, ImageLoader.load(imagePath));
        particle.setVelocity((float) random.nextDouble(-3.2, 3.2),
                (float) random.nextDouble(-5.8, -2.6));
        particle.setGravity(0, 0.18f);
        particle.setSpinDegreesPerFrame((float) random.nextDouble(-12, 12));
        particle.setLifetimeFrames(DEATH_GIB_LIFETIME);
        map.addParticle(particle);
    }
    

    public void collectCoin()
    {
		coins++;
        int chime = ThreadLocalRandom.current().nextInt(1, 4);
        AudioManager.getInstance().playSoundEffect("chime" + chime + ".wav");
	}

    public int getCoins()
	{
		return coins;
	}

    public void setCoins(int coins)
    {
        this.coins = coins;
    }



    public PlayerState getPlayerState()
    {
        return playerState;
    }

    public void setPlayerState(PlayerState playerState)
    {
        this.playerState = playerState;
    }

    public AirGroundState getAirGroundState()
    {
        return airGroundState;
    }

    public Direction getFacingDirection()
    {
        return facingDirection;
    }

    public Rectangle getAttackBox()
    {
        return attackBox;
    }

    public void setFacingDirection(Direction facingDirection)
    {
        this.facingDirection = facingDirection;
    }

    public void setLevelState(LevelState levelState)
    {
        this.levelState = levelState;
    }

    public boolean isDeathGibsSpawned()
    {
        return deathGibsSpawned;
    }

    public void addListener(PlayerListener listener)
    {
        listeners.add(listener);
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler)
    {
        if (deathGibsSpawned)
        {
            return;
        }

        float alpha = getDrawAlpha();
        if (alpha < 1f) {
            graphicsHandler.setAlpha(alpha);
        }
        try {
            super.draw(graphicsHandler);
        } finally {
            if (alpha < 1f) {
                graphicsHandler.setAlpha(1f);
            }
        }
        // attack box is intentionally not drawn -- it's only used for collision detection against enemies
    }

    float getDrawAlpha() {
        return invincibilityTimer > 0 && (invincibilityTimer / 6) % 2 == 1 ? 0.5f : 1f;
    }

    protected void updateFacingFromMouse() {
        if (map == null) return;

        Rectangle bounds = getBounds();
        float playerScreenX = bounds.getX1() + (bounds.getWidth() / 2f) - map.getCamera().getX();
        float mouseScreenX = Mouse.getGameMouseX();

        if (mouseScreenX < playerScreenX) {
            facingDirection = Direction.LEFT;
        } else if (mouseScreenX > playerScreenX) {
            facingDirection = Direction.RIGHT;
        }
    }

    protected void updateAiming() {
        if (map == null) return;

        // Convert mouse screen position to world coordinates using Camera
        float cameraX = map.getCamera().getX();
        float cameraY = map.getCamera().getY();
        mousePosX = Mouse.getGameMouseX() + cameraX;
        mousePosY = Mouse.getGameMouseY() + cameraY;

        // Get player center in screen coordinates
        Rectangle bounds = getBounds();
        float playerScreenX = bounds.getX1() + (bounds.getWidth() / 2f) - cameraX;
        float playerScreenY = bounds.getY1() + (bounds.getHeight() / 2f) - cameraY;

        // Calculate angle from player to mouse cursor
        aimAngle = Mouse.getAngleTo(playerScreenX, playerScreenY);
    }

    public boolean hasShotgun(){
        return hasShotgun;
    }
    public Shotgun getShotgun(){
        return playerShotgun;
    }

    // Ammo unlock methods
    public void unlockSingleAmmo() {
        hasSingleAmmo = true;
    }

    public void unlockTwelveAmmo() {
        hasTwelveAmmo = true;
    }

    public void unlockCannonAmmo() {
        hasCannonAmmo = true;
    }

    public boolean isSingleAmmoUnlocked() {
        return hasSingleAmmo;
    }

    public boolean isTwelveAmmoUnlocked() {
        return hasTwelveAmmo;
    }

    public boolean isCannonAmmoUnlocked() {
        return hasCannonAmmo;
    }
    
    public int getSingleAmmoDamage() {
		return singleAmmoDamage;
	}

	public int getTwelveAmmoDamage() {
		return twelveAmmoDamage;
	}

	public int getCannonAmmoDamage() {
		return cannonAmmoDamage;
	}
	
	public void increaseSingleAmmoDamage(int amount) {
		singleAmmoDamage += amount;
	}

	public void increaseTwelveAmmoDamage(int amount) {
		twelveAmmoDamage += amount;
	}

	public void increaseCannonAmmoDamage(int amount) {
		cannonAmmoDamage += amount;
	}
    
    
    protected void updateShotgunOwnership() {
		if (hasSingleAmmo || hasTwelveAmmo || hasCannonAmmo) {
			hasShotgun = true;
			if (playerShotgun == null) {
				playerShotgun = new Shotgun(getX(), getY(), this);
			}
		}
	}

    public void applyRecoil(float recoilForce, float targetX, float targetY)
    {
        float[] barrelPosition = getShotgun().getCurrentGunBarrelEndPixelPosition();
        float recoilDirectionX = barrelPosition[0] - targetX;
        float recoilDirectionY = barrelPosition[1] - targetY;
        applyRecoilVector(recoilDirectionX, recoilDirectionY, recoilForce);
    }

    private void applyRecoilVector(float recoilDirectionX, float recoilDirectionY, float recoilForce)
    {
        float directionLength = (float) Math.hypot(recoilDirectionX, recoilDirectionY);

        if (directionLength == 0)
        {
            return;
        }

        recoilX = recoilDirectionX / directionLength * recoilForce;
        recoilY = recoilDirectionY / directionLength * recoilForce;

        this.velocityX += recoilX;
        this.velocityY += recoilY;
        System.out.println("Force passed: " + recoilForce + "| Recoil X: " + recoilX + " | Recoil Y: " + recoilY);


        this.momentumY = 0;

        if (recoilY < 0 && airGroundState == AirGroundState.GROUND)
        {
            this.airGroundState = AirGroundState.AIR;
            this.playerState = PlayerState.JUMPING;
        }
        //old recoil system
       /* // Angle Calculation
        double recoilAngle = -aimAngle;

        // Polar Vector Calculations
        recoilX = (float) Math.cos(recoilAngle) * recoilForce;
        recoilY = (float) -Math.sin(recoilAngle) * recoilForce;

        this.velocityX += recoilX;
        this.velocityY += recoilY;

        //old still semi-function jump recoil
        if (recoilY < 0)
        {
            this.jumpForce += Math.abs(recoilY);
            this.jumpControlled = false; // a recoil boost isn't affected by the jump key
        }
        else
        {
            this.momentumY += recoilY;
        }

        if(recoilY < 0 && airGroundState == AirGroundState.GROUND)
        {
            this.airGroundState = AirGroundState.AIR;
            this.playerState = PlayerState.JUMPING;
        }*/
    }

    public void pickupShotgun() {
        hasShotgun = true;
        playerShotgun = new Shotgun(x,y, this);
    }

    private void shootSingleShot(float mouseX, float mouseY) {
        GunPOne gunPOne = new GunPOne(
                            new Point(getShotgun().getCurrentGunBarrelEndPixelPosition()[0],
                                    getShotgun().getCurrentGunBarrelEndPixelPosition()[1]),
                                    0,
                            mouseX,
                            mouseY
                        );
                        map.addEnemy(gunPOne);

                        // Applies recoil to the character
                        applyRecoil(singleAmmoRecoil, mouseX, mouseY);
                        System.out.println("Firing single ammo");
    }

    private void shootCannonBall(float mouseX, float mouseY) {
        GunPCannonBall gunPCannonBall = new GunPCannonBall(
                                new Point(getShotgun().getCurrentGunBarrelEndPixelPosition()[0],
                                        getShotgun().getCurrentGunBarrelEndPixelPosition()[1]),
                                mouseX,
                                mouseY  
                        );
                        map.addEnemy(gunPCannonBall);
                        applyRecoil(cannonAmmoRecoil, mouseX, mouseY);
                        System.out.println("Firing cannon ammo");
    }

    public String getAmmoMode() {
        return ammoMode;
    }

    // Uncomment this to have game draw player's bounds to make it easier to visualize
    /*
    public void drawBoundsForDebug(GraphicsHandler graphicsHandler) {
        drawBounds(graphicsHandler, new Color(255, 0, 0, 100));
    }
    */
}