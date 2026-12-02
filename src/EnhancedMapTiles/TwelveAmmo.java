package EnhancedMapTiles;

import Level.Player;
import Utils.Point;

public class TwelveAmmo extends Ammo {

    public TwelveAmmo(Point location) {
        super(location, "Resources/ammo12shot.png", 1.4f);
    }
    
    @Override
    public void update(Player player)
    {
        if (intersects(player))
        {
            player.unlockTwelveAmmo();
        }

        super.update(player);
    }
    
}
