package com.cultivera.cvera.cellar;

/**
 * Server-tick clock. A 1,200-unit point gives integral rates for 20 s, 15 s and 10 s. A player who
 * changes to a faster juice keeps all the progress made on the current point.
 */
public record WineAlcohol(int points, int elapsed, int pace) {
    /** Game ticks per point without juice. */
    public static final int NORMAL = 400;

    /** No separate timer runs for a sober player. */
    public static final WineAlcohol SOBER = new WineAlcohol(0, 0, NORMAL);

    private static final int PER_POINT = 1200;

    /** Sanitize a persisted player record. */
    public WineAlcohol {
        points = Math.min(9, Math.max(0, points));
        elapsed = points == 0 ? 0 : Math.min(PER_POINT - 1, Math.max(0, elapsed));
        if (points == 0 || pace != 300 && pace != 200) pace = NORMAL;
    }

    /** The drink which brings the player up to seven or more still takes effect. */
    public boolean drunk() {
        return points >= 7;
    }

    /** Name of the current tooltip/message key suffix. */
    public String stage() {
        return drunk() ? "drunk" : points > 3 ? "merry" : points > 0 ? "sip" : "sober";
    }

    /** Successful drinks restart the current point and end juice acceleration. */
    public WineAlcohol drink(String recipe) {
        return drunk() ? this : new WineAlcohol(points + WineFlavor.alcohol(recipe), 0, NORMAL);
    }

    /** No stacking or timer reset on repeated juice, even if a weaker juice follows. */
    public WineAlcohol juice(String id) {
        int speed =
                switch (id) {
                    case "cvera:juice/cvera/dewberry", "cvera:bottle/juice/cvera/dewberry" -> 300;
                    case "cvera:juice/cvera/dewberry_punch",
                            "cvera:bottle/juice/cvera/dewberry_punch" ->
                            200;
                    default -> NORMAL;
                };
        return speed < pace && points > 0 ? new WineAlcohol(points, elapsed, speed) : this;
    }

    /** Elapsed time advances only on online player ticks. */
    public WineAlcohol tick() {
        if (points == 0) return this;
        int next = elapsed + PER_POINT / pace;
        return next < PER_POINT
                ? new WineAlcohol(points, next, pace)
                : new WineAlcohol(points - 1, next - PER_POINT, pace);
    }

    /** Number of online ticks until the last point has worn off. */
    public int remaining() {
        int rate = PER_POINT / pace;
        return (points * PER_POINT - elapsed + rate - 1) / rate;
    }
}
