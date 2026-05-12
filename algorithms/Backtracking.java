/*
 * ============================================================================
 * BACKTRACKING TEMPLATES — Coding Interview Reference
 * ============================================================================
 *
 * Backtracking is a systematic way to explore ALL possible solutions by
 * building candidates incrementally and abandoning ("backtracking") a
 * candidate as soon as it is determined that it cannot lead to a valid
 * solution.
 *
 * Core Pattern: CHOOSE → EXPLORE → UNCHOOSE
 *   1. CHOOSE   — Make a decision (add element, place queen, pick character)
 *   2. EXPLORE  — Recurse into the subproblem with the decision applied
 *   3. UNCHOOSE — Undo the decision to restore state for the next candidate
 *
 * When to use Backtracking:
 *   - "Find ALL solutions" or "Print ALL possibilities"
 *   - Permutations, combinations, subsets
 *   - Constraint satisfaction (N-Queens, Sudoku)
 *   - Path-finding on grids (word search)
 *   - When the problem space is a decision tree
 *
 * TIP: Backtracking vs DP
 *   - Backtracking ENUMERATES all solutions (explores branches of a tree)
 *   - DP COUNTS or OPTIMIZES (min/max) — it looks for ONE optimal answer
 *   - If a problem says "count the number of ways" you might use DP
 *   - If a problem says "list all ways" you almost always need backtracking
 *   - If subproblems OVERLAP → think DP.  If no overlap → think backtracking
 *
 * TIP: Handling Duplicates (Sort + Skip Pattern)
 *   1. Sort the input array first
 *   2. In the loop, skip an element if it equals the previous element
 *      AND the previous element was not used in the current path
 *      (i.e., `i > start && nums[i] == nums[i-1]` for combinations/subsets,
 *       or using a boolean[] used array for permutations)
 *   This ensures each duplicate value is only used once per position.
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Backtracking algorithm templates for common interview problems.
 *
 * <p>Covers:
 * <ul>
 *   <li>Permutations (LC 46, 47)</li>
 *   <li>Combinations (LC 77, 39, 40)</li>
 *   <li>Subsets (LC 78, 90)</li>
 *   <li>N-Queens (LC 51)</li>
 *   <li>Palindrome Partitioning (LC 131)</li>
 *   <li>Word Search (LC 79)</li>
 * </ul>
 *
 * <p>Time complexity varies per problem (typically exponential).
 * Space complexity is O(N) for the recursion stack + O(answer) for results.
 */
public class Backtracking {

    // ==================== GENERIC BACKTRACKING TEMPLATE ====================

    /*
     * GENERIC BACKTRACKING SKELETON
     * ─────────────────────────────
     *
     *   void backtrack(result, currentState, choices, ...) {
     *       // Base case: if currentState is a complete solution
     *       if (isSolution(currentState)) {
     *           result.add(new ArrayList<>(currentState));  // deep copy!
     *           return;
     *       }
     *
     *       for (choice : choices) {
     *           if (!isValid(choice)) continue;    // pruning
     *
     *           // CHOOSE
     *           currentState.add(choice);
     *           markUsed(choice);
     *
     *           // EXPLORE
     *           backtrack(result, currentState, remaining_choices, ...);
     *
     *           // UNCHOOSE (undo the decision)
     *           currentState.removeLast();
     *           unmarkUsed(choice);
     *       }
     *   }
     *
     * KEY INSIGHT: The "unchoose" step is what makes it backtracking.
     * Without it, you'd just be doing DFS and would be stuck with one path.
     */

    // ==================== PERMUTATIONS ====================

    /**
     * Generate all permutations of distinct integers.
     * <p>Pattern: LC 46 — Permutations
     *
     * <p>Strategy: Use a boolean[] to track which elements are already placed.
     * At each level of recursion, try every unused element.
     *
     * @param nums array of distinct integers
     * @return list of all permutations
     *
     * Time:  O(N! * N) — N! permutations, each takes O(N) to copy
     * Space: O(N) recursion depth + O(N! * N) for the result
     */
    public static List<List<Integer>> permute(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();
        boolean[] used = new boolean[nums.length];
        permuteHelper(nums, used, new ArrayList<>(), result);
        return result;
    }

    private static void permuteHelper(int[] nums, boolean[] used,
                                       List<Integer> current, List<List<Integer>> result) {
        // Base case: permutation is complete when its size equals the input size
        if (current.size() == nums.length) {
            result.add(new ArrayList<>(current)); // MUST deep copy — current mutates
            return;
        }

        for (int i = 0; i < nums.length; i++) {
            if (used[i]) continue; // skip already-used elements

            // CHOOSE
            used[i] = true;
            current.add(nums[i]);

            // EXPLORE
            permuteHelper(nums, used, current, result);

            // UNCHOOSE
            current.remove(current.size() - 1);
            used[i] = false;
        }
    }

    /**
     * Generate all unique permutations of integers that MAY contain duplicates.
     * <p>Pattern: LC 47 — Permutations II
     *
     * <p>Key trick to avoid duplicates:
     *   1. Sort the array first
     *   2. If nums[i] == nums[i-1] AND used[i-1] == false, skip nums[i].
     *      This means: "if the previous identical value was NOT used in
     *      the current branch, don't start a new branch with this copy."
     *      This enforces that duplicates are used in left-to-right order.
     *
     * @param nums array of integers (may contain duplicates)
     * @return list of all unique permutations
     *
     * Time:  O(N! * N) worst case (fewer when there are many duplicates)
     * Space: O(N) recursion depth
     */
    public static List<List<Integer>> permuteUnique(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();
        Arrays.sort(nums); // CRITICAL: sort so duplicates are adjacent
        boolean[] used = new boolean[nums.length];
        permuteUniqueHelper(nums, used, new ArrayList<>(), result);
        return result;
    }

    private static void permuteUniqueHelper(int[] nums, boolean[] used,
                                             List<Integer> current, List<List<Integer>> result) {
        if (current.size() == nums.length) {
            result.add(new ArrayList<>(current));
            return;
        }

        for (int i = 0; i < nums.length; i++) {
            if (used[i]) continue;

            // Skip duplicate: if same as previous AND previous was not used in this branch
            // WHY: If used[i-1] is false, it means we already explored the branch where
            // nums[i-1] was at this position — using nums[i] (same value) would be redundant.
            if (i > 0 && nums[i] == nums[i - 1] && !used[i - 1]) continue;

            used[i] = true;
            current.add(nums[i]);
            permuteUniqueHelper(nums, used, current, result);
            current.remove(current.size() - 1);
            used[i] = false;
        }
    }

    // ==================== COMBINATIONS ====================

    /**
     * Generate all combinations of k numbers chosen from [1..n].
     * <p>Pattern: LC 77 — Combinations
     *
     * <p>Strategy: Use a 'start' index to avoid picking the same element twice
     * and to ensure combinations are generated in non-decreasing order.
     *
     * @param n range upper bound [1..n]
     * @param k number of elements to choose
     * @return list of all C(n,k) combinations
     *
     * Time:  O(C(n,k) * k) — C(n,k) combinations, each takes O(k) to copy
     * Space: O(k) recursion depth
     */
    public static List<List<Integer>> combine(int n, int k) {
        List<List<Integer>> result = new ArrayList<>();
        combineHelper(n, k, 1, new ArrayList<>(), result);
        return result;
    }

    private static void combineHelper(int n, int k, int start,
                                       List<Integer> current, List<List<Integer>> result) {
        if (current.size() == k) {
            result.add(new ArrayList<>(current));
            return;
        }

        // TIP: Pruning — we need (k - current.size()) more elements.
        // So i can go at most up to n - (k - current.size()) + 1.
        // This avoids exploring branches that can't possibly complete.
        int remaining = k - current.size();
        for (int i = start; i <= n - remaining + 1; i++) {
            current.add(i);                                      // CHOOSE
            combineHelper(n, k, i + 1, current, result);        // EXPLORE
            current.remove(current.size() - 1);                  // UNCHOOSE
        }
    }

    /**
     * Find all unique combinations that sum to target. Each number may be used
     * UNLIMITED times (unbounded).
     * <p>Pattern: LC 39 — Combination Sum
     *
     * <p>Key insight: Pass 'i' (not 'i+1') as the start index to allow reuse
     * of the same element.
     *
     * @param candidates array of distinct positive integers
     * @param target     target sum
     * @return list of all combinations that sum to target
     *
     * Time:  O(N^(T/M)) where T = target, M = min candidate
     * Space: O(T/M) recursion depth
     */
    public static List<List<Integer>> combinationSum(int[] candidates, int target) {
        List<List<Integer>> result = new ArrayList<>();
        Arrays.sort(candidates); // sort to enable early termination
        combSumHelper(candidates, target, 0, new ArrayList<>(), result);
        return result;
    }

    private static void combSumHelper(int[] candidates, int remaining, int start,
                                       List<Integer> current, List<List<Integer>> result) {
        if (remaining == 0) {
            result.add(new ArrayList<>(current));
            return;
        }

        for (int i = start; i < candidates.length; i++) {
            // Pruning: if current candidate exceeds remaining, all after it will too
            if (candidates[i] > remaining) break;

            current.add(candidates[i]);
            // NOTE: pass 'i' not 'i+1' — same element can be reused
            combSumHelper(candidates, remaining - candidates[i], i, current, result);
            current.remove(current.size() - 1);
        }
    }

    /**
     * Find all unique combinations that sum to target. Each number may be used
     * AT MOST ONCE, and input may contain duplicates.
     * <p>Pattern: LC 40 — Combination Sum II
     *
     * <p>Uses the classic sort + skip-duplicates pattern:
     *   if (i > start && candidates[i] == candidates[i-1]) continue;
     *
     * @param candidates array of positive integers (may have duplicates)
     * @param target     target sum
     * @return list of all unique combinations
     *
     * Time:  O(2^N * N) worst case
     * Space: O(N) recursion depth
     */
    public static List<List<Integer>> combinationSum2(int[] candidates, int target) {
        List<List<Integer>> result = new ArrayList<>();
        Arrays.sort(candidates); // CRITICAL: sort to group duplicates
        combSum2Helper(candidates, target, 0, new ArrayList<>(), result);
        return result;
    }

    private static void combSum2Helper(int[] candidates, int remaining, int start,
                                        List<Integer> current, List<List<Integer>> result) {
        if (remaining == 0) {
            result.add(new ArrayList<>(current));
            return;
        }

        for (int i = start; i < candidates.length; i++) {
            if (candidates[i] > remaining) break; // pruning

            // Skip duplicates at the SAME recursion level
            // i > start (not i > 0) because we only skip duplicates among siblings,
            // not between parent and child — the first occurrence is always valid
            if (i > start && candidates[i] == candidates[i - 1]) continue;

            current.add(candidates[i]);
            combSum2Helper(candidates, remaining - candidates[i], i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    // ==================== SUBSETS ====================

    /**
     * Generate all subsets (power set) of distinct integers.
     * <p>Pattern: LC 78 — Subsets
     *
     * <p>Unlike combinations/permutations, every intermediate state is a valid
     * subset, so we add to result at every node (not just at leaves).
     *
     * @param nums array of distinct integers
     * @return list of all 2^n subsets
     *
     * Time:  O(2^N * N) — 2^N subsets, each up to N elements to copy
     * Space: O(N) recursion depth
     */
    public static List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();
        subsetsHelper(nums, 0, new ArrayList<>(), result);
        return result;
    }

    private static void subsetsHelper(int[] nums, int start,
                                       List<Integer> current, List<List<Integer>> result) {
        // Every node in the recursion tree is a valid subset — add it
        result.add(new ArrayList<>(current));

        for (int i = start; i < nums.length; i++) {
            current.add(nums[i]);                                // CHOOSE
            subsetsHelper(nums, i + 1, current, result);        // EXPLORE
            current.remove(current.size() - 1);                  // UNCHOOSE
        }
    }

    /**
     * Generate all unique subsets when input may contain duplicates.
     * <p>Pattern: LC 90 — Subsets II
     *
     * <p>Same sort + skip-duplicates pattern as Combination Sum II.
     *
     * @param nums array of integers (may have duplicates)
     * @return list of all unique subsets
     *
     * Time:  O(2^N * N)
     * Space: O(N)
     */
    public static List<List<Integer>> subsetsWithDup(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();
        Arrays.sort(nums); // sort so duplicates are adjacent
        subsetsWithDupHelper(nums, 0, new ArrayList<>(), result);
        return result;
    }

    private static void subsetsWithDupHelper(int[] nums, int start,
                                              List<Integer> current, List<List<Integer>> result) {
        result.add(new ArrayList<>(current));

        for (int i = start; i < nums.length; i++) {
            // Skip duplicate elements at the same level of recursion
            if (i > start && nums[i] == nums[i - 1]) continue;

            current.add(nums[i]);
            subsetsWithDupHelper(nums, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    // ==================== N-QUEENS ====================

    /**
     * Solve the N-Queens problem: place N queens on an NxN board so that
     * no two queens threaten each other.
     * <p>Pattern: LC 51 — N-Queens
     *
     * <p>Strategy: Place queens row by row. For each row, try every column
     * and check validity using three boolean arrays:
     *   - cols[c]           — is column c occupied?
     *   - diag1[r - c + N]  — is the '\' diagonal occupied? (r-c is constant on '\' diags)
     *   - diag2[r + c]      — is the '/' diagonal occupied? (r+c is constant on '/' diags)
     *
     * @param n board size (n x n)
     * @return list of all valid board configurations
     *
     * Time:  O(N!) — upper bound; pruning makes it much faster in practice
     * Space: O(N) for the recursion stack and tracking arrays
     */
    public static List<List<String>> solveNQueens(int n) {
        List<List<String>> result = new ArrayList<>();
        int[] queens = new int[n]; // queens[row] = column where queen is placed
        boolean[] cols = new boolean[n];
        boolean[] diag1 = new boolean[2 * n]; // '\' diagonal: index = row - col + n - 1
        boolean[] diag2 = new boolean[2 * n]; // '/' diagonal: index = row + col
        nQueensHelper(n, 0, queens, cols, diag1, diag2, result);
        return result;
    }

    private static void nQueensHelper(int n, int row, int[] queens,
                                       boolean[] cols, boolean[] diag1, boolean[] diag2,
                                       List<List<String>> result) {
        if (row == n) {
            // All queens placed — build the board representation
            result.add(buildBoard(queens, n));
            return;
        }

        for (int col = 0; col < n; col++) {
            int d1 = row - col + n - 1; // '\' diagonal index (shifted to be non-negative)
            int d2 = row + col;          // '/' diagonal index

            // Check if this position is safe (no conflicts)
            if (cols[col] || diag1[d1] || diag2[d2]) continue;

            // CHOOSE — place queen
            queens[row] = col;
            cols[col] = diag1[d1] = diag2[d2] = true;

            // EXPLORE — move to next row
            nQueensHelper(n, row + 1, queens, cols, diag1, diag2, result);

            // UNCHOOSE — remove queen
            cols[col] = diag1[d1] = diag2[d2] = false;
        }
    }

    /** Helper to build the board as list of strings from queens placement. */
    private static List<String> buildBoard(int[] queens, int n) {
        List<String> board = new ArrayList<>();
        for (int row = 0; row < n; row++) {
            char[] rowChars = new char[n];
            Arrays.fill(rowChars, '.');
            rowChars[queens[row]] = 'Q';
            board.add(new String(rowChars));
        }
        return board;
    }

    // ==================== PALINDROME PARTITIONING ====================

    /**
     * Partition a string such that every substring in the partition is a palindrome.
     * Return all possible palindrome partitionings.
     * <p>Pattern: LC 131 — Palindrome Partitioning
     *
     * <p>Strategy: At each position, try all possible substrings starting at 'start'.
     * If a substring is a palindrome, include it and recurse on the remainder.
     *
     * @param s input string
     * @return list of all palindrome partitionings
     *
     * Time:  O(N * 2^N) — 2^N possible partitions, O(N) to check palindrome
     * Space: O(N) recursion depth
     */
    public static List<List<String>> palindromePartition(String s) {
        List<List<String>> result = new ArrayList<>();
        partitionHelper(s, 0, new ArrayList<>(), result);
        return result;
    }

    private static void partitionHelper(String s, int start,
                                         List<String> current, List<List<String>> result) {
        // Base case: reached end of string — all parts are palindromes
        if (start == s.length()) {
            result.add(new ArrayList<>(current));
            return;
        }

        // Try every possible end position for the substring starting at 'start'
        for (int end = start; end < s.length(); end++) {
            // Only proceed if s[start..end] is a palindrome (pruning)
            if (isPalindrome(s, start, end)) {
                current.add(s.substring(start, end + 1));                // CHOOSE
                partitionHelper(s, end + 1, current, result);            // EXPLORE
                current.remove(current.size() - 1);                      // UNCHOOSE
            }
        }
    }

    /**
     * Check if s[left..right] is a palindrome using two pointers.
     * Time: O(N), Space: O(1)
     */
    private static boolean isPalindrome(String s, int left, int right) {
        while (left < right) {
            if (s.charAt(left++) != s.charAt(right--)) return false;
        }
        return true;
    }

    // ==================== WORD SEARCH ON GRID ====================

    /**
     * Determine if a word exists in a 2D grid of characters. The word can be
     * constructed by sequentially adjacent cells (horizontal or vertical).
     * Each cell may be used at most once per path.
     * <p>Pattern: LC 79 — Word Search
     *
     * <p>Strategy: Try starting from every cell. DFS/backtrack on the grid,
     * marking cells as visited by temporarily changing their value to '#'.
     *
     * @param board 2D character grid
     * @param word  target word to find
     * @return true if the word exists in the grid
     *
     * Time:  O(M * N * 3^L) where M,N = grid dims, L = word length
     *        3^L because after the first move, we have at most 3 directions
     *        (we don't go back to the cell we came from)
     * Space: O(L) recursion depth (word length)
     */
    public static boolean wordSearch(char[][] board, String word) {
        int rows = board.length, cols = board[0].length;

        // Try every cell as the starting point
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (wordSearchDFS(board, word, r, c, 0)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static final int[][] DIRECTIONS = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    private static boolean wordSearchDFS(char[][] board, String word,
                                          int row, int col, int index) {
        // Base case: all characters matched
        if (index == word.length()) return true;

        // Boundary and character mismatch check
        if (row < 0 || row >= board.length || col < 0 || col >= board[0].length
                || board[row][col] != word.charAt(index)) {
            return false;
        }

        // CHOOSE — mark cell as visited by replacing with sentinel
        char saved = board[row][col];
        board[row][col] = '#'; // sentinel — guaranteed not in the word

        // EXPLORE — try all 4 directions
        for (int[] dir : DIRECTIONS) {
            if (wordSearchDFS(board, word, row + dir[0], col + dir[1], index + 1)) {
                board[row][col] = saved; // restore before returning
                return true;
            }
        }

        // UNCHOOSE — restore cell
        board[row][col] = saved;
        return false;
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all backtracking templates with sample inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== BACKTRACKING TEMPLATES ==========\n");

        // --- Permutations ---
        System.out.println("--- Permutations (LC 46) ---");
        System.out.println("permute([1,2,3]) = " + permute(new int[]{1, 2, 3}));
        // Output: [[1,2,3],[1,3,2],[2,1,3],[2,3,1],[3,1,2],[3,2,1]]

        System.out.println("\n--- Permutations with Duplicates (LC 47) ---");
        System.out.println("permuteUnique([1,1,2]) = " + permuteUnique(new int[]{1, 1, 2}));
        // Output: [[1,1,2],[1,2,1],[2,1,1]]

        // --- Combinations ---
        System.out.println("\n--- Combinations (LC 77) ---");
        System.out.println("combine(4, 2) = " + combine(4, 2));
        // Output: [[1,2],[1,3],[1,4],[2,3],[2,4],[3,4]]

        System.out.println("\n--- Combination Sum (LC 39) ---");
        System.out.println("combinationSum([2,3,6,7], 7) = "
                + combinationSum(new int[]{2, 3, 6, 7}, 7));
        // Output: [[2,2,3],[7]]

        System.out.println("\n--- Combination Sum II (LC 40) ---");
        System.out.println("combinationSum2([10,1,2,7,6,1,5], 8) = "
                + combinationSum2(new int[]{10, 1, 2, 7, 6, 1, 5}, 8));
        // Output: [[1,1,6],[1,2,5],[1,7],[2,6]]

        // --- Subsets ---
        System.out.println("\n--- Subsets (LC 78) ---");
        System.out.println("subsets([1,2,3]) = " + subsets(new int[]{1, 2, 3}));
        // Output: [[],[1],[1,2],[1,2,3],[1,3],[2],[2,3],[3]]

        System.out.println("\n--- Subsets with Duplicates (LC 90) ---");
        System.out.println("subsetsWithDup([1,2,2]) = " + subsetsWithDup(new int[]{1, 2, 2}));
        // Output: [[],[1],[1,2],[1,2,2],[2],[2,2]]

        // --- N-Queens ---
        System.out.println("\n--- N-Queens (LC 51) ---");
        List<List<String>> queens = solveNQueens(4);
        System.out.println("solveNQueens(4) has " + queens.size() + " solutions:");
        for (List<String> board : queens) {
            for (String row : board) System.out.println("  " + row);
            System.out.println();
        }

        // --- Palindrome Partitioning ---
        System.out.println("--- Palindrome Partitioning (LC 131) ---");
        System.out.println("palindromePartition(\"aab\") = " + palindromePartition("aab"));
        // Output: [[a, a, b], [aa, b]]

        // --- Word Search ---
        System.out.println("\n--- Word Search (LC 79) ---");
        char[][] board = {
            {'A', 'B', 'C', 'E'},
            {'S', 'F', 'C', 'S'},
            {'A', 'D', 'E', 'E'}
        };
        System.out.println("wordSearch(board, \"ABCCED\") = " + wordSearch(board, "ABCCED"));
        // Output: true
        System.out.println("wordSearch(board, \"SEE\") = " + wordSearch(board, "SEE"));
        // Output: true
        System.out.println("wordSearch(board, \"ABCB\") = " + wordSearch(board, "ABCB"));
        // Output: false
    }
}
