package warehouse.model;

/**
 * Location — physical node in the warehouse graph.
 *
 * Fan-out (Ce) = 0 → no dependencies
 * Fan-in (Ca)  = 6 → used by Order, Warehouse, OrderService,
 *                    WarehouseService, NearestNeighborAlgorithm, DistanceUtils
 * Instability  = 0/(6+0) = 0.00  → very stable (correct for a model)
 */
public class Location {

    private int id;
    private String name;
    private int x;
    private int y;

    public Location(int id, String name, int x, int y) {
        this.id   = id;
        this.name = name;
        this.x    = x;
        this.y    = y;
    }

    public int    getId()    { return id; }
    public String getName()  { return name; }
    public int    getX()     { return x; }
    public int    getY()     { return y; }

    /**
     * Euclidean distance to another location.
     * ⚠️ Note: NearestNeighborAlgorithm duplicates this formula 3 times
     *    instead of calling this method — a direct DRY violation.
     */
    public double distanceTo(Location other) {
        int dx = this.x - other.x;
        int dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return name + "(id=" + id + ", x=" + x + ", y=" + y + ")";
    }
}
