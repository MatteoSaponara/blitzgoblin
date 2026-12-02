package EnhancedMapTiles;

import Level.Player;
import Utils.Point;

public class SingleAmmo extends Ammo {

    public SingleAmmo(Point location) {
        super(location, "Resources/SingleAmmo.png");
    }
    
    @Override
    public void update(Player player)
    {
        if (intersects(player))
        {
            player.unlockSingleAmmo();
        }

        super.update(player);
    }
}
