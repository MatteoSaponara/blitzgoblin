
package EnhancedMapTiles;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.SpriteSheet;
import Level.EnhancedMapTile;
import Level.Player;
import Level.TileType;
import Utils.Point;

import java.util.HashMap;

public class InvisWall extends EnhancedMapTile {

    public InvisWall(Point location) {
        super(location.x, location.y,
                new SpriteSheet(ImageLoader.load("HiddenEndBox.png"), 16, 16),
                TileType.NOT_PASSABLE);
    }

    @Override
    public void update(Player player) {
        super.update(player);
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("DEFAULT", new Frame[] {
                new FrameBuilder(spriteSheet.getSprite(0, 0), 1)
                        .withScale(1.0f)
                        .withBounds(0, 0, 16, 16)
                        .build()
            });
        }};
    }
}
