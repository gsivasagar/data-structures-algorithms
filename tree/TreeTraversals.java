/*
 * ============================================================================
 * TREE TRAVERSAL TEMPLATES
 * ============================================================================
 *
 * This file contains all fundamental binary tree traversal patterns:
 * inorder, preorder, postorder (both recursive and iterative), level-order
 * BFS, zigzag traversal, and the space-efficient Morris traversal.
 *
 * TRAVERSAL ORDER SUMMARY:
 *  ┌────────────┬─────────────────────┬──────────────────────────────────┐
 *  │ Traversal  │ Order               │ Common Uses                      │
 *  ├────────────┼─────────────────────┼──────────────────────────────────┤
 *  │ Inorder    │ Left → Root → Right │ BST sorted order, kth smallest  │
 *  │ Preorder   │ Root → Left → Right │ Serialize tree, copy tree       │
 *  │ Postorder  │ Left → Right → Root │ Delete tree, evaluate expr      │
 *  │ Level-order│ Top → Bottom, L→R   │ BFS, level-by-level processing  │
 *  └────────────┴─────────────────────┴──────────────────────────────────┘
 *
 * TIP: For BSTs, inorder traversal gives nodes in sorted (ascending) order.
 * This is a crucial property exploited in many BST problems.
 *
 * APPLICABLE PROBLEMS:
 *  - LC 94   Binary Tree Inorder Traversal
 *  - LC 144  Binary Tree Preorder Traversal
 *  - LC 145  Binary Tree Postorder Traversal
 *  - LC 102  Binary Tree Level Order Traversal
 *  - LC 103  Binary Tree Zigzag Level Order Traversal
 *  - LC 99   Recover Binary Search Tree (Morris)
 *  - LC 230  Kth Smallest Element in a BST (Inorder)
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Comprehensive tree traversal templates for coding interviews.
 *
 * <p>Includes recursive and iterative versions of all standard traversals,
 * plus Morris traversal for O(1) space inorder.
 */
public class TreeTraversals {

    // ==================== TREE NODE DEFINITION ====================

    /**
     * Standard binary tree node used across all tree problems.
     *
     * <p>This is the standard definition used by LeetCode.
     */
    static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }

        TreeNode(int val, TreeNode left, TreeNode right) {
            this.val = val;
            this.left = left;
            this.right = right;
        }
    }

    // ==================== INORDER TRAVERSAL (Left → Root → Right) ====================

    /**
     * Inorder traversal — recursive.
     *
     * <p>Pattern: LC 94. For BSTs, produces sorted output.
     *
     * @param root root of the binary tree
     * @return list of values in inorder
     *
     * Time:  O(n)
     * Space: O(h) where h = height (O(n) worst, O(log n) balanced)
     */
    public static List<Integer> inorderRecursive(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        inorderHelper(root, result);
        return result;
    }

    private static void inorderHelper(TreeNode node, List<Integer> result) {
        if (node == null) return;
        inorderHelper(node.left, result);   // Left
        result.add(node.val);               // Root (process)
        inorderHelper(node.right, result);  // Right
    }

    /**
     * Inorder traversal — iterative using explicit stack.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>Push all left children onto stack (go as far left as possible).</li>
     *   <li>Pop and process the node.</li>
     *   <li>Move to the right child and repeat.</li>
     * </ol>
     *
     * TIP: The iterative inorder pattern is used in many problems:
     * BST validation, kth smallest, BST iterator.
     *
     * @param root root of the binary tree
     * @return list of values in inorder
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static List<Integer> inorderIterative(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode curr = root;

        while (curr != null || !stack.isEmpty()) {
            // Go as far left as possible
            while (curr != null) {
                stack.push(curr);
                curr = curr.left;
            }

            // Process the leftmost unprocessed node
            curr = stack.pop();
            result.add(curr.val);

            // Move to right subtree
            curr = curr.right;
        }
        return result;
    }

    // ==================== PREORDER TRAVERSAL (Root → Left → Right) ====================

    /**
     * Preorder traversal — recursive.
     *
     * <p>Pattern: LC 144. Root is always first. Useful for serialization.
     *
     * @param root root of the binary tree
     * @return list of values in preorder
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static List<Integer> preorderRecursive(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        preorderHelper(root, result);
        return result;
    }

    private static void preorderHelper(TreeNode node, List<Integer> result) {
        if (node == null) return;
        result.add(node.val);                // Root (process first)
        preorderHelper(node.left, result);   // Left
        preorderHelper(node.right, result);  // Right
    }

    /**
     * Preorder traversal — iterative using stack.
     *
     * <p>Algorithm: Push root, then repeatedly pop, process, and push
     * right child first, then left child (so left is processed first).
     *
     * TIP: Push RIGHT before LEFT so that left child is popped first.
     *
     * @param root root of the binary tree
     * @return list of values in preorder
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static List<Integer> preorderIterative(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;

        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);

        while (!stack.isEmpty()) {
            TreeNode node = stack.pop();
            result.add(node.val);

            // TIP: Push right first, then left, so left is processed first
            if (node.right != null) stack.push(node.right);
            if (node.left != null) stack.push(node.left);
        }
        return result;
    }

    // ==================== POSTORDER TRAVERSAL (Left → Right → Root) ====================

    /**
     * Postorder traversal — recursive.
     *
     * <p>Pattern: LC 145. Root is always last. Useful for deletion
     * and bottom-up computation.
     *
     * @param root root of the binary tree
     * @return list of values in postorder
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static List<Integer> postorderRecursive(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        postorderHelper(root, result);
        return result;
    }

    private static void postorderHelper(TreeNode node, List<Integer> result) {
        if (node == null) return;
        postorderHelper(node.left, result);  // Left
        postorderHelper(node.right, result); // Right
        result.add(node.val);                // Root (process last)
    }

    /**
     * Postorder traversal — iterative using two stacks.
     *
     * <p>Trick: Modified preorder (Root → Right → Left) pushed to a second
     * stack, then pop the second stack to get (Left → Right → Root).
     *
     * @param root root of the binary tree
     * @return list of values in postorder
     *
     * Time:  O(n)
     * Space: O(n) — two stacks
     */
    public static List<Integer> postorderIterativeTwoStacks(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;

        Deque<TreeNode> stack1 = new ArrayDeque<>();
        Deque<TreeNode> stack2 = new ArrayDeque<>();

        stack1.push(root);
        while (!stack1.isEmpty()) {
            TreeNode node = stack1.pop();
            stack2.push(node); // Push to second stack instead of processing

            // Push left first, then right (opposite of preorder)
            if (node.left != null) stack1.push(node.left);
            if (node.right != null) stack1.push(node.right);
        }

        // Pop from stack2 gives postorder
        while (!stack2.isEmpty()) {
            result.add(stack2.pop().val);
        }
        return result;
    }

    /**
     * Postorder traversal — iterative using single stack.
     *
     * <p>Approach: Modified preorder (Root → Right → Left), then reverse.
     * This is simpler to code than the classic single-stack approach.
     *
     * @param root root of the binary tree
     * @return list of values in postorder
     *
     * Time:  O(n)
     * Space: O(n)
     */
    public static List<Integer> postorderIterativeSingleStack(TreeNode root) {
        LinkedList<Integer> result = new LinkedList<>();
        if (root == null) return result;

        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);

        while (!stack.isEmpty()) {
            TreeNode node = stack.pop();
            // TIP: addFirst gives us reverse order — effectively reversing
            // a modified preorder (Root → Right → Left) into postorder
            result.addFirst(node.val);

            // Push left first, then right (right will be processed first
            // due to stack LIFO, creating Root → Right → Left order)
            if (node.left != null) stack.push(node.left);
            if (node.right != null) stack.push(node.right);
        }
        return result;
    }

    // ==================== LEVEL ORDER TRAVERSAL (BFS) ====================

    /**
     * Level order traversal — BFS using Queue.
     *
     * <p>Pattern: LC 102 Binary Tree Level Order Traversal.
     * Returns a list of lists, where each inner list contains values
     * at that level.
     *
     * @param root root of the binary tree
     * @return list of lists, each containing values at that level
     *
     * Time:  O(n)
     * Space: O(w) where w = max width of tree (up to n/2 at last level)
     */
    public static List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> result = new ArrayList<>();
        if (root == null) return result;

        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            int levelSize = queue.size(); // Snapshot current level size
            List<Integer> level = new ArrayList<>();

            for (int i = 0; i < levelSize; i++) {
                TreeNode node = queue.poll();
                level.add(node.val);

                if (node.left != null) queue.offer(node.left);
                if (node.right != null) queue.offer(node.right);
            }

            result.add(level);
        }
        return result;
    }

    // ==================== ZIGZAG LEVEL ORDER TRAVERSAL ====================

    /**
     * Zigzag (spiral) level order traversal.
     *
     * <p>Pattern: LC 103. Alternates direction: left→right for even levels,
     * right→left for odd levels.
     *
     * TIP: Use a deque or LinkedList.addFirst for odd levels instead of
     * reversing the list. This is cleaner and more efficient.
     *
     * @param root root of the binary tree
     * @return list of lists in zigzag order
     *
     * Time:  O(n)
     * Space: O(w) where w = max width
     */
    public static List<List<Integer>> zigzagLevelOrder(TreeNode root) {
        List<List<Integer>> result = new ArrayList<>();
        if (root == null) return result;

        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        boolean leftToRight = true;

        while (!queue.isEmpty()) {
            int levelSize = queue.size();
            LinkedList<Integer> level = new LinkedList<>();

            for (int i = 0; i < levelSize; i++) {
                TreeNode node = queue.poll();

                if (leftToRight) {
                    level.addLast(node.val);  // Normal: add to end
                } else {
                    level.addFirst(node.val); // Reverse: add to front
                }

                if (node.left != null) queue.offer(node.left);
                if (node.right != null) queue.offer(node.right);
            }

            result.add(level);
            leftToRight = !leftToRight; // Alternate direction
        }
        return result;
    }

    // ==================== MORRIS TRAVERSAL (O(1) SPACE INORDER) ====================

    /**
     * Morris Inorder Traversal — O(1) space, O(n) time.
     *
     * <p>Achieves inorder traversal WITHOUT recursion or stack by
     * temporarily modifying the tree structure using threaded links.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>If current has no left child: process it, move right.</li>
     *   <li>If current has left child: find inorder predecessor
     *       (rightmost node in left subtree).</li>
     *   <li>If predecessor's right is null: set it to current (create
     *       thread), move current to left.</li>
     *   <li>If predecessor's right is current: remove thread (restore
     *       tree), process current, move right.</li>
     * </ol>
     *
     * TIP: Morris traversal modifies the tree temporarily but restores
     * it. Use with caution in multi-threaded environments or when the
     * tree must not be modified.
     *
     * <p>Pattern: LC 99 Recover Binary Search Tree (when O(1) space needed).
     *
     * @param root root of the binary tree
     * @return list of values in inorder
     *
     * Time:  O(n) — each edge traversed at most 3 times
     * Space: O(1) — no stack, no recursion (output list excluded)
     */
    public static List<Integer> morrisInorder(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        TreeNode curr = root;

        while (curr != null) {
            if (curr.left == null) {
                // No left subtree: process current and go right
                result.add(curr.val);
                curr = curr.right;
            } else {
                // Find inorder predecessor (rightmost in left subtree)
                TreeNode predecessor = curr.left;
                while (predecessor.right != null && predecessor.right != curr) {
                    predecessor = predecessor.right;
                }

                if (predecessor.right == null) {
                    // Create thread: predecessor → current
                    predecessor.right = curr;
                    curr = curr.left; // Move to left subtree
                } else {
                    // Thread exists (we've come back): remove it, process current
                    predecessor.right = null; // Restore tree structure
                    result.add(curr.val);     // Process current
                    curr = curr.right;        // Move to right subtree
                }
            }
        }
        return result;
    }

    // ==================== HELPER: BUILD TREE ====================

    /**
     * Builds a binary tree from a level-order array representation.
     * Uses null to indicate absent nodes (like LeetCode's format).
     *
     * @param values array of Integer values (null for absent nodes)
     * @return root of the constructed tree
     *
     * Time:  O(n)
     * Space: O(n)
     */
    public static TreeNode buildTree(Integer[] values) {
        if (values == null || values.length == 0 || values[0] == null) {
            return null;
        }

        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        int i = 1;

        while (i < values.length) {
            TreeNode parent = queue.poll();

            // Left child
            if (i < values.length && values[i] != null) {
                parent.left = new TreeNode(values[i]);
                queue.offer(parent.left);
            }
            i++;

            // Right child
            if (i < values.length && values[i] != null) {
                parent.right = new TreeNode(values[i]);
                queue.offer(parent.right);
            }
            i++;
        }
        return root;
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all traversal patterns with a sample tree.
     *
     * <pre>
     *        1
     *       / \
     *      2   3
     *     / \   \
     *    4   5   6
     * </pre>
     */
    public static void main(String[] args) {
        System.out.println("=== Tree Traversal Templates ===\n");

        // Build sample tree:
        //        1
        //       / \
        //      2   3
        //     / \   \
        //    4   5   6
        Integer[] values = {1, 2, 3, 4, 5, null, 6};
        TreeNode root = buildTree(values);

        // --- Inorder: Left → Root → Right ---
        System.out.println("Inorder (recursive):  " + inorderRecursive(root));
        // Expected: [4, 2, 5, 1, 3, 6]
        System.out.println("Inorder (iterative):  " + inorderIterative(root));
        // Expected: [4, 2, 5, 1, 3, 6]

        // --- Preorder: Root → Left → Right ---
        System.out.println("Preorder (recursive): " + preorderRecursive(root));
        // Expected: [1, 2, 4, 5, 3, 6]
        System.out.println("Preorder (iterative): " + preorderIterative(root));
        // Expected: [1, 2, 4, 5, 3, 6]

        // --- Postorder: Left → Right → Root ---
        System.out.println("Postorder (recursive):     " + postorderRecursive(root));
        // Expected: [4, 5, 2, 6, 3, 1]
        System.out.println("Postorder (2 stacks):      "
                + postorderIterativeTwoStacks(root));
        // Expected: [4, 5, 2, 6, 3, 1]
        System.out.println("Postorder (single stack):   "
                + postorderIterativeSingleStack(root));
        // Expected: [4, 5, 2, 6, 3, 1]

        // --- Level Order (BFS) ---
        System.out.println("Level order: " + levelOrder(root));
        // Expected: [[1], [2, 3], [4, 5, 6]]

        // --- Zigzag Level Order ---
        System.out.println("Zigzag:      " + zigzagLevelOrder(root));
        // Expected: [[1], [3, 2], [4, 5, 6]]

        // --- Morris Inorder ---
        // Rebuild tree since Morris modifies temporarily
        root = buildTree(values);
        System.out.println("Morris inorder: " + morrisInorder(root));
        // Expected: [4, 2, 5, 1, 3, 6]

        System.out.println("\n=== Done ===");
    }
}
