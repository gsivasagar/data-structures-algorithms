/*
 * ============================================================================
 * DYNAMIC PROGRAMMING TEMPLATES — Coding Interview Reference
 * ============================================================================
 *
 * Dynamic Programming (DP) solves problems by breaking them into overlapping
 * subproblems and storing their solutions to avoid redundant computation.
 *
 * Two Approaches:
 *   1. TOP-DOWN (Memoization)  — Recursive + cache. Natural, easy to write.
 *   2. BOTTOM-UP (Tabulation)  — Iterative, fills a table. Often faster.
 *
 * Steps to Solve a DP Problem:
 *   1. Define the STATE — what does dp[i] (or dp[i][j]) represent?
 *   2. Find the RECURRENCE — how does dp[i] relate to smaller subproblems?
 *   3. Identify BASE CASES — dp[0], dp[1], etc.
 *   4. Determine the ORDER — fill the table so dependencies are met.
 *   5. Optimize SPACE if possible — often 2D can be reduced to 1D.
 *
 * TIP: How to Identify if a Problem is DP
 *   - "Find the minimum/maximum..."
 *   - "Count the number of ways..."
 *   - "Is it possible to...?" (decision problems)
 *   - The problem has OPTIMAL SUBSTRUCTURE (optimal solution uses optimal sub-solutions)
 *   - The problem has OVERLAPPING SUBPROBLEMS (same subproblems recur)
 *   - Choices at each step affect future choices
 *   - Contrast with Greedy: DP considers ALL options, Greedy picks locally best
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Dynamic Programming pattern templates for common interview problems.
 *
 * <p>Covers:
 * <ul>
 *   <li>1D DP: Climbing Stairs (LC 70), House Robber (LC 198), Coin Change (LC 322), LIS (LC 300)</li>
 *   <li>2D DP: Unique Paths (LC 62), Edit Distance (LC 72), LCS (LC 1143)</li>
 *   <li>Knapsack: 0/1 (classic), Unbounded, Partition Equal Subset Sum (LC 416)</li>
 *   <li>Space Optimization techniques</li>
 * </ul>
 */
public class DynamicProgramming {

    // ==================== 1D DP — CLIMBING STAIRS / FIBONACCI ====================

    /**
     * Count the number of ways to climb n stairs, taking 1 or 2 steps at a time.
     * <p>Pattern: LC 70 — Climbing Stairs / Fibonacci
     *
     * <p>dp[i] = number of distinct ways to reach step i
     * <p>Recurrence: dp[i] = dp[i-1] + dp[i-2]
     * (you can arrive from one step below or two steps below)
     *
     * @param n number of stairs
     * @return number of distinct ways to reach the top
     *
     * Time:  O(N)
     * Space: O(1) — only need two previous values
     */
    public static int climbStairs(int n) {
        if (n <= 2) return n;

        // Space-optimized: only track the two most recent values
        int prev2 = 1; // dp[1] = 1 way
        int prev1 = 2; // dp[2] = 2 ways

        for (int i = 3; i <= n; i++) {
            int curr = prev1 + prev2;
            prev2 = prev1;
            prev1 = curr;
        }
        return prev1;
    }

    /**
     * Top-down (memoization) version of climbing stairs.
     * Useful to understand the recursive structure before converting to bottom-up.
     *
     * @param n number of stairs
     * @return number of distinct ways
     *
     * Time:  O(N) with memoization
     * Space: O(N) for memo array + recursion stack
     */
    public static int climbStairsMemo(int n) {
        int[] memo = new int[n + 1];
        Arrays.fill(memo, -1);
        return climbStairsHelper(n, memo);
    }

    private static int climbStairsHelper(int n, int[] memo) {
        if (n <= 2) return n;
        if (memo[n] != -1) return memo[n]; // already computed
        memo[n] = climbStairsHelper(n - 1, memo) + climbStairsHelper(n - 2, memo);
        return memo[n];
    }

    // ==================== 1D DP — HOUSE ROBBER ====================

    /**
     * Maximum money you can rob from houses in a line, without robbing two adjacent houses.
     * <p>Pattern: LC 198 — House Robber
     *
     * <p>dp[i] = max money robbing from houses[0..i]
     * <p>Recurrence: dp[i] = max(dp[i-1], dp[i-2] + nums[i])
     *   - Skip house i: dp[i-1]
     *   - Rob house i:  dp[i-2] + nums[i]  (can't rob i-1 if we rob i)
     *
     * @param nums money at each house
     * @return maximum money that can be robbed
     *
     * Time:  O(N)
     * Space: O(1) — space optimized
     */
    public static int houseRobber(int[] nums) {
        if (nums.length == 0) return 0;
        if (nums.length == 1) return nums[0];

        // prev2 = dp[i-2], prev1 = dp[i-1]
        int prev2 = 0;
        int prev1 = nums[0];

        for (int i = 1; i < nums.length; i++) {
            int curr = Math.max(prev1, prev2 + nums[i]);
            prev2 = prev1;
            prev1 = curr;
        }
        return prev1;
    }

    // ==================== 1D DP — COIN CHANGE ====================

    /**
     * Find the minimum number of coins needed to make up the given amount.
     * <p>Pattern: LC 322 — Coin Change
     *
     * <p>dp[i] = minimum coins to make amount i
     * <p>Recurrence: dp[i] = min(dp[i - coin] + 1) for each coin
     * <p>Base case: dp[0] = 0 (zero coins for zero amount)
     *
     * <p>This is an UNBOUNDED problem — each coin can be used infinitely.
     *
     * @param coins coin denominations
     * @param amount target amount
     * @return minimum coins needed, or -1 if impossible
     *
     * Time:  O(amount * coins.length)
     * Space: O(amount)
     */
    public static int coinChange(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        // Initialize with impossible value (amount + 1 is effectively infinity
        // since we can never need more than 'amount' coins with coin value >= 1)
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;

        for (int i = 1; i <= amount; i++) {
            for (int coin : coins) {
                if (coin <= i) {
                    dp[i] = Math.min(dp[i], dp[i - coin] + 1);
                }
            }
        }

        // If dp[amount] was never updated, it's impossible
        return dp[amount] > amount ? -1 : dp[amount];
    }

    /**
     * Coin Change — Top-down memoization version.
     *
     * @param coins  coin denominations
     * @param amount target amount
     * @return minimum coins needed, or -1 if impossible
     *
     * Time:  O(amount * coins.length)
     * Space: O(amount) for memo + recursion stack
     */
    public static int coinChangeMemo(int[] coins, int amount) {
        int[] memo = new int[amount + 1];
        Arrays.fill(memo, -2); // -2 = not computed, -1 = impossible
        return coinChangeHelper(coins, amount, memo);
    }

    private static int coinChangeHelper(int[] coins, int amount, int[] memo) {
        if (amount < 0) return -1;
        if (amount == 0) return 0;
        if (memo[amount] != -2) return memo[amount];

        int minCoins = Integer.MAX_VALUE;
        for (int coin : coins) {
            int sub = coinChangeHelper(coins, amount - coin, memo);
            if (sub >= 0 && sub < minCoins) {
                minCoins = sub + 1;
            }
        }
        memo[amount] = (minCoins == Integer.MAX_VALUE) ? -1 : minCoins;
        return memo[amount];
    }

    // ==================== 1D DP — LONGEST INCREASING SUBSEQUENCE ====================

    /**
     * Find the length of the longest strictly increasing subsequence.
     * <p>Pattern: LC 300 — Longest Increasing Subsequence (O(n²) version)
     *
     * <p>dp[i] = length of the LIS ending at index i
     * <p>Recurrence: dp[i] = max(dp[j] + 1) for all j < i where nums[j] < nums[i]
     * <p>Answer: max(dp[i]) for all i
     *
     * @param nums array of integers
     * @return length of the longest increasing subsequence
     *
     * Time:  O(N²)
     * Space: O(N)
     */
    public static int lisDP(int[] nums) {
        if (nums.length == 0) return 0;

        int[] dp = new int[nums.length];
        Arrays.fill(dp, 1); // every element is a subsequence of length 1
        int maxLen = 1;

        for (int i = 1; i < nums.length; i++) {
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
            maxLen = Math.max(maxLen, dp[i]);
        }
        return maxLen;
    }

    /**
     * Find the length of the LIS using the patience sorting / binary search approach.
     * <p>Pattern: LC 300 — Longest Increasing Subsequence (O(n log n) version)
     *
     * <p>Maintain a list 'tails' where tails[i] is the smallest possible tail
     * element of any increasing subsequence of length i+1.
     * For each number:
     *   - If it's larger than all tails, extend the longest subsequence.
     *   - Otherwise, binary search to find the first tail >= num and replace it.
     *
     * <p>NOTE: 'tails' does NOT contain the actual LIS, only the tails.
     *          But its length equals the LIS length.
     *
     * @param nums array of integers
     * @return length of the longest increasing subsequence
     *
     * Time:  O(N log N) — N elements, binary search for each
     * Space: O(N)
     */
    public static int lisBinarySearch(int[] nums) {
        // tails[i] = smallest tail of all increasing subsequences of length i+1
        List<Integer> tails = new ArrayList<>();

        for (int num : nums) {
            // Binary search for the position to insert/replace
            int lo = 0, hi = tails.size();
            while (lo < hi) {
                int mid = lo + (hi - lo) / 2;
                if (tails.get(mid) < num) {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }

            if (lo == tails.size()) {
                tails.add(num); // extend — num is larger than all tails
            } else {
                tails.set(lo, num); // replace — keep the smallest possible tail
            }
        }
        return tails.size();
    }

    // ==================== 2D DP — UNIQUE PATHS ====================

    /**
     * Count unique paths from top-left to bottom-right in an m x n grid.
     * Can only move right or down.
     * <p>Pattern: LC 62 — Unique Paths
     *
     * <p>dp[i][j] = number of unique paths to reach cell (i, j)
     * <p>Recurrence: dp[i][j] = dp[i-1][j] + dp[i][j-1]
     * <p>Base case: first row and first column are all 1s (only one way to reach)
     *
     * @param m number of rows
     * @param n number of columns
     * @return number of unique paths
     *
     * Time:  O(M * N)
     * Space: O(N) — space optimized to single row
     */
    public static int uniquePaths(int m, int n) {
        // Space optimization: only need the current row and it's built left-to-right
        int[] dp = new int[n];
        Arrays.fill(dp, 1); // base case: first row is all 1s

        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                // dp[j] already holds the value from the row above (dp[i-1][j])
                // dp[j-1] holds the left neighbor (dp[i][j-1]), already updated this row
                dp[j] = dp[j] + dp[j - 1];
            }
        }
        return dp[n - 1];
    }

    /**
     * Unique Paths — full 2D DP version (easier to understand).
     *
     * Time:  O(M * N)
     * Space: O(M * N)
     */
    public static int uniquePaths2D(int m, int n) {
        int[][] dp = new int[m][n];

        // Base cases: first row and first column
        for (int i = 0; i < m; i++) dp[i][0] = 1;
        for (int j = 0; j < n; j++) dp[0][j] = 1;

        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                dp[i][j] = dp[i - 1][j] + dp[i][j - 1]; // from above + from left
            }
        }
        return dp[m - 1][n - 1];
    }

    // ==================== 2D DP — EDIT DISTANCE ====================

    /**
     * Find the minimum number of operations (insert, delete, replace) to convert
     * word1 into word2.
     * <p>Pattern: LC 72 — Edit Distance (Levenshtein Distance)
     *
     * <p>dp[i][j] = edit distance between word1[0..i-1] and word2[0..j-1]
     * <p>Recurrence:
     *   - If word1[i-1] == word2[j-1]: dp[i][j] = dp[i-1][j-1]  (no operation needed)
     *   - Else: dp[i][j] = 1 + min(
     *       dp[i-1][j],     // DELETE from word1
     *       dp[i][j-1],     // INSERT into word1
     *       dp[i-1][j-1]    // REPLACE in word1
     *     )
     * <p>Base cases: dp[i][0] = i (delete all), dp[0][j] = j (insert all)
     *
     * @param word1 source string
     * @param word2 target string
     * @return minimum edit distance
     *
     * Time:  O(M * N) where M, N are lengths of word1, word2
     * Space: O(M * N), can be optimized to O(min(M, N))
     */
    public static int editDistance(String word1, String word2) {
        int m = word1.length(), n = word2.length();
        int[][] dp = new int[m + 1][n + 1];

        // Base cases
        for (int i = 0; i <= m; i++) dp[i][0] = i; // delete all chars from word1
        for (int j = 0; j <= n; j++) dp[0][j] = j; // insert all chars into word1

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1]; // characters match — no cost
                } else {
                    dp[i][j] = 1 + Math.min(
                        dp[i - 1][j - 1], // replace
                        Math.min(
                            dp[i - 1][j],  // delete
                            dp[i][j - 1]   // insert
                        )
                    );
                }
            }
        }
        return dp[m][n];
    }

    /**
     * Edit Distance — space-optimized to O(N) using two rows.
     *
     * Time:  O(M * N)
     * Space: O(N)
     */
    public static int editDistanceOptimized(String word1, String word2) {
        int m = word1.length(), n = word2.length();
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        // Base case: first row
        for (int j = 0; j <= n; j++) prev[j] = j;

        for (int i = 1; i <= m; i++) {
            curr[0] = i; // base case: first column
            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    curr[j] = prev[j - 1];
                } else {
                    curr[j] = 1 + Math.min(prev[j - 1], Math.min(prev[j], curr[j - 1]));
                }
            }
            // Swap prev and curr
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[n]; // answer is in prev because of the final swap
    }

    // ==================== 2D DP — LONGEST COMMON SUBSEQUENCE ====================

    /**
     * Find the length of the longest common subsequence of two strings.
     * <p>Pattern: LC 1143 — Longest Common Subsequence
     *
     * <p>dp[i][j] = LCS length of text1[0..i-1] and text2[0..j-1]
     * <p>Recurrence:
     *   - If text1[i-1] == text2[j-1]: dp[i][j] = dp[i-1][j-1] + 1
     *   - Else: dp[i][j] = max(dp[i-1][j], dp[i][j-1])
     *
     * @param text1 first string
     * @param text2 second string
     * @return length of the longest common subsequence
     *
     * Time:  O(M * N)
     * Space: O(M * N), can be reduced to O(min(M, N))
     */
    public static int longestCommonSubsequence(String text1, String text2) {
        int m = text1.length(), n = text2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1; // both chars contribute to LCS
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]); // skip one char
                }
            }
        }
        return dp[m][n];
    }

    /**
     * LCS — space-optimized version using a single 1D array.
     *
     * <p>Trick: We iterate row by row. dp[j] represents dp[i-1][j] before update.
     * We need dp[i-1][j-1] which gets overwritten by dp[j-1] update, so we save it.
     *
     * Time:  O(M * N)
     * Space: O(N)
     */
    public static int lcsOptimized(String text1, String text2) {
        int m = text1.length(), n = text2.length();
        int[] dp = new int[n + 1];

        for (int i = 1; i <= m; i++) {
            int prev = 0; // dp[i-1][j-1], initially dp[i-1][0] = 0
            for (int j = 1; j <= n; j++) {
                int temp = dp[j]; // save dp[i-1][j] before overwriting
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[j] = prev + 1;
                } else {
                    dp[j] = Math.max(dp[j], dp[j - 1]);
                }
                prev = temp; // prev becomes dp[i-1][j] for next iteration
            }
        }
        return dp[n];
    }

    // ==================== KNAPSACK — 0/1 KNAPSACK ====================

    /**
     * 0/1 Knapsack: given items with weights and values, find the maximum value
     * that fits in a knapsack of given capacity. Each item can be used at most once.
     *
     * <p>dp[i][w] = max value using items[0..i-1] with capacity w
     * <p>Recurrence:
     *   - Skip item i: dp[i][w] = dp[i-1][w]
     *   - Take item i (if weight[i-1] <= w): dp[i][w] = dp[i-1][w - weight[i-1]] + value[i-1]
     *   - dp[i][w] = max of the two
     *
     * @param weights array of item weights
     * @param values  array of item values
     * @param capacity knapsack capacity
     * @return maximum value achievable
     *
     * Time:  O(N * capacity)
     * Space: O(capacity) — space optimized
     */
    public static int knapsack01(int[] weights, int[] values, int capacity) {
        int n = weights.length;
        // Space optimization: use 1D array, iterate capacity BACKWARDS
        // WHY backwards? We use dp[i-1][...] values, and if we go forwards,
        // dp[w - weight[i]] would reflect the current row (item used twice).
        int[] dp = new int[capacity + 1];

        for (int i = 0; i < n; i++) {
            // MUST iterate backwards to avoid using an item twice
            for (int w = capacity; w >= weights[i]; w--) {
                dp[w] = Math.max(dp[w], dp[w - weights[i]] + values[i]);
            }
        }
        return dp[capacity];
    }

    /**
     * 0/1 Knapsack — full 2D version (easier to understand).
     *
     * Time:  O(N * capacity)
     * Space: O(N * capacity)
     */
    public static int knapsack01Full(int[] weights, int[] values, int capacity) {
        int n = weights.length;
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {
                dp[i][w] = dp[i - 1][w]; // don't take item i
                if (weights[i - 1] <= w) {
                    dp[i][w] = Math.max(dp[i][w],
                        dp[i - 1][w - weights[i - 1]] + values[i - 1]); // take item i
                }
            }
        }
        return dp[n][capacity];
    }

    // ==================== KNAPSACK — UNBOUNDED KNAPSACK ====================

    /**
     * Unbounded Knapsack: each item can be used unlimited times.
     *
     * <p>dp[w] = max value achievable with capacity w
     * <p>Recurrence: dp[w] = max(dp[w], dp[w - weight[i]] + value[i]) for each item i
     *
     * <p>Key difference from 0/1: iterate capacity FORWARDS (allows item reuse).
     *
     * @param weights  item weights
     * @param values   item values
     * @param capacity knapsack capacity
     * @return maximum value achievable
     *
     * Time:  O(N * capacity)
     * Space: O(capacity)
     */
    public static int knapsackUnbounded(int[] weights, int[] values, int capacity) {
        int[] dp = new int[capacity + 1];

        for (int w = 1; w <= capacity; w++) {
            for (int i = 0; i < weights.length; i++) {
                if (weights[i] <= w) {
                    // Forward iteration allows using the same item again
                    dp[w] = Math.max(dp[w], dp[w - weights[i]] + values[i]);
                }
            }
        }
        return dp[capacity];
    }

    // ==================== KNAPSACK — PARTITION EQUAL SUBSET SUM ====================

    /**
     * Determine if an array can be partitioned into two subsets with equal sum.
     * <p>Pattern: LC 416 — Partition Equal Subset Sum
     *
     * <p>This is a 0/1 Knapsack problem in disguise:
     *   - Target = totalSum / 2
     *   - Can we select a subset that sums to target?
     *
     * <p>dp[j] = can we form sum j using some subset of elements?
     *
     * @param nums array of positive integers
     * @return true if array can be partitioned into two equal-sum subsets
     *
     * Time:  O(N * sum/2)
     * Space: O(sum/2)
     */
    public static boolean canPartition(int[] nums) {
        int totalSum = 0;
        for (int num : nums) totalSum += num;

        // If total sum is odd, can't partition into two equal halves
        if (totalSum % 2 != 0) return false;

        int target = totalSum / 2;
        boolean[] dp = new boolean[target + 1];
        dp[0] = true; // base case: sum of 0 is always achievable (empty subset)

        for (int num : nums) {
            // Iterate backwards (0/1 knapsack — each element used at most once)
            for (int j = target; j >= num; j--) {
                dp[j] = dp[j] || dp[j - num];
            }
            // Early termination — if we can already make target, we're done
            if (dp[target]) return true;
        }
        return dp[target];
    }

    // ==================== SPACE OPTIMIZATION GUIDE ====================

    /*
     * SPACE OPTIMIZATION — Reducing 2D DP to 1D
     * ──────────────────────────────────────────
     *
     * Many 2D DP problems only depend on the PREVIOUS ROW:
     *   dp[i][j] depends on dp[i-1][...] and dp[i][j-1]
     *
     * Technique 1: Two rows (prev[] and curr[])
     *   - Keep two arrays, swap after each row.
     *   - Example: Edit Distance (see editDistanceOptimized above)
     *
     * Technique 2: Single row with careful iteration order
     *   - 0/1 Knapsack: iterate capacity BACKWARDS (use each item once)
     *   - Unbounded Knapsack: iterate capacity FORWARDS (reuse items)
     *   - LCS: save dp[i-1][j-1] in a temp variable before overwriting
     *   - Example: knapsack01, lcsOptimized above
     *
     * Technique 3: Variables only (when dp[i] depends on dp[i-1] and dp[i-2])
     *   - Just use two variables: prev1, prev2
     *   - Example: Fibonacci, House Robber, Climbing Stairs
     *
     * TIP: Always write the full 2D solution first in an interview,
     *      then optimize space if asked. Correctness before optimization!
     */

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all DP templates with sample inputs and expected outputs.
     */
    public static void main(String[] args) {
        System.out.println("========== DYNAMIC PROGRAMMING TEMPLATES ==========\n");

        // --- 1D DP ---
        System.out.println("===== 1D DP =====\n");

        System.out.println("--- Climbing Stairs (LC 70) ---");
        System.out.println("climbStairs(5) = " + climbStairs(5));         // 8
        System.out.println("climbStairsMemo(5) = " + climbStairsMemo(5)); // 8

        System.out.println("\n--- House Robber (LC 198) ---");
        System.out.println("houseRobber([2,7,9,3,1]) = "
                + houseRobber(new int[]{2, 7, 9, 3, 1})); // 12 (rob houses 0,2,4)

        System.out.println("\n--- Coin Change (LC 322) ---");
        System.out.println("coinChange([1,5,11], 15) = "
                + coinChange(new int[]{1, 5, 11}, 15));   // 3 (5+5+5)
        System.out.println("coinChangeMemo([1,5,11], 15) = "
                + coinChangeMemo(new int[]{1, 5, 11}, 15)); // 3
        System.out.println("coinChange([2], 3) = "
                + coinChange(new int[]{2}, 3));             // -1 (impossible)

        System.out.println("\n--- Longest Increasing Subsequence (LC 300) ---");
        int[] lisInput = {10, 9, 2, 5, 3, 7, 101, 18};
        System.out.println("lisDP([10,9,2,5,3,7,101,18]) = " + lisDP(lisInput));            // 4
        System.out.println("lisBinarySearch([10,9,2,5,3,7,101,18]) = " + lisBinarySearch(lisInput)); // 4

        // --- 2D DP ---
        System.out.println("\n===== 2D DP =====\n");

        System.out.println("--- Unique Paths (LC 62) ---");
        System.out.println("uniquePaths(3, 7) = " + uniquePaths(3, 7));     // 28
        System.out.println("uniquePaths2D(3, 7) = " + uniquePaths2D(3, 7)); // 28

        System.out.println("\n--- Edit Distance (LC 72) ---");
        System.out.println("editDistance(\"horse\", \"ros\") = "
                + editDistance("horse", "ros"));     // 3
        System.out.println("editDistanceOptimized(\"horse\", \"ros\") = "
                + editDistanceOptimized("horse", "ros")); // 3

        System.out.println("\n--- Longest Common Subsequence (LC 1143) ---");
        System.out.println("longestCommonSubsequence(\"abcde\", \"ace\") = "
                + longestCommonSubsequence("abcde", "ace")); // 3 ("ace")
        System.out.println("lcsOptimized(\"abcde\", \"ace\") = "
                + lcsOptimized("abcde", "ace")); // 3

        // --- Knapsack ---
        System.out.println("\n===== KNAPSACK PATTERNS =====\n");

        System.out.println("--- 0/1 Knapsack ---");
        int[] weights = {1, 3, 4, 5};
        int[] values  = {1, 4, 5, 7};
        int capacity = 7;
        System.out.println("knapsack01(w=[1,3,4,5], v=[1,4,5,7], cap=7) = "
                + knapsack01(weights, values, capacity));     // 9 (items 2+3: weight 3+4=7, value 4+5=9)
        System.out.println("knapsack01Full(w=[1,3,4,5], v=[1,4,5,7], cap=7) = "
                + knapsack01Full(weights, values, capacity)); // 9

        System.out.println("\n--- Unbounded Knapsack ---");
        System.out.println("knapsackUnbounded(w=[1,3,4,5], v=[1,4,5,7], cap=7) = "
                + knapsackUnbounded(weights, values, capacity)); // 10 (item with w=3,v=4 x2 + w=1,v=1)

        System.out.println("\n--- Partition Equal Subset Sum (LC 416) ---");
        System.out.println("canPartition([1,5,11,5]) = "
                + canPartition(new int[]{1, 5, 11, 5})); // true ([1,5,5] and [11])
        System.out.println("canPartition([1,2,3,5]) = "
                + canPartition(new int[]{1, 2, 3, 5})); // false
    }
}
