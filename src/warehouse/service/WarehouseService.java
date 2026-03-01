package warehouse.service;

import warehouse.model.Location;
import warehouse.model.Warehouse;

/**
 * WarehouseService — builds and manages warehouse layout.
 *
 * ⚠️ CASE A — DELIVERY_FEE hardcoded AGAIN (4th copy in project!)
 *
 * Fan-out (Ce) = 2 → uses Warehouse, Location
 * Fan-in (Ca)  = 2 → used by Main, OrderService
 * Instability  = 2/(2+2) = 0.50
 */
public class WarehouseService {

    // ⚠️ CASE A — Delivery fee hardcoded a 4th time (should be config/properties file)
    private static final double DELIVERY_FEE = 50.0;

    /**
     * Builds warehouse layout with 11 nodes and 12 edges.
     */
    public Warehouse buildWarehouse() {
        Warehouse warehouse = new Warehouse("MartWarehouse-Central");

        Location entry   = new Location(0,  "ENTRY",    0, 0);
        Location aisleA  = new Location(1,  "Aisle-A",  2, 0);
        Location aisleB  = new Location(2,  "Aisle-B",  4, 0);
        Location aisleC  = new Location(3,  "Aisle-C",  6, 0);
        Location shelfA1 = new Location(4,  "Shelf-A1", 2, 3);
        Location shelfA2 = new Location(5,  "Shelf-A2", 2, 6);
        Location shelfB1 = new Location(6,  "Shelf-B1", 4, 3);
        Location shelfB2 = new Location(7,  "Shelf-B2", 4, 6);
        Location shelfC1 = new Location(8,  "Shelf-C1", 6, 3);
        Location shelfC2 = new Location(9,  "Shelf-C2", 6, 6);
        Location exit    = new Location(10, "EXIT",     4, 9);

        warehouse.addLocation(entry);
        warehouse.addLocation(aisleA);
        warehouse.addLocation(aisleB);
        warehouse.addLocation(aisleC);
        warehouse.addLocation(shelfA1);
        warehouse.addLocation(shelfA2);
        warehouse.addLocation(shelfB1);
        warehouse.addLocation(shelfB2);
        warehouse.addLocation(shelfC1);
        warehouse.addLocation(shelfC2);
        warehouse.addLocation(exit);

        warehouse.addEdge(0, 1, 2);
        warehouse.addEdge(1, 2, 2);
        warehouse.addEdge(2, 3, 2);
        warehouse.addEdge(1, 4, 3);
        warehouse.addEdge(4, 5, 3);
        warehouse.addEdge(2, 6, 3);
        warehouse.addEdge(6, 7, 3);
        warehouse.addEdge(3, 8, 3);
        warehouse.addEdge(8, 9, 3);
        warehouse.addEdge(5, 7, 2);
        warehouse.addEdge(7, 9, 2);
        warehouse.addEdge(7, 10, 3);

        return warehouse;
    }

    /**
     * Print all warehouse locations.
     */
    public void printWarehouseLayout(Warehouse warehouse) {
        System.out.println("\n========================================");
        System.out.println("  WAREHOUSE: " + warehouse.getWarehouseName());
        System.out.println("========================================");
        System.out.println("  Base Delivery Fee (hardcoded): Rs." + DELIVERY_FEE);
        System.out.println("  Locations registered:");
        for (Location loc : warehouse.getLocations()) {
            System.out.println("    [" + loc.getId() + "] " + loc.getName()
                    + "  (x=" + loc.getX() + ", y=" + loc.getY() + ")");
        }
        System.out.println("========================================\n");
    }
}
