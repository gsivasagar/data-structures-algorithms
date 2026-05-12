/*
 * ============================================================================
 * UnionFind.java — Disjoint Set Union (DSU) / Union-Find Implementation
 * ============================================================================
 *
 * Overview:
 *   Union-Find (also called Disjoint Set Union or DSU) is a data structure
 *   that tracks a set of elements partitioned into non-overlapping subsets
 *   (connected components). It provides near-constant-time operations to:
 *     - Merge two components (union)
 *     - Check if two elements are in the same component (find/isConnected)
 *
 * When to use:
 *   - Detecting cycles in undirected graphs
 *   - Finding connected components
 *   - Kruskal's minimum spanning tree algorithm
 *   - Dynamic connectivity queries ("are X and Y connected?")
 *   - Grouping / merging accounts, networks, regions
 *
 * Key Optimizations:
 *   1. Path Compression — during find(), make every node point directly
 *      to the root, flattening the tree.
 *   2. Union by Rank — always attach the shorter tree under the taller
 *      tree's root, keeping the tree balanced.
 *
 *   With both optimizations, operations run in O(α(n)) amortized time,
 *   where α is the inverse Ackermann function — effectively constant
 *   (α(n) ≤ 4 for any practical input size).
 *
 * Applicable Problems:
 *   - LC 200  (Number of Islands — alternative to BFS/DFS)
 *   - LC 547  (Number of Provinces / Friend Circles)
 *   - LC 684  (Redundant Connection — cycle detection)
 *   - LC 721  (Accounts Merge)
 *   - LC 1971 (Find if Path Exists in Graph)
 *   - LC 323  (Number of Connected Components in Undirected Graph)
 *   - LC 990  (Satisfiability of Equality Equations)
 *   - LC 1135 (Connecting Cities With Minimum Cost — Kruskal's MST)
 *
 * TIP: Union-Find is often interchangeable with BFS/DFS for connectivity
 *      problems, but it excels when edges arrive dynamically (online) or
 *      when you need to count/track components efficiently.
 * ============================================================================
 */

package datastructures;

/**
 * Disjoint Set Union (Union-Find) with path compression and union by rank.
 *
 * <p>Complexity summary:
 * <ul>
 *   <li>find:               O(α(n)) amortized ≈ O(1)</li>
 *   <li>union:              O(α(n)) amortized ≈ O(1)</li>
 *   <li>isConnected:        O(α(n)) amortized ≈ O(1)</li>
 *   <li>getComponentCount:  O(1)</li>
 *   <li>getComponentSize:   O(α(n)) amortized ≈ O(1)</li>
 *   <li>Space:              O(n) for parent, rank, and size arrays</li>
 * </ul>
 */
public class UnionFind {

    /** parent[i] = parent of element i. If parent[i] == i, then i is a root. */
    private int[] parent;

    /**
     * rank[i] = upper bound on the height of the subtree rooted at i.
     * Used to keep the tree balanced during union operations.
     */
    private int[] rank;

    /**
     * size[i] = number of elements in the component rooted at i.
     * Only meaningful when i is a root (use find(i) first).
     */
    private int[] size;

    /** The number of disjoint components (connected components). */
    private int componentCount;

    // ==================== CONSTRUCTOR ====================

    /**
     * Initializes a Union-Find structure with n elements (0 to n-1).
     * Each element starts in its own component.
     *
     * @param n the number of elements
     *
     * Time:  O(n) — initialize all arrays
     * Space: O(n) — three arrays of size n
     */
    public UnionFind(int n) {
        this.parent = new int[n];
        this.rank = new int[n];
        this.size = new int[n];
        this.componentCount = n;

        for (int i = 0; i < n; i++) {
            parent[i] = i;  // Each element is its own parent (self-loop = root)
            rank[i] = 0;    // Initial rank is 0 (single node, height 0)
            size[i] = 1;    // Each component initially has size 1
        }
    }

    // ==================== FIND (WITH PATH COMPRESSION) ====================

    /**
     * Finds the root (representative) of the component containing element x.
     *
     * <p>Uses <b>path compression</b>: during traversal to the root, every
     * node along the path is made to point directly to the root. This
     * flattens the tree, making future queries faster.
     *
     * <pre>
     * Before path compression:     After path compression:
     *         0                            0
     *        /                           / | \
     *       1                           1  2  3
     *      /
     *     2
     *    /
     *   3
     *
     * find(3) compresses the path: 3→2→1→0 becomes 3→0, 2→0, 1→0
     * </pre>
     *
     * @param x the element to find the root of
     * @return the root of the component containing x
     *
     * Time:  O(α(n)) amortized — nearly O(1) with path compression
     * Space: O(α(n)) amortized for recursion (or O(1) for iterative variant)
     *
     * TIP: Path compression can be done recursively (cleaner) or iteratively
     *      (avoids stack overflow for very deep trees). Below is the recursive version.
     */
    public int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]); // Path compression: point directly to root
        }
        return parent[x];
    }

    /*
     * Iterative find with path compression (alternative — avoids recursion):
     *
     * public int findIterative(int x) {
     *     int root = x;
     *     while (root != parent[root]) {
     *         root = parent[root];
     *     }
     *     // Path compression: point all nodes to root
     *     while (x != root) {
     *         int next = parent[x];
     *         parent[x] = root;
     *         x = next;
     *     }
     *     return root;
     * }
     */

    // ==================== UNION (WITH UNION BY RANK) ====================

    /**
     * Merges the components containing elements x and y.
     *
     * <p>Uses <b>union by rank</b>: the tree with smaller rank is attached
     * under the root of the tree with larger rank. This prevents the tree
     * from becoming too tall (keeps operations efficient).
     *
     * <p>Returns true if x and y were in different components (merge happened),
     * false if they were already connected (no-op).
     *
     * @param x the first element
     * @param y the second element
     * @return true if the union was performed (components were different)
     *
     * Time:  O(α(n)) amortized — dominated by the find() calls
     * Space: O(1) — only pointer/rank updates
     *
     * TIP: Returning a boolean is useful for cycle detection. If union()
     *      returns false, x and y are already connected, meaning the edge
     *      (x, y) creates a cycle. This is the key insight for LC 684.
     */
    public boolean union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);

        // Already in the same component — no merge needed
        if (rootX == rootY) {
            return false;
        }

        // Union by rank: attach smaller tree under larger tree's root
        if (rank[rootX] < rank[rootY]) {
            parent[rootX] = rootY;
            size[rootY] += size[rootX]; // Update size of the absorbing component
        } else if (rank[rootX] > rank[rootY]) {
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
        } else {
            // Same rank: arbitrarily choose rootX as the new root, increment its rank
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
            rank[rootX]++;
        }

        componentCount--; // One fewer component after merging
        return true;
    }

    // ==================== IS CONNECTED ====================

    /**
     * Checks whether elements x and y are in the same component.
     *
     * @param x the first element
     * @param y the second element
     * @return true if x and y are in the same component
     *
     * Time:  O(α(n)) amortized
     * Space: O(1)
     */
    public boolean isConnected(int x, int y) {
        return find(x) == find(y);
    }

    // ==================== COMPONENT COUNT ====================

    /**
     * Returns the current number of disjoint components.
     *
     * <p>Starts at n (each element is its own component) and decreases
     * by 1 with each successful union.
     *
     * <p>Applicable problems: LC 200 (Number of Islands), LC 547 (Number of Provinces),
     * LC 323 (Number of Connected Components)
     *
     * @return the number of connected components
     *
     * Time:  O(1)
     * Space: O(1)
     */
    public int getComponentCount() {
        return componentCount;
    }

    // ==================== COMPONENT SIZE ====================

    /**
     * Returns the number of elements in the component containing element x.
     *
     * <p>The size is tracked at the root of each component. We find the
     * root of x and return its size.
     *
     * @param x the element to query
     * @return the size of the component containing x
     *
     * Time:  O(α(n)) amortized — dominated by find()
     * Space: O(1)
     */
    public int getComponentSize(int x) {
        return size[find(x)];
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates Union-Find operations with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== UNION-FIND (DISJOINT SET UNION) ==========\n");

        // Create a Union-Find with 10 elements (0 through 9)
        UnionFind uf = new UnionFind(10);
        System.out.println("Initial component count: " + uf.getComponentCount());
        // Expected: 10 (each element is its own component)

        // --- Perform unions ---
        System.out.println("\n--- Performing Unions ---");

        // Create component {0, 1, 2}
        System.out.println("union(0, 1): " + uf.union(0, 1)); // true
        System.out.println("union(1, 2): " + uf.union(1, 2)); // true

        // Create component {3, 4, 5}
        System.out.println("union(3, 4): " + uf.union(3, 4)); // true
        System.out.println("union(4, 5): " + uf.union(4, 5)); // true

        // Create component {6, 7}
        System.out.println("union(6, 7): " + uf.union(6, 7)); // true

        System.out.println("\nComponent count after unions: " + uf.getComponentCount());
        // Expected: 5 components: {0,1,2}, {3,4,5}, {6,7}, {8}, {9}

        // --- Test connectivity ---
        System.out.println("\n--- Connectivity Queries ---");
        System.out.println("isConnected(0, 2): " + uf.isConnected(0, 2)); // true
        System.out.println("isConnected(0, 3): " + uf.isConnected(0, 3)); // false
        System.out.println("isConnected(3, 5): " + uf.isConnected(3, 5)); // true
        System.out.println("isConnected(6, 7): " + uf.isConnected(6, 7)); // true
        System.out.println("isConnected(8, 9): " + uf.isConnected(8, 9)); // false

        // --- Test component size ---
        System.out.println("\n--- Component Sizes ---");
        System.out.println("Size of component containing 0: " + uf.getComponentSize(0)); // 3
        System.out.println("Size of component containing 3: " + uf.getComponentSize(3)); // 3
        System.out.println("Size of component containing 6: " + uf.getComponentSize(6)); // 2
        System.out.println("Size of component containing 8: " + uf.getComponentSize(8)); // 1

        // --- Merge two larger components ---
        System.out.println("\n--- Merging Larger Components ---");
        System.out.println("union(2, 4): " + uf.union(2, 4)); // true — merges {0,1,2} and {3,4,5}
        System.out.println("Component count: " + uf.getComponentCount()); // 4
        System.out.println("Size of merged component: " + uf.getComponentSize(0)); // 6
        System.out.println("isConnected(0, 5): " + uf.isConnected(0, 5)); // true

        // --- Redundant union (cycle detection) ---
        System.out.println("\n--- Cycle Detection (Redundant Union) ---");
        System.out.println("union(0, 5): " + uf.union(0, 5)); // false — already connected!
        // TIP: In LC 684 (Redundant Connection), this false return identifies the redundant edge.

        // --- Example: Number of Islands pattern ---
        System.out.println("\n--- Example: Number of Islands Pattern (LC 200) ---");
        System.out.println("Grid (1 = land, 0 = water):");
        int[][] grid = {
            {1, 1, 0, 0, 0},
            {1, 1, 0, 0, 0},
            {0, 0, 1, 0, 0},
            {0, 0, 0, 1, 1}
        };
        for (int[] row : grid) {
            StringBuilder sb = new StringBuilder("  ");
            for (int cell : row) sb.append(cell).append(" ");
            System.out.println(sb);
        }

        int rows = grid.length, cols = grid[0].length;
        UnionFind islandUF = new UnionFind(rows * cols);
        int waterCount = 0;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 0) {
                    waterCount++;
                    continue;
                }
                // Connect with right and down neighbors (avoid double-counting)
                if (c + 1 < cols && grid[r][c + 1] == 1) {
                    islandUF.union(r * cols + c, r * cols + c + 1);
                }
                if (r + 1 < rows && grid[r + 1][c] == 1) {
                    islandUF.union(r * cols + c, (r + 1) * cols + c);
                }
            }
        }
        // Total components minus water cells = number of islands
        System.out.println("Number of islands: " + (islandUF.getComponentCount() - waterCount));
        // Expected: 3
    }
}
