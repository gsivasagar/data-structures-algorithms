/*
 * ============================================================================
 * TWO POINTERS TEMPLATES — Comprehensive Interview Reference
 * ============================================================================
 *
 * The two-pointer technique uses two indices to traverse data (usually an
 * array or string) simultaneously, reducing brute-force O(n²) solutions
 * to O(n).
 *
 * ┌──────────────────────────────────────────────────────────────────────────┐
 * │  FOUR MAIN PATTERNS                                                    │
 * │                                                                        │
 * │  1. OPPOSITE DIRECTION  (←  →)                                         │
 * │     Pointers start at both ends and move inward.                       │
 * │     Use when: sorted array pair-sum, palindrome check, container area. │
 * │                                                                        │
 * │  2. SAME DIRECTION      (→  →)   (slow / fast)                         │
 * │     Both pointers move left-to-right; slow pointer marks the "write"   │
 * │     position while fast pointer scans.                                 │
 * │     Use when: removing duplicates, partitioning, moving elements.      │
 * │                                                                        │
 * │  3. FAST-SLOW (FLOYD'S) (→  →→)                                       │
 * │     One pointer moves 1 step, the other moves 2 steps.                │
 * │     Use when: cycle detection (linked list, number sequences),         │
 * │     finding the middle of a linked list.                               │
 * │                                                                        │
 * │  4. MERGE PATTERN       (→  →)   on two separate sequences             │
 * │     One pointer per sequence; advance the one pointing at the smaller  │
 * │     element.                                                           │
 * │     Use when: merging sorted arrays/lists, intersection of sorted      │
 * │     arrays.                                                            │
 * └──────────────────────────────────────────────────────────────────────────┘
 *
 * Applicable LeetCode Problems:
 *   LC 167  — Two Sum II (sorted, opposite direction)
 *   LC 11   — Container With Most Water (opposite direction)
 *   LC 125  — Valid Palindrome (opposite direction)
 *   LC 15   — 3Sum (opposite direction inside loop)
 *   LC 26   — Remove Duplicates from Sorted Array (same direction)
 *   LC 283  — Move Zeroes (same direction)
 *   LC 88   — Merge Sorted Array (merge pattern)
 *   LC 202  — Happy Number (fast-slow on number sequence)
 */

// ==================== IMPORTS ====================
import java.util.*;

/**
 * Reusable two-pointer templates for coding interviews.
 *
 * <p>Complexity summary (n = array/string length):
 * <ul>
 *   <li>Opposite direction (Two Sum II, palindrome) — O(n) time, O(1) space</li>
 *   <li>Container With Most Water                   — O(n) time, O(1) space</li>
 *   <li>3Sum                                        — O(n²) time, O(1) extra space</li>
 *   <li>Same direction (remove dups, move zeroes)   — O(n) time, O(1) space</li>
 *   <li>Fast-slow (Happy Number)                    — O(log n) time, O(1) space</li>
 *   <li>Merge sorted arrays                         — O(n + m) time, O(1) space</li>
 * </ul>
 */
public class TwoPointers {

    // ============================================================
    //  PATTERN 1: OPPOSITE DIRECTION  (←  →)
    // ============================================================

    // ==================== TWO SUM II ====================

    /**
     * Two Sum II — find two numbers in a SORTED array that add up to target.
     * Returns 1-indexed positions.
     *
     * <p>Why it works: if the current sum is too small, moving left pointer
     * right increases the sum. If too large, moving right pointer left
     * decreases it. Because the array is sorted, we never miss a valid pair.
     *
     * <p>Applicable: LC 167
     *
     * @param numbers sorted array (ascending), 1-indexed answer expected
     * @param target  desired sum
     * @return 1-indexed positions [i, j] of the two numbers
     *
     * Time:  O(n)
     * Space: O(1)
     */
    public static int[] twoSumSorted(int[] numbers, int target) {
        int left = 0, right = numbers.length - 1;

        while (left < right) {
            int sum = numbers[left] + numbers[right];

            if (sum == target) {
                return new int[]{left + 1, right + 1}; // 1-indexed
            } else if (sum < target) {
                left++;    // need a bigger sum → move left pointer right
            } else {
                right--;   // need a smaller sum → move right pointer left
            }
        }

        return new int[]{-1, -1}; // guaranteed to have a solution per LC 167
    }

    // ==================== CONTAINER WITH MOST WATER ====================

    /**
     * Container With Most Water — find two lines that together with the x-axis
     * form a container holding the most water.
     *
     * <p>Greedy insight: always move the pointer pointing to the shorter line,
     * because the area is limited by the shorter line and moving the taller
     * one inward can only decrease width without increasing height.
     *
     * <p>Applicable: LC 11
     *
     * @param height array of line heights
     * @return maximum area of water the container can hold
     *
     * Time:  O(n)
     * Space: O(1)
     */
    public static int maxArea(int[] height) {
        int left = 0, right = height.length - 1;
        int maxWater = 0;

        while (left < right) {
            // Area = width × min(height[left], height[right])
            int w = right - left;
            int h = Math.min(height[left], height[right]);
            maxWater = Math.max(maxWater, w * h);

            // Move the shorter side inward — only chance of finding a taller line
            if (height[left] < height[right]) {
                left++;
            } else {
                right--;
            }
        }

        return maxWater;
    }

    // ==================== VALID PALINDROME ====================

    /**
     * Check if a string is a valid palindrome, considering only alphanumeric
     * characters and ignoring case.
     *
     * <p>Applicable: LC 125
     *
     * @param s input string
     * @return true if s is a palindrome (ignoring non-alphanumeric chars)
     *
     * Time:  O(n)
     * Space: O(1)
     */
    public static boolean isPalindrome(String s) {
        int left = 0, right = s.length() - 1;

        while (left < right) {
            // Skip non-alphanumeric characters from both ends
            while (left < right && !Character.isLetterOrDigit(s.charAt(left))) {
                left++;
            }
            while (left < right && !Character.isLetterOrDigit(s.charAt(right))) {
                right--;
            }

            if (Character.toLowerCase(s.charAt(left)) != Character.toLowerCase(s.charAt(right))) {
                return false;
            }
            left++;
            right--;
        }

        return true;
    }

    // ==================== 3SUM ====================

    /**
     * 3Sum — find all unique triplets that sum to zero.
     *
     * <p>Strategy: sort → fix one element → use Two Sum II on the rest.
     * Skip duplicates at every level to avoid duplicate triplets.
     *
     * <p>Applicable: LC 15
     *
     * @param nums input array
     * @return list of all unique triplets summing to zero
     *
     * Time:  O(n²) — outer loop O(n) × inner two-pointer O(n)
     * Space: O(1) extra (excluding output list)
     */
    public static List<List<Integer>> threeSum(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();
        Arrays.sort(nums); // Sort first!

        for (int i = 0; i < nums.length - 2; i++) {
            // TIP: Early termination — if smallest possible value > 0, no solution
            if (nums[i] > 0) break;

            // Skip duplicates for the first element
            if (i > 0 && nums[i] == nums[i - 1]) continue;

            int left = i + 1, right = nums.length - 1;
            int target = -nums[i];

            while (left < right) {
                int sum = nums[left] + nums[right];

                if (sum == target) {
                    result.add(Arrays.asList(nums[i], nums[left], nums[right]));

                    // Skip duplicates for second and third elements
                    while (left < right && nums[left] == nums[left + 1]) left++;
                    while (left < right && nums[right] == nums[right - 1]) right--;

                    left++;
                    right--;
                } else if (sum < target) {
                    left++;
                } else {
                    right--;
                }
            }
        }

        return result;
    }

    // ============================================================
    //  PATTERN 2: SAME DIRECTION  (→  →)
    // ============================================================

    // ==================== REMOVE DUPLICATES ====================

    /**
     * Remove duplicates from a sorted array IN-PLACE.
     * Returns the number of unique elements (k). The first k elements
     * of the array contain the unique values.
     *
     * <p>The "slow" pointer marks the write position; the "fast" pointer scans.
     *
     * <p>Applicable: LC 26
     *
     * @param nums sorted array (ascending)
     * @return k — number of unique elements
     *
     * Time:  O(n)
     * Space: O(1)
     */
    public static int removeDuplicates(int[] nums) {
        if (nums.length == 0) return 0;

        int slow = 0; // points to the last unique element written

        for (int fast = 1; fast < nums.length; fast++) {
            if (nums[fast] != nums[slow]) {
                slow++;
                nums[slow] = nums[fast]; // write the new unique element
            }
            // If nums[fast] == nums[slow], just skip (fast moves on)
        }

        return slow + 1; // length = last index + 1
    }

    // ==================== MOVE ZEROES ====================

    /**
     * Move all zeroes to the end while maintaining the relative order
     * of non-zero elements. Done IN-PLACE.
     *
     * <p>Applicable: LC 283
     *
     * @param nums array to modify in-place
     *
     * Time:  O(n)
     * Space: O(1)
     */
    public static void moveZeroes(int[] nums) {
        int slow = 0; // next position to place a non-zero element

        // Pass 1: Move all non-zero elements to the front
        for (int fast = 0; fast < nums.length; fast++) {
            if (nums[fast] != 0) {
                // TIP: Swap instead of overwrite to minimize writes.
                // If slow == fast, the swap is a no-op (still correct).
                int temp = nums[slow];
                nums[slow] = nums[fast];
                nums[fast] = temp;
                slow++;
            }
        }
        // After the loop, all positions from slow onward are already zero
        // because we swapped zeroes to the right as we moved non-zeroes left.
    }

    // ============================================================
    //  PATTERN 3: FAST-SLOW POINTER (FLOYD'S)
    // ============================================================

    // TIP: For linked list cycle detection using Floyd's algorithm,
    // see LinkedListPatterns.java — it requires a ListNode class.

    // ==================== HAPPY NUMBER ====================

    /**
     * Determine if a number is "happy". A happy number is defined by the
     * process of replacing the number by the sum of the squares of its digits,
     * and repeating until the number equals 1 (happy) or loops endlessly
     * in a cycle (not happy).
     *
     * <p>This uses Floyd's cycle detection without a HashSet — O(1) space!
     *
     * <p>Applicable: LC 202
     *
     * @param n positive integer to check
     * @return true if n is a happy number
     *
     * Time:  O(log n) — the number of digits decreases or enters a small cycle
     * Space: O(1)
     */
    public static boolean isHappy(int n) {
        int slow = n;
        int fast = getNext(n);

        // Floyd's: if there's a cycle, fast will meet slow.
        // If n is happy, fast will reach 1 first.
        while (fast != 1 && slow != fast) {
            slow = getNext(slow);          // move 1 step
            fast = getNext(getNext(fast));  // move 2 steps
        }

        return fast == 1;
    }

    /**
     * Compute the sum of squares of digits of n.
     *
     * @param n input number
     * @return sum of squares of its digits
     *
     * Time:  O(log n) — number of digits
     * Space: O(1)
     */
    private static int getNext(int n) {
        int sum = 0;
        while (n > 0) {
            int digit = n % 10;
            sum += digit * digit;
            n /= 10;
        }
        return sum;
    }

    // ============================================================
    //  PATTERN 4: MERGE PATTERN  (→  →) on two sequences
    // ============================================================

    // ==================== MERGE SORTED ARRAY ====================

    /**
     * Merge two sorted arrays into nums1. nums1 has enough space at the end
     * to hold all elements (length = m + n, last n slots are 0).
     *
     * <p>Key insight: merge from the END (right to left) to avoid overwriting
     * elements in nums1 that haven't been processed yet.
     *
     * <p>Applicable: LC 88
     *
     * @param nums1 first sorted array (length m + n, with trailing zeros)
     * @param m     number of real elements in nums1
     * @param nums2 second sorted array
     * @param n     number of elements in nums2
     *
     * Time:  O(m + n)
     * Space: O(1)
     */
    public static void mergeSortedArrays(int[] nums1, int m, int[] nums2, int n) {
        int p1 = m - 1;       // pointer for nums1's real elements
        int p2 = n - 1;       // pointer for nums2
        int write = m + n - 1; // write position (end of nums1)

        // TIP: We only need to check p2 >= 0. If p2 < 0 and p1 >= 0,
        // remaining nums1 elements are already in the correct position.
        while (p1 >= 0 && p2 >= 0) {
            if (nums1[p1] > nums2[p2]) {
                nums1[write] = nums1[p1];
                p1--;
            } else {
                nums1[write] = nums2[p2];
                p2--;
            }
            write--;
        }

        // Copy remaining elements from nums2 (if any)
        while (p2 >= 0) {
            nums1[write] = nums2[p2];
            p2--;
            write--;
        }
        // No need to copy remaining nums1 elements — they're already in place
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all two-pointer templates with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== Two Pointers Templates ==========\n");

        // --- Two Sum II (LC 167) ---
        int[] sorted = {2, 7, 11, 15};
        System.out.println("Two Sum II (sorted):");
        System.out.println("  Array: " + Arrays.toString(sorted) + ", target = 9");
        System.out.println("  Indices (1-based): " + Arrays.toString(twoSumSorted(sorted, 9)));
        // [1, 2]
        System.out.println();

        // --- Container With Most Water (LC 11) ---
        int[] heights = {1, 8, 6, 2, 5, 4, 8, 3, 7};
        System.out.println("Container With Most Water:");
        System.out.println("  Heights: " + Arrays.toString(heights));
        System.out.println("  Max area: " + maxArea(heights)); // 49
        System.out.println();

        // --- Valid Palindrome (LC 125) ---
        String pal = "A man, a plan, a canal: Panama";
        System.out.println("Valid Palindrome:");
        System.out.println("  \"" + pal + "\" → " + isPalindrome(pal)); // true
        System.out.println();

        // --- 3Sum (LC 15) ---
        int[] arr3 = {-1, 0, 1, 2, -1, -4};
        System.out.println("3Sum:");
        System.out.println("  Array: " + Arrays.toString(arr3));
        System.out.println("  Triplets: " + threeSum(arr3));
        // [[-1,-1,2], [-1,0,1]]
        System.out.println();

        // --- Remove Duplicates (LC 26) ---
        int[] dups = {0, 0, 1, 1, 1, 2, 2, 3, 3, 4};
        int k = removeDuplicates(dups);
        System.out.println("Remove Duplicates:");
        System.out.println("  Unique count: " + k); // 5
        System.out.print("  Array (first k): ");
        for (int i = 0; i < k; i++) System.out.print(dups[i] + " ");
        // 0 1 2 3 4
        System.out.println("\n");

        // --- Move Zeroes (LC 283) ---
        int[] zeroes = {0, 1, 0, 3, 12};
        moveZeroes(zeroes);
        System.out.println("Move Zeroes:");
        System.out.println("  Result: " + Arrays.toString(zeroes)); // [1, 3, 12, 0, 0]
        System.out.println();

        // --- Happy Number (LC 202) ---
        System.out.println("Happy Number:");
        System.out.println("  19 → " + isHappy(19)); // true
        System.out.println("   2 → " + isHappy(2));  // false
        System.out.println();

        // --- Merge Sorted Array (LC 88) ---
        int[] nums1 = {1, 2, 3, 0, 0, 0};
        int[] nums2 = {2, 5, 6};
        mergeSortedArrays(nums1, 3, nums2, 3);
        System.out.println("Merge Sorted Array:");
        System.out.println("  Result: " + Arrays.toString(nums1)); // [1,2,2,3,5,6]
        System.out.println();

        // ==================== QUICK REFERENCE ====================
        // TIP: Two-pointer pattern selection guide:
        //   • Need pair in sorted array?          → Opposite direction
        //   • Need to remove/partition in-place?  → Same direction (slow/fast)
        //   • Need cycle detection?               → Floyd's fast-slow
        //   • Need to combine two sorted inputs?  → Merge pattern
        //   • String matching / comparison?        → Usually opposite or same direction
    }
}
