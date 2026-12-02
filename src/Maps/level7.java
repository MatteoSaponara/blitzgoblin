package Maps;

import EnhancedMapTiles.CannonAmmo;
import EnhancedMapTiles.SingleAmmo;
import EnhancedMapTiles.TwelveAmmo;
import Level.EnhancedMapTile;
import Tilesets.HellTileset;
import java.awt.Color;
import java.util.ArrayList;
import Engine.AudioManager;


public class level7 extends ThemedLevelMap {
    public level7() {
		AudioManager.getInstance().stopMusic();
        super("level7.txt", new HellTileset(), "vantasm.wav");
        mapBackgroundColor = new Color(25, 0, 0);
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
