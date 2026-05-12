/*
 * ============================================================================
 * COMMON TREE PATTERN TEMPLATES
 * ============================================================================
 *
 * This file contains the most frequently tested binary tree patterns in
 * coding interviews. These patterns form the foundation for solving the
 * majority of tree problems.
 *
 * PATTERN CATEGORIES:
 *  1. Basic Properties — depth, balance, diameter
 *  2. Tree Comparison  — same tree, subtree check
 *  3. Tree Modification — invert
 *  4. Path Problems    — path sum, all paths
 *  5. BST Patterns     — validate, LCA, kth smallest
 *  6. Serialize/Deserialize — BFS-based
 *  7. Construction     — build from traversals
 *
 * KEY THINKING FRAMEWORKS:
 *  - Most tree problems use DFS (recursive).
 *  - Ask: "What info do I need from left/right subtrees?"
 *  - Return value carries info UP the tree (bottom-up).
 *  - Parameters carry info DOWN the tree (top-down).
 *  - Use a global/class variable when you need to aggregate across subtrees
 *    (e.g., diameter, path sum).
 *
 * APPLICABLE PROBLEMS:
 *  - LC 104  Maximum Depth of Binary Tree
 *  - LC 100  Same Tree
 *  - LC 572  Subtree of Another Tree
 *  - LC 226  Invert Binary Tree
 *  - LC 110  Balanced Binary Tree
 *  - LC 543  Diameter of Binary Tree
 *  - LC 112  Path Sum
 *  - LC 113  Path Sum II
 *  - LC 236  Lowest Common Ancestor of a Binary Tree
 *  - LC 235  Lowest Common Ancestor of a BST
 *  - LC 98   Validate Binary Search Tree
 *  - LC 230  Kth Smallest Element in a BST
 *  - LC 297  Serialize and Deserialize Binary Tree
 *  - LC 105  Construct Binary Tree from Preorder and Inorder Traversal
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Templates for the most common binary tree patterns in interviews.
 *
 * <p>Each method is self-contained and can be copied independently.
 * Most follow a recursive DFS approach.
 */
public class TreePatterns {

    // ==================== TREE NODE DEFINITION ====================

    /**
     * Standard binary tree node (same as LeetCode's definition).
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

    // ==================== 1. MAX DEPTH (LC 104) ====================

    /**
     * Maximum depth (height) of a binary tree.
     *
     * <p>The depth is the number of nodes along the longest path from root
     * to the farthest leaf node.
     *
     * <p>Pattern: LC 104 Maximum Depth of Binary Tree.
     *
     * @param root root of the binary tree
     * @return maximum depth
     *
     * Time:  O(n)
     * Space: O(h) — recursion stack
     */
    public static int maxDepth(TreeNode root) {
        if (root == null) return 0;
        // Bottom-up: get depth of each subtree, take the max, add 1 for current
        return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
    }

    // ==================== 2. SAME TREE / SUBTREE (LC 100, LC 572) ====================

    /**
     * Checks if two trees are structurally identical with same values.
     *
     * <p>Pattern: LC 100 Same Tree.
     *
     * @param p root of first tree
     * @param q root of second tree
     * @return true if trees are identical
     *
     * Time:  O(min(n, m)) where n, m are sizes of the trees
     * Space: O(min(h1, h2))
     */
    public static boolean isSameTree(TreeNode p, TreeNode q) {
        // Base cases
        if (p == null && q == null) return true;
        if (p == null || q == null) return false;
        if (p.val != q.val) return false;

        // Both subtrees must match
        return isSameTree(p.left, q.left) && isSameTree(p.right, q.right);
    }

    /**
     * Checks if tree t is a subtree of tree s.
     *
     * <p>A subtree of s is a tree consisting of a node in s and ALL of
     * that node's descendants.
     *
     * <p>Pattern: LC 572 Subtree of Another Tree.
     *
     * TIP: Check isSameTree at every node. A subtree must match the
     * ENTIRE structure from that node down — not just a partial match.
     *
     * @param s the main tree
     * @param t the potential subtree
     * @return true if t is a subtree of s
     *
     * Time:  O(n * m) where n = |s|, m = |t|
     * Space: O(h) recursion depth
     */
    public static boolean isSubtree(TreeNode s, TreeNode t) {
        if (s == null) return false;

        // Check if trees rooted at current node match
        if (isSameTree(s, t)) return true;

        // Otherwise check left and right subtrees
        return isSubtree(s.left, t) || isSubtree(s.right, t);
    }

    // ==================== 3. INVERT BINARY TREE (LC 226) ====================

    /**
     * Inverts a binary tree (mirror image).
     *
     * <p>Pattern: LC 226 Invert Binary Tree.
     *
     * TIP: Simply swap left and right children at every node.
     * Can do this top-down or bottom-up — both work.
     *
     * @param root root of the tree
     * @return root of the inverted tree
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static TreeNode invertTree(TreeNode root) {
        if (root == null) return null;

        // Swap left and right
        TreeNode temp = root.left;
        root.left = root.right;
        root.right = temp;

        // Recursively invert subtrees
        invertTree(root.left);
        invertTree(root.right);

        return root;
    }

    // ==================== 4. IS BALANCED (LC 110) ====================

    /**
     * Checks if a binary tree is height-balanced.
     * A balanced tree: for every node, the height difference of left
     * and right subtrees is at most 1.
     *
     * <p>Pattern: LC 110 Balanced Binary Tree.
     *
     * TIP: Use -1 as a sentinel to propagate "unbalanced" status upward.
     * This avoids redundant height calculations (O(n) vs O(n^2) naive).
     *
     * @param root root of the tree
     * @return true if tree is balanced
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static boolean isBalanced(TreeNode root) {
        return balancedHeight(root) != -1;
    }

    /**
     * Returns the height of the tree if balanced, -1 if unbalanced.
     *
     * @param node current node
     * @return height if balanced, -1 if any subtree is unbalanced
     */
    private static int balancedHeight(TreeNode node) {
        if (node == null) return 0;

        int left = balancedHeight(node.left);
        if (left == -1) return -1; // Left subtree unbalanced — early exit

        int right = balancedHeight(node.right);
        if (right == -1) return -1; // Right subtree unbalanced — early exit

        // Check balance at current node
        if (Math.abs(left - right) > 1) return -1;

        return 1 + Math.max(left, right);
    }

    // ==================== 5. DIAMETER OF BINARY TREE (LC 543) ====================

    /**
     * Class-level variable to track the maximum diameter found during DFS.
     *
     * TIP: We use a class variable because the diameter might pass through
     * any node, not just the root. Each node computes left + right depth
     * and updates the global max.
     */
    private static int maxDiameter;

    /**
     * Diameter of a binary tree — the length of the longest path between
     * any two nodes (measured in number of edges).
     *
     * <p>Pattern: LC 543 Diameter of Binary Tree.
     *
     * <p>Key Insight: The longest path through a node = left depth + right depth.
     * The diameter is the maximum of this across all nodes.
     *
     * @param root root of the tree
     * @return diameter (number of edges in longest path)
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static int diameterOfBinaryTree(TreeNode root) {
        maxDiameter = 0;
        depthForDiameter(root);
        return maxDiameter;
    }

    /**
     * Computes depth while updating the global diameter.
     *
     * @param node current node
     * @return depth of the node (number of edges to deepest leaf)
     */
    private static int depthForDiameter(TreeNode node) {
        if (node == null) return 0;

        int left = depthForDiameter(node.left);
        int right = depthForDiameter(node.right);

        // Update diameter: longest path THROUGH this node
        maxDiameter = Math.max(maxDiameter, left + right);

        // Return depth of this node (used by parent's calculation)
        return 1 + Math.max(left, right);
    }

    // ==================== 6. PATH SUM (LC 112, LC 113) ====================

    /**
     * Checks if there exists a root-to-leaf path with the given sum.
     *
     * <p>Pattern: LC 112 Path Sum.
     *
     * TIP: A leaf is a node with NO children. Make sure to check both
     * left and right are null — a node with only one child is NOT a leaf.
     *
     * @param root      root of the tree
     * @param targetSum target sum
     * @return true if such a path exists
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static boolean hasPathSum(TreeNode root, int targetSum) {
        if (root == null) return false;

        // Check if this is a leaf node with the right remaining sum
        if (root.left == null && root.right == null) {
            return root.val == targetSum;
        }

        // Recurse: subtract current value from target
        int remaining = targetSum - root.val;
        return hasPathSum(root.left, remaining) || hasPathSum(root.right, remaining);
    }

    /**
     * Finds all root-to-leaf paths that sum to the target.
     *
     * <p>Pattern: LC 113 Path Sum II.
     *
     * <p>Uses backtracking: add current node to path, explore, then remove it.
     *
     * @param root      root of the tree
     * @param targetSum target sum
     * @return list of all valid paths
     *
     * Time:  O(n^2) — O(n) paths, each O(n) to copy
     * Space: O(h) for recursion + O(n) for current path
     */
    public static List<List<Integer>> pathSum(TreeNode root, int targetSum) {
        List<List<Integer>> result = new ArrayList<>();
        pathSumHelper(root, targetSum, new ArrayList<>(), result);
        return result;
    }

    private static void pathSumHelper(TreeNode node, int remaining,
                                       List<Integer> currentPath,
                                       List<List<Integer>> result) {
        if (node == null) return;

        currentPath.add(node.val);

        // Leaf check with matching sum
        if (node.left == null && node.right == null && remaining == node.val) {
            result.add(new ArrayList<>(currentPath)); // Copy the current path
        } else {
            pathSumHelper(node.left, remaining - node.val, currentPath, result);
            pathSumHelper(node.right, remaining - node.val, currentPath, result);
        }

        // Backtrack: remove current node from path
        currentPath.remove(currentPath.size() - 1);
    }

    // ==================== 7. LOWEST COMMON ANCESTOR ====================

    /**
     * Lowest Common Ancestor in a BINARY TREE (not BST).
     *
     * <p>Pattern: LC 236 Lowest Common Ancestor of a Binary Tree.
     *
     * <p>Key Insight: Post-order DFS. If a node is p or q, return it.
     * If left and right subtrees both return non-null, current node is LCA.
     * Otherwise, return whichever side is non-null.
     *
     * TIP: This assumes both p and q EXIST in the tree. If they might
     * not exist, you need additional checks.
     *
     * @param root root of the tree
     * @param p    first node
     * @param q    second node
     * @return lowest common ancestor of p and q
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        // Base case: null or found one of the target nodes
        if (root == null || root == p || root == q) {
            return root;
        }

        // Search in left and right subtrees
        TreeNode left = lowestCommonAncestor(root.left, p, q);
        TreeNode right = lowestCommonAncestor(root.right, p, q);

        // If both sides found something, root is the LCA
        if (left != null && right != null) {
            return root;
        }

        // Otherwise, return whichever side found something
        return left != null ? left : right;
    }

    /**
     * Lowest Common Ancestor in a BST.
     *
     * <p>Pattern: LC 235 Lowest Common Ancestor of a BST.
     *
     * <p>Exploits BST property: if both nodes are smaller, go left;
     * if both are larger, go right; otherwise, current node is LCA.
     *
     * TIP: This is O(h) which is O(log n) for balanced BSTs — much
     * better than the general binary tree approach.
     *
     * @param root root of the BST
     * @param p    first node
     * @param q    second node
     * @return lowest common ancestor of p and q
     *
     * Time:  O(h) — O(log n) if balanced
     * Space: O(1) iterative, O(h) recursive
     */
    public static TreeNode lowestCommonAncestorBST(TreeNode root, TreeNode p, TreeNode q) {
        TreeNode curr = root;
        while (curr != null) {
            if (p.val < curr.val && q.val < curr.val) {
                curr = curr.left;  // Both in left subtree
            } else if (p.val > curr.val && q.val > curr.val) {
                curr = curr.right; // Both in right subtree
            } else {
                return curr; // Split point — this is the LCA
            }
        }
        return null;
    }

    // ==================== 8. VALIDATE BST (LC 98) ====================

    /**
     * Validates whether a binary tree is a valid BST.
     *
     * <p>Pattern: LC 98 Validate Binary Search Tree.
     *
     * <p>A valid BST requires:
     * <ul>
     *   <li>Left subtree values are STRICTLY less than root.</li>
     *   <li>Right subtree values are STRICTLY greater than root.</li>
     *   <li>Both subtrees are also valid BSTs.</li>
     * </ul>
     *
     * TIP: The common mistake is checking only immediate children.
     * You must propagate min/max bounds down the tree. For example:
     * [5, 1, 6, null, null, 3, 7] — the 3 violates the BST property
     * (it's in the right subtree of 5 but 3 < 5).
     *
     * @param root root of the tree
     * @return true if valid BST
     *
     * Time:  O(n)
     * Space: O(h)
     */
    public static boolean isValidBST(TreeNode root) {
        return isValidBSTHelper(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    /**
     * Helper with min/max bounds.
     * Uses long to handle edge cases where node values are Integer.MIN_VALUE
     * or Integer.MAX_VALUE.
     *
     * @param node current node
     * @param min  exclusive lower bound
     * @param max  exclusive upper bound
     * @return true if subtree rooted at node is a valid BST within bounds
     */
    private static boolean isValidBSTHelper(TreeNode node, long min, long max) {
        if (node == null) return true;

        // Current value must be within (min, max) exclusive
        if (node.val <= min || node.val >= max) return false;

        // Left subtree: all values must be < node.val
        // Right subtree: all values must be > node.val
        return isValidBSTHelper(node.left, min, node.val)
            && isValidBSTHelper(node.right, node.val, max);
    }

    // ==================== 9. KTH SMALLEST IN BST (LC 230) ====================

    /**
     * Finds the kth smallest element in a BST using iterative inorder.
     *
     * <p>Pattern: LC 230 Kth Smallest Element in a BST.
     *
     * <p>Key Insight: Inorder traversal of BST gives sorted order.
     * The kth element popped is the answer.
     *
     * TIP: Iterative inorder is preferred here because we can stop
     * early without traversing the entire tree.
     *
     * @param root root of the BST
     * @param k    1-indexed position
     * @return kth smallest value
     *
     * Time:  O(h + k) — traverse down + k pops
     * Space: O(h)
     */
    public static int kthSmallest(TreeNode root, int k) {
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode curr = root;

        while (curr != null || !stack.isEmpty()) {
            // Go as far left as possible
            while (curr != null) {
                stack.push(curr);
                curr = curr.left;
            }

            curr = stack.pop();
            k--;
            if (k == 0) return curr.val; // Found the kth element!

            curr = curr.right;
        }

        return -1; // k is larger than tree size (shouldn't happen with valid input)
    }

    // ==================== 10. SERIALIZE / DESERIALIZE (LC 297) ====================

    /**
     * Serializes a binary tree to a string using BFS (level-order).
     *
     * <p>Pattern: LC 297 Serialize and Deserialize Binary Tree.
     *
     * <p>Format: comma-separated values, "null" for absent nodes.
     * Example: "1,2,3,null,null,4,5"
     *
     * @param root root of the tree
     * @return string representation
     *
     * Time:  O(n)
     * Space: O(n)
     */
    public static String serialize(TreeNode root) {
        if (root == null) return "";

        StringBuilder sb = new StringBuilder();
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            TreeNode node = queue.poll();

            if (node == null) {
                sb.append("null,");
            } else {
                sb.append(node.val).append(",");
                queue.offer(node.left);  // Add even if null
                queue.offer(node.right); // Add even if null
            }
        }

        // Remove trailing comma
        sb.setLength(sb.length() - 1);
        return sb.toString();
    }

    /**
     * Deserializes a string back to a binary tree using BFS.
     *
     * <p>Pattern: LC 297 Serialize and Deserialize Binary Tree.
     *
     * @param data string representation from serialize()
     * @return root of the reconstructed tree
     *
     * Time:  O(n)
     * Space: O(n)
     */
    public static TreeNode deserialize(String data) {
        if (data == null || data.isEmpty()) return null;

        String[] values = data.split(",");
        TreeNode root = new TreeNode(Integer.parseInt(values[0]));
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        int i = 1;
        while (!queue.isEmpty() && i < values.length) {
            TreeNode parent = queue.poll();

            // Left child
            if (!values[i].equals("null")) {
                parent.left = new TreeNode(Integer.parseInt(values[i]));
                queue.offer(parent.left);
            }
            i++;

            // Right child
            if (i < values.length && !values[i].equals("null")) {
                parent.right = new TreeNode(Integer.parseInt(values[i]));
                queue.offer(parent.right);
            }
            i++;
        }

        return root;
    }

    // ==================== 11. CONSTRUCT FROM TRAVERSALS (LC 105) ====================

    /**
     * Constructs a binary tree from preorder and inorder traversal arrays.
     *
     * <p>Pattern: LC 105 Construct Binary Tree from Preorder and Inorder.
     *
     * <p>Key Insight:
     * <ul>
     *   <li>Preorder: first element is always the root.</li>
     *   <li>Inorder: root splits the array into left and right subtrees.</li>
     * </ul>
     *
     * TIP: Use a HashMap for O(1) lookup of root position in inorder array.
     * This reduces overall time from O(n^2) to O(n).
     *
     * @param preorder preorder traversal array
     * @param inorder  inorder traversal array
     * @return root of the constructed tree
     *
     * Time:  O(n) with HashMap
     * Space: O(n) for HashMap + O(h) recursion
     */
    public static TreeNode buildFromPreorderInorder(int[] preorder, int[] inorder) {
        // Map each value to its index in inorder array for O(1) lookup
        Map<Integer, Integer> inorderMap = new HashMap<>();
        for (int i = 0; i < inorder.length; i++) {
            inorderMap.put(inorder[i], i);
        }
        return buildHelper(preorder, 0, preorder.length - 1,
                           0, inorder.length - 1, inorderMap);
    }

    /**
     * Recursive helper for tree construction.
     *
     * @param preorder   preorder array
     * @param preStart   start index in preorder
     * @param preEnd     end index in preorder
     * @param inStart    start index in inorder
     * @param inEnd      end index in inorder
     * @param inorderMap value → index mapping for inorder array
     * @return root of subtree
     */
    private static TreeNode buildHelper(int[] preorder, int preStart, int preEnd,
                                         int inStart, int inEnd,
                                         Map<Integer, Integer> inorderMap) {
        if (preStart > preEnd || inStart > inEnd) return null;

        // Root is always the first element in preorder range
        int rootVal = preorder[preStart];
        TreeNode root = new TreeNode(rootVal);

        // Find root's position in inorder to split left/right
        int rootIndexInorder = inorderMap.get(rootVal);

        // Number of nodes in the left subtree
        int leftSubtreeSize = rootIndexInorder - inStart;

        // Build left subtree:
        //   preorder: [preStart+1 ... preStart+leftSize]
        //   inorder:  [inStart ... rootIndex-1]
        root.left = buildHelper(preorder,
                preStart + 1, preStart + leftSubtreeSize,
                inStart, rootIndexInorder - 1,
                inorderMap);

        // Build right subtree:
        //   preorder: [preStart+leftSize+1 ... preEnd]
        //   inorder:  [rootIndex+1 ... inEnd]
        root.right = buildHelper(preorder,
                preStart + leftSubtreeSize + 1, preEnd,
                rootIndexInorder + 1, inEnd,
                inorderMap);

        return root;
    }

    // ==================== HELPER: BUILD TREE ====================

    /**
     * Builds a binary tree from level-order array (LeetCode format).
     *
     * @param values array of Integer values (null for absent nodes)
     * @return root of the tree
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
            if (i < values.length && values[i] != null) {
                parent.left = new TreeNode(values[i]);
                queue.offer(parent.left);
            }
            i++;
            if (i < values.length && values[i] != null) {
                parent.right = new TreeNode(values[i]);
                queue.offer(parent.right);
            }
            i++;
        }
        return root;
    }

    /**
     * Simple level-order string for printing trees.
     */
    private static String treeToString(TreeNode root) {
        if (root == null) return "[]";
        List<String> vals = new ArrayList<>();
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            TreeNode node = queue.poll();
            if (node == null) {
                vals.add("null");
            } else {
                vals.add(String.valueOf(node.val));
                queue.offer(node.left);
                queue.offer(node.right);
            }
        }
        // Remove trailing nulls
        while (!vals.isEmpty() && vals.get(vals.size() - 1).equals("null")) {
            vals.remove(vals.size() - 1);
        }
        return vals.toString();
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates key tree patterns with sample inputs.
     *
     * <pre>
     *        3
     *       / \
     *      9   20
     *         / \
     *        15   7
     * </pre>
     */
    public static void main(String[] args) {
        System.out.println("=== Tree Pattern Templates ===\n");

        // Build sample tree:
        //        3
        //       / \
        //      9   20
        //         / \
        //        15   7
        Integer[] values = {3, 9, 20, null, null, 15, 7};
        TreeNode root = buildTree(values);

        // --- Max Depth ---
        System.out.println("Max depth: " + maxDepth(root)); // 3

        // --- Is Balanced ---
        System.out.println("Is balanced: " + isBalanced(root)); // true

        // --- Diameter ---
        System.out.println("Diameter: " + diameterOfBinaryTree(root)); // 3

        // --- Invert Tree ---
        TreeNode inverted = invertTree(buildTree(values));
        System.out.println("Inverted: " + treeToString(inverted));
        // Expected: [3, 20, 9, 7, 15]

        // --- Same Tree ---
        TreeNode tree1 = buildTree(new Integer[]{1, 2, 3});
        TreeNode tree2 = buildTree(new Integer[]{1, 2, 3});
        System.out.println("Same tree: " + isSameTree(tree1, tree2)); // true

        // --- Subtree ---
        TreeNode mainTree = buildTree(new Integer[]{3, 4, 5, 1, 2});
        TreeNode subTree = buildTree(new Integer[]{4, 1, 2});
        System.out.println("Is subtree: " + isSubtree(mainTree, subTree)); // true

        // --- Path Sum ---
        //        5
        //       / \
        //      4   8
        //     /   / \
        //    11  13   4
        //   / \       \
        //  7   2       1
        Integer[] psValues = {5, 4, 8, 11, null, 13, 4, 7, 2, null, null, null, 1};
        TreeNode psRoot = buildTree(psValues);
        System.out.println("Has path sum 22: " + hasPathSum(psRoot, 22)); // true
        System.out.println("All paths sum 22: " + pathSum(psRoot, 22));
        // Expected: [[5,4,11,2], [5,8,4,5]] — wait, let me recalculate
        // Path 1: 5→4→11→2 = 22 ✓
        // Path 2: 5→8→4→1 = 18 ✗  (no second path summing to 22 with this tree)

        // --- Validate BST ---
        //     2
        //    / \
        //   1   3
        TreeNode bst = buildTree(new Integer[]{2, 1, 3});
        System.out.println("Is valid BST: " + isValidBST(bst)); // true

        TreeNode notBst = buildTree(new Integer[]{5, 1, 4, null, null, 3, 6});
        System.out.println("Is valid BST (invalid): " + isValidBST(notBst)); // false

        // --- LCA (Binary Tree) ---
        //        3
        //       / \
        //      5   1
        //     / \ / \
        //    6  2 0  8
        TreeNode lcaRoot = buildTree(new Integer[]{3, 5, 1, 6, 2, 0, 8});
        TreeNode p = lcaRoot.left;       // node 5
        TreeNode q = lcaRoot.right;      // node 1
        System.out.println("LCA of 5 and 1: "
                + lowestCommonAncestor(lcaRoot, p, q).val); // 3

        TreeNode p2 = lcaRoot.left;             // node 5
        TreeNode q2 = lcaRoot.left.right;       // node 2
        System.out.println("LCA of 5 and 2: "
                + lowestCommonAncestor(lcaRoot, p2, q2).val); // 5

        // --- LCA (BST) ---
        //        6
        //       / \
        //      2   8
        //     / \ / \
        //    0  4 7  9
        TreeNode bstRoot = buildTree(new Integer[]{6, 2, 8, 0, 4, 7, 9});
        TreeNode bp = bstRoot.left;  // node 2
        TreeNode bq = bstRoot.right; // node 8
        System.out.println("LCA BST of 2 and 8: "
                + lowestCommonAncestorBST(bstRoot, bp, bq).val); // 6

        // --- Kth Smallest in BST ---
        System.out.println("2nd smallest in BST: "
                + kthSmallest(bstRoot, 2)); // 2 (sorted: 0,2,4,6,7,8,9)

        // --- Serialize / Deserialize ---
        String serialized = serialize(root);
        System.out.println("Serialized: " + serialized);
        TreeNode deserialized = deserialize(serialized);
        System.out.println("Deserialized: " + treeToString(deserialized));

        // --- Build from Preorder + Inorder ---
        int[] preorder = {3, 9, 20, 15, 7};
        int[] inorder = {9, 3, 15, 20, 7};
        TreeNode constructed = buildFromPreorderInorder(preorder, inorder);
        System.out.println("Constructed from traversals: "
                + treeToString(constructed));
        // Expected: [3, 9, 20, null, null, 15, 7]

        System.out.println("\n=== Done ===");
    }
}
