/*
 * ============================================================================
 * SHORTEST PATH ALGORITHM TEMPLATES
 * ============================================================================
 *
 * This file contains the three core shortest path algorithms used in coding
 * interviews: Dijkstra's, Bellman-Ford, and their variants.
 *
 * ┌──────────────────┬──────────────────┬───────────────────┬─────────────────┐
 * │ Algorithm        │ BFS              │ Dijkstra          │ Bellman-Ford    │
 * ├──────────────────┼──────────────────┼───────────────────┼─────────────────┤
 * │ Graph Type       │ Unweighted       │ Non-negative wts  │ Any weights     │
 * │ Negative Weights │ N/A              │ NO                │ YES             │
 * │ Negative Cycles  │ N/A              │ NO                │ Detects them    │
 * │ Time Complexity  │ O(V + E)         │ O((V+E) log V)    │ O(V * E)        │
 * │ Best For         │ Unweighted       │ Weighted, no neg  │ Neg wts / K     │
 * │                  │ shortest path    │ general purpose   │ limited edges   │
 * │ Data Structure   │ Queue            │ PriorityQueue     │ Relaxation loop │
 * └──────────────────┴──────────────────┴───────────────────┴─────────────────┘
 *
 * DECISION GUIDE:
 *  1. Unweighted graph? → Use BFS (see GraphTraversal.java)
 *  2. Weighted, all non-negative? → Use Dijkstra
 *  3. Weighted with negative edges? → Use Bellman-Ford
 *  4. Need to limit number of edges/stops? → Use Bellman-Ford (LC 787)
 *
 * APPLICABLE PROBLEMS:
 *  - LC 743  Network Delay Time (Dijkstra)
 *  - LC 787  Cheapest Flights Within K Stops (Bellman-Ford variant)
 *  - LC 1514 Path with Maximum Probability (modified Dijkstra)
 *  - LC 1631 Path With Minimum Effort (modified Dijkstra)
 *  - LC 505  The Maze II (Dijkstra on implicit graph)
 *  - LC 882  Reachable Nodes In Subdivided Graph
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Templates for Dijkstra's and Bellman-Ford shortest path algorithms.
 *
 * <p>Key complexity summary:
 * <ul>
 *   <li>Dijkstra: O((V + E) log V) with binary heap</li>
 *   <li>Bellman-Ford: O(V * E)</li>
 * </ul>
 */
public class ShortestPath {

    // ==================== DIJKSTRA'S ALGORITHM ====================

    /**
     * Dijkstra's Algorithm — single source shortest path.
     *
     * <p>Finds shortest distances from a source node to all other nodes
     * in a graph with NON-NEGATIVE edge weights.
     *
     * <p>Implementation uses a min-heap (PriorityQueue). We use the
     * "lazy deletion" approach: instead of decreasing keys, we add
     * duplicate entries and skip stale ones.
     *
     * <p>Pattern: LC 743 Network Delay Time.
     *
     * TIP: Always check for non-negative weights. Dijkstra gives WRONG
     * results with negative edge weights.
     *
     * @param graph  adjacency list: graph[u] = list of {neighbor, weight}
     * @param source starting node
     * @param n      number of nodes
     * @return dist array where dist[i] = shortest distance from source to i
     *         (Integer.MAX_VALUE if unreachable)
     *
     * Time:  O((V + E) log V) with binary heap
     * Space: O(V + E)
     */
    public static int[] dijkstra(List<int[]>[] graph, int source, int n) {
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[source] = 0;

        // Min-heap: {distance, node}
        // TIP: Put distance first so PQ sorts by distance naturally
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.offer(new int[]{0, source});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int d = curr[0], u = curr[1];

            // TIP: Skip stale entries — this node was already processed
            // with a shorter distance. This is the "lazy deletion" trick.
            if (d > dist[u]) continue;

            for (int[] edge : graph[u]) {
                int v = edge[0], weight = edge[1];
                int newDist = dist[u] + weight;

                // Relaxation: found a shorter path to v
                if (newDist < dist[v]) {
                    dist[v] = newDist;
                    pq.offer(new int[]{newDist, v});
                }
            }
        }
        return dist;
    }

    /**
     * Dijkstra's Algorithm with path reconstruction.
     *
     * <p>Returns both the shortest distances and the actual shortest path
     * to any target node.
     *
     * @param graph  adjacency list: graph[u] = list of {neighbor, weight}
     * @param source starting node
     * @param target target node
     * @param n      number of nodes
     * @return shortest path from source to target as a list, empty if no path
     *
     * Time:  O((V + E) log V)
     * Space: O(V + E)
     */
    public static List<Integer> dijkstraWithPath(List<int[]>[] graph, int source,
                                                  int target, int n) {
        int[] dist = new int[n];
        int[] prev = new int[n]; // prev[v] = previous node on shortest path to v
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[source] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.offer(new int[]{0, source});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int d = curr[0], u = curr[1];

            if (d > dist[u]) continue;

            // TIP: Can early-terminate when we pop the target node.
            // Once popped, we have the shortest distance to target.
            if (u == target) break;

            for (int[] edge : graph[u]) {
                int v = edge[0], weight = edge[1];
                int newDist = dist[u] + weight;
                if (newDist < dist[v]) {
                    dist[v] = newDist;
                    prev[v] = u; // Track predecessor
                    pq.offer(new int[]{newDist, v});
                }
            }
        }

        // Reconstruct path by backtracking from target
        List<Integer> path = new ArrayList<>();
        if (dist[target] == Integer.MAX_VALUE) return path; // No path exists

        for (int node = target; node != -1; node = prev[node]) {
            path.add(node);
        }
        Collections.reverse(path);
        return path;
    }

    // ==================== BELLMAN-FORD ALGORITHM ====================

    /**
     * Bellman-Ford Algorithm — handles graphs with negative edge weights.
     *
     * <p>Core Idea: Relax ALL edges V-1 times. After V-1 iterations,
     * all shortest paths (with at most V-1 edges) are found.
     *
     * <p>Can also detect negative weight cycles: if any edge can still be
     * relaxed after V-1 iterations, a negative cycle exists.
     *
     * @param n      number of nodes
     * @param edges  edge list: {from, to, weight}
     * @param source starting node
     * @return dist array (Integer.MAX_VALUE if unreachable),
     *         null if negative cycle detected
     *
     * Time:  O(V * E)
     * Space: O(V)
     */
    public static int[] bellmanFord(int n, int[][] edges, int source) {
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[source] = 0;

        // Relax all edges V-1 times
        for (int i = 0; i < n - 1; i++) {
            boolean updated = false;
            for (int[] edge : edges) {
                int u = edge[0], v = edge[1], w = edge[2];
                // TIP: Check dist[u] != MAX to avoid integer overflow
                if (dist[u] != Integer.MAX_VALUE && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    updated = true;
                }
            }
            // Early termination: if no update in this round, we're done
            // This is a significant optimization for sparse graphs
            if (!updated) break;
        }

        // Check for negative weight cycles (one more relaxation pass)
        for (int[] edge : edges) {
            int u = edge[0], v = edge[1], w = edge[2];
            if (dist[u] != Integer.MAX_VALUE && dist[u] + w < dist[v]) {
                // Negative cycle detected!
                return null;
            }
        }

        return dist;
    }

    /**
     * Bellman-Ford variant — Cheapest flights within K stops.
     *
     * <p>Key Modification: Instead of V-1 iterations, we only do K+1
     * iterations (K stops = K+1 edges). We also copy the dist array
     * before each round to prevent "cascading" updates within the same
     * iteration.
     *
     * <p>Pattern: LC 787 Cheapest Flights Within K Stops.
     *
     * TIP: The copy of dist[] is CRITICAL. Without it, updates from the
     * current iteration can cascade and allow paths longer than K+1 edges.
     *
     * @param n       number of cities
     * @param flights array of {from, to, price}
     * @param src     source city
     * @param dst     destination city
     * @param k       maximum number of stops
     * @return cheapest price, or -1 if no route within K stops
     *
     * Time:  O(K * E)
     * Space: O(V)
     */
    public static int cheapestFlightsWithinKStops(int n, int[][] flights,
                                                   int src, int dst, int k) {
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[src] = 0;

        // K stops means at most K+1 edges
        for (int i = 0; i <= k; i++) {
            // TIP: Copy dist to prevent cascading relaxations
            // We want to only use distances from the PREVIOUS round
            int[] prev = Arrays.copyOf(dist, n);

            boolean updated = false;
            for (int[] flight : flights) {
                int u = flight[0], v = flight[1], w = flight[2];
                // Use prev[] for source distance, not current dist[]
                if (prev[u] != Integer.MAX_VALUE && prev[u] + w < dist[v]) {
                    dist[v] = prev[u] + w;
                    updated = true;
                }
            }
            // Early termination
            if (!updated) break;
        }

        return dist[dst] == Integer.MAX_VALUE ? -1 : dist[dst];
    }

    // ==================== HELPER: BUILD WEIGHTED GRAPH ====================

    /**
     * Builds a weighted adjacency list from edges.
     *
     * @param n     number of nodes
     * @param edges array of {from, to, weight}
     * @param directed true for directed, false for undirected
     * @return adjacency list where graph[u] = list of {neighbor, weight}
     *
     * Time:  O(V + E)
     * Space: O(V + E)
     */
    @SuppressWarnings("unchecked")
    public static List<int[]>[] buildWeightedGraph(int n, int[][] edges, boolean directed) {
        List<int[]>[] graph = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }
        for (int[] edge : edges) {
            graph[edge[0]].add(new int[]{edge[1], edge[2]});
            if (!directed) {
                graph[edge[1]].add(new int[]{edge[0], edge[2]});
            }
        }
        return graph;
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates shortest path algorithms with sample inputs.
     */
    public static void main(String[] args) {
        System.out.println("=== Shortest Path Templates ===\n");

        // --- Build a weighted directed graph ---
        //     0 --(1)--> 1 --(3)--> 3
        //     |          |
        //   (4)        (1)
        //     |          |
        //     v          v
        //     2 --(5)--> 3
        int[][] edges = {
            {0, 1, 1}, {0, 2, 4},
            {1, 2, 1}, {1, 3, 3},
            {2, 3, 5}
        };

        // ---- Dijkstra ----
        List<int[]>[] graph = buildWeightedGraph(4, edges, true);
        int[] dist = dijkstra(graph, 0, 4);
        System.out.println("Dijkstra from 0: " + Arrays.toString(dist));
        // Expected: [0, 1, 2, 4]

        // ---- Dijkstra with Path Reconstruction ----
        List<Integer> path = dijkstraWithPath(graph, 0, 3, 4);
        System.out.println("Shortest path 0 → 3: " + path);
        // Expected: [0, 1, 3]

        // ---- Bellman-Ford ----
        int[] bfDist = bellmanFord(4, edges, 0);
        System.out.println("Bellman-Ford from 0: " + Arrays.toString(bfDist));
        // Expected: [0, 1, 2, 4]

        // ---- Bellman-Ford with negative edge (no negative cycle) ----
        int[][] negEdges = {
            {0, 1, 4}, {0, 2, 5},
            {1, 2, -3}, {2, 3, 4}
        };
        int[] negDist = bellmanFord(4, negEdges, 0);
        System.out.println("Bellman-Ford (neg edges) from 0: "
                + Arrays.toString(negDist));
        // Expected: [0, 4, 1, 5]

        // ---- Bellman-Ford — negative cycle detection ----
        int[][] negCycleEdges = {
            {0, 1, 1}, {1, 2, -1},
            {2, 0, -1}
        };
        int[] cycleResult = bellmanFord(3, negCycleEdges, 0);
        System.out.println("Negative cycle detected: " + (cycleResult == null));
        // Expected: true

        // ---- Cheapest Flights Within K Stops (LC 787) ----
        //   0 --(100)--> 1
        //   |             |
        //  (500)        (100)
        //   |             |
        //   v             v
        //   2 <--(100)--- 2    (but we use directed edges)
        int[][] flights = {
            {0, 1, 100}, {1, 2, 100}, {0, 2, 500}
        };
        int cheapest = cheapestFlightsWithinKStops(3, flights, 0, 2, 1);
        System.out.println("Cheapest with K=1 stops: " + cheapest);
        // Expected: 200 (0→1→2)

        int cheapestDirect = cheapestFlightsWithinKStops(3, flights, 0, 2, 0);
        System.out.println("Cheapest with K=0 stops: " + cheapestDirect);
        // Expected: 500 (0→2 direct)

        System.out.println("\n=== Done ===");
    }
}
