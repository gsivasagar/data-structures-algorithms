/*
 * ============================================================================
 * Trie.java — Prefix Tree (Trie) Implementation
 * ============================================================================
 *
 * Overview:
 *   A Trie (pronounced "try") is a tree-like data structure used to
 *   efficiently store and retrieve keys in a dataset of strings. Each
 *   node represents a single character, and paths from root to marked
 *   nodes represent complete words.
 *
 * When to use:
 *   - Prefix-based search (autocomplete, typeahead)
 *   - Dictionary/word validation
 *   - Word search in grids (LC 212)
 *   - Longest common prefix
 *   - Spell checking / auto-correct
 *   - IP routing (longest prefix matching)
 *
 * Key Properties:
 *   - Each node has up to 26 children (for lowercase English letters)
 *   - Common prefixes share the same path → space efficient for similar strings
 *   - Search/insert time depends on word length, NOT dictionary size
 *
 * Applicable Problems:
 *   - LC 208  (Implement Trie)
 *   - LC 211  (Design Add and Search Words — with wildcard '.')
 *   - LC 212  (Word Search II — Trie + backtracking)
 *   - LC 648  (Replace Words — prefix replacement)
 *   - LC 676  (Implement Magic Dictionary)
 *   - LC 720  (Longest Word in Dictionary)
 *   - LC 1268 (Search Suggestions System — autocomplete)
 *
 * TIP: For problems with only lowercase letters, use a children[26] array
 *      for speed. For larger character sets (Unicode), use a HashMap.
 * ============================================================================
 */

package datastructures;

import java.util.ArrayList;
import java.util.List;

/**
 * A Trie (prefix tree) supporting insert, search, prefix matching,
 * wildcard search, and autocomplete.
 *
 * <p>Complexity summary:
 * <ul>
 *   <li>insert:           O(m) time, O(m) space (m = word length)</li>
 *   <li>search:           O(m) time, O(1) space</li>
 *   <li>startsWith:       O(m) time, O(1) space</li>
 *   <li>searchWithWildcard: O(26^d * m) worst case (d = number of dots)</li>
 *   <li>autocomplete:     O(p + k) time (p = prefix length, k = total chars in results)</li>
 * </ul>
 */
public class Trie {

    // ==================== TRIE NODE DEFINITION ====================

    /**
     * A node in the Trie. Each node represents a character position.
     *
     * <p>Design choices:
     * <ul>
     *   <li>{@code children[26]} — fast O(1) lookup, suitable for lowercase letters only</li>
     *   <li>{@code isEndOfWord} — marks whether a complete word ends at this node</li>
     *   <li>{@code word} — (optional) stores the complete word at end-of-word nodes,
     *       useful in problems like LC 212 (Word Search II) to avoid reconstructing words</li>
     * </ul>
     *
     * TIP: For larger character sets, replace children[26] with a
     *      HashMap&lt;Character, TrieNode&gt; for flexibility.
     */
    static class TrieNode {
        TrieNode[] children;
        boolean isEndOfWord;
        String word; // Optional: stores the complete word (useful for LC 212)

        TrieNode() {
            this.children = new TrieNode[26]; // 26 lowercase English letters
            this.isEndOfWord = false;
            this.word = null;
        }
    }

    /** Root of the Trie. The root node itself doesn't store a character. */
    private final TrieNode root;

    /**
     * Constructs an empty Trie.
     *
     * Time:  O(1)
     * Space: O(1) — only the root node is created
     */
    public Trie() {
        this.root = new TrieNode();
    }

    // ==================== INSERT ====================

    /**
     * Inserts a word into the Trie.
     *
     * <p>Traverses the Trie character by character, creating new nodes
     * as needed. Marks the last node as an end-of-word.
     *
     * <p>Applicable problems: LC 208 (Implement Trie — Prefix Tree)
     *
     * @param word the word to insert (assumed lowercase English letters)
     *
     * Time:  O(m) — where m is the length of the word
     * Space: O(m) — worst case, creates m new nodes if no prefix exists
     */
    public void insert(String word) {
        TrieNode current = root;

        for (char c : word.toCharArray()) {
            int index = c - 'a'; // Map character to array index (0-25)

            // Create a new node if this character path doesn't exist
            if (current.children[index] == null) {
                current.children[index] = new TrieNode();
            }

            current = current.children[index];
        }

        // Mark the end of the word
        current.isEndOfWord = true;
        current.word = word; // Store the complete word (optional, useful for some problems)
    }

    // ==================== SEARCH (EXACT MATCH) ====================

    /**
     * Returns true if the word is in the Trie (exact match).
     *
     * <p>Traverses the Trie and checks that:
     * <ol>
     *   <li>Every character has a corresponding child node.</li>
     *   <li>The final node is marked as end-of-word.</li>
     * </ol>
     *
     * <p>Applicable problems: LC 208 (Implement Trie — Prefix Tree)
     *
     * @param word the word to search for
     * @return true if the exact word exists in the Trie
     *
     * Time:  O(m) — where m is the length of the word
     * Space: O(1) — no extra space beyond the pointer
     *
     * TIP: search("app") returns false if only "apple" was inserted.
     *      Use startsWith("app") for prefix matching.
     */
    public boolean search(String word) {
        TrieNode node = traverseTo(word);
        // Must reach a node AND that node must be marked as end-of-word
        return node != null && node.isEndOfWord;
    }

    // ==================== PREFIX MATCH (startsWith) ====================

    /**
     * Returns true if any word in the Trie starts with the given prefix.
     *
     * <p>Same as search, but does NOT require the end node to be
     * marked as end-of-word — just reaching the node is sufficient.
     *
     * <p>Applicable problems: LC 208 (Implement Trie — Prefix Tree),
     * LC 648 (Replace Words)
     *
     * @param prefix the prefix to check
     * @return true if any word in the Trie has this prefix
     *
     * Time:  O(m) — where m is the length of the prefix
     * Space: O(1)
     */
    public boolean startsWith(String prefix) {
        return traverseTo(prefix) != null;
    }

    // ==================== WILDCARD SEARCH ====================

    /**
     * Searches the Trie where '.' matches any single character.
     *
     * <p>Uses recursive DFS. For regular characters, follow the specific
     * child. For '.', try all 26 possible children.
     *
     * <p>Applicable problems: LC 211 (Design Add and Search Words Data Structure)
     *
     * <pre>
     * Example:
     *   insert("bad"), insert("dad"), insert("mad")
     *   searchWithWildcard("b.d") → true  (matches "bad")
     *   searchWithWildcard(".ad") → true  (matches "bad", "dad", "mad")
     *   searchWithWildcard("...") → true  (matches all 3-letter words)
     *   searchWithWildcard("b..") → true  (matches "bad")
     * </pre>
     *
     * @param word the word to search, may contain '.' wildcards
     * @return true if any word matches the pattern
     *
     * Time:  O(26^d * m) — worst case, where d = number of '.' characters
     *        In practice, much faster due to pruning.
     * Space: O(m) — recursion stack depth equals word length
     */
    public boolean searchWithWildcard(String word) {
        return searchWildcardHelper(word, 0, root);
    }

    /**
     * Recursive helper for wildcard search.
     *
     * @param word  the pattern to match
     * @param index current character position in the pattern
     * @param node  current Trie node
     * @return true if a match is found from this point
     */
    private boolean searchWildcardHelper(String word, int index, TrieNode node) {
        // Base case: we've matched all characters
        if (index == word.length()) {
            return node.isEndOfWord;
        }

        char c = word.charAt(index);

        if (c == '.') {
            // Wildcard: try ALL possible children
            for (int i = 0; i < 26; i++) {
                if (node.children[i] != null
                        && searchWildcardHelper(word, index + 1, node.children[i])) {
                    return true;
                }
            }
            return false; // No child matched
        } else {
            // Regular character: follow the specific child
            int childIndex = c - 'a';
            if (node.children[childIndex] == null) {
                return false; // Character path doesn't exist
            }
            return searchWildcardHelper(word, index + 1, node.children[childIndex]);
        }
    }

    // ==================== AUTOCOMPLETE (FIND ALL WORDS WITH PREFIX) ====================

    /**
     * Returns all words in the Trie that start with the given prefix.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>Traverse to the node representing the end of the prefix.</li>
     *   <li>From that node, perform DFS to find all end-of-word nodes.</li>
     *   <li>Collect and return all complete words found.</li>
     * </ol>
     *
     * <p>Applicable problems: LC 1268 (Search Suggestions System),
     * LC 642 (Design Search Autocomplete System)
     *
     * @param prefix the prefix to search for
     * @return list of all words starting with the given prefix
     *
     * Time:  O(p + k) — p = prefix length to traverse, k = total characters
     *        in all matching words (DFS exploration)
     * Space: O(m + r) — m = max word length (recursion stack), r = result size
     */
    public List<String> findAllWordsWithPrefix(String prefix) {
        List<String> results = new ArrayList<>();
        TrieNode prefixNode = traverseTo(prefix);

        if (prefixNode == null) {
            return results; // No words with this prefix
        }

        // DFS from the prefix node to collect all words
        collectWords(prefixNode, new StringBuilder(prefix), results);

        return results;
    }

    /**
     * DFS helper to collect all words from a given node.
     *
     * @param node    current Trie node
     * @param current the string built so far
     * @param results list to add complete words to
     */
    private void collectWords(TrieNode node, StringBuilder current, List<String> results) {
        if (node.isEndOfWord) {
            results.add(current.toString());
        }

        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                current.append((char) ('a' + i));
                collectWords(node.children[i], current, results);
                current.deleteCharAt(current.length() - 1); // Backtrack
            }
        }
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Traverses the Trie to the node corresponding to the last character
     * of the given string. Returns null if the path doesn't exist.
     *
     * <p>This is a shared helper used by search() and startsWith().
     *
     * @param str the string to traverse
     * @return the node at the end of the path, or null
     *
     * Time:  O(m) — where m is the length of the string
     * Space: O(1)
     */
    private TrieNode traverseTo(String str) {
        TrieNode current = root;

        for (char c : str.toCharArray()) {
            int index = c - 'a';
            if (current.children[index] == null) {
                return null; // Path doesn't exist
            }
            current = current.children[index];
        }

        return current;
    }

    /**
     * Returns the root of the Trie (useful for external traversal,
     * e.g., in Word Search II where you traverse the Trie alongside a grid).
     *
     * @return the root TrieNode
     */
    public TrieNode getRoot() {
        return root;
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates Trie operations with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== TRIE (PREFIX TREE) ==========\n");

        Trie trie = new Trie();

        // --- Insert words ---
        System.out.println("--- Inserting words ---");
        String[] words = {"apple", "app", "application", "apt", "bat", "bad", "badge", "banner"};
        for (String word : words) {
            trie.insert(word);
            System.out.println("  Inserted: " + word);
        }
        System.out.println();

        // --- Search (exact match) ---
        System.out.println("--- Search (exact match) ---");
        System.out.println("  search(\"apple\"):       " + trie.search("apple"));       // true
        System.out.println("  search(\"app\"):         " + trie.search("app"));         // true
        System.out.println("  search(\"ap\"):          " + trie.search("ap"));          // false (prefix only)
        System.out.println("  search(\"application\"): " + trie.search("application")); // true
        System.out.println("  search(\"banana\"):      " + trie.search("banana"));      // false
        System.out.println();

        // --- Prefix match (startsWith) ---
        System.out.println("--- Prefix Match (startsWith) ---");
        System.out.println("  startsWith(\"app\"):  " + trie.startsWith("app"));  // true
        System.out.println("  startsWith(\"ap\"):   " + trie.startsWith("ap"));   // true
        System.out.println("  startsWith(\"bat\"):  " + trie.startsWith("bat"));  // true
        System.out.println("  startsWith(\"ban\"):  " + trie.startsWith("ban"));  // true
        System.out.println("  startsWith(\"cat\"):  " + trie.startsWith("cat"));  // false
        System.out.println();

        // --- Wildcard search ---
        System.out.println("--- Wildcard Search (LC 211 pattern) ---");
        System.out.println("  searchWithWildcard(\"b.d\"):   " + trie.searchWithWildcard("b.d"));   // true (bad)
        System.out.println("  searchWithWildcard(\"ba.\"):   " + trie.searchWithWildcard("ba."));   // true (bat, bad)
        System.out.println("  searchWithWildcard(\"....\"):  " + trie.searchWithWildcard("...."));  // false (no 4-letter words ending properly)
        System.out.println("  searchWithWildcard(\"..t\"):   " + trie.searchWithWildcard("..t"));   // true (bat, apt)
        System.out.println("  searchWithWildcard(\"a.p\"):   " + trie.searchWithWildcard("a.p"));   // true (app)
        System.out.println();

        // --- Autocomplete ---
        System.out.println("--- Autocomplete (findAllWordsWithPrefix) ---");
        System.out.println("  prefix \"app\": " + trie.findAllWordsWithPrefix("app"));
        // Expected: [app, apple, application]
        System.out.println("  prefix \"ba\":  " + trie.findAllWordsWithPrefix("ba"));
        // Expected: [bad, badge, banner, bat]
        System.out.println("  prefix \"z\":   " + trie.findAllWordsWithPrefix("z"));
        // Expected: []
        System.out.println("  prefix \"\":    " + trie.findAllWordsWithPrefix(""));
        // Expected: all words
    }
}
