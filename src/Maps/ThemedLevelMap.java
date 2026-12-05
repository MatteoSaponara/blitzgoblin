package Maps;

import Engine.AudioManager;
import EnhancedMapTiles.EndLevelBox;
import Level.EnhancedMapTile;
import Level.Map;
import Level.Tileset;

import java.util.ArrayList;

abstract class ThemedLevelMap extends Map {
    protected ThemedLevelMap(String mapFileName, Tileset tileset) {
        this(mapFileName, tileset, "8BitCave.wav");
    }

    protected ThemedLevelMap(String mapFileName, Tileset tileset, String musicFileName) {
        super(mapFileName, tileset);
        this.playerStartPosition = getMapTile(5, 16).getLocation();
        AudioManager.getInstance().playMusic(musicFileName);
    }

    @Override
    public ArrayList<EnhancedMapTile> loadEnhancedMapTiles() {
        ArrayList<EnhancedMapTile> enhancedMapTiles = new ArrayList<>();
        enhancedMapTiles.add(new EndLevelBox(getMapTile(35, 14).getLocation()));
        enhancedMapTiles.add(new EndLevelBox(getMapTile(35, 15).getLocation()));
        enhancedMapTiles.add(new EndLevelBox(getMapTile(35, 16).getLocation()));
        return enhancedMapTiles;
    }
}
