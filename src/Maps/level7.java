package Maps;

import Tilesets.HellTileset;

public class level7 extends level1 {
    public static int startingGameplayLayer = 0; //set to layer you want gameplay to start in on load

    public level7() {
        super("level7.txt", new HellTileset(), startingGameplayLayer);
    }
}
