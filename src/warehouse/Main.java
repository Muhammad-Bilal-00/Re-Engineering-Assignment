package warehouse;

import warehouse.model.Order;
import warehouse.model.RouteResult;
import warehouse.model.Warehouse;
import warehouse.service.OrderService;
import warehouse.service.RouteOptimizerService;
import warehouse.service.WarehouseService;
import warehouse.service.DeliveryService;
import warehouse.utils.PrintUtils;
import warehouse.utils.LogUtils;

import java.util.List;

/**
 * Main entry point.
 * Fan-out (Ce) = 8 → GOD CLASS (Fan-out > 5)
 * Uses: WarehouseService, OrderService, RouteOptimizerService,
 *       DeliveryService, PrintUtils, LogUtils, Warehouse, Order, RouteResult
 *
 * SECURITY HOTSPOT: Runtime.exec() used for system logging — SonarCloud flags this.
 */
public class Main {

    // ⚠️ CASE A – Hard-coded delivery fee duplicated here too
    private static final double DELIVERY_FEE = 50.0;

    // ⚠️ SECURITY HOTSPOT – hardcoded credential string (SonarCloud flags this)
    private static final String ADMIN_KEY = "admin1234";

    public static void main(String[] args) throws Exception {

        PrintUtils.printHeader("MART WAREHOUSE ROUTING OPTIMIZER");
        System.out.println("  Initializing system...\n");
        System.out.println("  Admin key loaded: " + ADMIN_KEY);

        // ⚠️ SECURITY HOTSPOT: Runtime.exec – command injection risk (SonarCloud flags)
        Runtime rt = Runtime.getRuntime();
        String osName = System.getProperty("os.name");
        if (osName != null && osName.toLowerCase().contains("win")) {
            rt.exec("cmd /c echo system initialized");  // flagged by SonarCloud
        } else {
            rt.exec("echo system initialized");         // flagged by SonarCloud
        }

        // STEP 1: Build warehouse
        WarehouseService warehouseService = new WarehouseService();
        Warehouse warehouse = warehouseService.buildWarehouse();
        warehouseService.printWarehouseLayout(warehouse);

        // STEP 2: Create orders
        PrintUtils.printSectionTitle("LOADING ORDERS");
        OrderService orderService = new OrderService();
        List<Order> orders = orderService.createSampleOrders(warehouse);

        System.out.println("\n  Total orders loaded: " + orders.size());
        for (Order order : orders) {
            orderService.printOrderDetails(order);
        }

        // STEP 3: Process with validation (this triggers CC=35 method)
        PrintUtils.printSectionTitle("PROCESSING WITH FULL VALIDATION");
        List<Order> processedOrders = orderService.processOrdersWithValidation(warehouse, "STANDARD");
        System.out.println("  Processed orders: " + processedOrders.size());

        // STEP 4: Optimize routes
        PrintUtils.printSectionTitle("ROUTE OPTIMIZATION RESULTS");
        RouteOptimizerService optimizerService = new RouteOptimizerService(warehouse);
        for (Order order : orders) {
            RouteResult result = optimizerService.optimizeOrder(order);
            optimizerService.printRoute(result, order);
        }

        // STEP 5: Dijkstra demo
        PrintUtils.printSectionTitle("DIJKSTRA SHORTEST PATH DEMO");
        double dist = optimizerService.shortestDistance(0, 10);
        System.out.printf("  ENTRY to EXIT: %.2f units%n", dist);

        // STEP 6: Delivery service demo
        PrintUtils.printSectionTitle("DELIVERY FEE SUMMARY");
        DeliveryService deliveryService = new DeliveryService();
        for (Order order : orders) {
            deliveryService.printDeliveryInfo(order);
        }

        // STEP 7: Log result
        LogUtils.log("Simulation complete. Delivery fee applied: Rs." + DELIVERY_FEE);

        PrintUtils.printHeader("SIMULATION COMPLETE");
        System.out.println("  All orders processed. See routes above.");
    }
}
