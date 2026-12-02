package NPCs;

import Utils.Point;

public class ArmoredSign extends Sign {

    public ArmoredSign(Point location) {
        super(location, "BlankSigns.png", "Enemy goblins with helmets\n" +
										  "are immune to all damage!\n" + 
										  "(Except cannonballs, ammo type 3)");
    }
}
