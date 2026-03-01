package warehouse.utils;

import warehouse.model.Location;

/**
 * DistanceUtils — distance calculation helpers.
 *
 * ⚠️ DEAD CODE — Fan-in (Ca) = 0. Nobody imports this class!
 *    NearestNeighborAlgorithm duplicates its formula 3 times instead of using it.
 *
 * Fan-out (Ce) = 1 → uses Location
 * Fan-in (Ca)  = 0 → UNUSED — dead code
 * Instability  = 1/(0+1) = 1.00
 */
public class DistanceUtils {

    private DistanceUtils() {}

    public static double euclidean(Location a, Location b) {
        int dx = a.getX() - b.getX();
        int dy = a.getY() - b.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    public static int manhattan(Location a, Location b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }

    public static String format(double dist) {
        return String.format("%.2f", dist);
    }
}
