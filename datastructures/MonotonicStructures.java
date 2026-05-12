/*
 * ============================================================================
 * MonotonicStructures.java — Monotonic Stack & Monotonic Deque Templates
 * ============================================================================
 *
 * Overview:
 *   A monotonic stack is a stack that maintains its elements in either
 *   strictly increasing or strictly decreasing order. A monotonic deque
 *   extends this idea to support efficient operations at both ends.
 *
 *   These structures are powerful tools for solving "next greater/smaller
 *   element" problems and sliding window extrema in O(n) time.
 *
 * When to use:
 *   - "Find the next/previous greater/smaller element" → Monotonic Stack
 *   - "Sliding window maximum/minimum"                → Monotonic Deque
 *   - "Largest rectangle" / "Trapping rain water"     → Monotonic Stack
 *   - Any problem where you need to efficiently track extrema as you
 *     scan through an array
 *
 * Key Insight:
 *   Each element is pushed and popped at most once, giving O(n) amortized
 *   time for the entire array processing, despite using a loop inside a loop.
 *
 * Patterns Covered:
 *   1. Next Greater Element          — LC 496, LC 503
 *   2. Next Smaller Element
 *   3. Previous Greater Element
 *   4. Previous Smaller Element
 *   5. Daily Temperatures             — LC 739
 *   6. Sliding Window Maximum         — LC 239
 *   7. Largest Rectangle in Histogram — LC 84
 *
 * TIP: The key to monotonic stack problems is understanding what to store
 *      (values vs indices) and what order to maintain (increasing vs
 *      decreasing). Think about what "violation" of the monotonic property
 *      tells you.
 * ============================================================================
 */

package datastructures;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
 * Templates for monotonic stack and monotonic deque patterns.
 *
 * <p>All operations process each element at most twice (push + pop),
 * yielding O(n) amortized time complexity.
 *
 * <p>Complexity summary:
 * <ul>
 *   <li>Next/Previous Greater/Smaller Element: O(n) time, O(n) space</li>
 *   <li>Sliding Window Maximum:                O(n) time, O(k) space</li>
 *   <li>Largest Rectangle in Histogram:        O(n) time, O(n) space</li>
 * </ul>
 */
public class MonotonicStructures {

    // ==================== MONOTONIC STACK: NEXT GREATER ELEMENT ====================

    /**
     * Finds the next greater element for each element in the array.
     *
     * <p>For each element, the result is the first element to its RIGHT
     * that is strictly greater. If no such element exists, the result is -1.
     *
     * <p>Strategy: Traverse RIGHT to LEFT. Maintain a decreasing stack.
     * The stack top is the candidate for "next greater." Pop elements that
     * are ≤ current (they can never be the answer for anything to the left).
     *
     * <p>Applicable problems: LC 496 (Next Greater Element I),
     * LC 503 (Next Greater Element II — circular array variant),
     * LC 739 (Daily Temperatures)
     *
     * <pre>
     * Input:  [4, 5, 2, 25]
     * Output: [5, 25, 25, -1]
     * </pre>
     *
     * @param nums the input array
     * @return array where result[i] is the next greater element of nums[i]
     *
     * Time:  O(n) — each element pushed and popped at most once
     * Space: O(n) — for the stack and result array
     */
    public static int[] nextGreaterElement(int[] nums) {
        int n = nums.length;
        int[] result = new int[n];
        // Stack stores values (use indices if you need positions)
        Stack<Integer> stack = new Stack<>();

        // Traverse from RIGHT to LEFT
        for (int i = n - 1; i >= 0; i--) {
            // Pop elements that are NOT greater than current
            // They can't be "next greater" for anyone to the left
            while (!stack.isEmpty() && stack.peek() <= nums[i]) {
                stack.pop();
            }

            // Stack top is the next greater element (or -1 if empty)
            result[i] = stack.isEmpty() ? -1 : stack.peek();

            // Push current element — it could be "next greater" for elements to its left
            stack.push(nums[i]);
        }

        return result;
    }

    // ==================== MONOTONIC STACK: NEXT SMALLER ELEMENT ====================

    /**
     * Finds the next smaller element for each element in the array.
     *
     * <p>For each element, the result is the first element to its RIGHT
     * that is strictly smaller. If none exists, the result is -1.
     *
     * <p>Strategy: Traverse RIGHT to LEFT. Maintain an increasing stack.
     * The stack top is the candidate for "next smaller."
     *
     * <pre>
     * Input:  [4, 5, 2, 10, 8]
     * Output: [2, 2, -1, 8, -1]
     * </pre>
     *
     * @param nums the input array
     * @return array where result[i] is the next smaller element of nums[i]
     *
     * Time:  O(n) — each element pushed and popped at most once
     * Space: O(n) — for the stack and result array
     */
    public static int[] nextSmallerElement(int[] nums) {
        int n = nums.length;
        int[] result = new int[n];
        Stack<Integer> stack = new Stack<>();

        // Traverse from RIGHT to LEFT
        for (int i = n - 1; i >= 0; i--) {
            // Pop elements that are NOT smaller than current
            while (!stack.isEmpty() && stack.peek() >= nums[i]) {
                stack.pop();
            }

            result[i] = stack.isEmpty() ? -1 : stack.peek();
            stack.push(nums[i]);
        }

        return result;
    }

    // ==================== MONOTONIC STACK: PREVIOUS GREATER ELEMENT ====================

    /**
     * Finds the previous greater element for each element in the array.
     *
     * <p>For each element, the result is the first element to its LEFT
     * that is strictly greater. If none exists, the result is -1.
     *
     * <p>Strategy: Traverse LEFT to RIGHT. Maintain a decreasing stack.
     *
     * <pre>
     * Input:  [10, 4, 2, 20, 40, 12, 30]
     * Output: [-1, 10, 4, -1, -1, 40, 40]
     * </pre>
     *
     * @param nums the input array
     * @return array where result[i] is the previous greater element of nums[i]
     *
     * Time:  O(n) — each element pushed and popped at most once
     * Space: O(n) — for the stack and result array
     */
    public static int[] previousGreaterElement(int[] nums) {
        int n = nums.length;
        int[] result = new int[n];
        Stack<Integer> stack = new Stack<>();

        // Traverse from LEFT to RIGHT
        for (int i = 0; i < n; i++) {
            // Pop elements that are NOT greater than current
            while (!stack.isEmpty() && stack.peek() <= nums[i]) {
                stack.pop();
            }

            result[i] = stack.isEmpty() ? -1 : stack.peek();
            stack.push(nums[i]);
        }

        return result;
    }

    // ==================== MONOTONIC STACK: PREVIOUS SMALLER ELEMENT ====================

    /**
     * Finds the previous smaller element for each element in the array.
     *
     * <p>For each element, the result is the first element to its LEFT
     * that is strictly smaller. If none exists, the result is -1.
     *
     * <p>Strategy: Traverse LEFT to RIGHT. Maintain an increasing stack.
     *
     * <pre>
     * Input:  [4, 5, 2, 10, 8]
     * Output: [-1, 4, -1, 2, 2]
     * </pre>
     *
     * @param nums the input array
     * @return array where result[i] is the previous smaller element of nums[i]
     *
     * Time:  O(n) — each element pushed and popped at most once
     * Space: O(n) — for the stack and result array
     *
     * TIP: Summary of all four monotonic stack variants:
     *   | Direction  | Comparison | Stack Order | Finds             |
     *   |------------|------------|-------------|-------------------|
     *   | R → L      | pop ≤      | Decreasing  | Next Greater      |
     *   | R → L      | pop ≥      | Increasing  | Next Smaller      |
     *   | L → R      | pop ≤      | Decreasing  | Previous Greater  |
     *   | L → R      | pop ≥      | Increasing  | Previous Smaller  |
     */
    public static int[] previousSmallerElement(int[] nums) {
        int n = nums.length;
        int[] result = new int[n];
        Stack<Integer> stack = new Stack<>();

        // Traverse from LEFT to RIGHT
        for (int i = 0; i < n; i++) {
            // Pop elements that are NOT smaller than current
            while (!stack.isEmpty() && stack.peek() >= nums[i]) {
                stack.pop();
            }

            result[i] = stack.isEmpty() ? -1 : stack.peek();
            stack.push(nums[i]);
        }

        return result;
    }

    // ==================== MONOTONIC DEQUE: SLIDING WINDOW MAXIMUM ====================

    /**
     * Finds the maximum value in every sliding window of size k.
     *
     * <p>Uses a monotonic decreasing deque where the front always holds
     * the index of the maximum element in the current window. Elements
     * are removed from the back if they're smaller than the incoming
     * element (they can never be the max while the incoming element exists
     * in the window).
     *
     * <p>Applicable problems: LC 239 (Sliding Window Maximum)
     *
     * <pre>
     * Input:  nums = [1,3,-1,-3,5,3,6,7], k = 3
     * Output: [3, 3, 5, 5, 6, 7]
     *
     * Window positions:        Max:
     * [1  3  -1] -3  5  3  6  7    → 3
     *  1 [3  -1  -3] 5  3  6  7    → 3
     *  1  3 [-1  -3  5] 3  6  7    → 5
     *  1  3  -1 [-3  5  3] 6  7    → 5
     *  1  3  -1  -3 [5  3  6] 7    → 6
     *  1  3  -1  -3  5 [3  6  7]   → 7
     * </pre>
     *
     * @param nums the input array
     * @param k    the window size
     * @return array of maximum values for each window position
     *
     * Time:  O(n) — each element is added and removed from deque at most once
     * Space: O(k) — deque holds at most k elements
     *
     * TIP: Store INDICES in the deque, not values. You need indices to check
     *      whether elements have fallen out of the window.
     */
    public static int[] slidingWindowMaximum(int[] nums, int k) {
        if (nums == null || nums.length == 0 || k == 0) return new int[0];

        int n = nums.length;
        int[] result = new int[n - k + 1];

        // Deque stores INDICES; front has the index of the max in current window
        Deque<Integer> deque = new ArrayDeque<>();

        for (int i = 0; i < n; i++) {
            // Remove elements that have fallen out of the window (from front)
            while (!deque.isEmpty() && deque.peekFirst() < i - k + 1) {
                deque.pollFirst();
            }

            // Remove elements from back that are smaller than nums[i]
            // They can never be the maximum while nums[i] is in the window
            while (!deque.isEmpty() && nums[deque.peekLast()] <= nums[i]) {
                deque.pollLast();
            }

            // Add current index
            deque.offerLast(i);

            // Once we've processed at least k elements, record the result
            if (i >= k - 1) {
                result[i - k + 1] = nums[deque.peekFirst()];
            }
        }

        return result;
    }

    // ==================== LARGEST RECTANGLE IN HISTOGRAM ====================

    /**
     * Finds the area of the largest rectangle in a histogram.
     *
     * <p>Uses a monotonic increasing stack of indices. When we encounter
     * a bar shorter than the stack top, we know the bar at the stack top
     * can no longer extend right — so we calculate its area.
     *
     * <p>Key insight: For each bar, we need to find the first shorter bar
     * to its left and right. The monotonic stack gives us both boundaries.
     *
     * <p>Applicable problems: LC 84 (Largest Rectangle in Histogram),
     * LC 85 (Maximal Rectangle — extends this to 2D)
     *
     * <pre>
     * Input:  heights = [2, 1, 5, 6, 2, 3]
     * Output: 10
     * Explanation: The largest rectangle has area = 5 * 2 = 10 (bars at index 2 and 3)
     * </pre>
     *
     * @param heights array of bar heights
     * @return the area of the largest rectangle
     *
     * Time:  O(n) — each bar is pushed and popped at most once
     * Space: O(n) — for the stack
     */
    public static int largestRectangleInHistogram(int[] heights) {
        int n = heights.length;
        int maxArea = 0;

        // Stack stores indices of bars in increasing height order
        Stack<Integer> stack = new Stack<>();

        for (int i = 0; i <= n; i++) {
            // Use height 0 as a sentinel to flush remaining bars at the end
            int currentHeight = (i == n) ? 0 : heights[i];

            // While the current bar is shorter than the stack top,
            // the bar at stack top can no longer extend right
            while (!stack.isEmpty() && currentHeight < heights[stack.peek()]) {
                int height = heights[stack.pop()]; // Height of the rectangle

                // Width: from the previous bar in stack (left boundary) to i (right boundary)
                // If stack is empty, the bar extends all the way to the left edge
                int width = stack.isEmpty() ? i : i - stack.peek() - 1;

                maxArea = Math.max(maxArea, height * width);
            }

            stack.push(i);
        }

        return maxArea;
    }

    // ==================== BONUS: NEXT GREATER ELEMENT (MAP VERSION) ====================

    /**
     * Next Greater Element I variant — maps elements from nums1 to their
     * next greater element in nums2.
     *
     * <p>This is the exact LC 496 problem. Uses a monotonic stack on nums2
     * to build a map, then looks up each element of nums1.
     *
     * <p>Applicable problems: LC 496 (Next Greater Element I)
     *
     * @param nums1 subset array (query elements)
     * @param nums2 superset array (search space)
     * @return array of next greater elements for each element in nums1
     *
     * Time:  O(n + m) — where n = nums1.length, m = nums2.length
     * Space: O(m) — for the map and stack
     */
    public static int[] nextGreaterElementMap(int[] nums1, int[] nums2) {
        Map<Integer, Integer> nextGreater = new HashMap<>();
        Stack<Integer> stack = new Stack<>();

        // Build the next-greater map from nums2
        for (int num : nums2) {
            // Pop elements that found their next greater (which is num)
            while (!stack.isEmpty() && stack.peek() < num) {
                nextGreater.put(stack.pop(), num);
            }
            stack.push(num);
        }

        // Look up each element of nums1 in the map
        int[] result = new int[nums1.length];
        for (int i = 0; i < nums1.length; i++) {
            result[i] = nextGreater.getOrDefault(nums1[i], -1);
        }

        return result;
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all monotonic structure patterns with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== MONOTONIC STRUCTURES ==========\n");

        // --- Next Greater Element ---
        System.out.println("--- Next Greater Element ---");
        int[] arr1 = {4, 5, 2, 25};
        System.out.println("Input:  " + Arrays.toString(arr1));
        System.out.println("Output: " + Arrays.toString(nextGreaterElement(arr1)));
        // Expected: [5, 25, 25, -1]
        System.out.println();

        // --- Next Smaller Element ---
        System.out.println("--- Next Smaller Element ---");
        int[] arr2 = {4, 5, 2, 10, 8};
        System.out.println("Input:  " + Arrays.toString(arr2));
        System.out.println("Output: " + Arrays.toString(nextSmallerElement(arr2)));
        // Expected: [2, 2, -1, 8, -1]
        System.out.println();

        // --- Previous Greater Element ---
        System.out.println("--- Previous Greater Element ---");
        int[] arr3 = {10, 4, 2, 20, 40, 12, 30};
        System.out.println("Input:  " + Arrays.toString(arr3));
        System.out.println("Output: " + Arrays.toString(previousGreaterElement(arr3)));
        // Expected: [-1, 10, 4, -1, -1, 40, 40]
        System.out.println();

        // --- Previous Smaller Element ---
        System.out.println("--- Previous Smaller Element ---");
        int[] arr4 = {4, 5, 2, 10, 8};
        System.out.println("Input:  " + Arrays.toString(arr4));
        System.out.println("Output: " + Arrays.toString(previousSmallerElement(arr4)));
        // Expected: [-1, 4, -1, 2, 2]
        System.out.println();

        // --- Sliding Window Maximum ---
        System.out.println("--- Sliding Window Maximum (Monotonic Deque) ---");
        int[] arr5 = {1, 3, -1, -3, 5, 3, 6, 7};
        int k = 3;
        System.out.println("Input:  " + Arrays.toString(arr5) + ", k = " + k);
        System.out.println("Output: " + Arrays.toString(slidingWindowMaximum(arr5, k)));
        // Expected: [3, 3, 5, 5, 6, 7]
        System.out.println();

        // --- Largest Rectangle in Histogram ---
        System.out.println("--- Largest Rectangle in Histogram ---");
        int[] heights = {2, 1, 5, 6, 2, 3};
        System.out.println("Heights: " + Arrays.toString(heights));
        System.out.println("Largest rectangle area: " + largestRectangleInHistogram(heights));
        // Expected: 10
        System.out.println();

        // --- Next Greater Element (Map version — LC 496) ---
        System.out.println("--- Next Greater Element (Map variant — LC 496) ---");
        int[] nums1 = {4, 1, 2};
        int[] nums2 = {1, 3, 4, 2};
        System.out.println("nums1:  " + Arrays.toString(nums1));
        System.out.println("nums2:  " + Arrays.toString(nums2));
        System.out.println("Output: " + Arrays.toString(nextGreaterElementMap(nums1, nums2)));
        // Expected: [-1, 3, -1]
    }
}
