package NPCs;

import Utils.Point;

public class AmmoSign extends Sign {

    public AmmoSign(Point location) {
        super(location, "BlankSigns.png", "Pick up different ammo types\n" +
                                          "whenever you see them nearby.\n" +
                                          "There's even an example to your\n" +
                                          "right, in case that wasn't clear.");
    }
}
