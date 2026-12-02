package Enemies;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import Engine.Mouse;
import GameObject.Frame;
import GameObject.SpriteSheet;
import Interfaces.IBullet;
import Interfaces.IDamagable;
import Interfaces.IArmored;
import Level.Enemy;
import Level.MapEntity;
import Level.MapEntityStatus;
import Level.Player;
import Utils.Direction;
import Utils.Point;

import java.util.HashMap;

public class GunPOne extends Enemy implements IBullet {
    private float movementSpeed;
    private float distanceTraveled;
    private float maxDistance;

    private float moveX;
    private float moveY;

    public GunPOne(Point spawnPoint, int numLayerIN, float targetX, float targetY) {
        super(spawnPoint.x-(3*4), spawnPoint.y-(3*4),
                new SpriteSheet(ImageLoader.load("Bullet1.png"), 16, 16),"DEFAULT");

        movementSpeed = 8f;
        maxDistance = 3000f;
        distanceTraveled = 0;

        float dx = targetX - spawnPoint.x;
        float dy = targetY - spawnPoint.y;

        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance != 0) {
            moveX = dx / distance * movementSpeed;
            moveY = dy / distance * movementSpeed;
        }
        this.numLayer = numLayerIN;
        initialize();
    }

    @Override
    public void update(Player player) {
        if (map == null) {
            return;
        }

        moveXHandleCollision(moveX);
        moveYHandleCollision(moveY);

        distanceTraveled += movementSpeed;
        spawnBulletTrail(moveX, moveY);

        for (Enemy enemy : map.getActiveEnemies()) {
            if (enemy != this &&
                    enemy.getMapEntityStatus() == MapEntityStatus.ACTIVE &&
                    (!(enemy instanceof HeroEnemy) || ((HeroEnemy) enemy).canBeShot()) &&
                    this.intersects(enemy) &&
                    (!(enemy instanceof FinalBoss) || ((FinalBoss) enemy).isDamageTargetHitBy(this))) {
				
                if (enemy instanceof IDamagable) {
                    if(!(enemy instanceof IArmored)) {
                        ((IDamagable) enemy).takeDamage(player.getSingleAmmoDamage());
                        this.mapEntityStatus = MapEntityStatus.REMOVED;
                    }
                    if(player.hasShotgun() && !(enemy instanceof Turret || enemy instanceof Lever)){ //applying projectile force to enemy
                        float amountMovedXIN, amountMovedYIN;
                        amountMovedXIN = (float)(player.getCurrentAmmoModeRecoilValue() * (Math.cos(player.getShotgun().getLastFiredGunAimAngle())));
                        amountMovedYIN = (float)(player.getCurrentAmmoModeRecoilValue() * (Math.sin(player.getShotgun().getLastFiredGunAimAngle())));
                        enemy.PushObject(amountMovedXIN, -amountMovedYIN);
                    }
                    return;
                    
                } else if (enemy instanceof IArmored) {
					this.mapEntityStatus = MapEntityStatus.REMOVED;
					return;
                }
                
                /*
                this.mapEntityStatus = MapEntityStatus.REMOVED;
				enemy.setMapEntityStatus(MapEntityStatus.REMOVED);
				*/
				return;
                
            }
        }

        if (distanceTraveled >= maxDistance) {
            this.mapEntityStatus = MapEntityStatus.REMOVED;
            return;
        }

        super.update();
    }

    @Override
    public void onEndCollisionCheckX(boolean hasCollided, Direction direction, MapEntity entityCollidedWith) {
        if (hasCollided) {
            this.mapEntityStatus = MapEntityStatus.REMOVED;
        }
    }

    @Override
    public void onEndCollisionCheckY(boolean hasCollided, Direction direction, MapEntity entityCollidedWith) {
        if (hasCollided) {
            this.mapEntityStatus = MapEntityStatus.REMOVED;
        }
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("DEFAULT", new Frame[] {
                new FrameBuilder(spriteSheet.getSprite(0, 0))
                    .withScale(1.4f)
                    .withBounds(0, 0, 16, 16)
                    .build()
            });
        }};
    }
}
