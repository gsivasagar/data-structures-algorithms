/*
 * ============================================================================
 * GRAPH TRAVERSAL TEMPLATES — BFS & DFS
 * ============================================================================
 *
 * This file contains foundational graph traversal patterns used extensively
 * in coding interviews. It covers Breadth-First Search (BFS) and Depth-First
 * Search (DFS) with multiple variations for different problem types.
 *
 * KEY CONCEPTS:
 *  - Adjacency list representation is preferred for sparse graphs (most
 *    interview problems). O(V + E) space vs O(V^2) for adjacency matrix.
 *  - BFS explores nodes level by level → optimal for shortest path in
 *    unweighted graphs.
 *  - DFS explores as deep as possible before backtracking → natural for
 *    connectivity, cycle detection, and exhaustive search.
 *
 * WHEN TO USE:
 *  - BFS: shortest path (unweighted), level-order traversal, multi-source
 *         problems, word transformations.
 *  - DFS: cycle detection, connected components, topological sort,
 *         exhaustive exploration, path finding.
 *
 * APPLICABLE PROBLEMS:
 *  - LC 200  Number of Islands
 *  - LC 994  Rotting Oranges
 *  - LC 127  Word Ladder
 *  - LC 133  Clone Graph
 *  - LC 207  Course Schedule
 *  - LC 695  Max Area of Island
 *  - LC 547  Number of Provinces
 *  - LC 841  Keys and Rooms
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Comprehensive graph traversal templates for coding interviews.
 *
 * <p>Time complexities (for adjacency list representation):
 * <ul>
 *   <li>BFS: O(V + E) time, O(V) space</li>
 *   <li>DFS: O(V + E) time, O(V) space (recursion stack or explicit stack)</li>
 * </ul>
 */
public class GraphTraversal {

    // ==================== GRAPH REPRESENTATION ====================

    /**
     * Builds an adjacency list from an edge list for an undirected graph.
     *
     * @param n        number of nodes (0-indexed: 0 to n-1)
     * @param edges    array of edges where edges[i] = [u, v]
     * @return adjacency list representation
     *
     * Time:  O(V + E)
     * Space: O(V + E)
     */
    public static List<List<Integer>> buildUndirectedGraph(int n, int[][] edges) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            // Undirected: add edge in both directions
            graph.get(edge[0]).add(edge[1]);
            graph.get(edge[1]).add(edge[0]);
        }
        return graph;
    }

    /**
     * Builds an adjacency list from an edge list for a directed graph.
     *
     * @param n        number of nodes (0-indexed: 0 to n-1)
     * @param edges    array of edges where edges[i] = [from, to]
     * @return adjacency list representation
     *
     * Time:  O(V + E)
     * Space: O(V + E)
     */
    public static List<List<Integer>> buildDirectedGraph(int n, int[][] edges) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            // Directed: only add edge from source to destination
            graph.get(edge[0]).add(edge[1]);
        }
        return graph;
    }

    // ==================== BFS TEMPLATES ====================

    /**
     * Standard BFS on a graph — finds shortest path distances from source
     * in an unweighted graph.
     *
     * <p>Pattern: LC 200, LC 695, LC 841
     *
     * @param graph  adjacency list representation
     * @param source starting node
     * @return array of shortest distances from source (-1 if unreachable)
     *
     * Time:  O(V + E)
     * Space: O(V) for the queue and visited set
     */
    public static int[] bfsShortestPath(List<List<Integer>> graph, int source) {
        int n = graph.size();
        int[] dist = new int[n];
        Arrays.fill(dist, -1); // -1 means unreachable

        Queue<Integer> queue = new LinkedList<>();
        dist[source] = 0;
        queue.offer(source);

        while (!queue.isEmpty()) {
            int node = queue.poll();
            for (int neighbor : graph.get(node)) {
                if (dist[neighbor] == -1) { // Not visited
                    dist[neighbor] = dist[node] + 1;
                    queue.offer(neighbor);
                }
            }
        }
        return dist;
    }

    /**
     * BFS with level tracking — processes nodes level by level.
     * Useful when you need to know the "depth" or "round" of each node.
     *
     * <p>Pattern: Level-order traversal, minimum steps problems.
     *
     * @param graph  adjacency list representation
     * @param source starting node
     * @return number of levels (0-indexed depth of farthest node + 1)
     *
     * Time:  O(V + E)
     * Space: O(V)
     */
    public static int bfsWithLevelTracking(List<List<Integer>> graph, int source) {
        int n = graph.size();
        boolean[] visited = new boolean[n];
        Queue<Integer> queue = new LinkedList<>();

        visited[source] = true;
        queue.offer(source);
        int levels = 0;

        while (!queue.isEmpty()) {
            // TIP: Process all nodes at current level before moving on.
            // Snapshot the size BEFORE processing so newly-added nodes
            // don't get processed in this level.
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                int node = queue.poll();
                for (int neighbor : graph.get(node)) {
                    if (!visited[neighbor]) {
                        visited[neighbor] = true;
                        queue.offer(neighbor);
                    }
                }
            }
            levels++;
        }
        return levels;
    }

    /**
     * Multi-source BFS — starts BFS from multiple sources simultaneously.
     * Classic pattern for LC 994 (Rotting Oranges) and similar spreading
     * problems (fire spreading, zombie infection, etc.).
     *
     * <p>Pattern: LC 994 Rotting Oranges, LC 286 Walls and Gates.
     *
     * <p>Key Insight: Adding all sources to the queue initially is equivalent
     * to connecting them all to a virtual "super source" with distance 0.
     *
     * @param grid   2D grid where 2=source, 1=target, 0=empty
     * @return minimum time to reach all targets, or -1 if impossible
     *
     * Time:  O(rows * cols)
     * Space: O(rows * cols)
     */
    public static int multiSourceBFS(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        Queue<int[]> queue = new LinkedList<>();
        int freshCount = 0;

        // Step 1: Add ALL sources to the queue at once
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 2) {
                    queue.offer(new int[]{r, c});
                } else if (grid[r][c] == 1) {
                    freshCount++;
                }
            }
        }

        // TIP: If no targets exist, answer is 0 (nothing to process)
        if (freshCount == 0) return 0;

        int[][] dirs = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        int time = 0;

        // Step 2: BFS level by level — each level = one time unit
        while (!queue.isEmpty()) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                int[] cell = queue.poll();
                for (int[] d : dirs) {
                    int nr = cell[0] + d[0];
                    int nc = cell[1] + d[1];
                    // Only process valid cells that are "fresh" (value 1)
                    if (nr >= 0 && nr < rows && nc >= 0 && nc < cols
                            && grid[nr][nc] == 1) {
                        grid[nr][nc] = 2; // Mark as processed (acts as visited)
                        freshCount--;
                        queue.offer(new int[]{nr, nc});
                    }
                }
            }
            time++;
        }

        // TIP: If freshCount > 0, some cells were unreachable
        return freshCount == 0 ? time - 1 : -1;
    }

    /**
     * BFS on implicit graph — Word Ladder pattern.
     * The graph is not given explicitly; neighbors are generated on the fly
     * by transforming each character position.
     *
     * <p>Pattern: LC 127 Word Ladder, LC 752 Open the Lock.
     *
     * @param beginWord starting word
     * @param endWord   target word
     * @param wordList  list of valid words
     * @return length of shortest transformation sequence, or 0 if none
     *
     * Time:  O(M^2 * N) where M = word length, N = wordList size
     * Space: O(M * N)
     */
    public static int wordLadderBFS(String beginWord, String endWord, List<String> wordList) {
        Set<String> wordSet = new HashSet<>(wordList);
        if (!wordSet.contains(endWord)) return 0;

        Queue<String> queue = new LinkedList<>();
        queue.offer(beginWord);
        // TIP: Remove from wordSet instead of maintaining a separate visited set.
        // This avoids duplicate visits and saves space.
        wordSet.remove(beginWord);

        int level = 1; // beginWord counts as the first word in the sequence

        while (!queue.isEmpty()) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                String word = queue.poll();
                char[] chars = word.toCharArray();

                // Try changing each position to every letter a-z
                for (int j = 0; j < chars.length; j++) {
                    char original = chars[j];
                    for (char c = 'a'; c <= 'z'; c++) {
                        if (c == original) continue;
                        chars[j] = c;
                        String transformed = new String(chars);

                        if (transformed.equals(endWord)) return level + 1;

                        if (wordSet.contains(transformed)) {
                            queue.offer(transformed);
                            wordSet.remove(transformed); // Mark visited
                        }
                    }
                    chars[j] = original; // Restore for next position
                }
            }
            level++;
        }
        return 0; // No transformation sequence found
    }

    // ==================== DFS TEMPLATES ====================

    /**
     * Recursive DFS on a graph.
     * Explores all reachable nodes from the source.
     *
     * <p>Pattern: LC 200, LC 695, LC 547
     *
     * @param graph   adjacency list
     * @param node    current node
     * @param visited visited array
     *
     * Time:  O(V + E)
     * Space: O(V) — recursion stack in worst case (linear graph)
     */
    public static void dfsRecursive(List<List<Integer>> graph, int node, boolean[] visited) {
        visited[node] = true;
        // Process node here (e.g., count area, add to component, etc.)

        for (int neighbor : graph.get(node)) {
            if (!visited[neighbor]) {
                dfsRecursive(graph, neighbor, visited);
            }
        }
    }

    /**
     * Iterative DFS using an explicit stack.
     * Preferred when recursion depth might cause stack overflow
     * (e.g., very deep graphs, large grids).
     *
     * <p>Pattern: LC 200, LC 695
     *
     * @param graph  adjacency list
     * @param source starting node
     * @return list of nodes in DFS order
     *
     * Time:  O(V + E)
     * Space: O(V)
     */
    public static List<Integer> dfsIterative(List<List<Integer>> graph, int source) {
        int n = graph.size();
        boolean[] visited = new boolean[n];
        List<Integer> order = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();

        stack.push(source);
        while (!stack.isEmpty()) {
            int node = stack.pop();
            if (visited[node]) continue; // TIP: Check AFTER popping, not before pushing
            visited[node] = true;
            order.add(node);

            // Push neighbors in reverse order to match recursive DFS order
            List<Integer> neighbors = graph.get(node);
            for (int i = neighbors.size() - 1; i >= 0; i--) {
                if (!visited[neighbors.get(i)]) {
                    stack.push(neighbors.get(i));
                }
            }
        }
        return order;
    }

    /**
     * Cycle detection in an UNDIRECTED graph using DFS.
     *
     * <p>Key Insight: In an undirected graph, if we visit a neighbor that
     * is already visited AND it's not the parent we came from, there's a cycle.
     *
     * <p>Pattern: Graph validity checks, LC 261 Graph Valid Tree.
     *
     * @param graph adjacency list (undirected)
     * @param n     number of nodes
     * @return true if cycle exists
     *
     * Time:  O(V + E)
     * Space: O(V)
     */
    public static boolean hasCycleUndirected(List<List<Integer>> graph, int n) {
        boolean[] visited = new boolean[n];
        // Check all components (graph may be disconnected)
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                if (dfsCycleUndirected(graph, i, -1, visited)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Helper for undirected cycle detection.
     *
     * @param graph   adjacency list
     * @param node    current node
     * @param parent  parent node (-1 if root)
     * @param visited visited array
     * @return true if cycle found in this component
     */
    private static boolean dfsCycleUndirected(List<List<Integer>> graph, int node,
                                               int parent, boolean[] visited) {
        visited[node] = true;
        for (int neighbor : graph.get(node)) {
            if (!visited[neighbor]) {
                if (dfsCycleUndirected(graph, neighbor, node, visited)) {
                    return true;
                }
            } else if (neighbor != parent) {
                // TIP: Visited neighbor that isn't our parent → CYCLE
                return true;
            }
        }
        return false;
    }

    /**
     * Cycle detection in a DIRECTED graph using DFS with 3-color marking.
     *
     * <p>Colors:
     * <ul>
     *   <li>WHITE (0) — unvisited</li>
     *   <li>GRAY  (1) — currently being explored (in recursion stack)</li>
     *   <li>BLACK (2) — fully processed</li>
     * </ul>
     *
     * <p>Key Insight: A back edge (edge to a GRAY node) indicates a cycle
     * in a directed graph. Cross edges (to BLACK nodes) are fine.
     *
     * <p>Pattern: LC 207 Course Schedule, LC 210 Course Schedule II.
     *
     * @param graph directed adjacency list
     * @param n     number of nodes
     * @return true if cycle exists
     *
     * Time:  O(V + E)
     * Space: O(V)
     */
    public static boolean hasCycleDirected(List<List<Integer>> graph, int n) {
        int[] color = new int[n]; // All WHITE (0) initially

        for (int i = 0; i < n; i++) {
            if (color[i] == 0) { // WHITE — unvisited
                if (dfsCycleDirected(graph, i, color)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static final int WHITE = 0, GRAY = 1, BLACK = 2;

    /**
     * Helper for directed cycle detection with 3-color DFS.
     *
     * @param graph adjacency list
     * @param node  current node
     * @param color color array
     * @return true if cycle found
     */
    private static boolean dfsCycleDirected(List<List<Integer>> graph, int node, int[] color) {
        color[node] = GRAY; // Mark as "in progress"

        for (int neighbor : graph.get(node)) {
            if (color[neighbor] == GRAY) {
                // Back edge found → cycle!
                return true;
            }
            if (color[neighbor] == WHITE) {
                if (dfsCycleDirected(graph, neighbor, color)) {
                    return true;
                }
            }
            // If BLACK, skip — already fully explored, no cycle through this path
        }

        color[node] = BLACK; // Mark as fully processed
        return false;
    }

    /**
     * Counts the number of connected components in an undirected graph.
     *
     * <p>Pattern: LC 200 Number of Islands, LC 547 Number of Provinces.
     *
     * @param graph adjacency list (undirected)
     * @param n     number of nodes
     * @return number of connected components
     *
     * Time:  O(V + E)
     * Space: O(V)
     */
    public static int countConnectedComponents(List<List<Integer>> graph, int n) {
        boolean[] visited = new boolean[n];
        int components = 0;

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                // Each unvisited node starts a new component
                dfsRecursive(graph, i, visited);
                components++;
            }
        }
        return components;
    }

    // ==================== GRID DFS (BONUS) ====================

    /**
     * DFS on a 2D grid — Number of Islands pattern.
     * Treats the grid as an implicit graph where each cell connects to its
     * 4 neighbors (up, down, left, right).
     *
     * <p>Pattern: LC 200 Number of Islands, LC 695 Max Area of Island.
     *
     * @param grid 2D grid where '1' = land, '0' = water
     * @return number of islands
     *
     * Time:  O(rows * cols)
     * Space: O(rows * cols) worst case recursion depth
     */
    public static int numIslands(char[][] grid) {
        if (grid == null || grid.length == 0) return 0;

        int rows = grid.length, cols = grid[0].length;
        int count = 0;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == '1') {
                    count++;
                    dfsGrid(grid, r, c); // Sink the entire island
                }
            }
        }
        return count;
    }

    private static void dfsGrid(char[][] grid, int r, int c) {
        int rows = grid.length, cols = grid[0].length;
        // Boundary check + water check
        if (r < 0 || r >= rows || c < 0 || c >= cols || grid[r][c] != '1') {
            return;
        }
        grid[r][c] = '0'; // Mark visited by sinking the land
        // TIP: Modifying the grid avoids needing a separate visited array
        dfsGrid(grid, r + 1, c);
        dfsGrid(grid, r - 1, c);
        dfsGrid(grid, r, c + 1);
        dfsGrid(grid, r, c - 1);
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all traversal patterns with sample inputs.
     */
    public static void main(String[] args) {
        System.out.println("=== Graph Traversal Templates ===\n");

        // --- Build an undirected graph ---
        // Graph: 0--1--3
        //        |  |
        //        2  4
        int[][] edges = {{0, 1}, {0, 2}, {1, 3}, {1, 4}};
        List<List<Integer>> graph = buildUndirectedGraph(5, edges);
        System.out.println("Undirected graph: " + graph);

        // --- BFS Shortest Path ---
        int[] dist = bfsShortestPath(graph, 0);
        System.out.println("BFS distances from 0: " + Arrays.toString(dist));
        // Expected: [0, 1, 1, 2, 2]

        // --- BFS with Level Tracking ---
        int levels = bfsWithLevelTracking(graph, 0);
        System.out.println("BFS levels from 0: " + levels);
        // Expected: 3 (level 0: {0}, level 1: {1,2}, level 2: {3,4})

        // --- Iterative DFS ---
        List<Integer> dfsOrder = dfsIterative(graph, 0);
        System.out.println("DFS order from 0: " + dfsOrder);

        // --- Connected Components ---
        // Add isolated node 5 (create graph with 6 nodes, same edges)
        List<List<Integer>> graphWithIsolated = buildUndirectedGraph(6, edges);
        int comps = countConnectedComponents(graphWithIsolated, 6);
        System.out.println("Connected components: " + comps); // Expected: 2

        // --- Cycle Detection (Undirected) ---
        int[][] cycleEdges = {{0, 1}, {1, 2}, {2, 0}};
        List<List<Integer>> cycleGraph = buildUndirectedGraph(3, cycleEdges);
        System.out.println("Has cycle (undirected): "
                + hasCycleUndirected(cycleGraph, 3)); // true

        // --- Cycle Detection (Directed) ---
        int[][] dirEdges = {{0, 1}, {1, 2}, {2, 0}};
        List<List<Integer>> dirGraph = buildDirectedGraph(3, dirEdges);
        System.out.println("Has cycle (directed): "
                + hasCycleDirected(dirGraph, 3)); // true

        int[][] dagEdges = {{0, 1}, {0, 2}, {1, 2}};
        List<List<Integer>> dag = buildDirectedGraph(3, dagEdges);
        System.out.println("Has cycle (DAG): "
                + hasCycleDirected(dag, 3)); // false

        // --- Multi-source BFS (Rotting Oranges) ---
        int[][] orangeGrid = {
            {2, 1, 1},
            {1, 1, 0},
            {0, 1, 1}
        };
        System.out.println("Rotting oranges time: "
                + multiSourceBFS(orangeGrid)); // Expected: 4

        // --- Number of Islands ---
        char[][] islandGrid = {
            {'1', '1', '0', '0'},
            {'1', '0', '0', '1'},
            {'0', '0', '1', '1'}
        };
        System.out.println("Number of islands: "
                + numIslands(islandGrid)); // Expected: 3

        // --- Word Ladder ---
        List<String> wordList = Arrays.asList(
                "hot", "dot", "dog", "lot", "log", "cog");
        System.out.println("Word ladder length: "
                + wordLadderBFS("hit", "cog", wordList)); // Expected: 5

        System.out.println("\n=== Done ===");
    }
}
