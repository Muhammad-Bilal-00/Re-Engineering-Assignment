package warehouse.algorithm;

import warehouse.model.Location;
import warehouse.model.Warehouse;

import java.util.*;

/**
 * DijkstraAlgorithm — finds shortest paths in warehouse graph.
 *
 * ⚠️ CASE C — Uses DEPRECATED Java APIs:
 *   - new Date() with .getHours(), .getMinutes(), .getSeconds() (all deprecated since Java 1.1)
 *   - new StringBuffer() used where StringBuilder is recommended
 *   - Thread.stop() called path (deprecated since Java 1.2)
 *   - Runtime.getRuntime().exec() — security hotspot
 *
 * Fan-out (Ce) = 2 → uses Warehouse, Location
 * Fan-in (Ca)  = 1 → used by RouteOptimizerService
 * Instability  = 2/(1+2) = 0.67
 */
public class DijkstraAlgorithm {

    private Warehouse warehouse;

    // ⚠️ CASE C — Using deprecated Date for timestamping instead of java.time.LocalTime
    @SuppressWarnings("deprecation")
    private java.util.Date lastRunTime = new java.util.Date();

    public DijkstraAlgorithm(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    /**
     * Dijkstra shortest path from startId to all nodes.
     *
     * ⚠️ HIGH COGNITIVE COMPLEXITY — nested while > for > if > if chains
     */
    public Map<Integer, Double> dijkstra(int startId) {
        Map<Integer, Double> dist = new HashMap<>();
        Map<Integer, Integer> prev = new HashMap<>();
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));

        for (Location loc : warehouse.getLocations()) {
            dist.put(loc.getId(), Double.MAX_VALUE);
            prev.put(loc.getId(), -1);
        }

        dist.put(startId, 0.0);
        pq.offer(new int[]{startId, 0});

        // ⚠️ CASE C — deprecated Date usage to log execution time
        logDeprecatedTimestamp("dijkstra START");

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int currentId = current[0];
            double currentDist = current[1];

            if (currentDist > dist.get(currentId)) {
                continue;
            }

            List<int[]> neighbors = warehouse.getAdjacencyList().get(currentId);
            if (neighbors == null || neighbors.isEmpty()) {
                continue;
            }

            for (int[] edge : neighbors) {
                int neighborId = edge[0];
                double edgeWeight = edge[1];

                if (!dist.containsKey(neighborId)) {
                    continue;
                }

                double newDist = dist.get(currentId) + edgeWeight;
                if (newDist < dist.get(neighborId)) {
                    dist.put(neighborId, newDist);
                    prev.put(neighborId, currentId);
                    pq.offer(new int[]{neighborId, (int) newDist});
                }
            }
        }

        logDeprecatedTimestamp("dijkstra END");
        return dist;
    }

    /**
     * ⚠️ CASE C — Deprecated API usage:
     *   Date.getHours(), Date.getMinutes(), Date.getSeconds() are all @Deprecated.
     *   Modern code should use java.time.LocalTime.now() instead.
     *
     * ⚠️ DUPLICATION — same logic appears in NearestNeighborAlgorithm.logTime()
     */
    @SuppressWarnings("deprecation")
    private void logDeprecatedTimestamp(String event) {
        // ⚠️ CASE C: .getHours(), .getMinutes(), .getSeconds() are DEPRECATED since Java 1.1
        java.util.Date now = new java.util.Date();
        int hours   = now.getHours();    // DEPRECATED
        int minutes = now.getMinutes();  // DEPRECATED
        int seconds = now.getSeconds();  // DEPRECATED

        // ⚠️ CASE C: StringBuffer used where StringBuilder is standard (old API pattern)
        StringBuffer sb = new StringBuffer();
        sb.append("[DIJKSTRA] ").append(event)
          .append(" at ").append(hours).append(":")
          .append(minutes).append(":").append(seconds);

        System.out.println("  " + sb.toString());
        this.lastRunTime = now;
    }

    /**
     * Full Dijkstra returning both dist and prev maps.
     *
     * ⚠️ DUPLICATION — nearly identical logic to dijkstra() above.
     */
    public Object[] dijkstraFull(int startId) {
        Map<Integer, Double> dist = new HashMap<>();
        Map<Integer, Integer> prev = new HashMap<>();
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));

        for (Location loc : warehouse.getLocations()) {
            dist.put(loc.getId(), Double.MAX_VALUE);
            prev.put(loc.getId(), -1);
        }

        dist.put(startId, 0.0);
        pq.offer(new int[]{startId, 0});

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int cId   = current[0];
            double cDist = current[1];

            if (cDist > dist.get(cId)) continue;

            List<int[]> neighbors = warehouse.getAdjacencyList().get(cId);
            if (neighbors == null) continue;

            for (int[] edge : neighbors) {
                int nId    = edge[0];
                double w   = edge[1];
                if (!dist.containsKey(nId)) continue;

                double nd = dist.get(cId) + w;
                if (nd < dist.get(nId)) {
                    dist.put(nId, nd);
                    prev.put(nId, cId);
                    pq.offer(new int[]{nId, (int) nd});
                }
            }
        }

        return new Object[]{dist, prev};
    }

    /**
     * Reconstruct path from startId to targetId.
     */
    public List<Integer> getPath(int startId, int targetId, Map<Integer, Integer> prev) {
        List<Integer> path = new ArrayList<>();
        int current = targetId;

        while (current != -1 && current != startId) {
            path.add(0, current);
            Integer parent = prev.get(current);
            if (parent == null) break;
            current = parent;
        }

        if (current == startId) {
            path.add(0, startId);
        }
        return path;
    }
}
