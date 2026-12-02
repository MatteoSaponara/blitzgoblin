package Tilesets;

import Builders.FrameBuilder;
import Builders.MapTileBuilder;
import GameObject.Frame;
import Level.TileType;
import java.util.ArrayList;

public class DungeonTileset extends CommonTileset {

    public DungeonTileset() {
        super("Resources/DungeonTileset.png");
    }

    @Override
    protected int getFlowerFrameDelay() {
        return 12;
    }

    @Override
    protected int[] getYellowFlowerFrameColumns() {
        return new int[] {2, 3, 4};
    }

    @Override
    protected int[] getPurpleFlowerFrameColumns() {
        return new int[] {3, 4, 5};
    }

    @Override
    public ArrayList<MapTileBuilder> defineTiles() {
        ArrayList<MapTileBuilder> mapTiles = super.defineTiles();

        Frame torchPoleFrame = new FrameBuilder(getSubImage(4, 3))
                .withScale(tileScale)
                .build();
        MapTileBuilder torchPoleTile = new MapTileBuilder(torchPoleFrame)
                .withTileType(TileType.PASSABLE);
        mapTiles.add(torchPoleTile);

        return mapTiles;
    }
}
