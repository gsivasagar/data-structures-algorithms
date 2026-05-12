/*
 * ============================================================================
 * SLIDING WINDOW TEMPLATES — Comprehensive Interview Reference
 * ============================================================================
 *
 * A sliding window maintains a contiguous subarray/substring and expands or
 * shrinks it to find an optimal result, converting O(n²) brute force into O(n).
 *
 * ┌──────────────────────────────────────────────────────────────────────────┐
 * │  THREE MAIN FLAVORS                                                    │
 * │                                                                        │
 * │  1. FIXED-SIZE WINDOW  (window size k is given)                        │
 * │     - Expand to size k, then slide: add right element, remove left.    │
 * │     - Use when: "max/min/average of every subarray of size k."         │
 * │     - Template: one loop, check when (right - left + 1 == k).         │
 * │                                                                        │
 * │  2. VARIABLE-SIZE WINDOW  (find longest/shortest valid window)         │
 * │     - Expand right until condition met/broken, shrink left to restore. │
 * │     - For LONGEST:  expand greedily, shrink only when invalid.         │
 * │     - For SHORTEST: expand until valid, then shrink while still valid. │
 * │     - Template: while loop to shrink inside for loop that expands.     │
 * │                                                                        │
 * │  3. WINDOW WITH HASHMAP  (frequency counting)                          │
 * │     - Use a HashMap or int[] to track character/element frequencies    │
 * │       inside the window.                                               │
 * │     - Track a "formed" or "valid" counter to know when the window      │
 * │       satisfies the condition.                                         │
 * │     - Use when: "substring containing all chars of pattern",           │
 * │       "at most K distinct characters", etc.                            │
 * └──────────────────────────────────────────────────────────────────────────┘
 *
 * Applicable LeetCode Problems:
 *   LC 643  — Maximum Average Subarray I (fixed window)
 *   LC 3    — Longest Substring Without Repeating Characters (variable)
 *   LC 76   — Minimum Window Substring (variable + HashMap, shortest)
 *   LC 340  — Longest Substring with At Most K Distinct Characters (HashMap)
 *   LC 567  — Permutation in String (fixed window + HashMap)
 *   LC 424  — Longest Repeating Character Replacement (variable)
 *   LC 209  — Minimum Size Subarray Sum (variable, shortest)
 */

// ==================== IMPORTS ====================
import java.util.*;

/**
 * Reusable sliding window templates for coding interviews.
 *
 * <p>Complexity summary (n = array/string length):
 * <ul>
 *   <li>Fixed-size window                    — O(n) time, O(1) space</li>
 *   <li>Variable-size (longest/shortest)     — O(n) time, O(min(n,m)) space (m = charset)</li>
 *   <li>Window with HashMap/frequency count  — O(n) time, O(m) space</li>
 * </ul>
 */
public class SlidingWindow {

    // ============================================================
    //  FIXED-SIZE WINDOW
    // ============================================================

    // ==================== MAX AVERAGE SUBARRAY OF SIZE K ====================

    /**
     * Find the maximum average value of any contiguous subarray of size k.
     *
     * <p>Fixed-size window: first build a window of size k, then slide it
     * one position at a time — add the new element, subtract the old.
     *
     * <p>Applicable: LC 643
     *
     * @param nums array of integers
     * @param k    window size
     * @return maximum average of any subarray of size k
     *
     * Time:  O(n)
     * Space: O(1)
     */
    public static double findMaxAverage(int[] nums, int k) {
        // Build the initial window of size k
        double windowSum = 0;
        for (int i = 0; i < k; i++) {
            windowSum += nums[i];
        }

        double maxSum = windowSum;

        // Slide the window: add right, remove left
        for (int right = k; right < nums.length; right++) {
            windowSum += nums[right];          // add the new element entering the window
            windowSum -= nums[right - k];      // remove the element leaving the window
            maxSum = Math.max(maxSum, windowSum);
        }

        return maxSum / k;
    }

    // ==================== MAX IN EVERY WINDOW OF SIZE K ====================

    /**
     * Find the maximum value in every contiguous window of size k.
     *
     * <p>Uses a monotonic deque to maintain candidates in decreasing order.
     * The front of the deque always holds the index of the current window's max.
     *
     * <p>Applicable: LC 239 (Sliding Window Maximum)
     *
     * @param nums array of integers
     * @param k    window size
     * @return array of maximums for each window position
     *
     * Time:  O(n) — each element is added/removed from the deque at most once
     * Space: O(k) — deque holds at most k indices
     */
    public static int[] maxSlidingWindow(int[] nums, int k) {
        if (nums.length == 0 || k == 0) return new int[0];

        int n = nums.length;
        int[] result = new int[n - k + 1];
        Deque<Integer> deque = new ArrayDeque<>(); // stores INDICES, not values

        for (int i = 0; i < n; i++) {
            // Remove indices that are out of the current window
            while (!deque.isEmpty() && deque.peekFirst() < i - k + 1) {
                deque.pollFirst();
            }

            // Remove indices of elements smaller than nums[i] from the back.
            // They can never be the max while nums[i] is in the window.
            while (!deque.isEmpty() && nums[deque.peekLast()] < nums[i]) {
                deque.pollLast();
            }

            deque.offerLast(i);

            // Window is fully formed starting at index k - 1
            if (i >= k - 1) {
                result[i - k + 1] = nums[deque.peekFirst()];
            }
        }

        return result;
    }

    // ============================================================
    //  VARIABLE-SIZE WINDOW — LONGEST
    // ============================================================

    // ==================== LONGEST SUBSTRING WITHOUT REPEATING CHARS ====================

    /**
     * Find the length of the longest substring without repeating characters.
     *
     * <p>Variable-size window: expand right greedily. When a duplicate is found
     * (character already in window), shrink from the left until the duplicate
     * is removed.
     *
     * <p>Applicable: LC 3
     *
     * @param s input string
     * @return length of longest substring with all unique characters
     *
     * Time:  O(n) — each character is visited at most twice (once by right, once by left)
     * Space: O(min(n, m)) where m = size of the character set (e.g., 128 for ASCII)
     */
    public static int lengthOfLongestSubstring(String s) {
        // Map: character → its most recent index in the string
        Map<Character, Integer> lastSeen = new HashMap<>();
        int maxLen = 0;
        int left = 0;

        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);

            // If c was seen before AND is within our current window, shrink
            if (lastSeen.containsKey(c) && lastSeen.get(c) >= left) {
                // TIP: Jump left directly past the previous occurrence.
                // This is O(1) per step instead of shrinking one-by-one.
                left = lastSeen.get(c) + 1;
            }

            lastSeen.put(c, right);
            maxLen = Math.max(maxLen, right - left + 1);
        }

        return maxLen;
    }

    // ==================== LONGEST REPEATING CHARACTER REPLACEMENT ====================

    /**
     * Find the length of the longest substring where you can replace at most k
     * characters to make all characters the same.
     *
     * <p>Key insight: the window is valid when (windowSize - maxFreq <= k),
     * meaning the number of characters that need replacement is at most k.
     *
     * <p>TIP: We don't need to decrease maxFreq when shrinking the window.
     * A smaller maxFreq can only produce a smaller or equal window — we're
     * looking for the maximum, so we only care when maxFreq increases.
     *
     * <p>Applicable: LC 424
     *
     * @param s input string (uppercase English letters)
     * @param k maximum replacements allowed
     * @return length of the longest valid substring
     *
     * Time:  O(n)
     * Space: O(1) — frequency array of fixed size 26
     */
    public static int characterReplacement(String s, int k) {
        int[] freq = new int[26];
        int left = 0, maxFreq = 0, maxLen = 0;

        for (int right = 0; right < s.length(); right++) {
            freq[s.charAt(right) - 'A']++;
            maxFreq = Math.max(maxFreq, freq[s.charAt(right) - 'A']);

            // Window size = right - left + 1
            // Characters to replace = windowSize - maxFreq
            int windowSize = right - left + 1;
            if (windowSize - maxFreq > k) {
                // Window is invalid — shrink from left
                freq[s.charAt(left) - 'A']--;
                left++;
            }

            maxLen = Math.max(maxLen, right - left + 1);
        }

        return maxLen;
    }

    // ============================================================
    //  VARIABLE-SIZE WINDOW — SHORTEST
    // ============================================================

    // ==================== MINIMUM SIZE SUBARRAY SUM ====================

    /**
     * Find the minimal length of a contiguous subarray whose sum >= target.
     * Returns 0 if no such subarray exists.
     *
     * <p>Variable-size window (shortest): expand until sum >= target, then
     * shrink while still valid to find the minimum length.
     *
     * <p>Applicable: LC 209
     *
     * @param target target sum
     * @param nums   array of positive integers
     * @return minimal length of subarray with sum >= target, or 0
     *
     * Time:  O(n)
     * Space: O(1)
     */
    public static int minSubArrayLen(int target, int[] nums) {
        int left = 0, sum = 0;
        int minLen = Integer.MAX_VALUE;

        for (int right = 0; right < nums.length; right++) {
            sum += nums[right]; // expand

            // Shrink while the window is still valid
            while (sum >= target) {
                minLen = Math.min(minLen, right - left + 1);
                sum -= nums[left];
                left++;
            }
        }

        return minLen == Integer.MAX_VALUE ? 0 : minLen;
    }

    // ============================================================
    //  WINDOW WITH HASHMAP / FREQUENCY COUNTING
    // ============================================================

    // ==================== MINIMUM WINDOW SUBSTRING ====================

    /**
     * Find the minimum window in s that contains all characters of t
     * (including duplicates).
     *
     * <p>Uses two HashMaps: one for the required character counts (from t),
     * one for the current window's counts. A "formed" counter tracks how
     * many unique characters in t have been fully satisfied.
     *
     * <p>Applicable: LC 76
     *
     * @param s source string
     * @param t target string (characters to include)
     * @return minimum window substring, or "" if no valid window exists
     *
     * Time:  O(|s| + |t|)
     * Space: O(|s| + |t|) worst case for the HashMaps
     */
    public static String minWindow(String s, String t) {
        if (s.length() == 0 || t.length() == 0 || s.length() < t.length()) {
            return "";
        }

        // Count required characters from t
        Map<Character, Integer> required = new HashMap<>();
        for (char c : t.toCharArray()) {
            required.merge(c, 1, Integer::sum);
        }

        int requiredSize = required.size(); // number of unique chars we need
        int formed = 0;                      // unique chars with satisfied count

        Map<Character, Integer> windowCounts = new HashMap<>();
        int left = 0;
        int minLen = Integer.MAX_VALUE;
        int minLeft = 0; // start index of the best window

        for (int right = 0; right < s.length(); right++) {
            // Expand: add s[right] to the window
            char c = s.charAt(right);
            windowCounts.merge(c, 1, Integer::sum);

            // Check if the frequency of c in the window matches what's required
            if (required.containsKey(c) &&
                windowCounts.get(c).intValue() == required.get(c).intValue()) {
                formed++;
            }

            // Shrink: contract the window from the left while all chars are satisfied
            while (formed == requiredSize) {
                // Update answer
                int windowSize = right - left + 1;
                if (windowSize < minLen) {
                    minLen = windowSize;
                    minLeft = left;
                }

                // Remove s[left] from the window
                char leftChar = s.charAt(left);
                windowCounts.merge(leftChar, -1, Integer::sum);

                if (required.containsKey(leftChar) &&
                    windowCounts.get(leftChar) < required.get(leftChar)) {
                    formed--;
                }

                left++;
            }
        }

        return minLen == Integer.MAX_VALUE ? "" : s.substring(minLeft, minLeft + minLen);
    }

    // ==================== LONGEST SUBSTRING WITH AT MOST K DISTINCT CHARS ====================

    /**
     * Find the length of the longest substring with at most k distinct characters.
     *
     * <p>Applicable: LC 340, LC 159 (k=2)
     *
     * @param s input string
     * @param k maximum number of distinct characters allowed
     * @return length of the longest valid substring
     *
     * Time:  O(n)
     * Space: O(k)
     */
    public static int longestWithKDistinct(String s, int k) {
        if (k == 0 || s.length() == 0) return 0;

        Map<Character, Integer> freq = new HashMap<>();
        int left = 0, maxLen = 0;

        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            freq.merge(c, 1, Integer::sum);

            // Shrink while we have more than k distinct characters
            while (freq.size() > k) {
                char leftChar = s.charAt(left);
                freq.merge(leftChar, -1, Integer::sum);
                if (freq.get(leftChar) == 0) {
                    freq.remove(leftChar);
                }
                left++;
            }

            maxLen = Math.max(maxLen, right - left + 1);
        }

        return maxLen;
    }

    // ==================== PERMUTATION IN STRING ====================

    /**
     * Check if s2 contains any permutation of s1 as a substring.
     *
     * <p>Uses a fixed-size sliding window of length s1.length() with a
     * frequency array. Instead of comparing entire arrays each step,
     * maintain a "matches" counter: how many of the 26 character slots
     * have equal counts in both arrays.
     *
     * <p>Applicable: LC 567, LC 438 (Find All Anagrams — similar approach)
     *
     * @param s1 pattern string
     * @param s2 source string to search in
     * @return true if any permutation of s1 is a substring of s2
     *
     * Time:  O(n) where n = s2.length()
     * Space: O(1) — two arrays of fixed size 26
     */
    public static boolean checkInclusion(String s1, String s2) {
        if (s1.length() > s2.length()) return false;

        int[] s1Count = new int[26];
        int[] s2Count = new int[26];

        // Initialize counts for the first window
        for (int i = 0; i < s1.length(); i++) {
            s1Count[s1.charAt(i) - 'a']++;
            s2Count[s2.charAt(i) - 'a']++;
        }

        // Count how many of 26 character slots already match
        int matches = 0;
        for (int i = 0; i < 26; i++) {
            if (s1Count[i] == s2Count[i]) matches++;
        }

        // Slide the window across s2
        int windowSize = s1.length();
        for (int right = windowSize; right < s2.length(); right++) {
            if (matches == 26) return true;

            // Add character entering the window (right)
            int addIdx = s2.charAt(right) - 'a';
            s2Count[addIdx]++;
            if (s2Count[addIdx] == s1Count[addIdx]) {
                matches++;
            } else if (s2Count[addIdx] == s1Count[addIdx] + 1) {
                // Was matching before this increment, now it doesn't
                matches--;
            }

            // Remove character leaving the window (right - windowSize)
            int removeIdx = s2.charAt(right - windowSize) - 'a';
            s2Count[removeIdx]--;
            if (s2Count[removeIdx] == s1Count[removeIdx]) {
                matches++;
            } else if (s2Count[removeIdx] == s1Count[removeIdx] - 1) {
                matches--;
            }
        }

        return matches == 26;
    }

    // ============================================================
    //  GENERIC SLIDING WINDOW TEMPLATE
    // ============================================================

    /**
     * Generic sliding window template that covers most problems.
     *
     * <pre>
     * int slidingWindow(String/int[] input) {
     *     // Step 1: Define state variables
     *     Map/int[] freq = ...;          // track frequencies or counts
     *     int left = 0;
     *     int result = 0;                // or Integer.MAX_VALUE for shortest
     *
     *     // Step 2: Expand the window with the right pointer
     *     for (int right = 0; right < input.length; right++) {
     *         // Add input[right] to the window state
     *         updateState(input[right]);
     *
     *         // Step 3: Shrink the window while condition is met/broken
     *         //   For LONGEST valid:  shrink while INVALID
     *         //   For SHORTEST valid: shrink while VALID
     *         while (windowIsInvalid / windowIsValid) {
     *             // [For shortest] Update result BEFORE shrinking
     *             result = Math.min(result, right - left + 1);
     *
     *             // Remove input[left] from the window state
     *             removeState(input[left]);
     *             left++;
     *         }
     *
     *         // [For longest] Update result AFTER shrinking
     *         result = Math.max(result, right - left + 1);
     *     }
     *
     *     return result;
     * }
     * </pre>
     *
     * <p>TIP: The key decisions for any sliding window problem:
     * <ol>
     *   <li>What STATE do you track? (frequencies, sum, count of distinct, etc.)</li>
     *   <li>When is the window VALID? (sum >= target, distinct <= k, no repeats, etc.)</li>
     *   <li>Are you looking for LONGEST or SHORTEST?</li>
     *   <li>When do you UPDATE the answer — before or after shrinking?</li>
     * </ol>
     */
    // This is a documentation-only method — the template is in the Javadoc above.
    // Each real problem adapts the template to its specific state and conditions.

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all sliding window templates with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== Sliding Window Templates ==========\n");

        // --- Max Average Subarray of size K (LC 643) ---
        int[] nums1 = {1, 12, -5, -6, 50, 3};
        System.out.println("Max Average Subarray (k=4):");
        System.out.println("  Array: " + Arrays.toString(nums1));
        System.out.printf("  Max average: %.5f%n", findMaxAverage(nums1, 4)); // 12.75
        System.out.println();

        // --- Sliding Window Maximum (LC 239) ---
        int[] nums2 = {1, 3, -1, -3, 5, 3, 6, 7};
        System.out.println("Sliding Window Maximum (k=3):");
        System.out.println("  Array: " + Arrays.toString(nums2));
        System.out.println("  Maxes: " + Arrays.toString(maxSlidingWindow(nums2, 3)));
        // [3, 3, 5, 5, 6, 7]
        System.out.println();

        // --- Longest Substring Without Repeating Characters (LC 3) ---
        String s1 = "abcabcbb";
        System.out.println("Longest Substring Without Repeating Chars:");
        System.out.println("  \"" + s1 + "\" → " + lengthOfLongestSubstring(s1)); // 3
        System.out.println();

        // --- Longest Repeating Character Replacement (LC 424) ---
        System.out.println("Longest Repeating Character Replacement:");
        System.out.println("  \"AABABBA\", k=1 → " + characterReplacement("AABABBA", 1)); // 4
        System.out.println();

        // --- Minimum Size Subarray Sum (LC 209) ---
        int[] nums3 = {2, 3, 1, 2, 4, 3};
        System.out.println("Minimum Size Subarray Sum (target=7):");
        System.out.println("  Array: " + Arrays.toString(nums3));
        System.out.println("  Min length: " + minSubArrayLen(7, nums3)); // 2
        System.out.println();

        // --- Minimum Window Substring (LC 76) ---
        System.out.println("Minimum Window Substring:");
        System.out.println("  s=\"ADOBECODEBANC\", t=\"ABC\" → \""
                + minWindow("ADOBECODEBANC", "ABC") + "\""); // "BANC"
        System.out.println();

        // --- Longest Substring with At Most K Distinct (LC 340) ---
        System.out.println("Longest Substring with At Most K Distinct:");
        System.out.println("  \"eceba\", k=2 → " + longestWithKDistinct("eceba", 2)); // 3
        System.out.println("  \"aa\", k=1 → " + longestWithKDistinct("aa", 1));       // 2
        System.out.println();

        // --- Permutation in String (LC 567) ---
        System.out.println("Permutation in String:");
        System.out.println("  s1=\"ab\", s2=\"eidbaooo\" → " + checkInclusion("ab", "eidbaooo")); // true
        System.out.println("  s1=\"ab\", s2=\"eidboaoo\" → " + checkInclusion("ab", "eidboaoo")); // false
        System.out.println();

        // ==================== QUICK REFERENCE ====================
        // TIP: Sliding window selection guide:
        //   • Fixed window size given?       → Fixed-size template
        //   • Find longest valid window?     → Expand greedily, shrink when invalid
        //   • Find shortest valid window?    → Expand until valid, shrink while valid
        //   • Need char/element frequencies? → Add a HashMap/array to any template
        //   • Anagram/permutation check?     → Fixed window + frequency matching
    }
}
