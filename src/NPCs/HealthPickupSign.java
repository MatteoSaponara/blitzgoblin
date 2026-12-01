package NPCs;

import Utils.Point;

public class HealthPickupSign extends Sign {

    public HealthPickupSign(Point location) {
        super(location, "BlankSigns.png", "If you are missing health after taking a hit\nUse the health pickups to recover health.\nThey look like hearts.");
    }
}
