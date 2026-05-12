/*
 * ============================================================================
 * BIT MANIPULATION TEMPLATES — Coding Interview Reference
 * ============================================================================
 *
 * Bit manipulation uses bitwise operators to solve problems efficiently,
 * often achieving O(1) space and eliminating the need for extra data structures.
 *
 * Bitwise Operators in Java:
 *   &  — AND        |  — OR         ^  — XOR
 *   ~  — NOT        << — Left Shift >> — Right Shift (arithmetic, sign-extending)
 *   >>> — Unsigned Right Shift (fills with 0s)
 *
 * ============================================================================
 * XOR PROPERTIES CHEATSHEET
 * ============================================================================
 *   a ^ a = 0          (self-cancellation)
 *   a ^ 0 = a          (identity)
 *   a ^ b = b ^ a      (commutative)
 *   (a ^ b) ^ c = a ^ (b ^ c)  (associative)
 *   a ^ b ^ a = b      (used in Single Number — all pairs cancel)
 *
 * ============================================================================
 * COMMON BIT FORMULAS REFERENCE TABLE
 * ============================================================================
 *   Operation                  | Formula                  | Example (n=0b1010)
 *   ─────────────────────────  | ──────────────────────── | ──────────────────
 *   Get i-th bit               | (n >> i) & 1             | bit 1 → 1
 *   Set i-th bit to 1          | n | (1 << i)             | set bit 0 → 0b1011
 *   Clear i-th bit to 0        | n & ~(1 << i)            | clear bit 1 → 0b1000
 *   Toggle i-th bit            | n ^ (1 << i)             | toggle bit 0 → 0b1011
 *   Check if power of 2        | n > 0 && (n & (n-1)) == 0| 8 → true
 *   Turn off rightmost set bit | n & (n - 1)              | 0b1010 → 0b1000
 *   Isolate rightmost set bit  | n & (-n)                 | 0b1010 → 0b0010
 *   Check if even/odd          | (n & 1) == 0             | 10 → true (even)
 *   Multiply by 2^k            | n << k                   | 5 << 2 = 20
 *   Divide by 2^k              | n >> k                   | 20 >> 2 = 5
 *   Set all bits below i       | (1 << i) - 1             | i=3 → 0b0111
 *   Check if n-th bit is set   | (n & (1 << i)) != 0      | bit 3 → true
 *   Count set bits (popcount)  | Integer.bitCount(n)      | 0b1010 → 2
 *   Highest set bit position   | 31 - Integer.numberOfLeadingZeros(n) | 0b1010 → 3
 *   Lowest set bit position    | Integer.numberOfTrailingZeros(n)     | 0b1010 → 1
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Bit manipulation templates for common interview problems.
 *
 * <p>Covers:
 * <ul>
 *   <li>Basic bit operations: get, set, clear, toggle, isPowerOfTwo</li>
 *   <li>Count Set Bits / Brian Kernighan's (LC 191)</li>
 *   <li>Single Number variants (LC 136, 137, 260)</li>
 *   <li>Counting Bits for 0..n (LC 338)</li>
 *   <li>Subsets via bitmask enumeration</li>
 *   <li>Common bit formulas and tricks</li>
 * </ul>
 */
public class BitManipulation {

    // ==================== BASIC BIT OPERATIONS ====================

    /**
     * Get the i-th bit of n (0-indexed from the right).
     * <p>Shift n right by i positions, then mask with 1.
     *
     * @param n the number
     * @param i bit position (0-indexed from LSB)
     * @return 0 or 1
     *
     * Time: O(1), Space: O(1)
     */
    public static int getBit(int n, int i) {
        return (n >> i) & 1;
    }

    /**
     * Set the i-th bit of n to 1.
     * <p>Create a mask with only bit i set, then OR with n.
     *
     * @param n the number
     * @param i bit position to set
     * @return n with bit i set to 1
     *
     * Time: O(1), Space: O(1)
     */
    public static int setBit(int n, int i) {
        return n | (1 << i);
    }

    /**
     * Clear the i-th bit of n (set to 0).
     * <p>Create a mask with all bits set EXCEPT bit i, then AND with n.
     *
     * @param n the number
     * @param i bit position to clear
     * @return n with bit i cleared to 0
     *
     * Time: O(1), Space: O(1)
     */
    public static int clearBit(int n, int i) {
        return n & ~(1 << i);
    }

    /**
     * Toggle (flip) the i-th bit of n.
     * <p>XOR with a mask having only bit i set. XOR flips: 0→1, 1→0.
     *
     * @param n the number
     * @param i bit position to toggle
     * @return n with bit i toggled
     *
     * Time: O(1), Space: O(1)
     */
    public static int toggleBit(int n, int i) {
        return n ^ (1 << i);
    }

    /**
     * Check if n is a power of 2.
     * <p>A power of 2 has exactly one bit set: n & (n-1) clears that bit.
     * If result is 0, n was a power of 2.
     *
     * <p>Examples: 8 = 1000, 7 = 0111. 8 & 7 = 0000 → true
     *
     * @param n the number (must be positive for meaningful result)
     * @return true if n is a power of 2
     *
     * Time: O(1), Space: O(1)
     */
    public static boolean isPowerOfTwo(int n) {
        return n > 0 && (n & (n - 1)) == 0;
    }

    // ==================== COUNT SET BITS — BRIAN KERNIGHAN'S ====================

    /**
     * Count the number of 1-bits (set bits / Hamming weight) in an integer.
     * <p>Pattern: LC 191 — Number of 1 Bits
     *
     * <p>Brian Kernighan's Algorithm: n & (n-1) removes the LOWEST set bit.
     * Repeat until n becomes 0. The number of iterations = number of set bits.
     *
     * <p>Example: n = 0b1011
     *   1011 & 1010 = 1010 (removed bit 0) → count = 1
     *   1010 & 1001 = 1000 (removed bit 1) → count = 2
     *   1000 & 0111 = 0000 (removed bit 3) → count = 3
     *
     * @param n the integer
     * @return number of set bits
     *
     * Time:  O(k) where k = number of set bits (NOT 32 — much faster for sparse bits)
     * Space: O(1)
     */
    public static int countSetBits(int n) {
        int count = 0;
        while (n != 0) {
            n = n & (n - 1); // remove the lowest set bit
            count++;
        }
        return count;
    }

    // TIP: Java has Integer.bitCount(n) built-in, which uses a clever parallel
    // counting algorithm. In an interview, show Brian Kernighan's to demonstrate
    // understanding, then mention the built-in.

    // ==================== SINGLE NUMBER — XOR TRICKS ====================

    /**
     * Find the element that appears exactly once when all others appear twice.
     * <p>Pattern: LC 136 — Single Number
     *
     * <p>XOR all elements: pairs cancel out (a ^ a = 0), leaving the unique one.
     *
     * @param nums array where every element appears twice except one
     * @return the single element
     *
     * Time:  O(N)
     * Space: O(1) — no extra data structures!
     */
    public static int singleNumber(int[] nums) {
        int result = 0;
        for (int num : nums) {
            result ^= num; // pairs cancel: a ^ a = 0, leaving the single number
        }
        return result;
    }

    /**
     * Find the element that appears exactly once when all others appear THREE times.
     * <p>Pattern: LC 137 — Single Number II
     *
     * <p>Strategy: Count the number of 1-bits at each bit position across all numbers.
     * If a bit position has a count not divisible by 3, that bit belongs to the
     * unique number.
     *
     * <p>Alternative (bit-state machine with ones/twos variables) is more clever
     * but harder to generalize. The counting approach works for ANY k appearances.
     *
     * @param nums array where every element appears three times except one
     * @return the single element
     *
     * Time:  O(32 * N) = O(N)
     * Space: O(1)
     */
    public static int singleNumberII(int[] nums) {
        int result = 0;

        // For each of the 32 bit positions
        for (int i = 0; i < 32; i++) {
            int bitSum = 0;
            for (int num : nums) {
                bitSum += (num >> i) & 1; // count 1s at bit position i
            }
            // If the count is not divisible by 3, this bit belongs to the unique number
            if (bitSum % 3 != 0) {
                result |= (1 << i);
            }
        }
        return result;
    }

    /**
     * Find the TWO elements that appear exactly once when all others appear twice.
     * <p>Pattern: LC 260 — Single Number III
     *
     * <p>Strategy:
     *   1. XOR all elements → result = a ^ b (the two unique numbers XORed)
     *   2. Find any set bit in the XOR result (this bit differs between a and b).
     *      Use the lowest set bit: diffBit = xor & (-xor)
     *   3. Partition all numbers into two groups based on this bit.
     *      Each group contains exactly one unique number (pairs still cancel).
     *
     * @param nums array where every element appears twice except two elements
     * @return array of the two unique elements
     *
     * Time:  O(N) — two passes
     * Space: O(1)
     */
    public static int[] singleNumberIII(int[] nums) {
        // Step 1: XOR everything → a ^ b
        int xor = 0;
        for (int num : nums) xor ^= num;

        // Step 2: Find the rightmost set bit (this bit differs between a and b)
        // Using the two's complement trick: n & (-n) isolates the lowest set bit
        int diffBit = xor & (-xor);

        // Step 3: Partition into two groups and XOR separately
        int[] result = new int[2];
        for (int num : nums) {
            if ((num & diffBit) == 0) {
                result[0] ^= num; // group where diffBit is 0
            } else {
                result[1] ^= num; // group where diffBit is 1
            }
        }
        return result;
    }

    // ==================== COUNTING BITS (0 TO N) ====================

    /**
     * For every number i in [0, n], count the number of 1-bits.
     * <p>Pattern: LC 338 — Counting Bits
     *
     * <p>DP recurrence using the "turn off rightmost bit" trick:
     *   dp[i] = dp[i & (i-1)] + 1
     *
     * <p>WHY: i & (i-1) removes the lowest set bit of i.
     * So dp[i] = (number of bits in i with lowest bit removed) + 1.
     *
     * @param n upper bound (inclusive)
     * @return array where result[i] = number of 1-bits in i
     *
     * Time:  O(N)
     * Space: O(N) for the result
     */
    public static int[] countBits(int n) {
        int[] dp = new int[n + 1];
        // dp[0] = 0 (base case)

        for (int i = 1; i <= n; i++) {
            dp[i] = dp[i & (i - 1)] + 1; // remove lowest set bit, add 1
        }
        return dp;
    }

    // TIP: Alternative recurrence: dp[i] = dp[i >> 1] + (i & 1)
    // Meaning: number of bits in i = (bits in i/2) + (is i odd?)
    // Both are O(N) with O(1) per element.

    // ==================== SUBSETS GENERATION USING BITMASK ====================

    /**
     * Generate all subsets of an array using bitmask enumeration.
     * <p>Related: LC 78 — Subsets
     *
     * <p>For n elements, there are 2^n subsets. Each subset corresponds to
     * a bitmask from 0 to 2^n - 1. If bit j is set in mask i, include nums[j].
     *
     * <p>Example: nums = [a, b, c], 2^3 = 8 masks
     *   000 → []       001 → [a]      010 → [b]      011 → [a,b]
     *   100 → [c]      101 → [a,c]    110 → [b,c]    111 → [a,b,c]
     *
     * <p>TIP: This approach is great when n ≤ 20 (2^20 ≈ 1M which is manageable).
     * For n > 20, use recursive backtracking with pruning instead.
     *
     * @param nums array of distinct integers
     * @return list of all subsets
     *
     * Time:  O(2^N * N) — enumerate 2^N masks, for each check N bits
     * Space: O(2^N * N) for the result
     */
    public static List<List<Integer>> subsetsWithBitmask(int[] nums) {
        int n = nums.length;
        int totalSubsets = 1 << n; // 2^n
        List<List<Integer>> result = new ArrayList<>();

        for (int mask = 0; mask < totalSubsets; mask++) {
            List<Integer> subset = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if ((mask & (1 << j)) != 0) { // if bit j is set, include nums[j]
                    subset.add(nums[j]);
                }
            }
            result.add(subset);
        }
        return result;
    }

    /**
     * Enumerate all submasks of a given bitmask.
     * <p>Useful in bitmask DP problems where you need to iterate over
     * all subsets of a set represented by a bitmask.
     *
     * <p>The trick: start from mask, subtract 1, AND with mask.
     * This iterates through all submasks in decreasing order.
     *
     * @param mask the bitmask whose submasks to enumerate
     * @return list of all submasks (including mask itself and 0)
     *
     * Time:  O(2^k) where k = number of set bits in mask
     * Space: O(2^k) for the result
     */
    public static List<Integer> enumerateSubmasks(int mask) {
        List<Integer> submasks = new ArrayList<>();
        // Iterate over all submasks of 'mask' (including mask and 0)
        for (int sub = mask; sub > 0; sub = (sub - 1) & mask) {
            submasks.add(sub);
        }
        submasks.add(0); // empty set
        return submasks;
    }

    // ==================== COMMON BIT FORMULAS ====================

    /**
     * Get the lowest (rightmost) set bit of n.
     * <p>Uses two's complement: -n flips all bits and adds 1, so n & (-n)
     * isolates the lowest set bit.
     *
     * <p>Example: n = 12 (1100), -n = ...0100, n & -n = 0100 = 4
     *
     * @param n the number
     * @return value with only the lowest set bit of n
     *
     * Time: O(1), Space: O(1)
     */
    public static int lowestSetBit(int n) {
        return n & (-n);
    }

    /**
     * Get the position of the highest (leftmost) set bit (0-indexed).
     * <p>Uses Integer.numberOfLeadingZeros to find the position.
     *
     * @param n the number (must be > 0)
     * @return position of highest set bit (0-indexed from LSB)
     *
     * Time: O(1), Space: O(1)
     */
    public static int highestSetBitPosition(int n) {
        if (n == 0) return -1; // no bits set
        return 31 - Integer.numberOfLeadingZeros(n);
    }

    /**
     * Turn off the rightmost set bit.
     * <p>This is the core of Brian Kernighan's algorithm.
     *
     * <p>Example: n = 0b1010, n-1 = 0b1001, n & (n-1) = 0b1000
     *
     * @param n the number
     * @return n with its rightmost set bit turned off
     *
     * Time: O(1), Space: O(1)
     */
    public static int turnOffRightmostSetBit(int n) {
        return n & (n - 1);
    }

    /**
     * Swap two integers using XOR (no temporary variable).
     *
     * <p>How it works:
     *   a ^= b  →  a = a ^ b
     *   b ^= a  →  b = b ^ (a ^ b) = a
     *   a ^= b  →  a = (a ^ b) ^ a = b
     *
     * <p>TIP: This is a fun trick but in practice, use a temp variable.
     * XOR swap fails when a and b refer to the same memory location (a ^= a = 0).
     *
     * @param arr the array
     * @param i first index
     * @param j second index
     *
     * Time: O(1), Space: O(1)
     */
    public static void xorSwap(int[] arr, int i, int j) {
        if (i == j) return; // IMPORTANT: XOR swap fails if i == j
        arr[i] ^= arr[j];
        arr[j] ^= arr[i];
        arr[i] ^= arr[j];
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all bit manipulation templates with sample inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== BIT MANIPULATION TEMPLATES ==========\n");

        // --- Basic Bit Operations ---
        System.out.println("===== BASIC BIT OPERATIONS =====\n");
        int n = 10; // binary: 1010
        System.out.println("n = " + n + " (binary: " + Integer.toBinaryString(n) + ")");
        System.out.println("getBit(10, 1) = " + getBit(n, 1));       // 1 (bit 1 is set)
        System.out.println("getBit(10, 0) = " + getBit(n, 0));       // 0 (bit 0 is not set)
        System.out.println("setBit(10, 0) = " + setBit(n, 0));       // 11 (1011)
        System.out.println("clearBit(10, 1) = " + clearBit(n, 1));   // 8 (1000)
        System.out.println("toggleBit(10, 0) = " + toggleBit(n, 0)); // 11 (1011)
        System.out.println("toggleBit(10, 1) = " + toggleBit(n, 1)); // 8 (1000)
        System.out.println("isPowerOfTwo(8) = " + isPowerOfTwo(8));   // true
        System.out.println("isPowerOfTwo(10) = " + isPowerOfTwo(10)); // false

        // --- Count Set Bits ---
        System.out.println("\n===== COUNT SET BITS / HAMMING WEIGHT (LC 191) =====\n");
        System.out.println("countSetBits(11) = " + countSetBits(11)); // 3 (1011 has 3 set bits)
        System.out.println("countSetBits(128) = " + countSetBits(128)); // 1 (10000000)
        System.out.println("Integer.bitCount(11) = " + Integer.bitCount(11)); // 3 (built-in)

        // --- Single Number ---
        System.out.println("\n===== SINGLE NUMBER — XOR TRICKS =====\n");

        System.out.println("--- Single Number (LC 136) ---");
        System.out.println("singleNumber([2,2,1]) = "
                + singleNumber(new int[]{2, 2, 1})); // 1

        System.out.println("\n--- Single Number II (LC 137) ---");
        System.out.println("singleNumberII([2,2,3,2]) = "
                + singleNumberII(new int[]{2, 2, 3, 2})); // 3
        System.out.println("singleNumberII([0,1,0,1,0,1,99]) = "
                + singleNumberII(new int[]{0, 1, 0, 1, 0, 1, 99})); // 99

        System.out.println("\n--- Single Number III (LC 260) ---");
        int[] result = singleNumberIII(new int[]{1, 2, 1, 3, 2, 5});
        System.out.println("singleNumberIII([1,2,1,3,2,5]) = ["
                + result[0] + ", " + result[1] + "]"); // [3, 5] or [5, 3]

        // --- Counting Bits ---
        System.out.println("\n===== COUNTING BITS (LC 338) =====\n");
        int[] bits = countBits(8);
        System.out.print("countBits(8) = [");
        for (int i = 0; i < bits.length; i++) {
            System.out.print(bits[i] + (i < bits.length - 1 ? ", " : ""));
        }
        System.out.println("]");
        // Output: [0, 1, 1, 2, 1, 2, 2, 3, 1]

        // --- Subsets with Bitmask ---
        System.out.println("\n===== SUBSETS VIA BITMASK =====\n");
        System.out.println("subsetsWithBitmask([1,2,3]) = "
                + subsetsWithBitmask(new int[]{1, 2, 3}));
        // Output: [[], [1], [2], [1,2], [3], [1,3], [2,3], [1,2,3]]

        System.out.println("enumerateSubmasks(0b1011 = 11) = "
                + enumerateSubmasks(0b1011));
        // All submasks of 1011: 1011, 1010, 1001, 1000, 0011, 0010, 0001, 0000

        // --- Common Bit Formulas ---
        System.out.println("\n===== COMMON BIT FORMULAS =====\n");
        System.out.println("lowestSetBit(12) = " + lowestSetBit(12));
        // 12 = 1100, lowest set bit = 0100 = 4
        System.out.println("highestSetBitPosition(12) = " + highestSetBitPosition(12));
        // 12 = 1100, highest set bit at position 3
        System.out.println("turnOffRightmostSetBit(10) = " + turnOffRightmostSetBit(10));
        // 10 = 1010, turn off rightmost → 1000 = 8

        int[] arr = {3, 7};
        System.out.println("Before XOR swap: " + Arrays.toString(arr));
        xorSwap(arr, 0, 1);
        System.out.println("After XOR swap:  " + Arrays.toString(arr)); // [7, 3]

        // --- Quick Reference ---
        System.out.println("\n===== QUICK REFERENCE =====");
        System.out.println("XOR properties:");
        System.out.println("  a ^ a = 0      (self-cancellation)");
        System.out.println("  a ^ 0 = a      (identity)");
        System.out.println("  a ^ b = b ^ a  (commutative)");
        System.out.println("  (a^b)^c = a^(b^c) (associative)");
        System.out.println("\nUseful built-ins:");
        System.out.println("  Integer.bitCount(n)              — count set bits");
        System.out.println("  Integer.numberOfLeadingZeros(n)  — leading zeros");
        System.out.println("  Integer.numberOfTrailingZeros(n) — trailing zeros");
        System.out.println("  Integer.highestOneBit(n)         — highest power of 2 ≤ n");
        System.out.println("  Integer.lowestOneBit(n)          — lowest set bit value");
        System.out.println("  Integer.reverse(n)               — reverse all 32 bits");
    }
}
