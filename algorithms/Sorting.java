/*
 * ============================================================================
 * SORTING TEMPLATES — Beyond Arrays.sort() — Interview Reference
 * ============================================================================
 *
 * Java's built-in sorting:
 *   • Arrays.sort(int[])      → Dual-Pivot Quicksort, O(n log n) avg, O(n²) worst
 *   • Arrays.sort(Object[])   → TimSort (merge sort variant), O(n log n) guaranteed
 *   • Collections.sort(List)  → TimSort
 *
 * TIP: Why the difference?
 *   - Primitives: Quicksort is faster in practice (cache-friendly, less overhead).
 *     Stability doesn't matter for primitives (no identity, only value).
 *   - Objects: TimSort is STABLE (preserves order of equal elements), which matters
 *     for objects. It also guarantees O(n log n) worst case.
 *
 * TIP: When to implement your own sort in interviews:
 *   - Quick Select: when you need Kth largest/smallest in O(n) average
 *   - Merge Sort (linked list): can't random-access, need O(1) extra space sort
 *   - Dutch National Flag: 3-way partition / sort 3 values in one pass
 *   - Counting Sort: small known range of values, need O(n) time
 *   - Custom comparators: sorting by complex criteria (e.g., largest number)
 *
 * Applicable LeetCode Problems:
 *   LC 215  — Kth Largest Element in an Array (Quick Select)
 *   LC 148  — Sort List (Merge Sort for Linked List)
 *   LC 75   — Sort Colors (Dutch National Flag)
 *   LC 274  — H-Index (Counting Sort)
 *   LC 179  — Largest Number (Custom Comparator)
 */

// ==================== IMPORTS ====================
import java.util.*;

/**
 * Essential sorting templates for coding interviews — algorithms that
 * Arrays.sort() doesn't cover.
 *
 * <p>Complexity summary:
 * <ul>
 *   <li>Quick Select       — O(n) avg, O(n²) worst | Space O(1)</li>
 *   <li>Merge Sort (list)  — O(n log n)             | Space O(log n) stack</li>
 *   <li>Dutch National Flag — O(n)                  | Space O(1)</li>
 *   <li>Counting Sort      — O(n + k)               | Space O(k)</li>
 * </ul>
 */
public class Sorting {

    // ============================================================
    //  QUICK SELECT — Kth LARGEST / SMALLEST
    // ============================================================

    /**
     * Find the Kth largest element in an unsorted array.
     *
     * <p>Quick Select is a partial sorting algorithm based on the partition
     * step of Quicksort. Instead of recursing into BOTH halves, we only
     * recurse into the half that contains the Kth element.
     *
     * <p>We convert "Kth largest" to an index: the Kth largest element
     * is at index (n - k) in sorted order.
     *
     * <p>Applicable: LC 215
     *
     * @param nums array of integers
     * @param k    1-indexed — the Kth largest (1 = largest, n = smallest)
     * @return the Kth largest element
     *
     * Time:  O(n) average, O(n²) worst case (mitigated by random pivot)
     * Space: O(1) — in-place partitioning
     */
    public static int findKthLargest(int[] nums, int k) {
        int targetIdx = nums.length - k; // convert to 0-indexed position in sorted order
        return quickSelect(nums, 0, nums.length - 1, targetIdx);
    }

    /**
     * Quick Select: recursively partition until the pivot lands at the target index.
     *
     * @param nums array to search
     * @param lo   left bound (inclusive)
     * @param hi   right bound (inclusive)
     * @param targetIdx desired 0-indexed position
     * @return element at targetIdx in sorted order
     *
     * Time:  O(n) average
     * Space: O(1) iterative (tail-call optimized via loop would be O(1) stack)
     */
    private static int quickSelect(int[] nums, int lo, int hi, int targetIdx) {
        while (lo < hi) {
            int pivotIdx = partition(nums, lo, hi);

            if (pivotIdx == targetIdx) {
                return nums[pivotIdx];
            } else if (pivotIdx < targetIdx) {
                lo = pivotIdx + 1;   // target is in the right portion
            } else {
                hi = pivotIdx - 1;   // target is in the left portion
            }
        }
        return nums[lo]; // lo == hi == targetIdx
    }

    /**
     * Lomuto partition scheme with random pivot.
     *
     * <p>Picks a random pivot, swaps it to the end, then partitions so that
     * all elements <= pivot are on the left, all > pivot are on the right.
     *
     * @param nums array to partition
     * @param lo   left bound (inclusive)
     * @param hi   right bound (inclusive)
     * @return final index of the pivot element
     *
     * Time:  O(hi - lo)
     * Space: O(1)
     */
    private static int partition(int[] nums, int lo, int hi) {
        // TIP: Random pivot avoids O(n²) on sorted/nearly-sorted input.
        int randomIdx = lo + new Random().nextInt(hi - lo + 1);
        swap(nums, randomIdx, hi); // move pivot to end

        int pivot = nums[hi];
        int storeIdx = lo; // boundary: everything before storeIdx is <= pivot

        for (int i = lo; i < hi; i++) {
            if (nums[i] <= pivot) {
                swap(nums, storeIdx, i);
                storeIdx++;
            }
        }

        swap(nums, storeIdx, hi); // place pivot in its final sorted position
        return storeIdx;
    }

    /** Swap two elements in an array. */
    private static void swap(int[] nums, int i, int j) {
        int temp = nums[i];
        nums[i] = nums[j];
        nums[j] = temp;
    }

    // ============================================================
    //  MERGE SORT FOR LINKED LIST
    // ============================================================

    /**
     * Simple singly-linked list node for the merge sort template.
     */
    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }

        ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            ListNode curr = this;
            while (curr != null) {
                sb.append(curr.val);
                if (curr.next != null) sb.append(" -> ");
                curr = curr.next;
            }
            return sb.toString();
        }
    }

    /**
     * Sort a linked list in O(n log n) time using merge sort.
     *
     * <p>Why merge sort for linked lists?
     * <ul>
     *   <li>No random access needed — merge sort only needs sequential access.</li>
     *   <li>O(1) extra space (excluding recursion stack) — we re-link existing nodes.</li>
     *   <li>Quicksort on linked lists is possible but slower due to poor cache behavior
     *       and lack of random-access for pivot selection.</li>
     * </ul>
     *
     * <p>Applicable: LC 148
     *
     * @param head head of the linked list
     * @return head of the sorted linked list
     *
     * Time:  O(n log n)
     * Space: O(log n) — recursion stack depth
     */
    public static ListNode sortList(ListNode head) {
        // Base case: empty list or single node is already sorted
        if (head == null || head.next == null) return head;

        // Step 1: Find the middle using slow-fast pointers
        ListNode mid = getMiddle(head);
        ListNode rightHalf = mid.next;
        mid.next = null; // split the list into two halves

        // Step 2: Recursively sort each half
        ListNode left = sortList(head);
        ListNode right = sortList(rightHalf);

        // Step 3: Merge the two sorted halves
        return mergeTwoLists(left, right);
    }

    /**
     * Find the middle node of a linked list (left-middle for even length).
     *
     * <p>TIP: For splitting, we want the node BEFORE the true middle so we
     * can cut the list. When the list has even length, this returns the
     * first of the two middle nodes.
     *
     * @param head head of the list
     * @return middle node (or left-middle if even length)
     *
     * Time:  O(n)
     * Space: O(1)
     */
    private static ListNode getMiddle(ListNode head) {
        ListNode slow = head, fast = head.next; // fast starts at head.next!

        // When fast reaches the end, slow is at the middle
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        return slow;
    }

    /**
     * Merge two sorted linked lists into one sorted list.
     *
     * @param l1 head of first sorted list
     * @param l2 head of second sorted list
     * @return head of the merged sorted list
     *
     * Time:  O(n + m)
     * Space: O(1)
     */
    private static ListNode mergeTwoLists(ListNode l1, ListNode l2) {
        ListNode dummy = new ListNode(0); // dummy head simplifies edge cases
        ListNode curr = dummy;

        while (l1 != null && l2 != null) {
            if (l1.val <= l2.val) {
                curr.next = l1;
                l1 = l1.next;
            } else {
                curr.next = l2;
                l2 = l2.next;
            }
            curr = curr.next;
        }

        // Attach the remaining nodes (one of l1 or l2 is null)
        curr.next = (l1 != null) ? l1 : l2;

        return dummy.next;
    }

    // ============================================================
    //  DUTCH NATIONAL FLAG / 3-WAY PARTITION
    // ============================================================

    /**
     * Sort an array containing only 0s, 1s, and 2s IN-PLACE in a single pass.
     *
     * <p>The Dutch National Flag algorithm uses three pointers:
     * <ul>
     *   <li>{@code lo} — boundary: everything before lo is 0</li>
     *   <li>{@code hi} — boundary: everything after hi is 2</li>
     *   <li>{@code mid} — current scanner</li>
     * </ul>
     *
     * <p>Invariant at all times:
     * <pre>
     *   [0, lo)  → all 0s
     *   [lo, mid) → all 1s
     *   [mid, hi] → unprocessed
     *   (hi, end] → all 2s
     * </pre>
     *
     * <p>Applicable: LC 75
     *
     * @param nums array of 0s, 1s, and 2s
     *
     * Time:  O(n) — single pass
     * Space: O(1)
     */
    public static void sortColors(int[] nums) {
        int lo = 0, mid = 0, hi = nums.length - 1;

        while (mid <= hi) {
            if (nums[mid] == 0) {
                // Swap to the "0" region and advance both lo and mid
                swap(nums, lo, mid);
                lo++;
                mid++;
            } else if (nums[mid] == 1) {
                // 1 is in the right place, just advance mid
                mid++;
            } else { // nums[mid] == 2
                // Swap to the "2" region and shrink hi
                // TIP: Do NOT advance mid — the swapped element hasn't been inspected yet
                swap(nums, mid, hi);
                hi--;
            }
        }
    }

    // ============================================================
    //  COUNTING SORT
    // ============================================================

    /**
     * Counting sort — O(n + k) sort for integers in a known range [0, maxVal].
     *
     * <p>Best when the range of values (k) is small relative to n.
     * NOT a comparison sort — it counts occurrences.
     *
     * <p>This version sorts the array in-place by expanding counts back into
     * the array.
     *
     * <p>Applicable: LC 274 (H-Index can use counting sort), LC 75 (alternative)
     *
     * @param nums   array of non-negative integers
     * @param maxVal maximum value in the array (defines count array size)
     *
     * Time:  O(n + k) where k = maxVal
     * Space: O(k)
     */
    public static void countingSort(int[] nums, int maxVal) {
        int[] count = new int[maxVal + 1];

        // Count occurrences
        for (int num : nums) {
            count[num]++;
        }

        // Write back sorted values
        int idx = 0;
        for (int val = 0; val <= maxVal; val++) {
            while (count[val] > 0) {
                nums[idx++] = val;
                count[val]--;
            }
        }
    }

    /**
     * H-Index calculation using counting Sort.
     *
     * <p>The H-Index is the maximum value h such that the researcher has at
     * least h papers with at least h citations each.
     *
     * <p>Key insight: any citation count > n can be capped at n (since h <= n).
     * This allows a counting sort with bucket size n+1.
     *
     * <p>Applicable: LC 274
     *
     * @param citations array of citation counts
     * @return the h-index
     *
     * Time:  O(n)
     * Space: O(n)
     */
    public static int hIndex(int[] citations) {
        int n = citations.length;
        int[] buckets = new int[n + 1]; // bucket[i] = # of papers with exactly i citations

        // Cap citations at n (any value > n is treated as n)
        for (int c : citations) {
            buckets[Math.min(c, n)]++;
        }

        // Walk from right to left, accumulating the count of papers with >= h citations
        int papers = 0;
        for (int h = n; h >= 0; h--) {
            papers += buckets[h];
            if (papers >= h) {
                return h; // found the largest h where papers >= h
            }
        }

        return 0;
    }

    // ============================================================
    //  CUSTOM COMPARATOR EXAMPLES
    // ============================================================

    /**
     * Sort intervals by start time (ascending), breaking ties by end time.
     *
     * <p>This is the most common sorting pattern for interval problems
     * (LC 56 Merge Intervals, LC 252/253 Meeting Rooms).
     *
     * @param intervals array of [start, end] pairs
     *
     * Time:  O(n log n)
     * Space: O(log n) for sorting
     */
    public static void sortIntervals(int[][] intervals) {
        // TIP: For 2D arrays, use comparator on the first element.
        // Integer.compare avoids overflow issues that (a - b) can cause.
        Arrays.sort(intervals, (a, b) -> {
            if (a[0] != b[0]) return Integer.compare(a[0], b[0]); // sort by start
            return Integer.compare(a[1], b[1]);                     // then by end
        });
    }

    /**
     * Given a list of non-negative integers, arrange them to form the largest number.
     *
     * <p>Key insight: compare two numbers a and b by checking which concatenation
     * is larger: "ab" vs "ba". For example, 9 vs 34: "934" > "349" → 9 comes first.
     *
     * <p>Applicable: LC 179
     *
     * @param nums array of non-negative integers
     * @return the largest number formed as a string
     *
     * Time:  O(n log n · k) where k = avg number of digits per number
     * Space: O(n) for the string array
     */
    public static String largestNumber(int[] nums) {
        // Convert to strings for concatenation-based comparison
        String[] strs = new String[nums.length];
        for (int i = 0; i < nums.length; i++) {
            strs[i] = String.valueOf(nums[i]);
        }

        // TIP: The comparator (b + a).compareTo(a + b) gives DESCENDING order
        // by concatenation — the arrangement that produces the larger number.
        Arrays.sort(strs, (a, b) -> (b + a).compareTo(a + b));

        // Edge case: if the largest number is "0", the result is "0" (not "000")
        if (strs[0].equals("0")) return "0";

        StringBuilder sb = new StringBuilder();
        for (String s : strs) {
            sb.append(s);
        }

        return sb.toString();
    }

    /**
     * Demonstrates common comparator patterns used in interviews.
     *
     * <p>Pattern summary:
     * <pre>
     * // Sort ascending by natural order
     * Arrays.sort(arr);
     *
     * // Sort descending (Integer array only — not int[])
     * Arrays.sort(arr, Collections.reverseOrder());
     *
     * // Sort 2D array by first element ascending
     * Arrays.sort(arr, (a, b) -> Integer.compare(a[0], b[0]));
     *
     * // Sort by first element asc, then by second element desc
     * Arrays.sort(arr, (a, b) -> a[0] != b[0]
     *     ? Integer.compare(a[0], b[0])
     *     : Integer.compare(b[1], a[1]));
     *
     * // Sort strings by length, then alphabetically
     * Arrays.sort(strs, Comparator.comparingInt(String::length)
     *                              .thenComparing(Comparator.naturalOrder()));
     *
     * // Sort by absolute value
     * Arrays.sort(arr, (a, b) -> Integer.compare(Math.abs(a), Math.abs(b)));
     *
     * // Sort with custom key extraction (e.g., frequency map)
     * Map&lt;Integer, Integer&gt; freq = ...;
     * Arrays.sort(arr, (a, b) -> Integer.compare(freq.get(a), freq.get(b)));
     * </pre>
     *
     * <p>TIP: Always use Integer.compare(a, b) instead of (a - b) to avoid
     * integer overflow. For example, Integer.MIN_VALUE - 1 overflows!
     */
    public static void comparatorPatterns() {
        // This method is for documentation only — see the Javadoc above.
        // Each pattern can be copied directly into interview code.
    }

    // ============================================================
    //  SORTING SELECTION GUIDE
    // ============================================================

    /*
     * ┌─────────────────────────────────────────────────────────────────────┐
     * │  WHEN TO USE WHICH SORT                                           │
     * ├──────────────────────┬──────────────────────────────────────────────┤
     * │  Situation           │  Recommended Sort                          │
     * ├──────────────────────┼──────────────────────────────────────────────┤
     * │  General-purpose     │  Arrays.sort() — don't reinvent the wheel  │
     * │  Kth element         │  Quick Select — O(n) avg, in-place         │
     * │  Sort linked list    │  Merge Sort — no random access needed      │
     * │  Only 2-3 values     │  Dutch National Flag — one pass O(n)       │
     * │  Small value range   │  Counting Sort — O(n + k), not comparison  │
     * │  Stability needed    │  Merge Sort or TimSort (Arrays.sort obj)   │
     * │  Nearly sorted       │  Insertion Sort — O(n) best case           │
     * │  Custom ordering     │  Any sort with a Comparator lambda         │
     * │  External / large    │  Merge Sort — sequential access, stable    │
     * └──────────────────────┴──────────────────────────────────────────────┘
     *
     * TIP: In interviews, you'll almost never implement a standard sort from
     * scratch (use Arrays.sort). But you WILL need:
     *   1. Quick Select for Kth element problems
     *   2. Merge Sort for linked list sorting
     *   3. Dutch National Flag for 3-way partition
     *   4. Counting Sort for constrained-range problems
     *   5. Custom Comparators for complex ordering
     */

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all sorting templates with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== Sorting Templates ==========\n");

        // --- Quick Select / Kth Largest (LC 215) ---
        int[] arr1 = {3, 2, 1, 5, 6, 4};
        System.out.println("Quick Select — Kth Largest:");
        System.out.println("  Array: " + Arrays.toString(arr1));
        System.out.println("  2nd largest: " + findKthLargest(arr1.clone(), 2)); // 5
        System.out.println("  1st largest: " + findKthLargest(arr1.clone(), 1)); // 6
        System.out.println();

        // --- Merge Sort for Linked List (LC 148) ---
        ListNode head = new ListNode(4,
                new ListNode(2, new ListNode(1, new ListNode(3))));
        System.out.println("Merge Sort Linked List:");
        System.out.println("  Before: " + head);
        head = sortList(head);
        System.out.println("  After:  " + head); // 1 -> 2 -> 3 -> 4
        System.out.println();

        // --- Dutch National Flag / Sort Colors (LC 75) ---
        int[] colors = {2, 0, 2, 1, 1, 0};
        System.out.println("Dutch National Flag (Sort Colors):");
        System.out.println("  Before: " + Arrays.toString(colors));
        sortColors(colors);
        System.out.println("  After:  " + Arrays.toString(colors)); // [0,0,1,1,2,2]
        System.out.println();

        // --- Counting Sort ---
        int[] arr2 = {4, 2, 2, 8, 3, 3, 1};
        System.out.println("Counting Sort:");
        System.out.println("  Before: " + Arrays.toString(arr2));
        countingSort(arr2, 8);
        System.out.println("  After:  " + Arrays.toString(arr2)); // [1,2,2,3,3,4,8]
        System.out.println();

        // --- H-Index (LC 274) ---
        int[] citations = {3, 0, 6, 1, 5};
        System.out.println("H-Index:");
        System.out.println("  Citations: " + Arrays.toString(citations));
        System.out.println("  H-Index: " + hIndex(citations)); // 3
        System.out.println();

        // --- Largest Number (LC 179) ---
        int[] arr3 = {3, 30, 34, 5, 9};
        System.out.println("Largest Number:");
        System.out.println("  Input: " + Arrays.toString(arr3));
        System.out.println("  Result: " + largestNumber(arr3)); // "9534330"
        System.out.println();

        // --- Interval Sorting ---
        int[][] intervals = {{3, 5}, {1, 4}, {1, 2}, {2, 6}};
        System.out.println("Sort Intervals:");
        System.out.print("  Before: ");
        for (int[] iv : intervals) System.out.print(Arrays.toString(iv) + " ");
        System.out.println();
        sortIntervals(intervals);
        System.out.print("  After:  ");
        for (int[] iv : intervals) System.out.print(Arrays.toString(iv) + " ");
        // [1,2] [1,4] [2,6] [3,5]
        System.out.println("\n");

        // ==================== COMPARATOR CHEAT SHEET ====================
        // TIP: Common comparator one-liners for quick interview use:
        //
        //   Ascending:    (a, b) -> Integer.compare(a, b)
        //   Descending:   (a, b) -> Integer.compare(b, a)
        //   By key:       (a, b) -> Integer.compare(map.get(a), map.get(b))
        //   By string:    (a, b) -> (b + a).compareTo(a + b)  // largest number
        //   By abs value: (a, b) -> Integer.compare(Math.abs(a), Math.abs(b))
        //   Multi-field:  Comparator.comparingInt(a -> a[0]).thenComparingInt(a -> a[1])
        //
        // NEVER use (a - b) for comparison — it can overflow!
    }
}
