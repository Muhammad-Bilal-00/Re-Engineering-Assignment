package warehouse.service;

import warehouse.model.Location;
import warehouse.model.Order;
import warehouse.model.Warehouse;

import java.util.ArrayList;
import java.util.List;

/**
 * OrderService — manages order creation and processing.
 *
 * TECHNICAL DEBT (Case A): DELIVERY_FEE hardcoded here AND in multiple other classes.
 * TECHNICAL DEBT (Case B): processOrdersWithValidation() has Cyclomatic Complexity = 35
 *
 * Fan-out (Ce) = 3 → uses Location, Order, Warehouse
 * Fan-in (Ca)  = 2 → used by Main, DeliveryService
 */
public class OrderService {

    // ⚠️ CASE A — Hard-coded delivery fee (same constant duplicated across services)
    private static final double DELIVERY_FEE = 50.0;

    // ⚠️ CASE A — Another hardcoded fee for express delivery (should be in config)
    private static final double EXPRESS_FEE = 80.0;

    // ──────────────────────────────────────────────────────────────────────────
    // CASE B: Cyclomatic Complexity = 35
    // Count: each if/else if/for/while/case/catch/&&/|| adds +1 to base of 1
    // ──────────────────────────────────────────────────────────────────────────
    /**
     * ⚠️ TECHNICAL DEBT — CC = 35 (massively over threshold of 10)
     * This method does validation, classification, routing logic,
     * business rules, and order creation all in ONE method.
     * Should be split into at least 6 smaller focused methods.
     */
    public List<Order> processOrdersWithValidation(Warehouse warehouse, String mode) {
        List<Order> result = new ArrayList<>();

        // Decision 1
        if (mode == null) {
            mode = "STANDARD";
        }

        // Decision 2
        if (mode.equals("STANDARD")) {

            // Decision 3
            for (int i = 0; i < 3; i++) {

                // Decision 4
                if (i == 0) {
                    Order o = new Order(2001, "Standard-Alpha");

                    // Decision 5
                    for (Location loc : warehouse.getLocations()) {

                        // Decision 6
                        if (loc == null) {
                            continue;
                        }

                        // Decision 7
                        if (loc.getId() == 4 || loc.getId() == 7) {  // || = Decision 8
                            o.addItemLocation(loc);
                        }
                    }
                    result.add(o);

                // Decision 9
                } else if (i == 1) {
                    Order o = new Order(2002, "Standard-Beta");

                    // Decision 10
                    int retries = 0;
                    while (retries < 3) {  // Decision 10

                        // Decision 11
                        if (retries == 0) {
                            Location loc = warehouse.getLocationById(5);
                            // Decision 12
                            if (loc != null) {
                                o.addItemLocation(loc);
                            }
                        // Decision 13
                        } else if (retries == 1) {
                            Location loc = warehouse.getLocationById(6);
                            // Decision 14
                            if (loc != null && loc.getName() != null) {  // && = Decision 15
                                o.addItemLocation(loc);
                            }
                        } else {
                            Location loc = warehouse.getLocationById(9);
                            // Decision 16
                            if (loc != null) {
                                o.addItemLocation(loc);
                            }
                        }
                        retries++;
                    }
                    result.add(o);

                } else {
                    // Decision 17
                    Order o = new Order(2003, "Standard-Gamma");
                    String priority = classifyPriority(i);

                    // Decision 18
                    switch (priority) {
                        case "HIGH":
                            // Decision 19
                            for (Location loc : warehouse.getLocations()) {
                                if (loc.getId() < 5) {  // Decision 20
                                    o.addItemLocation(loc);
                                }
                            }
                            break;
                        case "MEDIUM":
                            o.addItemLocation(warehouse.getLocationById(7));
                            break;
                        case "LOW":  // Decision 21
                            o.addItemLocation(warehouse.getLocationById(8));
                            break;
                        default:  // Decision 22
                            o.addItemLocation(warehouse.getLocationById(1));
                            break;
                    }
                    result.add(o);
                }
            }

        // Decision 23
        } else if (mode.equals("EXPRESS")) {

            // Decision 24
            for (int j = 0; j < 2; j++) {
                Order o = new Order(3000 + j, "Express-" + j);

                // Decision 25
                if (j == 0) {
                    double fee = EXPRESS_FEE;
                    // Decision 26
                    if (fee > 70.0) {
                        System.out.println("  [EXPRESS] Premium fee applied: Rs." + fee);
                    }

                    // Decision 27
                    for (Location loc : warehouse.getLocations()) {
                        // Decision 28
                        if (loc != null && loc.getY() > 3) {  // && = Decision 29
                            o.addItemLocation(loc);
                        }
                    }

                // Decision 30
                } else {
                    // Decision 31
                    for (int x = 0; x < warehouse.getLocations().size(); x++) {
                        Location loc = warehouse.getLocations().get(x);
                        // Decision 32
                        if (loc.getX() > 2 && loc.getY() < 9) {  // && = Decision 33
                            o.addItemLocation(loc);
                        }
                    }
                }
                result.add(o);
            }

        // Decision 34
        } else if (mode.equals("BULK")) {
            Order o = new Order(4001, "Bulk-Order");

            // Decision 35
            for (Location loc : warehouse.getLocations()) {
                o.addItemLocation(loc);
            }
            result.add(o);
        }

        if (result.isEmpty()) {
            return createSampleOrders(warehouse);
        }
        return result;
    }

    // ── Helper: classify priority ─────────────────────────────────────────────
    private String classifyPriority(int index) {
        if (index < 1)      return "HIGH";
        else if (index < 3) return "MEDIUM";
        else if (index < 6) return "LOW";
        else                return "STANDARD";
    }

    // ── Create sample orders ──────────────────────────────────────────────────
    public List<Order> createSampleOrders(Warehouse warehouse) {
        List<Order> orders = new ArrayList<>();

        Order order1 = new Order(1001, "Ahmed Khan");
        assignLocationsToOrder(order1, new int[]{4, 7, 9}, warehouse);
        orders.add(order1);

        Order order2 = new Order(1002, "Sara Malik");
        assignLocationsToOrder(order2, new int[]{5, 6, 10}, warehouse);
        orders.add(order2);

        Order order3 = new Order(1003, "Ali Raza");
        assignLocationsToOrder(order3, new int[]{1, 8, 7}, warehouse);
        orders.add(order3);

        return orders;
    }

    // ── Assign locations ──────────────────────────────────────────────────────
    private void assignLocationsToOrder(Order order, int[] locationIds, Warehouse warehouse) {
        if (order == null) {
            System.out.println("  [WARN] Order is null.");
            return;
        }
        if (locationIds == null || locationIds.length == 0) {
            System.out.println("  [WARN] No IDs for order " + order.getOrderId());
            return;
        }
        for (int id : locationIds) {
            Location loc = warehouse.getLocationById(id);
            if (loc == null) {
                System.out.println("  [WARN] Location " + id + " not found.");
                continue;
            }
            String type = classifyLocation(loc.getName());
            switch (type) {
                case "SHELF":
                    System.out.println("  [INFO] Shelf: " + loc.getName());
                    order.addItemLocation(loc);
                    break;
                case "AISLE":
                    System.out.println("  [INFO] Aisle: " + loc.getName());
                    order.addItemLocation(loc);
                    break;
                case "EXIT":
                    System.out.println("  [INFO] Exit: " + loc.getName());
                    order.addItemLocation(loc);
                    break;
                default:
                    System.out.println("  [INFO] General: " + loc.getName());
                    order.addItemLocation(loc);
                    break;
            }
        }
    }

    private String classifyLocation(String name) {
        if (name == null || name.isEmpty()) return "UNKNOWN";
        if (name.startsWith("Shelf"))       return "SHELF";
        else if (name.startsWith("Aisle"))  return "AISLE";
        else if (name.equals("EXIT"))       return "EXIT";
        else if (name.equals("ENTRY"))      return "ENTRY";
        else                                return "GENERAL";
    }

    // ── Print order ───────────────────────────────────────────────────────────
    public void printOrderDetails(Order order) {
        System.out.println("\n  Order ID  : " + order.getOrderId());
        System.out.println("  Customer  : " + order.getCustomerName());
        System.out.printf ("  Delivery Fee: Rs. %.2f%n", DELIVERY_FEE);
        System.out.print  ("  Locations : ");
        for (Location loc : order.getItemLocations()) {
            System.out.print("[" + loc.getName() + "] ");
        }
        System.out.println();
    }
}
