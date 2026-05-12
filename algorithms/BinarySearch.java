/*
 * ============================================================================
 * BINARY SEARCH TEMPLATES — Comprehensive Interview Reference
 * ============================================================================
 *
 * Binary search halves the search space each iteration, achieving O(log n)
 * on sorted (or partially sorted) data. Mastering the THREE boundary styles
 * is the key to solving every binary-search problem correctly on the first try.
 *
 * ┌────────────────────────────────────────────────────────────────────────────┐
 * │  WHEN TO USE EACH LOOP CONDITION                                         │
 * │                                                                          │
 * │  1. left <= right   (classic)                                            │
 * │     • Search space: [left, right] — both inclusive.                      │
 * │     • Terminates when left > right (search space is empty).              │
 * │     • Best for: exact-match search. Every element is a candidate and     │
 * │       we can return mid immediately when found.                          │
 * │     • After the loop, left == right + 1. `left` is the first index      │
 * │       where target could be inserted (lower-bound position).             │
 * │                                                                          │
 * │  2. left < right    (shrinking window)                                   │
 * │     • Search space: [left, right] but loop exits with left == right.     │
 * │     • We never exclude the answer from [left, right]; the window         │
 * │       collapses onto it.                                                 │
 * │     • Best for: finding a boundary (lower/upper bound), minimum in       │
 * │       rotated array, peak element. The answer is at left (== right)      │
 * │       when the loop ends.                                                │
 * │     • IMPORTANT: when moving left, use left = mid + 1;                   │
 * │       when moving right, use right = mid (NOT mid - 1) to avoid          │
 * │       skipping the answer.                                               │
 * │     • mid = left + (right - left) / 2 rounds DOWN, so the loop always   │
 * │       terminates when left + 1 == right (mid == left, left moves up).    │
 * │       If you need right = mid - 1 instead, use mid = left + (right -    │
 * │       left + 1) / 2 (round UP) to avoid infinite loops.                 │
 * │                                                                          │
 * │  3. left + 1 < right  (keep 2-element gap)                               │
 * │     • Search space: (left, right) — exclusive on both ends.             │
 * │     • Loop exits with left + 1 == right. Answer is at left, right,      │
 * │       or doesn't exist — you check both afterward.                      │
 * │     • Best for: problems where comparing adjacent elements matters, or  │
 * │       when you want to 100% avoid boundary bugs by post-processing.     │
 * │     • Slightly more code but very safe.                                  │
 * └────────────────────────────────────────────────────────────────────────────┘
 *
 * Applicable LeetCode Problems:
 *   LC 704  — Binary Search (standard)
 *   LC 34   — Find First and Last Position of Element in Sorted Array
 *   LC 33   — Search in Rotated Sorted Array
 *   LC 81   — Search in Rotated Sorted Array II (with duplicates)
 *   LC 153  — Find Minimum in Rotated Sorted Array
 *   LC 875  — Koko Eating Bananas (search on answer space)
 *   LC 162  — Find Peak Element
 */

// ==================== IMPORTS ====================
import java.util.Arrays;

/**
 * Reusable binary search templates for coding interviews.
 *
 * <p>Complexity summary (n = array length, m = answer range for search-on-answer):
 * <ul>
 *   <li>Standard / Lower / Upper bound — Time O(log n), Space O(1)</li>
 *   <li>Rotated array search          — Time O(log n), Space O(1)</li>
 *   <li>Search on answer space        — Time O(n · log m), Space O(1)</li>
 *   <li>Peak element                  — Time O(log n), Space O(1)</li>
 * </ul>
 */
public class BinarySearch {

    // ==================== STANDARD BINARY SEARCH ====================

    /**
     * Standard binary search — find exact target in a sorted array.
     *
     * <p>Uses {@code left <= right} because every index in [left, right] is a
     * candidate; we return immediately when we find the target.
     *
     * <p>Applicable: LC 704
     *
     * @param nums   sorted array (ascending)
     * @param target value to find
     * @return index of target, or -1 if not found
     *
     * Time:  O(log n)
     * Space: O(1)
     */
    public static int binarySearch(int[] nums, int target) {
        int left = 0, right = nums.length - 1;

        // TIP: Use left <= right when you want to inspect every element.
        // The loop ends when left > right, meaning the search space is empty.
        while (left <= right) {
            // Prevent integer overflow compared to (left + right) / 2
            int mid = left + (right - left) / 2;

            if (nums[mid] == target) {
                return mid;               // found — return immediately
            } else if (nums[mid] < target) {
                left = mid + 1;           // target is in the right half
            } else {
                right = mid - 1;          // target is in the left half
            }
        }
        // TIP: At this point, `left` is the insertion position (bisect_left).
        return -1;
    }

    // ==================== LOWER BOUND (bisect_left) ====================

    /**
     * Lower bound — returns the index of the FIRST element >= target.
     * Equivalent to Python's bisect_left or C++'s lower_bound.
     *
     * <p>If target exists, this gives the index of its first occurrence.
     * If target doesn't exist, this gives the insertion point.
     *
     * <p>Uses {@code left < right} (shrinking-window style).
     *
     * <p>Applicable: LC 34 (first position), LC 35 (search insert position)
     *
     * @param nums   sorted array (ascending)
     * @param target value to find
     * @return index of first element >= target, or nums.length if all are smaller
     *
     * Time:  O(log n)
     * Space: O(1)
     */
    public static int lowerBound(int[] nums, int target) {
        int left = 0, right = nums.length; // right is PAST the last index

        while (left < right) {
            int mid = left + (right - left) / 2;

            if (nums[mid] < target) {
                left = mid + 1;   // mid is too small — exclude it
            } else {
                right = mid;      // mid could be the answer — keep it
            }
            // Invariant: answer is always in [left, right]
        }

        // left == right == index of the first element >= target
        return left;
    }

    // ==================== UPPER BOUND (bisect_right) ====================

    /**
     * Upper bound — returns the index of the FIRST element > target.
     * Equivalent to Python's bisect_right or C++'s upper_bound.
     *
     * <p>If target exists, (upperBound - 1) gives the index of its last occurrence.
     *
     * <p>Applicable: LC 34 (last position = upperBound(target) - 1)
     *
     * @param nums   sorted array (ascending)
     * @param target value to find
     * @return index of first element > target, or nums.length if none is larger
     *
     * Time:  O(log n)
     * Space: O(1)
     */
    public static int upperBound(int[] nums, int target) {
        int left = 0, right = nums.length;

        while (left < right) {
            int mid = left + (right - left) / 2;

            if (nums[mid] <= target) {
                left = mid + 1;   // mid is <= target — not the answer
            } else {
                right = mid;      // mid is > target — could be the answer
            }
        }

        return left;
    }

    /**
     * Find first and last position of target in a sorted array.
     * Returns [-1, -1] if target is not found.
     *
     * <p>Combines lowerBound and upperBound.
     *
     * <p>Applicable: LC 34
     *
     * @param nums   sorted array (ascending)
     * @param target value to find
     * @return int[2] — {first index, last index} or {-1, -1}
     *
     * Time:  O(log n)
     * Space: O(1)
     */
    public static int[] searchRange(int[] nums, int target) {
        int first = lowerBound(nums, target);

        // target doesn't exist if first is out of bounds or element at first != target
        if (first == nums.length || nums[first] != target) {
            return new int[]{-1, -1};
        }

        int last = upperBound(nums, target) - 1;
        return new int[]{first, last};
    }

    // ==================== ROTATED SORTED ARRAY (NO DUPLICATES) ====================

    /**
     * Search in a rotated sorted array (no duplicate values).
     *
     * <p>Key insight: at least one half (left or right of mid) is always sorted.
     * Determine which half is sorted, then check if target lies in that sorted half.
     *
     * <p>Applicable: LC 33
     *
     * @param nums   rotated sorted array with unique elements
     * @param target value to find
     * @return index of target, or -1 if not found
     *
     * Time:  O(log n)
     * Space: O(1)
     */
    public static int searchRotated(int[] nums, int target) {
        int left = 0, right = nums.length - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            if (nums[mid] == target) return mid;

            // Determine which half is sorted
            if (nums[left] <= nums[mid]) {
                // Left half [left..mid] is sorted
                if (nums[left] <= target && target < nums[mid]) {
                    right = mid - 1;   // target is in the sorted left half
                } else {
                    left = mid + 1;    // target is in the right half
                }
            } else {
                // Right half [mid..right] is sorted
                if (nums[mid] < target && target <= nums[right]) {
                    left = mid + 1;    // target is in the sorted right half
                } else {
                    right = mid - 1;   // target is in the left half
                }
            }
        }

        return -1;
    }

    // ==================== ROTATED SORTED ARRAY (WITH DUPLICATES) ====================

    /**
     * Search in a rotated sorted array that MAY contain duplicates.
     *
     * <p>The only difference from the no-duplicates version: when
     * nums[left] == nums[mid] == nums[right], we cannot determine which half
     * is sorted. In that case, shrink both ends by one.
     *
     * <p>Applicable: LC 81
     *
     * @param nums   rotated sorted array (may have duplicates)
     * @param target value to find
     * @return true if target exists, false otherwise
     *
     * Time:  O(log n) average, O(n) worst case (e.g., all identical elements)
     * Space: O(1)
     */
    public static boolean searchRotatedWithDups(int[] nums, int target) {
        int left = 0, right = nums.length - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            if (nums[mid] == target) return true;

            // TIP: This is the ONLY extra case compared to LC 33.
            // When all three are equal, we can't determine the sorted side.
            if (nums[left] == nums[mid] && nums[mid] == nums[right]) {
                left++;
                right--;
            } else if (nums[left] <= nums[mid]) {
                // Left half is sorted
                if (nums[left] <= target && target < nums[mid]) {
                    right = mid - 1;
                } else {
                    left = mid + 1;
                }
            } else {
                // Right half is sorted
                if (nums[mid] < target && target <= nums[right]) {
                    left = mid + 1;
                } else {
                    right = mid - 1;
                }
            }
        }

        return false;
    }

    // ==================== FIND MINIMUM IN ROTATED SORTED ARRAY ====================

    /**
     * Find the minimum element in a rotated sorted array (no duplicates).
     *
     * <p>Uses {@code left < right} because we're looking for a boundary, not
     * an exact match. The minimum is at the rotation pivot.
     *
     * <p>Key insight: compare nums[mid] with nums[right].
     * - If nums[mid] > nums[right] → min is in [mid+1, right]
     * - If nums[mid] <= nums[right] → min is in [left, mid]
     *
     * <p>Applicable: LC 153
     *
     * @param nums rotated sorted array with unique elements
     * @return the minimum element
     *
     * Time:  O(log n)
     * Space: O(1)
     */
    public static int findMinInRotated(int[] nums) {
        int left = 0, right = nums.length - 1;

        // TIP: Compare with nums[right], NOT nums[left].
        // Comparing with nums[left] doesn't work for unrotated arrays.
        while (left < right) {
            int mid = left + (right - left) / 2;

            if (nums[mid] > nums[right]) {
                // Mid is in the "larger" rotated portion → min must be right of mid
                left = mid + 1;
            } else {
                // Mid could be the min itself → keep it
                right = mid;
            }
        }

        return nums[left]; // left == right, pointing at the minimum
    }

    // ==================== SEARCH ON ANSWER SPACE ====================

    /**
     * Search on answer space template — Binary search on the RESULT, not the input.
     *
     * <p>Pattern (Koko Eating Bananas / LC 875):
     * <ol>
     *   <li>Define a range [lo, hi] for the possible answer.</li>
     *   <li>For each candidate mid, check if it satisfies the constraint.</li>
     *   <li>Narrow the range based on feasibility.</li>
     * </ol>
     *
     * <p>This is a MINIMIZATION example: find the smallest valid answer.
     * For MAXIMIZATION, flip the condition and search for the largest valid answer.
     *
     * <p>Applicable: LC 875 (Koko Eating Bananas), LC 1011 (Capacity To Ship),
     *   LC 410 (Split Array Largest Sum), LC 1482 (Min Days to Make Bouquets)
     *
     * @param piles array of pile sizes
     * @param h     total hours allowed
     * @return minimum eating speed k such that Koko can finish in h hours
     *
     * Time:  O(n · log(max(piles)))  — n checks per binary search step
     * Space: O(1)
     */
    public static int minEatingSpeed(int[] piles, int h) {
        // Step 1: Define the answer range
        int lo = 1;                               // minimum possible speed
        int hi = Arrays.stream(piles).max().getAsInt(); // maximum possible speed

        // Step 2: Binary search on the answer
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;

            if (canFinish(piles, mid, h)) {
                hi = mid;       // mid works — try to go slower (smaller)
            } else {
                lo = mid + 1;   // mid too slow — must go faster (larger)
            }
        }

        // Step 3: lo == hi == minimum valid speed
        return lo;
    }

    /**
     * Feasibility check: can Koko finish all piles at speed k within h hours?
     *
     * @param piles pile sizes
     * @param k     eating speed (bananas per hour)
     * @param h     hours allowed
     * @return true if Koko can finish
     *
     * Time:  O(n)
     * Space: O(1)
     */
    private static boolean canFinish(int[] piles, int k, int h) {
        long hours = 0;
        for (int pile : piles) {
            // Ceiling division: (pile + k - 1) / k
            hours += (pile + k - 1) / k;
        }
        return hours <= h;
    }

    // ==================== PEAK ELEMENT ====================

    /**
     * Find a peak element — an element strictly greater than its neighbors.
     *
     * <p>Key insight: if nums[mid] < nums[mid + 1], a peak must exist to the right
     * (because the sequence is increasing toward mid+1 and must eventually drop
     * or reach the boundary). Otherwise, a peak exists at mid or to the left.
     *
     * <p>Uses {@code left < right} so the window collapses to the peak.
     *
     * <p>Applicable: LC 162
     *
     * @param nums array where nums[-1] = nums[n] = -∞ (conceptually)
     * @return index of any peak element
     *
     * Time:  O(log n)
     * Space: O(1)
     */
    public static int findPeakElement(int[] nums) {
        int left = 0, right = nums.length - 1;

        while (left < right) {
            int mid = left + (right - left) / 2;

            if (nums[mid] < nums[mid + 1]) {
                // Slope is going UP → peak must be to the right
                left = mid + 1;
            } else {
                // Slope is going DOWN or flat → peak is at mid or to the left
                right = mid;
            }
        }

        return left; // left == right == peak index
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all binary search templates with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== Binary Search Templates ==========\n");

        // --- Standard Binary Search (LC 704) ---
        int[] sorted = {1, 3, 5, 7, 9, 11, 13};
        System.out.println("Standard Binary Search:");
        System.out.println("  Array: " + Arrays.toString(sorted));
        System.out.println("  Search 7:  index = " + binarySearch(sorted, 7));   // 3
        System.out.println("  Search 4:  index = " + binarySearch(sorted, 4));   // -1
        System.out.println();

        // --- Lower Bound / Upper Bound (LC 34) ---
        int[] dups = {1, 2, 2, 2, 3, 4, 5};
        System.out.println("Lower & Upper Bound:");
        System.out.println("  Array: " + Arrays.toString(dups));
        System.out.println("  lowerBound(2) = " + lowerBound(dups, 2));   // 1
        System.out.println("  upperBound(2) = " + upperBound(dups, 2));   // 4
        System.out.println("  searchRange(2) = " + Arrays.toString(searchRange(dups, 2))); // [1,3]
        System.out.println("  searchRange(6) = " + Arrays.toString(searchRange(dups, 6))); // [-1,-1]
        System.out.println();

        // --- Rotated Array Search (LC 33) ---
        int[] rotated = {4, 5, 6, 7, 0, 1, 2};
        System.out.println("Search in Rotated Sorted Array (no dups):");
        System.out.println("  Array: " + Arrays.toString(rotated));
        System.out.println("  Search 0: index = " + searchRotated(rotated, 0));   // 4
        System.out.println("  Search 3: index = " + searchRotated(rotated, 3));   // -1
        System.out.println();

        // --- Rotated Array with Duplicates (LC 81) ---
        int[] rotDup = {2, 5, 6, 0, 0, 1, 2};
        System.out.println("Search in Rotated Sorted Array (with dups):");
        System.out.println("  Array: " + Arrays.toString(rotDup));
        System.out.println("  Search 0: " + searchRotatedWithDups(rotDup, 0));  // true
        System.out.println("  Search 3: " + searchRotatedWithDups(rotDup, 3));  // false
        System.out.println();

        // --- Find Min in Rotated (LC 153) ---
        System.out.println("Find Minimum in Rotated Sorted Array:");
        System.out.println("  Array: " + Arrays.toString(rotated));
        System.out.println("  Min = " + findMinInRotated(rotated));             // 0
        System.out.println();

        // --- Koko Eating Bananas (LC 875) ---
        int[] piles = {3, 6, 7, 11};
        int h = 8;
        System.out.println("Koko Eating Bananas (Search on Answer Space):");
        System.out.println("  Piles: " + Arrays.toString(piles) + ", hours = " + h);
        System.out.println("  Min speed = " + minEatingSpeed(piles, h));        // 4
        System.out.println();

        // --- Peak Element (LC 162) ---
        int[] peaks = {1, 2, 1, 3, 5, 6, 4};
        System.out.println("Find Peak Element:");
        System.out.println("  Array: " + Arrays.toString(peaks));
        System.out.println("  Peak index = " + findPeakElement(peaks));         // 5 (value 6)
        System.out.println();

        // ==================== QUICK REFERENCE ====================
        // TIP: Binary search checklist before submitting:
        //   1. Is the array/space SORTED (or at least monotonic w.r.t. feasibility)?
        //   2. Which loop style? (exact match → <=, boundary → <)
        //   3. Is mid calculation overflow-safe? Use left + (right - left) / 2
        //   4. Is the loop guaranteed to terminate? (search space shrinks every iter)
        //   5. Off-by-one on right init? (length vs length-1, max_val vs max_val+1)
    }
}
