package NPCs;

import Utils.Point;

public class CrouchSign extends Sign {

    public CrouchSign(Point location) {
        super(location, "BlankSigns.png", "When crouching on thin surfaces\n" +
										  "such as vines you are able to\n" + 
										  "fall through them.");
    }
}
