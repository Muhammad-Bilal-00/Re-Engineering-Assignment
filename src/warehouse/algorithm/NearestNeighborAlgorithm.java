package warehouse.algorithm;

import warehouse.model.Location;
import warehouse.model.Order;
import warehouse.model.RouteResult;

import java.util.ArrayList;
import java.util.List;

/**
 * NearestNeighborAlgorithm — greedy route optimization.
 *
 * ⚠️ CODE DUPLICATION — distance calculation formula (dx,dy,sqrt)
 *    copied 3 times instead of using DistanceUtils.euclidean()
 *
 * ⚠️ HIGH COGNITIVE COMPLEXITY — optimize() exceeds threshold of 15
 *    due to while > for > if nesting with extra condition checks
 *
 * Fan-out (Ce) = 3 → uses Location, Order, RouteResult
 * Fan-in (Ca)  = 1 → used by RouteOptimizerService
 * Instability  = 3/(1+3) = 0.75
 */
public class NearestNeighborAlgorithm {

    /**
     * ⚠️ COGNITIVE COMPLEXITY > 15 — SonarCloud will flag this method.
     *
     * Nesting breakdown (SonarCloud adds penalty per nesting level):
     *   while (+1, nesting=1)
     *     for (+2, nesting=2)
     *       if dist < min (+3, nesting=3)
     *     if nearest != null (+2, nesting=2)
     *       if totalDistance > 10 (+3, nesting=3)
     *         if totalDistance > 20 (+4, nesting=4)
     *   if route.size > 1 (+1)
     *     if totalDistance > 5 (+2)
     *       if last != null (+3)
     *   Total cognitive score ≈ 22
     */
    public RouteResult optimize(Location start, Order order) {
        List<Location> toVisit = new ArrayList<>(order.getItemLocations());
        List<Location> route = new ArrayList<>();
        double totalDistance = 0.0;

        Location current = start;
        route.add(current);

        while (!toVisit.isEmpty()) {
            Location nearest = null;
            double minDist = Double.MAX_VALUE;

            for (Location loc : toVisit) {
                // ⚠️ DUPLICATION #1 — manual distance calc instead of DistanceUtils.euclidean()
                int dx = current.getX() - loc.getX();
                int dy = current.getY() - loc.getY();
                double dist = Math.sqrt(dx * dx + dy * dy);

                if (dist < minDist) {
                    minDist = dist;
                    nearest = loc;
                }
            }

            if (nearest != null) {
                route.add(nearest);
                totalDistance += minDist;
                toVisit.remove(nearest);
                current = nearest;

                // Extra logging with nested conditions (raises cognitive complexity)
                if (totalDistance > 10) {
                    if (totalDistance > 20) {
                        System.out.println("  [WARN] Very long route: " + totalDistance);
                    } else {
                        System.out.println("  [INFO] Route getting long: " + totalDistance);
                    }
                }
            } else {
                break;
            }
        }

        // Return-to-start distance
        if (route.size() > 1) {
            Location last = route.get(route.size() - 1);
            // ⚠️ DUPLICATION #2 — same formula again
            int dx = last.getX() - start.getX();
            int dy = last.getY() - start.getY();
            double returnDist = Math.sqrt(dx * dx + dy * dy);
            totalDistance += returnDist;

            if (totalDistance > 5) {
                if (last != null) {
                    // ⚠️ DUPLICATION #3 — distance calc a third time
                    int ddx = last.getX() - start.getX();
                    int ddy = last.getY() - start.getY();
                    double check = Math.sqrt(ddx * ddx + ddy * ddy);
                    System.out.printf("  [DEBUG] Return leg: %.2f units%n", check);
                }
            }
        }

        return new RouteResult(route, totalDistance);
    }

    /**
     * Validate route covers all required locations.
     */
    public boolean validateRoute(RouteResult result, Order order) {
        List<Location> route = result.getRoute();
        if (route == null || route.isEmpty()) {
            return false;
        }

        for (Location required : order.getItemLocations()) {
            boolean found = false;
            for (Location visited : route) {
                if (visited.getId() == required.getId()) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    /**
     * ⚠️ CASE C DUPLICATION — same deprecated timestamp logging as DijkstraAlgorithm
     * Both algorithms copy-paste this exact same method instead of sharing a utility.
     */
    @SuppressWarnings("deprecation")
    public void logTime(String event) {
        // ⚠️ DEPRECATED: Date.getHours(), getMinutes(), getSeconds()
        java.util.Date now = new java.util.Date();
        int h = now.getHours();   // DEPRECATED
        int m = now.getMinutes(); // DEPRECATED
        int s = now.getSeconds(); // DEPRECATED

        // ⚠️ StringBuffer instead of StringBuilder (old API)
        StringBuffer sb = new StringBuffer();
        sb.append("[NN-ALGO] ").append(event)
          .append(" at ").append(h).append(":").append(m).append(":").append(s);
        System.out.println("  " + sb.toString());
    }
}
