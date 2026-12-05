package Enemies;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.SpriteSheet;
import Interfaces.IArmored;
import Interfaces.IBullet;
import Interfaces.IDamagable;
import Level.Enemy;
import Level.MapEntity;
import Level.MapEntityStatus;
import Level.Player;
import Utils.Direction;
import Utils.Point;

import java.util.HashMap;

public class GunPTwelveShot extends Enemy implements IBullet {
    private float movementSpeed;
    private float distanceTraveled;
    private float maxDistance;

    private float moveX;
    private float moveY;

    public GunPTwelveShot(Point spawnPoint, float targetX, float targetY) {
        super(spawnPoint.x-(3*4), spawnPoint.y-(3*4),
                new SpriteSheet(ImageLoader.load("Bullet1.png"), 7, 7),"DEFAULT");

        movementSpeed = 12f;
        maxDistance = 3000f;
        distanceTraveled = 0;

        float dx = targetX - spawnPoint.x;
        float dy = targetY - spawnPoint.y;

        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance != 0) {
            moveX = dx / distance * movementSpeed;
            moveY = dy / distance * movementSpeed;
        }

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
                    enemy.getMapEntityStatus() == MapEntityStatus.ACTIVE 
                    && !(enemy instanceof GunPTwelveShot)
                    && (!(enemy instanceof HeroEnemy) || ((HeroEnemy) enemy).canBeShot())
                    && this.intersects(enemy)
                    && (!(enemy instanceof FinalBoss) || ((FinalBoss) enemy).isDamageTargetHitBy(this))) {
                if (enemy instanceof IDamagable) {
                    if(!(enemy instanceof IArmored)) {
                        ((IDamagable) enemy).takeDamage(player.getTwelveAmmoDamage());
                        this.mapEntityStatus = MapEntityStatus.REMOVED;
                    }
                    if(player.hasShotgun() && !(enemy instanceof Turret || enemy instanceof Lever)){ //applying projectile force to enemy
                        float amountMovedXIN, amountMovedYIN;
                        //recoil is divided by 12 because there are 12 separate projectiles
                        amountMovedXIN = (float)((player.getCurrentAmmoModeRecoilValue()/12) * (Math.cos(player.getShotgun().getLastFiredGunAimAngle())));
                        amountMovedYIN = (float)((player.getCurrentAmmoModeRecoilValue()/12) * (Math.sin(player.getShotgun().getLastFiredGunAimAngle())));
                        enemy.PushObject(amountMovedXIN, -amountMovedYIN);
                    }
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
                    .withScale(2.5f)
                    .withBounds(0, 0, 7, 7)
                    .build()
            });
        }};
    }
}
