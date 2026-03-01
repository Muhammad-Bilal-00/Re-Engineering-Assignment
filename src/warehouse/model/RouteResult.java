package warehouse.model;

import java.util.List;

/**
 * RouteResult — result of route optimization.
 *
 * Fan-out (Ce) = 1 → uses Location
 * Fan-in (Ca)  = 2 → used by NearestNeighborAlgorithm, RouteOptimizerService
 * Instability  = 1/(2+1) = 0.33
 */
public class RouteResult {

    private List<Location> route;
    private double totalDistance;

    public RouteResult(List<Location> route, double totalDistance) {
        this.route         = route;
        this.totalDistance = totalDistance;
    }

    public List<Location> getRoute()      { return route; }
    public double getTotalDistance()      { return totalDistance; }
}
