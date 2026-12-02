package Maps;

import EnhancedMapTiles.CannonAmmo;
import EnhancedMapTiles.SingleAmmo;
import EnhancedMapTiles.TwelveAmmo;
import Level.EnhancedMapTile;
import Tilesets.DungeonTileset;
import java.awt.Color;
import java.util.ArrayList;

public class level6 extends ThemedLevelMap {
    public level6() {
        super("level6.txt", new DungeonTileset(), "Dungeon Theme 1.wav");
        mapBackgroundColor = new Color(6, 23, 43);
    }
    @Override
    public ArrayList<EnhancedMapTile> loadEnhancedMapTiles() {
        ArrayList<EnhancedMapTile> enhancedMapTiles = new ArrayList<>();

        SingleAmmo singleAmmo = new SingleAmmo(getMapTile(5, 16).getLocation());
        enhancedMapTiles.add(singleAmmo);
        TwelveAmmo twelveAmmo = new TwelveAmmo(getMapTile(5, 16).getLocation());
        enhancedMapTiles.add(twelveAmmo);
        CannonAmmo cannonAmmo = new CannonAmmo(getMapTile(5, 16).getLocation());
        enhancedMapTiles.add(cannonAmmo);

        return enhancedMapTiles;
    }
}

