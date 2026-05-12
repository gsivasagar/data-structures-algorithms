/*
 * ============================================================================
 * MINIMUM SPANNING TREE (MST) TEMPLATES
 * ============================================================================
 *
 * A Minimum Spanning Tree is a subset of edges in a weighted undirected graph
 * that connects ALL vertices with the MINIMUM total edge weight and NO CYCLES.
 *
 * Properties of MST:
 *  - Contains exactly V - 1 edges (for V vertices).
 *  - A tree (connected, acyclic).
 *  - May not be unique (if edges have duplicate weights).
 *
 * TWO MAIN ALGORITHMS:
 *  ┌─────────────────┬────────────────────────┬──────────────────────────┐
 *  │ Property        │ Kruskal's              │ Prim's                   │
 *  ├─────────────────┼────────────────────────┼──────────────────────────┤
 *  │ Strategy        │ Pick smallest edge     │ Grow tree from a node    │
 *  │                 │ that doesn't form cycle│ by adding cheapest edge  │
 *  │ Data Structure  │ Sort edges + Union-Find│ PriorityQueue            │
 *  │ Time Complexity │ O(E log E)             │ O(E log V) with heap     │
 *  │ Best For        │ Sparse graphs,         │ Dense graphs,            │
 *  │                 │ edge list given         │ adjacency list given     │
 *  │ Graph Format    │ Edge list (natural)    │ Adjacency list (natural) │
 *  └─────────────────┴────────────────────────┴──────────────────────────┘
 *
 * DECISION GUIDE:
 *  - Edge list given? → Kruskal's (no need to build adjacency list)
 *  - Dense graph (E ≈ V²)? → Prim's (or Kruskal's — similar performance)
 *  - Need Union-Find anyway? → Kruskal's (natural fit)
 *  - In practice, both work well. For interviews, Kruskal's is often
 *    easier to code from scratch.
 *
 * APPLICABLE PROBLEMS:
 *  - LC 1584 Min Cost to Connect All Points (MST on complete graph)
 *  - LC 1135 Connecting Cities With Minimum Cost
 *  - LC 1168 Optimize Water Distribution in a Village
 *  - LC 1489 Find Critical and Pseudo-Critical Edges in MST
 *
 * ============================================================================
 */

import java.util.*;

/**
 * MST templates using Kruskal's and Prim's algorithms.
 *
 * <p>Both produce a Minimum Spanning Tree with total weight minimized.
 */
public class MinimumSpanningTree {

    // ==================== UNION-FIND (for Kruskal's) ====================

    /**
     * Union-Find (Disjoint Set Union) data structure with:
     * - Path compression (in find)
     * - Union by rank (in union)
     *
     * <p>These optimizations give near O(1) amortized time per operation,
     * formally O(α(n)) where α is the inverse Ackermann function.
     */
    static class UnionFind {
        private int[] parent;
        private int[] rank;
        private int components; // Track number of connected components

        /**
         * Initialize Union-Find with n elements (0-indexed).
         *
         * @param n number of elements
         *
         * Time:  O(n)
         * Space: O(n)
         */
        public UnionFind(int n) {
            parent = new int[n];
            rank = new int[n];
            components = n;
            for (int i = 0; i < n; i++) {
                parent[i] = i; // Each element is its own parent initially
            }
        }

        /**
         * Find the root/representative of the set containing x.
         * Uses path compression to flatten the tree.
         *
         * @param x element to find
         * @return root of x's set
         *
         * Time: O(α(n)) amortized ≈ O(1)
         */
        public int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]); // Path compression
            }
            return parent[x];
        }

        /**
         * Union two sets. Returns true if they were in different sets
         * (i.e., the union actually merged something).
         *
         * @param x first element
         * @param y second element
         * @return true if x and y were in different sets (merged),
         *         false if already in the same set
         *
         * Time: O(α(n)) amortized ≈ O(1)
         */
        public boolean union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);

            if (rootX == rootY) return false; // Already connected

            // Union by rank: attach smaller tree under larger tree
            if (rank[rootX] < rank[rootY]) {
                parent[rootX] = rootY;
            } else if (rank[rootX] > rank[rootY]) {
                parent[rootY] = rootX;
            } else {
                parent[rootY] = rootX;
                rank[rootX]++;
            }
            components--;
            return true;
        }

        /**
         * @return number of connected components
         */
        public int getComponents() {
            return components;
        }
    }

    // ==================== KRUSKAL'S ALGORITHM ====================

    /**
     * Kruskal's Algorithm — builds MST by greedily selecting smallest edges.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>Sort all edges by weight (ascending).</li>
     *   <li>For each edge, if it connects two different components
     *       (using Union-Find), add it to MST.</li>
     *   <li>Stop when MST has V-1 edges.</li>
     * </ol>
     *
     * <p>Pattern: LC 1584 Min Cost to Connect All Points.
     *
     * TIP: If the graph is disconnected, Kruskal's will produce a
     * Minimum Spanning Forest (not a single tree).
     *
     * @param n     number of nodes
     * @param edges array of {from, to, weight}
     * @return total weight of MST, or -1 if graph is disconnected
     *
     * Time:  O(E log E) — dominated by sorting
     * Space: O(V) for Union-Find
     */
    public static int kruskal(int n, int[][] edges) {
        // Step 1: Sort edges by weight
        Arrays.sort(edges, (a, b) -> a[2] - b[2]);

        // Step 2: Process edges with Union-Find
        UnionFind uf = new UnionFind(n);
        int totalWeight = 0;
        int edgesUsed = 0;

        for (int[] edge : edges) {
            int u = edge[0], v = edge[1], weight = edge[2];

            // If u and v are in different components, add this edge
            if (uf.union(u, v)) {
                totalWeight += weight;
                edgesUsed++;

                // TIP: MST has exactly V-1 edges. Early termination.
                if (edgesUsed == n - 1) break;
            }
            // If already connected, skip (would create a cycle)
        }

        // Check if all nodes are connected
        return edgesUsed == n - 1 ? totalWeight : -1;
    }

    /**
     * Kruskal's with MST edge list — returns the edges in the MST.
     *
     * @param n     number of nodes
     * @param edges array of {from, to, weight}
     * @return list of edges in the MST, or empty if disconnected
     *
     * Time:  O(E log E)
     * Space: O(V + E)
     */
    public static List<int[]> kruskalWithEdges(int n, int[][] edges) {
        Arrays.sort(edges, (a, b) -> a[2] - b[2]);
        UnionFind uf = new UnionFind(n);
        List<int[]> mstEdges = new ArrayList<>();

        for (int[] edge : edges) {
            if (uf.union(edge[0], edge[1])) {
                mstEdges.add(edge);
                if (mstEdges.size() == n - 1) break;
            }
        }

        if (mstEdges.size() != n - 1) {
            return new ArrayList<>(); // Disconnected graph
        }
        return mstEdges;
    }

    // ==================== PRIM'S ALGORITHM ====================

    /**
     * Prim's Algorithm — grows MST from a starting node using a min-heap.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>Start from any node (node 0).</li>
     *   <li>Add all its edges to a min-heap.</li>
     *   <li>Pop the smallest edge; if it leads to an unvisited node,
     *       add that node to MST and push its edges.</li>
     *   <li>Repeat until MST has V nodes.</li>
     * </ol>
     *
     * <p>Pattern: LC 1584 Min Cost to Connect All Points.
     *
     * TIP: Prim's is conceptually similar to Dijkstra's — both use
     * a priority queue and grow a set greedily. The difference:
     * Dijkstra minimizes distance from source, Prim minimizes edge weight.
     *
     * @param n     number of nodes
     * @param edges array of {from, to, weight} (undirected)
     * @return total weight of MST, or -1 if graph is disconnected
     *
     * Time:  O(E log V) with binary heap
     * Space: O(V + E)
     */
    public static int prim(int n, int[][] edges) {
        // Build adjacency list
        @SuppressWarnings("unchecked")
        List<int[]>[] graph = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }
        for (int[] edge : edges) {
            graph[edge[0]].add(new int[]{edge[1], edge[2]});
            graph[edge[1]].add(new int[]{edge[0], edge[2]});
        }

        // Min-heap: {weight, node}
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        boolean[] inMST = new boolean[n];
        int totalWeight = 0;
        int nodesInMST = 0;

        // Start from node 0
        pq.offer(new int[]{0, 0}); // {weight=0, node=0}

        while (!pq.isEmpty() && nodesInMST < n) {
            int[] curr = pq.poll();
            int weight = curr[0], u = curr[1];

            // Skip if already in MST (lazy deletion, like Dijkstra)
            if (inMST[u]) continue;

            // Add to MST
            inMST[u] = true;
            totalWeight += weight;
            nodesInMST++;

            // Add all edges from this node to the heap
            for (int[] neighbor : graph[u]) {
                int v = neighbor[0], w = neighbor[1];
                if (!inMST[v]) {
                    pq.offer(new int[]{w, v});
                }
            }
        }

        return nodesInMST == n ? totalWeight : -1;
    }

    // ==================== LC 1584: MIN COST TO CONNECT ALL POINTS ====================

    /**
     * Min Cost to Connect All Points — complete graph MST.
     *
     * <p>Given n points, find the minimum cost to connect all points where
     * the cost between two points is the Manhattan distance.
     *
     * <p>Pattern: LC 1584.
     *
     * TIP: Since the graph is complete (every pair of points has an edge),
     * we have E = V*(V-1)/2 edges. Both Kruskal's and Prim's work.
     * Prim's is often slightly better here since we don't need to store
     * all edges upfront.
     *
     * @param points array of [x, y] coordinates
     * @return minimum cost to connect all points
     *
     * Time:  O(V^2 log V) — V^2 edges, each processed with log V heap
     * Space: O(V^2) for edges or O(V) for Prim's optimized
     */
    public static int minCostConnectPoints(int[][] points) {
        int n = points.length;

        // Prim's approach (avoids generating all edges upfront)
        boolean[] inMST = new boolean[n];
        // minDist[i] = minimum distance from node i to any node in MST
        int[] minDist = new int[n];
        Arrays.fill(minDist, Integer.MAX_VALUE);
        minDist[0] = 0;

        int totalCost = 0;

        for (int added = 0; added < n; added++) {
            // Find the non-MST node with smallest distance to MST
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!inMST[i] && (u == -1 || minDist[i] < minDist[u])) {
                    u = i;
                }
            }

            inMST[u] = true;
            totalCost += minDist[u];

            // Update distances from remaining nodes to MST
            for (int v = 0; v < n; v++) {
                if (!inMST[v]) {
                    int dist = Math.abs(points[u][0] - points[v][0])
                             + Math.abs(points[u][1] - points[v][1]);
                    minDist[v] = Math.min(minDist[v], dist);
                }
            }
        }

        return totalCost;
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates MST algorithms with sample inputs.
     */
    public static void main(String[] args) {
        System.out.println("=== Minimum Spanning Tree Templates ===\n");

        // --- Sample Graph ---
        //      0
        //    / | \
        //  1   4   7
        //  |     \
        //  2------3
        //        / \
        //       5   6
        //
        // Using a simpler example:
        //   0 --(1)-- 1
        //   |         |
        //  (4)       (2)
        //   |         |
        //   2 --(3)-- 3
        //   |
        //  (5)
        //   |
        //   4

        int[][] edges = {
            {0, 1, 1}, {0, 2, 4}, {1, 3, 2},
            {2, 3, 3}, {2, 4, 5}
        };

        // ---- Kruskal's ----
        // TIP: Kruskal's sorts edges, so make a copy if you need originals
        int[][] edgesCopy1 = Arrays.stream(edges).map(int[]::clone).toArray(int[][]::new);
        int kruskalWeight = kruskal(5, edgesCopy1);
        System.out.println("Kruskal's MST weight: " + kruskalWeight);
        // Expected: 1 + 2 + 3 + 5 = 11

        // ---- Kruskal's with edges ----
        int[][] edgesCopy2 = Arrays.stream(edges).map(int[]::clone).toArray(int[][]::new);
        List<int[]> mstEdges = kruskalWithEdges(5, edgesCopy2);
        System.out.print("MST edges: ");
        for (int[] e : mstEdges) {
            System.out.print(Arrays.toString(e) + " ");
        }
        System.out.println();

        // ---- Prim's ----
        int primWeight = prim(5, edges);
        System.out.println("Prim's MST weight: " + primWeight);
        // Expected: same as Kruskal's = 11

        // ---- LC 1584: Min Cost to Connect All Points ----
        int[][] points = {{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}};
        int minCost = minCostConnectPoints(points);
        System.out.println("Min cost to connect points: " + minCost);
        // Expected: 20

        // ---- Disconnected graph ----
        int[][] disconnected = {{0, 1, 5}};
        int disconnResult = kruskal(3, disconnected);
        System.out.println("Disconnected graph MST: " + disconnResult);
        // Expected: -1 (not all nodes connected)

        System.out.println("\n=== Done ===");
    }
}
