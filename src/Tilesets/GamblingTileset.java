package Tilesets;

import Level.TileType;

public class GamblingTileset extends CommonTileset {

    public GamblingTileset() {
        super("GamblingTileset.png");
    }

    @Override
    protected TileType getTreeTrunkTileType() {
        return TileType.PASSABLE;
    }
}
