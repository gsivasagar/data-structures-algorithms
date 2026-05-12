/*
 * ============================================================================
 * TOPOLOGICAL SORT TEMPLATES
 * ============================================================================
 *
 * Topological sort produces a linear ordering of vertices in a Directed
 * Acyclic Graph (DAG) such that for every directed edge u → v, vertex u
 * comes before v in the ordering.
 *
 * KEY CONCEPTS:
 *  - Only works on DAGs (Directed Acyclic Graphs). If a cycle exists,
 *    topological ordering is impossible.
 *  - Two main approaches: Kahn's (BFS) and DFS-based.
 *  - Multiple valid topological orderings may exist.
 *
 * KAHN'S vs DFS-BASED:
 *  ┌─────────────────┬───────────────────────┬───────────────────────────┐
 *  │ Property        │ Kahn's (BFS)          │ DFS-based                 │
 *  ├─────────────────┼───────────────────────┼───────────────────────────┤
 *  │ Approach        │ Repeatedly remove     │ Reverse postorder of DFS  │
 *  │                 │ nodes with indegree 0 │                           │
 *  │ Cycle Detection │ Easy: check if all    │ Needs coloring (GRAY      │
 *  │                 │ nodes are processed   │ node revisit = cycle)     │
 *  │ Best For        │ Course scheduling,    │ When you already have DFS │
 *  │                 │ build order, easy     │ infrastructure, finding   │
 *  │                 │ cycle detection       │ strongly connected comps  │
 *  │ Implementation  │ Simpler, iterative    │ Recursive, uses stack     │
 *  └─────────────────┴───────────────────────┴───────────────────────────┘
 *
 * TIP: In interviews, Kahn's is generally preferred because:
 *  1. It naturally detects cycles.
 *  2. It's iterative (no stack overflow risk).
 *  3. It produces the ordering directly (no reversal needed).
 *
 * APPLICABLE PROBLEMS:
 *  - LC 207  Course Schedule (can finish?)
 *  - LC 210  Course Schedule II (find ordering)
 *  - LC 269  Alien Dictionary (build graph from constraints)
 *  - LC 310  Minimum Height Trees
 *  - LC 444  Sequence Reconstruction
 *  - LC 1136 Parallel Courses
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Topological sort templates for coding interviews.
 *
 * <p>Time: O(V + E) for all variants.
 * <p>Space: O(V + E) for adjacency list + auxiliary structures.
 */
public class TopologicalSort {

    // ==================== KAHN'S ALGORITHM (BFS-BASED) ====================

    /**
     * Kahn's Algorithm — BFS-based topological sort.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>Calculate indegree for every node.</li>
     *   <li>Add all nodes with indegree 0 to a queue.</li>
     *   <li>Process queue: remove node, reduce indegree of neighbors.</li>
     *   <li>If neighbor's indegree becomes 0, add to queue.</li>
     *   <li>If processed count != total nodes, there's a cycle.</li>
     * </ol>
     *
     * <p>Pattern: LC 210 Course Schedule II.
     *
     * @param numNodes total number of nodes (0-indexed)
     * @param edges    directed edges [from, to] meaning "from" must come before "to"
     * @return topological order, or empty array if cycle exists
     *
     * Time:  O(V + E)
     * Space: O(V + E)
     */
    public static int[] kahnsAlgorithm(int numNodes, int[][] edges) {
        // Step 1: Build adjacency list and calculate indegrees
        List<List<Integer>> graph = new ArrayList<>();
        int[] indegree = new int[numNodes];

        for (int i = 0; i < numNodes; i++) {
            graph.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            graph.get(edge[0]).add(edge[1]);
            indegree[edge[1]]++;
        }

        // Step 2: Add all nodes with indegree 0 to the queue
        // These nodes have no prerequisites — they can go first
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < numNodes; i++) {
            if (indegree[i] == 0) {
                queue.offer(i);
            }
        }

        // Step 3: Process the queue
        int[] result = new int[numNodes];
        int index = 0;

        while (!queue.isEmpty()) {
            int node = queue.poll();
            result[index++] = node;

            for (int neighbor : graph.get(node)) {
                indegree[neighbor]--;
                // When indegree drops to 0, all prerequisites are met
                if (indegree[neighbor] == 0) {
                    queue.offer(neighbor);
                }
            }
        }

        // Step 4: Check for cycle
        // TIP: If we couldn't process all nodes, a cycle exists.
        // Nodes in the cycle will never reach indegree 0.
        if (index != numNodes) {
            return new int[0]; // Cycle detected!
        }
        return result;
    }

    /**
     * Course Schedule — can all courses be finished?
     * Uses Kahn's Algorithm to detect if a valid ordering exists.
     *
     * <p>Pattern: LC 207 Course Schedule.
     *
     * @param numCourses    total number of courses
     * @param prerequisites prerequisites[i] = [course, prereq] meaning
     *                      you must take prereq before course
     * @return true if all courses can be finished
     *
     * Time:  O(V + E)
     * Space: O(V + E)
     */
    public static boolean canFinishCourses(int numCourses, int[][] prerequisites) {
        // TIP: Note the edge direction! prerequisites[i] = [a, b] means
        // b → a (must take b before a), so edge goes from b to a.
        int[][] edges = new int[prerequisites.length][2];
        for (int i = 0; i < prerequisites.length; i++) {
            edges[i] = new int[]{prerequisites[i][1], prerequisites[i][0]};
        }

        int[] order = kahnsAlgorithm(numCourses, edges);
        return order.length == numCourses;
    }

    /**
     * Course Schedule II — return the order in which courses should be taken.
     *
     * <p>Pattern: LC 210 Course Schedule II.
     *
     * @param numCourses    total number of courses
     * @param prerequisites prerequisites[i] = [course, prereq]
     * @return valid course order, or empty array if impossible
     *
     * Time:  O(V + E)
     * Space: O(V + E)
     */
    public static int[] findCourseOrder(int numCourses, int[][] prerequisites) {
        int[][] edges = new int[prerequisites.length][2];
        for (int i = 0; i < prerequisites.length; i++) {
            edges[i] = new int[]{prerequisites[i][1], prerequisites[i][0]};
        }
        return kahnsAlgorithm(numCourses, edges);
    }

    // ==================== DFS-BASED TOPOLOGICAL SORT ====================

    /**
     * DFS-based topological sort using reverse postorder.
     *
     * <p>Algorithm: Run DFS, and after fully exploring a node (all descendants
     * visited), push it to a stack. The stack order (or reversed list) gives
     * the topological sort.
     *
     * <p>Uses 3-color marking for cycle detection:
     * <ul>
     *   <li>0 (WHITE) — unvisited</li>
     *   <li>1 (GRAY)  — in current DFS path</li>
     *   <li>2 (BLACK) — fully processed</li>
     * </ul>
     *
     * @param numNodes total number of nodes
     * @param edges    directed edges [from, to]
     * @return topological order, or empty array if cycle exists
     *
     * Time:  O(V + E)
     * Space: O(V + E)
     */
    public static int[] dfsTopologicalSort(int numNodes, int[][] edges) {
        // Build adjacency list
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < numNodes; i++) {
            graph.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            graph.get(edge[0]).add(edge[1]);
        }

        int[] color = new int[numNodes]; // All WHITE (0)
        Deque<Integer> stack = new ArrayDeque<>(); // Stores reverse postorder

        for (int i = 0; i < numNodes; i++) {
            if (color[i] == 0) {
                if (!dfsTopoHelper(graph, i, color, stack)) {
                    return new int[0]; // Cycle detected
                }
            }
        }

        // Convert stack to array (stack top = first in topological order)
        int[] result = new int[numNodes];
        for (int i = 0; i < numNodes; i++) {
            result[i] = stack.pop();
        }
        return result;
    }

    /**
     * DFS helper for topological sort.
     *
     * @param graph adjacency list
     * @param node  current node
     * @param color color array for cycle detection
     * @param stack collects nodes in reverse postorder
     * @return false if cycle detected, true otherwise
     */
    private static boolean dfsTopoHelper(List<List<Integer>> graph, int node,
                                          int[] color, Deque<Integer> stack) {
        color[node] = 1; // GRAY — entering DFS path

        for (int neighbor : graph.get(node)) {
            if (color[neighbor] == 1) {
                // Back edge → cycle detected!
                return false;
            }
            if (color[neighbor] == 0) {
                if (!dfsTopoHelper(graph, neighbor, color, stack)) {
                    return false;
                }
            }
            // color[neighbor] == 2 (BLACK): already processed, skip
        }

        color[node] = 2; // BLACK — fully processed
        // TIP: Push AFTER processing all descendants.
        // This ensures all dependents are pushed first (they'll be after
        // this node in final order since we reverse at the end).
        stack.push(node);
        return true;
    }

    // ==================== ALIEN DICTIONARY (LC 269) ====================

    /**
     * Alien Dictionary — determine the order of characters in an alien
     * language given a sorted list of words.
     *
     * <p>Pattern: LC 269 Alien Dictionary.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>Compare adjacent words to extract ordering constraints (edges).</li>
     *   <li>Build a directed graph from these constraints.</li>
     *   <li>Run topological sort (Kahn's) on the graph.</li>
     * </ol>
     *
     * TIP: Watch for the edge case where a longer word comes before
     * its prefix (e.g., ["abc", "ab"]). This is an INVALID ordering.
     *
     * @param words sorted list of words in alien language
     * @return string of characters in alien alphabetical order,
     *         or "" if invalid ordering
     *
     * Time:  O(C) where C = total characters across all words
     * Space: O(U + min(U^2, N)) where U = unique characters, N = words count
     */
    public static String alienDictionary(String[] words) {
        // Step 1: Initialize graph for all unique characters
        Map<Character, List<Character>> graph = new HashMap<>();
        Map<Character, Integer> indegree = new HashMap<>();

        // Add all unique characters
        for (String word : words) {
            for (char c : word.toCharArray()) {
                graph.putIfAbsent(c, new ArrayList<>());
                indegree.putIfAbsent(c, 0);
            }
        }

        // Step 2: Compare adjacent words to extract ordering constraints
        for (int i = 0; i < words.length - 1; i++) {
            String word1 = words[i];
            String word2 = words[i + 1];

            // TIP: Invalid case — longer word before its prefix
            // e.g., "abc" before "ab" is impossible in any ordering
            if (word1.length() > word2.length()
                    && word1.startsWith(word2)) {
                return ""; // Invalid!
            }

            // Find the first differing character
            int minLen = Math.min(word1.length(), word2.length());
            for (int j = 0; j < minLen; j++) {
                char c1 = word1.charAt(j);
                char c2 = word2.charAt(j);
                if (c1 != c2) {
                    // c1 comes before c2 in alien alphabet
                    graph.get(c1).add(c2);
                    indegree.put(c2, indegree.get(c2) + 1);
                    break; // TIP: Only the FIRST difference matters!
                }
            }
        }

        // Step 3: Kahn's algorithm on character graph
        Queue<Character> queue = new LinkedList<>();
        for (char c : indegree.keySet()) {
            if (indegree.get(c) == 0) {
                queue.offer(c);
            }
        }

        StringBuilder result = new StringBuilder();
        while (!queue.isEmpty()) {
            char c = queue.poll();
            result.append(c);

            for (char neighbor : graph.get(c)) {
                indegree.put(neighbor, indegree.get(neighbor) - 1);
                if (indegree.get(neighbor) == 0) {
                    queue.offer(neighbor);
                }
            }
        }

        // If result doesn't include all characters, there's a cycle
        if (result.length() != indegree.size()) {
            return ""; // Cycle → invalid ordering
        }
        return result.toString();
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates topological sort patterns with sample inputs.
     */
    public static void main(String[] args) {
        System.out.println("=== Topological Sort Templates ===\n");

        // --- Kahn's Algorithm ---
        // Graph: 5 → 0, 5 → 2, 4 → 0, 4 → 1, 2 → 3, 3 → 1
        int[][] edges = {{5, 0}, {5, 2}, {4, 0}, {4, 1}, {2, 3}, {3, 1}};
        int[] order = kahnsAlgorithm(6, edges);
        System.out.println("Kahn's topo sort: " + Arrays.toString(order));
        // One valid: [4, 5, 2, 0, 3, 1]

        // --- Kahn's with cycle ---
        int[][] cycleEdges = {{0, 1}, {1, 2}, {2, 0}};
        int[] cycleOrder = kahnsAlgorithm(3, cycleEdges);
        System.out.println("Kahn's with cycle: " + Arrays.toString(cycleOrder)
                + " (empty = cycle)");
        // Expected: [] (empty, cycle detected)

        // --- DFS-based Topological Sort ---
        int[] dfsOrder = dfsTopologicalSort(6, edges);
        System.out.println("DFS topo sort: " + Arrays.toString(dfsOrder));
        // One valid ordering

        // --- Course Schedule (LC 207) ---
        int[][] prereqs207 = {{1, 0}, {0, 1}}; // Circular dependency
        System.out.println("Can finish (circular): "
                + canFinishCourses(2, prereqs207)); // false

        int[][] prereqs207b = {{1, 0}}; // Take 0 before 1
        System.out.println("Can finish (valid): "
                + canFinishCourses(2, prereqs207b)); // true

        // --- Course Schedule II (LC 210) ---
        int[][] prereqs210 = {{1, 0}, {2, 0}, {3, 1}, {3, 2}};
        int[] courseOrder = findCourseOrder(4, prereqs210);
        System.out.println("Course order: " + Arrays.toString(courseOrder));
        // Expected: [0, 1, 2, 3] or [0, 2, 1, 3]

        // --- Alien Dictionary (LC 269) ---
        String[] alienWords1 = {"wrt", "wrf", "er", "ett", "rftt"};
        System.out.println("Alien order: " + alienDictionary(alienWords1));
        // Expected: "wertf"

        // Invalid case: longer word before prefix
        String[] alienWords2 = {"abc", "ab"};
        System.out.println("Alien order (invalid): "
                + alienDictionary(alienWords2));
        // Expected: "" (invalid)

        System.out.println("\n=== Done ===");
    }
}
