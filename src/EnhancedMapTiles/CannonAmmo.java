package EnhancedMapTiles;

import Level.Player;
import Utils.Point;

public class CannonAmmo extends Ammo {

    public CannonAmmo(Point location) {
        super(location, "Resources/ammocannon.png", 1.4f);
    }
    
    @Override
    public void update(Player player)
    {
        if (intersects(player))
        {
            player.unlockCannonAmmo();
        }

        super.update(player);
    }
    
}
