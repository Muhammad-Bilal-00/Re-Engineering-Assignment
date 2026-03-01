package warehouse.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Order model — represents a customer order.
 *
 * ⚠️ CASE A: DELIVERY_FEE hardcoded here (original location of the debt).
 *    Same constant also appears in OrderService, RouteOptimizerService,
 *    DeliveryService, and WarehouseService — 5 places total!
 *
 * Fan-out (Ce) = 1 → uses Location
 * Fan-in (Ca)  = 3 → used by OrderService, NearestNeighborAlgorithm, Main
 * Instability  = 1/(3+1) = 0.25
 */
public class Order {

    private int orderId;
    private String customerName;
    private List<Location> itemLocations;

    // ⚠️ CASE A — Hardcoded delivery fee (should be in config.properties)
    private static final double DELIVERY_FEE = 50.0;

    public Order(int orderId, String customerName) {
        this.orderId      = orderId;
        this.customerName = customerName;
        this.itemLocations = new ArrayList<>();
    }

    public void addItemLocation(Location loc) {
        if (loc != null) {
            itemLocations.add(loc);
        }
    }

    public int getOrderId()                    { return orderId; }
    public String getCustomerName()            { return customerName; }
    public List<Location> getItemLocations()   { return itemLocations; }
    public double getDeliveryFee()             { return DELIVERY_FEE; }

    @Override
    public String toString() {
        return "Order#" + orderId + " [Customer: " + customerName
                + ", Items: " + itemLocations.size() + "]";
    }
}
