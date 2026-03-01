package warehouse.service;

import warehouse.algorithm.NearestNeighborAlgorithm;
import warehouse.algorithm.DijkstraAlgorithm;
import warehouse.model.Location;
import warehouse.model.Order;
import warehouse.model.RouteResult;
import warehouse.model.Warehouse;

import java.util.Map;
import java.util.List;

/**
 * RouteOptimizerService — orchestrates route optimization.
 *
 * ⚠️ GOD SERVICE: Fan-out (Ce) = 7  (threshold = 5)
 *    Uses: NearestNeighborAlgorithm, DijkstraAlgorithm,
 *          Location, Order, RouteResult, Warehouse, Map/List (java.util)
 *
 * Fan-in (Ca) = 1 → used by Main only
 * Instability = 7/(1+7) = 0.875
 *
 * ⚠️ CASE A — DELIVERY_FEE hardcoded again in this service
 */
public class RouteOptimizerService {

    // ⚠️ CASE A — Hard-coded fee duplicated from OrderService (should be in config file)
    private static final double DELIVERY_FEE   = 50.0;
    private static final double EXPRESS_FEE    = 80.0;
    private static final double BULK_FEE       = 30.0;

    private NearestNeighborAlgorithm nnAlgo;
    private DijkstraAlgorithm dijkstra;
    private Warehouse warehouse;

    public RouteOptimizerService(Warehouse warehouse) {
        this.warehouse = warehouse;
        this.nnAlgo    = new NearestNeighborAlgorithm();
        this.dijkstra  = new DijkstraAlgorithm(warehouse);
    }

    // ── Optimize route ────────────────────────────────────────────────────────
    public RouteResult optimizeOrder(Order order) {
        Location entry = warehouse.getLocationById(0);
        if (entry == null) {
            System.out.println("  [ERROR] ENTRY not found!");
            return null;
        }
        return nnAlgo.optimize(entry, order);
    }

    // ── Shortest distance via Dijkstra ────────────────────────────────────────
    public double shortestDistance(int fromId, int toId) {
        Map<Integer, Double> distances = dijkstra.dijkstra(fromId);
        Double dist = distances.get(toId);
        if (dist == null || dist == Double.MAX_VALUE) return -1;
        return dist;
    }

    // ── Print route with fee logic ────────────────────────────────────────────
    /**
     * ⚠️ HIGH COGNITIVE COMPLEXITY — deeply nested fee calculation
     * Cognitive Complexity > 15 (SonarCloud will flag this method)
     */
    public void printRoute(RouteResult result, Order order) {
        System.out.println("\n--------------------------------------------");
        System.out.println("  ORDER #" + order.getOrderId() + " — " + order.getCustomerName());
        System.out.println("--------------------------------------------");

        if (result == null || result.getRoute() == null || result.getRoute().isEmpty()) {
            System.out.println("  [ERROR] No route generated.");
            return;
        }

        // Print route
        System.out.println("  Optimized Picking Route:");
        System.out.print("  ");
        List<Location> route = result.getRoute();
        for (int i = 0; i < route.size(); i++) {
            System.out.print(route.get(i).getName());
            if (i < route.size() - 1) System.out.print(" --> ");
        }
        System.out.println();
        System.out.printf("  Total Distance: %.2f units%n", result.getTotalDistance());

        // ⚠️ DUPLICATED fee logic (same as DeliveryService.calculateFee — DRY violation)
        double fee;
        int itemCount = order.getItemLocations().size();

        if (itemCount <= 0) {
            fee = 0.0;
        } else if (itemCount == 1) {
            fee = DELIVERY_FEE * 0.5;
        } else if (itemCount == 2) {
            fee = DELIVERY_FEE * 0.75;
        } else if (itemCount == 3) {
            fee = DELIVERY_FEE;
        } else if (itemCount <= 5) {
            fee = DELIVERY_FEE * 1.2;
        } else if (itemCount <= 8) {
            fee = DELIVERY_FEE * 1.5;
        } else {
            fee = DELIVERY_FEE * 2.0;
        }

        // Distance surcharge — deeply nested
        if (result.getTotalDistance() > 0) {
            if (result.getTotalDistance() > 5) {
                if (result.getTotalDistance() > 10) {
                    if (result.getTotalDistance() > 20) {
                        fee += 15.0;
                    } else {
                        fee += 10.0;
                    }
                } else {
                    fee += 5.0;
                }
            }
        }

        System.out.printf("  Delivery Fee    : Rs. %.2f%n", fee);
        System.out.println("--------------------------------------------");
    }
}
