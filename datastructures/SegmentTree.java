/*
 * ============================================================================
 * SegmentTree.java — Segment Tree with Lazy Propagation
 * ============================================================================
 *
 * Overview:
 *   A Segment Tree is a binary tree used for efficient range queries and
 *   point/range updates on an array. Each node stores aggregated information
 *   (sum, min, max, etc.) for a contiguous range of array elements.
 *
 * When to use:
 *   - Repeated range queries (sum, min, max, GCD, etc.) on a mutable array
 *   - When you need both updates and queries in O(log n)
 *   - Range update + range query problems (with lazy propagation)
 *   - Problems where prefix sums don't work due to updates
 *
 * Key Properties:
 *   - Tree has 2n-1 nodes for an array of size n (stored in array of ~4n)
 *   - Each leaf corresponds to an array element
 *   - Each internal node stores the aggregate of its children's ranges
 *   - Height is O(log n)
 *
 * Variants Covered:
 *   1. Sum Segment Tree — range sum queries
 *   2. Min Segment Tree — range minimum queries
 *   3. Max Segment Tree — range maximum queries
 *   (Switch between them by changing the merge function)
 *
 * Lazy Propagation:
 *   - Defers range updates to avoid touching every element
 *   - Updates are "lazily" pushed down when needed
 *   - Enables O(log n) range updates instead of O(n)
 *
 * Applicable Problems:
 *   - LC 307  (Range Sum Query — Mutable)
 *   - LC 315  (Count of Smaller Numbers After Self)
 *   - LC 327  (Count of Range Sum)
 *   - LC 1094 (Car Pooling — can use segment tree)
 *   - LC 218  (The Skyline Problem)
 *   - LC 699  (Falling Squares)
 *
 * TIP: If the array is static (no updates), prefer a prefix sum array
 *      for O(1) queries. Use segment tree only when updates are needed.
 * ============================================================================
 */

package datastructures;

import java.util.Arrays;

/**
 * Segment Tree supporting point updates, range queries, and lazy propagation.
 *
 * <p>This implementation uses a 1-indexed array representation where:
 * <ul>
 *   <li>Node 1 is the root (covers the entire range)</li>
 *   <li>Left child of node i = 2*i</li>
 *   <li>Right child of node i = 2*i + 1</li>
 * </ul>
 *
 * <p>Complexity summary:
 * <ul>
 *   <li>Build:        O(n) time</li>
 *   <li>Point Update:  O(log n) time</li>
 *   <li>Range Query:   O(log n) time</li>
 *   <li>Range Update (lazy): O(log n) time</li>
 *   <li>Space:         O(n) — uses 4*n array</li>
 * </ul>
 */
public class SegmentTree {

    // ==================== SUM SEGMENT TREE (BASIC) ====================

    /**
     * A Sum Segment Tree for range sum queries with point updates.
     *
     * <p>Applicable problems: LC 307 (Range Sum Query — Mutable)
     */
    static class SumSegTree {

        private int[] tree; // 1-indexed segment tree array
        private int n;      // Size of the original array

        /**
         * Builds a sum segment tree from the given array.
         *
         * @param nums the input array (0-indexed)
         *
         * Time:  O(n) — each node is visited once during build
         * Space: O(n) — tree uses 4*n space to be safe
         */
        public SumSegTree(int[] nums) {
            this.n = nums.length;
            this.tree = new int[4 * n]; // 4*n is a safe upper bound
            if (n > 0) {
                build(nums, 1, 0, n - 1);
            }
        }

        /**
         * Recursively builds the segment tree.
         *
         * <p>Each leaf node stores an array element. Each internal node
         * stores the sum of its children.
         *
         * @param nums  the input array
         * @param node  current node index in the tree
         * @param start left boundary of the range
         * @param end   right boundary of the range
         *
         * Time:  O(n) — visits each node once (2n-1 nodes total)
         * Space: O(log n) — recursion stack depth
         */
        private void build(int[] nums, int node, int start, int end) {
            if (start == end) {
                // Leaf node: stores a single array element
                tree[node] = nums[start];
                return;
            }

            int mid = start + (end - start) / 2;
            build(nums, 2 * node, start, mid);       // Build left child
            build(nums, 2 * node + 1, mid + 1, end); // Build right child

            // Internal node: merge children (sum for this variant)
            tree[node] = tree[2 * node] + tree[2 * node + 1];
        }

        /**
         * Updates a single element in the array and propagates the change
         * up through the tree.
         *
         * <p>Applicable problems: LC 307 (Range Sum Query — Mutable)
         *
         * @param index the 0-based index of the element to update
         * @param val   the new value
         *
         * Time:  O(log n) — updates O(log n) nodes from leaf to root
         * Space: O(log n) — recursion stack
         */
        public void update(int index, int val) {
            update(1, 0, n - 1, index, val);
        }

        private void update(int node, int start, int end, int index, int val) {
            if (start == end) {
                // Leaf node: update the value
                tree[node] = val;
                return;
            }

            int mid = start + (end - start) / 2;
            if (index <= mid) {
                update(2 * node, start, mid, index, val);       // Go left
            } else {
                update(2 * node + 1, mid + 1, end, index, val); // Go right
            }

            // Re-merge after child update
            tree[node] = tree[2 * node] + tree[2 * node + 1];
        }

        /**
         * Queries the sum of elements in the range [left, right] (0-indexed, inclusive).
         *
         * <p>Applicable problems: LC 307 (Range Sum Query — Mutable)
         *
         * @param left  the left boundary (0-indexed, inclusive)
         * @param right the right boundary (0-indexed, inclusive)
         * @return the sum of elements in [left, right]
         *
         * Time:  O(log n) — visits at most O(log n) nodes
         * Space: O(log n) — recursion stack
         *
         * TIP: The key insight is that any query range can be decomposed
         *      into O(log n) pre-computed segments in the tree.
         */
        public int query(int left, int right) {
            return query(1, 0, n - 1, left, right);
        }

        private int query(int node, int start, int end, int left, int right) {
            // Case 1: Current range is completely outside the query range
            if (start > right || end < left) {
                return 0; // Identity element for sum
            }

            // Case 2: Current range is completely inside the query range
            if (left <= start && end <= right) {
                return tree[node]; // Use the pre-computed value
            }

            // Case 3: Partial overlap — query both children
            int mid = start + (end - start) / 2;
            int leftResult = query(2 * node, start, mid, left, right);
            int rightResult = query(2 * node + 1, mid + 1, end, left, right);

            return leftResult + rightResult; // Merge results
        }
    }

    // ==================== MIN SEGMENT TREE ====================

    /**
     * A Min Segment Tree for range minimum queries with point updates.
     *
     * <p>Almost identical to SumSegTree — only the merge function and
     * identity element differ:
     * <ul>
     *   <li>Merge: Math.min(left, right) instead of left + right</li>
     *   <li>Identity: Integer.MAX_VALUE instead of 0</li>
     * </ul>
     */
    static class MinSegTree {

        private int[] tree;
        private int n;

        /**
         * Builds a min segment tree from the given array.
         *
         * @param nums the input array
         *
         * Time:  O(n)
         * Space: O(n)
         */
        public MinSegTree(int[] nums) {
            this.n = nums.length;
            this.tree = new int[4 * n];
            Arrays.fill(tree, Integer.MAX_VALUE);
            if (n > 0) {
                build(nums, 1, 0, n - 1);
            }
        }

        private void build(int[] nums, int node, int start, int end) {
            if (start == end) {
                tree[node] = nums[start];
                return;
            }
            int mid = start + (end - start) / 2;
            build(nums, 2 * node, start, mid);
            build(nums, 2 * node + 1, mid + 1, end);
            tree[node] = Math.min(tree[2 * node], tree[2 * node + 1]); // Merge: MIN
        }

        /**
         * Updates a single element.
         *
         * @param index the 0-based index
         * @param val   the new value
         *
         * Time:  O(log n)
         * Space: O(log n)
         */
        public void update(int index, int val) {
            update(1, 0, n - 1, index, val);
        }

        private void update(int node, int start, int end, int index, int val) {
            if (start == end) {
                tree[node] = val;
                return;
            }
            int mid = start + (end - start) / 2;
            if (index <= mid) update(2 * node, start, mid, index, val);
            else update(2 * node + 1, mid + 1, end, index, val);
            tree[node] = Math.min(tree[2 * node], tree[2 * node + 1]);
        }

        /**
         * Queries the minimum value in [left, right].
         *
         * @param left  left boundary (0-indexed, inclusive)
         * @param right right boundary (0-indexed, inclusive)
         * @return the minimum value in the range
         *
         * Time:  O(log n)
         * Space: O(log n)
         */
        public int query(int left, int right) {
            return query(1, 0, n - 1, left, right);
        }

        private int query(int node, int start, int end, int left, int right) {
            if (start > right || end < left) return Integer.MAX_VALUE; // Identity for min
            if (left <= start && end <= right) return tree[node];
            int mid = start + (end - start) / 2;
            return Math.min(
                query(2 * node, start, mid, left, right),
                query(2 * node + 1, mid + 1, end, left, right)
            );
        }
    }

    // ==================== MAX SEGMENT TREE ====================

    /**
     * A Max Segment Tree for range maximum queries with point updates.
     *
     * <p>Merge: Math.max(left, right). Identity: Integer.MIN_VALUE.
     */
    static class MaxSegTree {

        private int[] tree;
        private int n;

        /**
         * Builds a max segment tree from the given array.
         *
         * @param nums the input array
         *
         * Time:  O(n)
         * Space: O(n)
         */
        public MaxSegTree(int[] nums) {
            this.n = nums.length;
            this.tree = new int[4 * n];
            Arrays.fill(tree, Integer.MIN_VALUE);
            if (n > 0) {
                build(nums, 1, 0, n - 1);
            }
        }

        private void build(int[] nums, int node, int start, int end) {
            if (start == end) {
                tree[node] = nums[start];
                return;
            }
            int mid = start + (end - start) / 2;
            build(nums, 2 * node, start, mid);
            build(nums, 2 * node + 1, mid + 1, end);
            tree[node] = Math.max(tree[2 * node], tree[2 * node + 1]); // Merge: MAX
        }

        /**
         * Updates a single element.
         *
         * @param index the 0-based index
         * @param val   the new value
         *
         * Time:  O(log n)
         * Space: O(log n)
         */
        public void update(int index, int val) {
            update(1, 0, n - 1, index, val);
        }

        private void update(int node, int start, int end, int index, int val) {
            if (start == end) {
                tree[node] = val;
                return;
            }
            int mid = start + (end - start) / 2;
            if (index <= mid) update(2 * node, start, mid, index, val);
            else update(2 * node + 1, mid + 1, end, index, val);
            tree[node] = Math.max(tree[2 * node], tree[2 * node + 1]);
        }

        /**
         * Queries the maximum value in [left, right].
         *
         * @param left  left boundary (0-indexed, inclusive)
         * @param right right boundary (0-indexed, inclusive)
         * @return the maximum value in the range
         *
         * Time:  O(log n)
         * Space: O(log n)
         */
        public int query(int left, int right) {
            return query(1, 0, n - 1, left, right);
        }

        private int query(int node, int start, int end, int left, int right) {
            if (start > right || end < left) return Integer.MIN_VALUE; // Identity for max
            if (left <= start && end <= right) return tree[node];
            int mid = start + (end - start) / 2;
            return Math.max(
                query(2 * node, start, mid, left, right),
                query(2 * node + 1, mid + 1, end, left, right)
            );
        }
    }

    // ==================== SUM SEGMENT TREE WITH LAZY PROPAGATION ====================

    /**
     * A Sum Segment Tree with Lazy Propagation for efficient range updates.
     *
     * <p>Lazy propagation defers range updates — instead of updating every
     * element in the range immediately, we store a pending update ("lazy"
     * value) at each node and push it down only when needed.
     *
     * <p>This is essential when you have:
     * <ul>
     *   <li>Range updates: "add val to all elements in [l, r]"</li>
     *   <li>Range queries: "sum of elements in [l, r]"</li>
     * </ul>
     *
     * <p>Without lazy propagation, range updates are O(n).
     * With lazy propagation, both operations are O(log n).
     *
     * <p>TIP: Think of lazy values as "IOUs" — the node knows it owes
     *      an update to its children but hasn't paid yet. It pays
     *      (pushes down) only when a query or update forces it to.
     */
    static class LazySegTree {

        private long[] tree;
        private long[] lazy; // Pending updates to propagate
        private int n;

        /**
         * Builds a lazy segment tree from the given array.
         *
         * @param nums the input array
         *
         * Time:  O(n)
         * Space: O(n) — tree and lazy arrays
         */
        public LazySegTree(int[] nums) {
            this.n = nums.length;
            this.tree = new long[4 * n];
            this.lazy = new long[4 * n]; // Initialized to 0 (no pending updates)
            if (n > 0) {
                build(nums, 1, 0, n - 1);
            }
        }

        private void build(int[] nums, int node, int start, int end) {
            if (start == end) {
                tree[node] = nums[start];
                return;
            }
            int mid = start + (end - start) / 2;
            build(nums, 2 * node, start, mid);
            build(nums, 2 * node + 1, mid + 1, end);
            tree[node] = tree[2 * node] + tree[2 * node + 1];
        }

        /**
         * Pushes the lazy value of a node down to its children.
         *
         * <p>This is the core of lazy propagation. When we need to access
         * a node's children (for a query or update that goes deeper),
         * we first push any pending update down.
         *
         * @param node  the current node
         * @param start left boundary of node's range
         * @param end   right boundary of node's range
         *
         * Time:  O(1)
         * Space: O(1)
         */
        private void pushDown(int node, int start, int end) {
            if (lazy[node] != 0) {
                int mid = start + (end - start) / 2;

                // Apply pending update to left child
                tree[2 * node] += lazy[node] * (mid - start + 1);
                lazy[2 * node] += lazy[node];

                // Apply pending update to right child
                tree[2 * node + 1] += lazy[node] * (end - mid);
                lazy[2 * node + 1] += lazy[node];

                // Clear the lazy value (update has been pushed down)
                lazy[node] = 0;
            }
        }

        /**
         * Adds a value to all elements in range [left, right] (0-indexed, inclusive).
         *
         * <p>Instead of updating each element individually (O(n)), we
         * update only the O(log n) nodes whose ranges are fully covered
         * and defer updates to their children using lazy values.
         *
         * @param left  left boundary (0-indexed, inclusive)
         * @param right right boundary (0-indexed, inclusive)
         * @param val   the value to add to each element in the range
         *
         * Time:  O(log n)
         * Space: O(log n) — recursion stack
         */
        public void rangeUpdate(int left, int right, long val) {
            rangeUpdate(1, 0, n - 1, left, right, val);
        }

        private void rangeUpdate(int node, int start, int end, int left, int right, long val) {
            // No overlap
            if (start > right || end < left) return;

            // Complete overlap — apply update and store lazy for children
            if (left <= start && end <= right) {
                tree[node] += val * (end - start + 1); // Update the sum for this range
                lazy[node] += val;                      // Store lazy for children
                return;
            }

            // Partial overlap — push down lazy and recurse
            pushDown(node, start, end);

            int mid = start + (end - start) / 2;
            rangeUpdate(2 * node, start, mid, left, right, val);
            rangeUpdate(2 * node + 1, mid + 1, end, left, right, val);

            // Re-merge after update
            tree[node] = tree[2 * node] + tree[2 * node + 1];
        }

        /**
         * Queries the sum of elements in range [left, right] (0-indexed, inclusive).
         *
         * <p>Before querying children, pushes down any pending lazy updates
         * to ensure correct results.
         *
         * @param left  left boundary (0-indexed, inclusive)
         * @param right right boundary (0-indexed, inclusive)
         * @return the sum of elements in [left, right]
         *
         * Time:  O(log n)
         * Space: O(log n) — recursion stack
         */
        public long query(int left, int right) {
            return query(1, 0, n - 1, left, right);
        }

        private long query(int node, int start, int end, int left, int right) {
            // No overlap
            if (start > right || end < left) return 0;

            // Complete overlap
            if (left <= start && end <= right) return tree[node];

            // Partial overlap — must push down lazy before going deeper
            pushDown(node, start, end);

            int mid = start + (end - start) / 2;
            return query(2 * node, start, mid, left, right)
                 + query(2 * node + 1, mid + 1, end, left, right);
        }
    }

    // ==================== HOW TO SWAP THE MERGE FUNCTION ====================

    /*
     * TIP: To change the segment tree type, modify THREE things:
     *
     * ┌──────────┬───────────────────────────────────────────────────────┐
     * │          │   Sum              Min                 Max           │
     * ├──────────┼───────────────────────────────────────────────────────┤
     * │ Merge    │   a + b            Math.min(a, b)      Math.max(a,b)│
     * │ Identity │   0                Integer.MAX_VALUE    Integer.MIN  │
     * │ Lazy     │   sum += val*(len)  min = val (set)     max = val    │
     * └──────────┴───────────────────────────────────────────────────────┘
     *
     * For interview purposes, the Sum variant is the most common.
     * Min/Max variants are shown in MinSegTree and MaxSegTree above.
     */

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all segment tree variants with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== SEGMENT TREE ==========\n");

        int[] arr = {1, 3, 5, 7, 9, 11};
        System.out.println("Array: " + Arrays.toString(arr));
        System.out.println();

        // --- Sum Segment Tree ---
        System.out.println("--- Sum Segment Tree (LC 307) ---");
        SumSegTree sumTree = new SumSegTree(arr);
        System.out.println("Sum [1, 3]: " + sumTree.query(1, 3)); // 3+5+7 = 15
        System.out.println("Sum [0, 5]: " + sumTree.query(0, 5)); // 1+3+5+7+9+11 = 36
        sumTree.update(2, 10); // Change index 2 from 5 to 10
        System.out.println("After update(2, 10):");
        System.out.println("Sum [1, 3]: " + sumTree.query(1, 3)); // 3+10+7 = 20
        System.out.println("Sum [0, 5]: " + sumTree.query(0, 5)); // 1+3+10+7+9+11 = 41
        System.out.println();

        // --- Min Segment Tree ---
        System.out.println("--- Min Segment Tree ---");
        int[] arr2 = {1, 3, 5, 7, 9, 11};
        MinSegTree minTree = new MinSegTree(arr2);
        System.out.println("Min [0, 5]: " + minTree.query(0, 5)); // 1
        System.out.println("Min [2, 4]: " + minTree.query(2, 4)); // 5
        minTree.update(0, 100); // Change index 0 from 1 to 100
        System.out.println("After update(0, 100):");
        System.out.println("Min [0, 5]: " + minTree.query(0, 5)); // 3
        System.out.println("Min [0, 0]: " + minTree.query(0, 0)); // 100
        System.out.println();

        // --- Max Segment Tree ---
        System.out.println("--- Max Segment Tree ---");
        int[] arr3 = {1, 3, 5, 7, 9, 11};
        MaxSegTree maxTree = new MaxSegTree(arr3);
        System.out.println("Max [0, 5]: " + maxTree.query(0, 5)); // 11
        System.out.println("Max [0, 2]: " + maxTree.query(0, 2)); // 5
        maxTree.update(1, 50); // Change index 1 from 3 to 50
        System.out.println("After update(1, 50):");
        System.out.println("Max [0, 2]: " + maxTree.query(0, 2)); // 50
        System.out.println();

        // --- Lazy Segment Tree (Range Updates) ---
        System.out.println("--- Lazy Segment Tree (Range Updates) ---");
        int[] arr4 = {1, 3, 5, 7, 9, 11};
        LazySegTree lazyTree = new LazySegTree(arr4);
        System.out.println("Sum [0, 5]: " + lazyTree.query(0, 5)); // 36
        System.out.println("Sum [1, 3]: " + lazyTree.query(1, 3)); // 15

        // Add 10 to all elements in [1, 4]
        // Array conceptually becomes: {1, 13, 15, 17, 19, 11}
        lazyTree.rangeUpdate(1, 4, 10);
        System.out.println("\nAfter rangeUpdate([1,4], +10):");
        System.out.println("Sum [0, 5]: " + lazyTree.query(0, 5)); // 36 + 4*10 = 76
        System.out.println("Sum [1, 3]: " + lazyTree.query(1, 3)); // 15 + 3*10 = 45
        System.out.println("Sum [0, 0]: " + lazyTree.query(0, 0)); // 1 (unchanged)
        System.out.println("Sum [5, 5]: " + lazyTree.query(5, 5)); // 11 (unchanged)

        // Another range update: add 5 to all elements in [0, 5]
        // Array conceptually becomes: {6, 18, 20, 22, 24, 16}
        lazyTree.rangeUpdate(0, 5, 5);
        System.out.println("\nAfter rangeUpdate([0,5], +5):");
        System.out.println("Sum [0, 5]: " + lazyTree.query(0, 5)); // 76 + 6*5 = 106
        System.out.println("Sum [2, 4]: " + lazyTree.query(2, 4)); // 20+22+24 = 66
    }
}
