package warehouse.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Warehouse — graph of locations and edges.
 *
 * Fan-out (Ce) = 1 → uses Location
 * Fan-in (Ca)  = 4 → used by WarehouseService, DijkstraAlgorithm,
 *                    RouteOptimizerService, Main
 * Instability  = 1/(4+1) = 0.20
 */
public class Warehouse {

    private String warehouseName;
    private List<Location> locations;
    private Map<Integer, List<int[]>> adjacencyList;

    public Warehouse(String warehouseName) {
        this.warehouseName  = warehouseName;
        this.locations      = new ArrayList<>();
        this.adjacencyList  = new HashMap<>();
    }

    public void addLocation(Location loc) {
        locations.add(loc);
        adjacencyList.put(loc.getId(), new ArrayList<>());
    }

    public void addEdge(int fromId, int toId, int distance) {
        adjacencyList.get(fromId).add(new int[]{toId, distance});
        adjacencyList.get(toId).add(new int[]{fromId, distance});
    }

    public Location getLocationById(int id) {
        for (Location loc : locations) {
            if (loc.getId() == id) return loc;
        }
        return null;
    }

    public String              getWarehouseName()    { return warehouseName; }
    public List<Location>      getLocations()        { return locations; }
    public Map<Integer, List<int[]>> getAdjacencyList() { return adjacencyList; }

    @Override
    public String toString() {
        return "Warehouse: " + warehouseName + " | Locations: " + locations.size();
    }
}
