package Tilesets;

import Builders.FrameBuilder;
import Builders.MapTileBuilder;
import GameObject.Frame;
import Level.TileType;

import java.util.ArrayList;

public class HellTileset extends CommonTileset {

    public HellTileset() {
        super("HellTileset.png");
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

        Frame lavaFrame = new FrameBuilder(getSubImage(3, 1))
                .withScale(tileScale)
                .build();
        MapTileBuilder lavaTile = new MapTileBuilder(lavaFrame)
                .withTileType(TileType.LAVA);
        mapTiles.add(lavaTile);

        return mapTiles;
    }
}
