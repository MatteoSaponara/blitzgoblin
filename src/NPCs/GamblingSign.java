package NPCs;

import Utils.Point;

public class GamblingSign extends Sign {

    public GamblingSign(Point location) {
        super(location, "BlankSigns.png", "Gamble one coin for a chance to win\n" +
                                          "permanent health, temporary hearts,\n" +
                                          "increased weapon damage, or coins.\n" +
                                          "You might also get nothing. Good\n" +
                                          "luck! I have no faith in you.");
    }
}
