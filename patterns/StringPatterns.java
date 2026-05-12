/*
 * ============================================================================
 * STRING PATTERNS — Coding Interview Templates
 * ============================================================================
 *
 * String problems are among the most common in interviews. Key categories:
 *   1. Pattern Matching: KMP, Rabin-Karp
 *   2. Palindromes: Expand-around-center, two-pointer
 *   3. Anagrams: Sorting-based key, frequency-based key
 *   4. String Manipulation: Parsing, prefix matching
 *
 * TIP: StringBuilder vs String concatenation in loops
 *   - String concatenation in a loop is O(n^2) because strings are immutable
 *     and each '+' creates a new String object.
 *   - StringBuilder.append() is O(1) amortized → O(n) total for n appends.
 *   - ALWAYS use StringBuilder inside loops!
 *
 * TIP: When to use char[] vs String
 *   - Use char[] when you need in-place modification (e.g., reverse, swap).
 *   - Use String when you need immutability or HashMap keys.
 *   - Convert: str.toCharArray(), new String(charArray)
 *
 * Patterns covered:
 *   - KMP Pattern Matching        (LC 28)
 *   - Rabin-Karp Rolling Hash     (LC 28)
 *   - Longest Palindromic Substr  (LC 5)
 *   - Valid Palindrome             (LC 125)
 *   - Group Anagrams              (LC 49)
 *   - Longest Common Prefix       (LC 14)
 *   - String to Integer (atoi)    (LC 8)
 *
 * ============================================================================
 */

import java.util.*;

/**
 * String pattern templates for coding interviews.
 *
 * <p>Complexity Summary:
 * <ul>
 *   <li>KMP:                    O(n + m) time, O(m) space</li>
 *   <li>Rabin-Karp:             O(n + m) avg, O(n*m) worst, O(1) extra space</li>
 *   <li>Longest Palindrome:     O(n^2) time, O(1) space</li>
 *   <li>Valid Palindrome:       O(n) time, O(1) space</li>
 *   <li>Group Anagrams:         O(n * k log k) time, O(n * k) space</li>
 *   <li>Longest Common Prefix:  O(n * m) time, O(1) space</li>
 *   <li>atoi:                   O(n) time, O(1) space</li>
 * </ul>
 */
public class StringPatterns {

    // ==================== KMP PATTERN MATCHING (LC 28) ====================

    /**
     * Builds the Longest Proper Prefix which is also Suffix (LPS) array.
     * LPS[i] = length of the longest proper prefix of pattern[0..i]
     * that is also a suffix of pattern[0..i].
     *
     * <p>This is the preprocessing step for KMP.
     *
     * <p>Example: pattern = "AABAACAABAA"
     *   LPS = [0, 1, 0, 1, 2, 0, 1, 2, 3, 4, 5]
     *
     * @param pattern the pattern string
     * @return LPS array
     *
     * Time:  O(m) where m = pattern length
     * Space: O(m)
     */
    public static int[] buildLPS(String pattern) {
        int m = pattern.length();
        int[] lps = new int[m];
        // lps[0] is always 0 (no proper prefix for single char)

        int len = 0; // Length of the previous longest prefix suffix
        int i = 1;

        while (i < m) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) {
                    // Don't increment i — try shorter prefix
                    // This is the KEY insight of KMP: fall back using LPS
                    len = lps[len - 1];
                } else {
                    lps[i] = 0;
                    i++;
                }
            }
        }

        return lps;
    }

    /**
     * KMP (Knuth-Morris-Pratt) pattern matching algorithm.
     * Finds the first occurrence of pattern in text without backtracking in text.
     *
     * <p>Algorithm:
     * 1. Build LPS array for the pattern.
     * 2. Use two pointers (i for text, j for pattern).
     * 3. On mismatch, use LPS to skip redundant comparisons.
     *
     * <p>Applies to: LC 28 — Find the Index of the First Occurrence in a String
     *
     * @param text    the text to search in
     * @param pattern the pattern to search for
     * @return index of first occurrence, or -1 if not found
     *
     * Time:  O(n + m) — never re-scan characters in text
     * Space: O(m) — for the LPS array
     */
    public static int kmpSearch(String text, String pattern) {
        if (pattern.isEmpty()) return 0;
        if (text.length() < pattern.length()) return -1;

        int[] lps = buildLPS(pattern);
        int i = 0; // Pointer for text
        int j = 0; // Pointer for pattern

        while (i < text.length()) {
            if (text.charAt(i) == pattern.charAt(j)) {
                i++;
                j++;
            }

            if (j == pattern.length()) {
                return i - j; // Found match at index (i - j)
                // For ALL occurrences: record (i-j), then j = lps[j-1];
            } else if (i < text.length() && text.charAt(i) != pattern.charAt(j)) {
                if (j != 0) {
                    j = lps[j - 1]; // Use LPS to skip — don't reset j to 0
                } else {
                    i++;
                }
            }
        }

        return -1;
    }

    // ==================== RABIN-KARP ROLLING HASH (LC 28) ====================

    /**
     * Rabin-Karp pattern matching using rolling hash.
     * Uses polynomial hashing to compare windows in O(1) instead of O(m).
     *
     * <p>Algorithm:
     * 1. Compute hash of pattern and first window of text.
     * 2. Slide window: update hash in O(1) by removing leading char, adding trailing.
     * 3. On hash match, verify with actual string comparison (avoid hash collisions).
     *
     * <p>TIP: Use a large prime (e.g., 1_000_000_007) to minimize hash collisions.
     *      The base is typically 26 or 31 for lowercase English letters.
     *
     * <p>Applies to: LC 28 — Find the Index of the First Occurrence in a String
     *
     * @param text    the text to search in
     * @param pattern the pattern to search for
     * @return index of first occurrence, or -1 if not found
     *
     * Time:  O(n + m) average, O(n * m) worst case (hash collisions)
     * Space: O(1) extra
     */
    public static int rabinKarp(String text, String pattern) {
        int n = text.length(), m = pattern.length();
        if (m > n) return -1;
        if (m == 0) return 0;

        long MOD = 1_000_000_007L;
        long BASE = 31L;

        // Compute BASE^(m-1) % MOD — needed to remove leading character
        long basePow = 1;
        for (int i = 0; i < m - 1; i++) {
            basePow = (basePow * BASE) % MOD;
        }

        // Compute initial hash for pattern and first window of text
        long patHash = 0, winHash = 0;
        for (int i = 0; i < m; i++) {
            patHash = (patHash * BASE + pattern.charAt(i)) % MOD;
            winHash = (winHash * BASE + text.charAt(i)) % MOD;
        }

        // Slide the window
        for (int i = 0; i <= n - m; i++) {
            if (patHash == winHash) {
                // Hash match — verify character by character to handle collisions
                if (text.substring(i, i + m).equals(pattern)) {
                    return i;
                }
            }

            // Roll the hash: remove text[i], add text[i + m]
            if (i < n - m) {
                winHash = (winHash - text.charAt(i) * basePow % MOD + MOD) % MOD;
                winHash = (winHash * BASE + text.charAt(i + m)) % MOD;
            }
        }

        return -1;
    }

    // ==================== LONGEST PALINDROMIC SUBSTRING (LC 5) ====================

    /**
     * Finds the longest palindromic substring using expand-around-center.
     *
     * <p>Algorithm:
     * For each character (and each pair of characters), expand outward while
     * characters match. Track the longest palindrome found.
     *
     * <p>Why expand-around-center?
     * - Simpler than Manacher's algorithm.
     * - O(1) space vs O(n) for DP.
     * - Handles both odd and even length palindromes naturally.
     *
     * <p>Applies to: LC 5 — Longest Palindromic Substring
     *
     * @param s input string
     * @return longest palindromic substring
     *
     * Time:  O(n^2) — expand takes O(n) for each of 2n-1 centers
     * Space: O(1) — only tracking start index and max length
     */
    public static String longestPalindrome(String s) {
        if (s == null || s.length() < 2) return s;

        int start = 0, maxLen = 1;

        for (int i = 0; i < s.length(); i++) {
            // Odd-length palindromes (single character center)
            int len1 = expandAroundCenter(s, i, i);
            // Even-length palindromes (two character center)
            int len2 = expandAroundCenter(s, i, i + 1);

            int len = Math.max(len1, len2);
            if (len > maxLen) {
                maxLen = len;
                // Calculate the start index of the palindrome
                // For both odd and even: center is at i, palindrome extends
                // (len-1)/2 characters to the left
                start = i - (len - 1) / 2;
            }
        }

        return s.substring(start, start + maxLen);
    }

    /**
     * Expands around center and returns the length of the longest palindrome.
     *
     * @param s    the string
     * @param left  left pointer (start of center)
     * @param right right pointer (end of center)
     * @return length of the palindrome found
     */
    private static int expandAroundCenter(String s, int left, int right) {
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            left--;
            right++;
        }
        // When loop exits, left and right have gone one step too far
        return right - left - 1;
    }

    // ==================== VALID PALINDROME (LC 125) ====================

    /**
     * Checks if a string is a valid palindrome, considering only
     * alphanumeric characters and ignoring cases.
     *
     * <p>Algorithm: Two pointers from both ends. Skip non-alphanumeric chars.
     * Compare in a case-insensitive manner.
     *
     * <p>Applies to: LC 125 — Valid Palindrome, LC 680 — Valid Palindrome II
     *
     * @param s input string
     * @return true if s is a palindrome (alphanumeric only, case-insensitive)
     *
     * Time:  O(n) — single pass
     * Space: O(1)
     */
    public static boolean isPalindrome(String s) {
        int left = 0, right = s.length() - 1;

        while (left < right) {
            // Skip non-alphanumeric from left
            while (left < right && !Character.isLetterOrDigit(s.charAt(left))) {
                left++;
            }
            // Skip non-alphanumeric from right
            while (left < right && !Character.isLetterOrDigit(s.charAt(right))) {
                right--;
            }

            // Compare case-insensitively
            if (Character.toLowerCase(s.charAt(left)) != Character.toLowerCase(s.charAt(right))) {
                return false;
            }

            left++;
            right--;
        }

        return true;
    }

    // ==================== GROUP ANAGRAMS (LC 49) ====================

    /**
     * Groups anagrams together using sorted-string keys.
     *
     * <p>Algorithm: For each string, sort its characters to create a canonical key.
     * All anagrams produce the same sorted key. Group by this key in a HashMap.
     *
     * <p>Applies to: LC 49 — Group Anagrams
     *
     * @param strs array of strings
     * @return grouped anagrams
     *
     * Time:  O(n * k log k) where n = number of strings, k = max string length
     * Space: O(n * k) — storing all strings in the map
     */
    public static List<List<String>> groupAnagramsSorting(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();

        for (String s : strs) {
            char[] chars = s.toCharArray();
            Arrays.sort(chars);
            String key = new String(chars); // Sorted string as key

            map.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }

        return new ArrayList<>(map.values());
    }

    /**
     * Groups anagrams together using frequency-count keys.
     * Avoids the O(k log k) sorting cost per string.
     *
     * <p>Algorithm: For each string, build a frequency array of 26 chars.
     * Convert to a string key like "2#1#0#...#0#" (counts separated by #).
     *
     * <p>Applies to: LC 49 — Group Anagrams
     *
     * @param strs array of strings
     * @return grouped anagrams
     *
     * Time:  O(n * k) where n = number of strings, k = max string length
     * Space: O(n * k)
     */
    public static List<List<String>> groupAnagramsFrequency(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();

        for (String s : strs) {
            int[] count = new int[26];
            for (char c : s.toCharArray()) {
                count[c - 'a']++;
            }

            // Build a unique key from frequency counts
            // TIP: Using '#' separator avoids ambiguity (e.g., "1" + "11" vs "11" + "1")
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 26; i++) {
                sb.append(count[i]).append('#');
            }
            String key = sb.toString();

            map.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }

        return new ArrayList<>(map.values());
    }

    // ==================== LONGEST COMMON PREFIX (LC 14) ====================

    /**
     * Finds the longest common prefix string amongst an array of strings.
     *
     * <p>Algorithm (Vertical scanning):
     * Compare characters column by column across all strings.
     * Stop when characters differ or any string is exhausted.
     *
     * <p>Applies to: LC 14 — Longest Common Prefix
     *
     * @param strs array of strings
     * @return longest common prefix
     *
     * Time:  O(n * m) where n = number of strings, m = min string length
     * Space: O(1)
     */
    public static String longestCommonPrefix(String[] strs) {
        if (strs == null || strs.length == 0) return "";

        // Use the first string as the reference
        for (int i = 0; i < strs[0].length(); i++) {
            char c = strs[0].charAt(i);

            // Compare this character position across all strings
            for (int j = 1; j < strs.length; j++) {
                if (i >= strs[j].length() || strs[j].charAt(i) != c) {
                    return strs[0].substring(0, i);
                }
            }
        }

        return strs[0]; // The entire first string is a prefix of all others
    }

    // ==================== STRING TO INTEGER — ATOI (LC 8) ====================

    /**
     * Converts a string to a 32-bit signed integer, handling edge cases:
     * 1. Leading whitespace is ignored.
     * 2. Optional '+' or '-' sign.
     * 3. Read digits until a non-digit character or end of string.
     * 4. Clamp to [Integer.MIN_VALUE, Integer.MAX_VALUE] on overflow.
     * 5. Return 0 if no valid conversion can be performed.
     *
     * <p>TIP: The overflow check is tricky. Check BEFORE multiplying:
     *   if (result > Integer.MAX_VALUE / 10) → overflow
     *   if (result == Integer.MAX_VALUE / 10 && digit > 7) → overflow
     *
     * <p>Applies to: LC 8 — String to Integer (atoi)
     *
     * @param s the input string
     * @return the converted integer, clamped to 32-bit range
     *
     * Time:  O(n) — single pass
     * Space: O(1)
     */
    public static int myAtoi(String s) {
        if (s == null || s.isEmpty()) return 0;

        int i = 0, n = s.length();

        // Step 1: Skip leading whitespace
        while (i < n && s.charAt(i) == ' ') {
            i++;
        }

        if (i == n) return 0; // All whitespace

        // Step 2: Handle optional sign
        int sign = 1;
        if (s.charAt(i) == '+' || s.charAt(i) == '-') {
            sign = (s.charAt(i) == '-') ? -1 : 1;
            i++;
        }

        // Step 3: Convert digits, checking for overflow
        int result = 0;
        while (i < n && Character.isDigit(s.charAt(i))) {
            int digit = s.charAt(i) - '0';

            // Overflow check BEFORE multiplying
            // Integer.MAX_VALUE = 2147483647, Integer.MAX_VALUE / 10 = 214748364
            if (result > Integer.MAX_VALUE / 10 ||
                (result == Integer.MAX_VALUE / 10 && digit > 7)) {
                return (sign == 1) ? Integer.MAX_VALUE : Integer.MIN_VALUE;
            }

            result = result * 10 + digit;
            i++;
        }

        return result * sign;
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all string patterns with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== STRING PATTERNS ==========\n");

        // --- KMP Pattern Matching (LC 28) ---
        System.out.println("--- KMP Pattern Matching (LC 28) ---");
        String text = "AABAACAADAABAABA";
        String pattern = "AABA";
        System.out.println("Text: " + text);
        System.out.println("Pattern: " + pattern);
        System.out.println("LPS array: " + Arrays.toString(buildLPS(pattern)));
        System.out.println("KMP first occurrence at index: " + kmpSearch(text, pattern));
        // Expected: 0
        System.out.println();

        // --- Rabin-Karp (LC 28) ---
        System.out.println("--- Rabin-Karp Rolling Hash (LC 28) ---");
        System.out.println("Text: " + text);
        System.out.println("Pattern: " + pattern);
        System.out.println("Rabin-Karp first occurrence at index: " + rabinKarp(text, pattern));
        // Expected: 0
        System.out.println();

        // --- Longest Palindromic Substring (LC 5) ---
        System.out.println("--- Longest Palindromic Substring (LC 5) ---");
        String palInput = "babad";
        System.out.println("Input: " + palInput);
        System.out.println("Longest palindrome: " + longestPalindrome(palInput));
        // Expected: "bab" or "aba"
        System.out.println();

        // --- Valid Palindrome (LC 125) ---
        System.out.println("--- Valid Palindrome (LC 125) ---");
        String pal1 = "A man, a plan, a canal: Panama";
        String pal2 = "race a car";
        System.out.println("\"" + pal1 + "\" → " + isPalindrome(pal1)); // true
        System.out.println("\"" + pal2 + "\" → " + isPalindrome(pal2)); // false
        System.out.println();

        // --- Group Anagrams (LC 49) ---
        System.out.println("--- Group Anagrams (LC 49) ---");
        String[] anagramInput = {"eat", "tea", "tan", "ate", "nat", "bat"};
        System.out.println("Input: " + Arrays.toString(anagramInput));
        System.out.println("Sorting-based: " + groupAnagramsSorting(anagramInput));
        System.out.println("Frequency-based: " + groupAnagramsFrequency(anagramInput));
        System.out.println();

        // --- Longest Common Prefix (LC 14) ---
        System.out.println("--- Longest Common Prefix (LC 14) ---");
        String[] prefixInput = {"flower", "flow", "flight"};
        System.out.println("Input: " + Arrays.toString(prefixInput));
        System.out.println("LCP: \"" + longestCommonPrefix(prefixInput) + "\"");
        // Expected: "fl"
        System.out.println();

        // --- String to Integer — atoi (LC 8) ---
        System.out.println("--- String to Integer — atoi (LC 8) ---");
        String[] atoiCases = {"42", "   -42", "4193 with words", "", "words 123", "2147483648"};
        for (String atoiCase : atoiCases) {
            System.out.println("\"" + atoiCase + "\" → " + myAtoi(atoiCase));
        }
        // Expected: 42, -42, 4193, 0, 0, 2147483647
    }
}
