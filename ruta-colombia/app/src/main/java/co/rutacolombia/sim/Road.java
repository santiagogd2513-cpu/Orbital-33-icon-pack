package co.rutacolombia.sim;

/** Condensed, continuous route model used by the playable Phase 2 corridor. */
public final class Road {
    // The real corridor is represented by named sectors in route/corridor-2015.json.
    // This playable build compresses it to 24 km to keep a phone-friendly preview.
    public static final double LENGTH = 24000;
    public static double center(double s) {
        return 42 * Math.sin(s / 210) + 22 * Math.sin(s / 91);
    }
    public static double elevation(double s) {
        return 18 * Math.sin(s / 370) + 6 * Math.sin(s / 140)
                + 8 * Math.sin(s / 1100) + 3 * Math.sin(s / 53);
    }
    public static double heading(double s) {
        return Math.atan2((center(s + .5) - center(s - .5)), 1);
    }
    public static double terrain(double x, double z) {
        double s = -z, d = Math.abs(x - center(s));
        double blend = Math.min(1, Math.max(0, (d - 6) / 100));
        double hills = 30 + 42 * Math.sin(x * .008 + s * .002)
                + 27 * Math.sin(x * .022 - s * .007) + 10 * Math.cos(x * .053 + s * .018);
        return elevation(s) - .12 + blend * Math.max(-10, hills);
    }
    public static double ground(double x, double z) {
        return Math.abs(x - center(-z)) <= 4.5 ? elevation(-z) : terrain(x, z);
    }
    private Road() {}
}
