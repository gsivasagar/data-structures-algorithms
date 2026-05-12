/*
 * ============================================================================
 * JAVA COLLECTIONS CHEATSHEET — Coding Interview Reference
 * ============================================================================
 *
 * This file is a comprehensive reference for Java collections commonly used
 * in coding interviews. Each section covers:
 *   - API methods with examples
 *   - Common interview patterns using that data structure
 *   - Time complexity for all operations
 *   - Gotchas and tips
 *
 * ============================================================================
 * COMPLEXITY TABLE — Common Operations
 * ============================================================================
 *
 * | Data Structure   | Add/Insert | Remove   | Search/Contains | Peek/Get |
 * |------------------|------------|----------|-----------------|----------|
 * | ArrayList        | O(1) amor. | O(n)     | O(n)            | O(1)     |
 * | LinkedList       | O(1)       | O(1)*    | O(n)            | O(n)     |
 * | HashMap          | O(1) avg   | O(1) avg | O(1) avg        | O(1) avg |
 * | HashSet          | O(1) avg   | O(1) avg | O(1) avg        | N/A      |
 * | TreeMap          | O(log n)   | O(log n) | O(log n)        | O(log n) |
 * | TreeSet          | O(log n)   | O(log n) | O(log n)        | O(log n) |
 * | PriorityQueue    | O(log n)   | O(log n) | O(n)            | O(1)     |
 * | ArrayDeque       | O(1) amor. | O(1)     | O(n)            | O(1)     |
 * | Stack (legacy)   | O(1)       | O(1)     | O(n)            | O(1)     |
 *
 * * LinkedList remove is O(1) only if you have a reference to the node.
 *   remove(Object) is O(n) because it requires linear search.
 *
 * TIP: PriorityQueue.remove(Object) is O(n) — it does a linear scan.
 *      PriorityQueue does NOT support efficient decrease-key.
 *
 * ============================================================================
 * COMMON GOTCHAS
 * ============================================================================
 *
 * 1. Integer cache: == works for -128 to 127, use .equals() for larger values.
 *    Integer a = 200; Integer b = 200; a == b → false! a.equals(b) → true.
 *
 * 2. Mutable keys in HashMap: If you modify an object after using it as a
 *    HashMap key, the map won't be able to find it (hash changed).
 *
 * 3. ConcurrentModificationException: Don't modify a collection while
 *    iterating over it with a for-each loop. Use Iterator.remove() instead.
 *
 * 4. Arrays.asList() returns a FIXED-SIZE list. Cannot add/remove elements.
 *    Use new ArrayList<>(Arrays.asList(...)) for a mutable list.
 *
 * 5. PriorityQueue is NOT sorted when iterated. Only poll() returns in order.
 *
 * 6. Comparator subtraction overflow: (a - b) can overflow for large values.
 *    Always use Integer.compare(a, b) instead.
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Comprehensive Java collections cheatsheet for coding interviews.
 * Each section demonstrates API usage, common patterns, and gotchas.
 */
public class JavaCollections {

    // ==================== PRIORITY QUEUE (HEAP) ====================

    /**
     * Demonstrates PriorityQueue (Heap) usage and patterns.
     *
     * <p>Key facts:
     * <ul>
     *   <li>Default is MIN-HEAP (smallest element at top).</li>
     *   <li>offer/poll/peek: O(log n), O(log n), O(1)</li>
     *   <li>remove(Object): O(n) — linear scan!</li>
     *   <li>Backed by a dynamic array (binary heap).</li>
     *   <li>NOT thread-safe. Use PriorityBlockingQueue for threads.</li>
     * </ul>
     *
     * TIP: PriorityQueue does NOT support decrease-key efficiently.
     *      Workaround: add the updated element and lazily skip stale entries.
     */
    public static void demoPriorityQueue() {
        System.out.println("=== PRIORITY QUEUE (HEAP) ===\n");

        // --- Min-Heap (default) ---
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        minHeap.offer(5);
        minHeap.offer(1);
        minHeap.offer(3);
        System.out.println("Min-Heap peek: " + minHeap.peek());     // 1
        System.out.println("Min-Heap poll: " + minHeap.poll());      // 1
        System.out.println("Min-Heap after poll: " + minHeap);       // [3, 5]

        // --- Max-Heap ---
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
        maxHeap.offer(5);
        maxHeap.offer(1);
        maxHeap.offer(3);
        System.out.println("Max-Heap peek: " + maxHeap.peek());     // 5

        // --- Custom comparator (e.g., sort int[] by second element) ---
        // Common for problems like: merge K sorted lists, closest points
        PriorityQueue<int[]> customHeap = new PriorityQueue<>((a, b) -> a[1] - b[1]);
        customHeap.offer(new int[]{0, 5});
        customHeap.offer(new int[]{1, 2});
        customHeap.offer(new int[]{2, 8});
        System.out.println("Custom Heap peek[1]: " + customHeap.peek()[1]); // 2

        // --- Top-K Pattern ---
        // To find K largest elements: use a MIN-HEAP of size K
        // Smallest of the K largest is at the top — easy to compare and evict
        System.out.println("\n--- Top-K Pattern (K=3 largest) ---");
        int[] nums = {3, 1, 5, 12, 2, 11, 7};
        int k = 3;
        PriorityQueue<Integer> topK = new PriorityQueue<>(); // Min-heap of size K
        for (int num : nums) {
            topK.offer(num);
            if (topK.size() > k) {
                topK.poll(); // Remove the smallest — keeps K largest
            }
        }
        System.out.println("Top " + k + " largest: " + topK); // [7, 12, 11]
        System.out.println("Kth largest: " + topK.peek());     // 7

        // --- Merge K Sorted Lists Pattern ---
        // Use a min-heap to always process the smallest element across K lists
        // Common methods: offer(element), poll(), peek(), size(), isEmpty()
        System.out.println("\n--- Common methods ---");
        PriorityQueue<Integer> pq = new PriorityQueue<>(Arrays.asList(4, 2, 7, 1));
        System.out.println("size(): " + pq.size());         // 4
        System.out.println("peek(): " + pq.peek());         // 1
        System.out.println("poll(): " + pq.poll());         // 1
        System.out.println("isEmpty(): " + pq.isEmpty());   // false
        System.out.println("contains(7): " + pq.contains(7)); // true (but O(n)!)
        System.out.println();
    }

    // ==================== HASHMAP / HASHSET ====================

    /**
     * Demonstrates HashMap and HashSet usage and patterns.
     *
     * <p>Key facts:
     * <ul>
     *   <li>Average O(1) for get, put, containsKey, remove.</li>
     *   <li>Worst case O(n) when all keys hash to same bucket (rare with good hash).</li>
     *   <li>Java 8+: buckets use red-black trees for collision chains > 8 → O(log n) worst.</li>
     *   <li>NOT ordered. Use LinkedHashMap for insertion order, TreeMap for sorted order.</li>
     * </ul>
     */
    public static void demoHashMap() {
        System.out.println("=== HASHMAP / HASHSET ===\n");

        // --- Useful HashMap methods ---
        Map<String, Integer> map = new HashMap<>();
        map.put("apple", 3);
        map.put("banana", 5);

        // getOrDefault — avoids null checks
        int count = map.getOrDefault("cherry", 0); // 0
        System.out.println("getOrDefault('cherry', 0): " + count);

        // putIfAbsent — only adds if key is not already present
        map.putIfAbsent("apple", 10); // Does NOT overwrite (apple already exists)
        System.out.println("After putIfAbsent('apple', 10): " + map.get("apple")); // Still 3

        // merge — combine values with a function
        map.merge("apple", 2, Integer::sum); // apple = 3 + 2 = 5
        System.out.println("After merge('apple', 2, sum): " + map.get("apple")); // 5

        // compute — compute a new value from key and existing value
        map.compute("banana", (key, val) -> val == null ? 1 : val + 1); // 5 + 1 = 6
        System.out.println("After compute('banana'): " + map.get("banana")); // 6

        // computeIfAbsent — compute only if key is absent (lazy initialization)
        map.computeIfAbsent("cherry", key -> 42);
        System.out.println("computeIfAbsent('cherry'): " + map.get("cherry")); // 42

        // --- Frequency Counting Pattern ---
        System.out.println("\n--- Frequency Counting Pattern ---");
        String word = "mississippi";
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : word.toCharArray()) {
            freq.merge(c, 1, Integer::sum);
            // Equivalent: freq.put(c, freq.getOrDefault(c, 0) + 1);
        }
        System.out.println("Frequency of '" + word + "': " + freq);

        // --- Two Sum Pattern (LC 1) ---
        System.out.println("\n--- Two Sum Pattern (LC 1) ---");
        int[] nums = {2, 7, 11, 15};
        int target = 9;
        Map<Integer, Integer> seen = new HashMap<>(); // value → index
        for (int i = 0; i < nums.length; i++) {
            int complement = target - nums[i];
            if (seen.containsKey(complement)) {
                System.out.println("Two Sum indices: [" + seen.get(complement) + ", " + i + "]");
                break;
            }
            seen.put(nums[i], i);
        }

        // --- Subarray Sum Equals K Pattern (LC 560) ---
        // Uses prefix sum + HashMap to count subarrays with sum = k
        System.out.println("\n--- Subarray Sum Equals K (LC 560) ---");
        int[] arr = {1, 1, 1};
        int kTarget = 2;
        Map<Integer, Integer> prefixCount = new HashMap<>();
        prefixCount.put(0, 1); // Empty prefix has sum 0
        int prefixSum = 0, result = 0;
        for (int num : arr) {
            prefixSum += num;
            // If (prefixSum - k) was seen before, those subarrays sum to k
            result += prefixCount.getOrDefault(prefixSum - kTarget, 0);
            prefixCount.merge(prefixSum, 1, Integer::sum);
        }
        System.out.println("Subarrays with sum " + kTarget + ": " + result); // 2

        // --- LinkedHashMap for LRU Cache (LC 146) ---
        System.out.println("\n--- LinkedHashMap (LRU Cache) ---");
        // accessOrder=true: entries are ordered by access time (LRU → MRU)
        // Override removeEldestEntry to auto-evict when size exceeds capacity
        int capacity = 3;
        LinkedHashMap<Integer, String> lruCache = new LinkedHashMap<>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Integer, String> eldest) {
                return size() > capacity;
            }
        };
        lruCache.put(1, "one");
        lruCache.put(2, "two");
        lruCache.put(3, "three");
        lruCache.get(1);           // Access key 1 → moves to end (most recent)
        lruCache.put(4, "four");   // Evicts key 2 (least recently used)
        System.out.println("LRU Cache: " + lruCache); // {3=three, 1=one, 4=four}

        // --- HashSet ---
        System.out.println("\n--- HashSet ---");
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3, 4, 5));
        System.out.println("contains(3): " + set.contains(3));   // true
        System.out.println("add(6): " + set.add(6));             // true (added)
        System.out.println("add(3): " + set.add(3));             // false (already exists)
        System.out.println("remove(1): " + set.remove(1));       // true
        System.out.println();
    }

    // ==================== TREEMAP / TREESET ====================

    /**
     * Demonstrates TreeMap and TreeSet usage and patterns.
     *
     * <p>Key facts:
     * <ul>
     *   <li>Backed by a Red-Black tree (self-balancing BST).</li>
     *   <li>All operations: O(log n).</li>
     *   <li>Keys are sorted in natural order (or by custom Comparator).</li>
     *   <li>Use when you need ordered operations (floor, ceiling, range queries).</li>
     * </ul>
     *
     * <p>When to use TreeMap vs HashMap:
     * - Need floor/ceiling/range queries → TreeMap
     * - Need ordered iteration → TreeMap
     * - Just need O(1) lookup → HashMap
     */
    public static void demoTreeMap() {
        System.out.println("=== TREEMAP / TREESET ===\n");

        TreeMap<Integer, String> tm = new TreeMap<>();
        tm.put(5, "five");
        tm.put(10, "ten");
        tm.put(15, "fifteen");
        tm.put(20, "twenty");
        tm.put(25, "twenty-five");

        // --- Floor and Ceiling ---
        // floorKey(k): largest key ≤ k (or null)
        // ceilingKey(k): smallest key ≥ k (or null)
        System.out.println("floorKey(12): " + tm.floorKey(12));       // 10
        System.out.println("ceilingKey(12): " + tm.ceilingKey(12));   // 15

        // --- Lower and Higher (strictly less / greater) ---
        // lowerKey(k): largest key < k (strictly less)
        // higherKey(k): smallest key > k (strictly greater)
        System.out.println("lowerKey(15): " + tm.lowerKey(15));       // 10
        System.out.println("higherKey(15): " + tm.higherKey(15));     // 20

        // --- First and Last ---
        System.out.println("firstKey(): " + tm.firstKey());           // 5
        System.out.println("lastKey(): " + tm.lastKey());             // 25

        // --- SubMap, HeadMap, TailMap ---
        // subMap(from, to): keys in [from, to) — from inclusive, to exclusive
        System.out.println("subMap(10, 20): " + tm.subMap(10, 20));   // {10=ten, 15=fifteen}
        // headMap(to): keys < to
        System.out.println("headMap(15): " + tm.headMap(15));         // {5=five, 10=ten}
        // tailMap(from): keys ≥ from
        System.out.println("tailMap(15): " + tm.tailMap(15));         // {15=fifteen, 20=twenty, 25=twenty-five}

        // --- Interval-based problems with TreeMap ---
        // Example: Find the interval containing a point
        // Use floorKey to find the interval that starts at or before the point
        System.out.println("\n--- Interval lookup with TreeMap ---");
        TreeMap<Integer, Integer> intervals = new TreeMap<>();
        // Intervals: [1,3], [5,8], [10,15]
        intervals.put(1, 3);
        intervals.put(5, 8);
        intervals.put(10, 15);

        int point = 6;
        Integer start = intervals.floorKey(point);
        if (start != null && intervals.get(start) >= point) {
            System.out.println(point + " is in interval [" + start + "," + intervals.get(start) + "]");
        }
        // Output: 6 is in interval [5,8]

        // --- TreeSet ---
        System.out.println("\n--- TreeSet ---");
        TreeSet<Integer> ts = new TreeSet<>(Arrays.asList(5, 10, 15, 20, 25));
        System.out.println("floor(12): " + ts.floor(12));       // 10
        System.out.println("ceiling(12): " + ts.ceiling(12));   // 15
        System.out.println("lower(15): " + ts.lower(15));       // 10
        System.out.println("higher(15): " + ts.higher(15));     // 20
        System.out.println("first(): " + ts.first());           // 5
        System.out.println("last(): " + ts.last());             // 25
        System.out.println("subSet(10, 20): " + ts.subSet(10, 20)); // [10, 15]
        System.out.println();
    }

    // ==================== ARRAYDEQUE (STACK AND QUEUE) ====================

    /**
     * Demonstrates ArrayDeque as both Stack and Queue.
     *
     * <p>Key facts:
     * <ul>
     *   <li>Prefer ArrayDeque over Stack class (Stack extends Vector → synchronized overhead).</li>
     *   <li>Prefer ArrayDeque over LinkedList for queue (better cache locality, no node overhead).</li>
     *   <li>Does NOT allow null elements (unlike LinkedList).</li>
     *   <li>Not thread-safe.</li>
     * </ul>
     *
     * <p>As Stack: push(), pop(), peek() — all operate on the FRONT (head).
     * <p>As Queue: offer() adds to TAIL, poll()/peek() operate on HEAD.
     */
    public static void demoArrayDeque() {
        System.out.println("=== ARRAYDEQUE (STACK & QUEUE) ===\n");

        // --- As Stack (LIFO) ---
        System.out.println("--- As Stack (LIFO) ---");
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        stack.push(1);   // Push to top (front)
        stack.push(2);
        stack.push(3);
        System.out.println("Stack: " + stack);          // [3, 2, 1] — top is 3
        System.out.println("peek(): " + stack.peek());  // 3 (does not remove)
        System.out.println("pop(): " + stack.pop());     // 3 (removes top)
        System.out.println("After pop: " + stack);       // [2, 1]

        // --- As Queue (FIFO) ---
        System.out.println("\n--- As Queue (FIFO) ---");
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.offer(1);  // Add to tail
        queue.offer(2);
        queue.offer(3);
        System.out.println("Queue: " + queue);           // [1, 2, 3] — head is 1
        System.out.println("peek(): " + queue.peek());   // 1 (front of queue)
        System.out.println("poll(): " + queue.poll());    // 1 (removes front)
        System.out.println("After poll: " + queue);       // [2, 3]

        // --- As Deque (Double-ended) ---
        System.out.println("\n--- As Deque (Double-ended) ---");
        ArrayDeque<Integer> deque = new ArrayDeque<>();
        deque.offerFirst(2);  // Add to front
        deque.offerLast(3);   // Add to back
        deque.offerFirst(1);  // Add to front
        System.out.println("Deque: " + deque);                  // [1, 2, 3]
        System.out.println("peekFirst(): " + deque.peekFirst()); // 1
        System.out.println("peekLast(): " + deque.peekLast());   // 3
        System.out.println("pollFirst(): " + deque.pollFirst()); // 1
        System.out.println("pollLast(): " + deque.pollLast());   // 3
        System.out.println("After ops: " + deque);               // [2]

        // TIP: Why prefer ArrayDeque over Stack?
        // 1. Stack extends Vector (synchronized — unnecessary overhead).
        // 2. Stack allows random access via get(index) — violates stack abstraction.
        // 3. ArrayDeque is faster and cleaner.
        System.out.println();
    }

    // ==================== ARRAYS UTILITY METHODS ====================

    /**
     * Demonstrates Arrays utility methods commonly used in interviews.
     */
    public static void demoArraysUtility() {
        System.out.println("=== ARRAYS UTILITY METHODS ===\n");

        // --- Arrays.sort() ---
        int[] arr = {5, 3, 8, 1, 2};
        Arrays.sort(arr);
        System.out.println("Sorted: " + Arrays.toString(arr)); // [1, 2, 3, 5, 8]

        // Sort a range [fromIndex, toIndex)
        int[] arr2 = {5, 3, 8, 1, 2};
        Arrays.sort(arr2, 1, 4); // Sort indices 1..3
        System.out.println("Partial sort: " + Arrays.toString(arr2)); // [5, 1, 3, 8, 2]

        // Custom comparator (requires Integer[], not int[])
        Integer[] boxed = {5, 3, 8, 1, 2};
        Arrays.sort(boxed, (a, b) -> b - a); // Descending
        System.out.println("Descending: " + Arrays.toString(boxed)); // [8, 5, 3, 2, 1]

        // Sort 2D array by first element, break ties by second
        int[][] intervals = {{3, 4}, {1, 2}, {1, 5}, {2, 3}};
        Arrays.sort(intervals, (a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        System.out.println("Sorted intervals: " + Arrays.deepToString(intervals));
        // [[1,2], [1,5], [2,3], [3,4]]

        // --- Arrays.binarySearch() ---
        // Array MUST be sorted first!
        int[] sorted = {1, 3, 5, 7, 9};
        int idx = Arrays.binarySearch(sorted, 5);
        System.out.println("\nbinarySearch(5) index: " + idx); // 2
        int notFound = Arrays.binarySearch(sorted, 6);
        System.out.println("binarySearch(6) index: " + notFound);
        // Returns -(insertion point) - 1 = -4
        // TIP: insertion point = index where 6 would be inserted = 3

        // --- Arrays.fill() ---
        int[] filled = new int[5];
        Arrays.fill(filled, -1);
        System.out.println("\nfilled: " + Arrays.toString(filled)); // [-1, -1, -1, -1, -1]

        // Fill a range
        Arrays.fill(filled, 1, 4, 0);
        System.out.println("partial fill: " + Arrays.toString(filled)); // [-1, 0, 0, 0, -1]

        // --- Arrays.copyOfRange() ---
        int[] original = {1, 2, 3, 4, 5};
        int[] copy = Arrays.copyOfRange(original, 1, 4); // [fromIndex, toIndex)
        System.out.println("\ncopyOfRange(1,4): " + Arrays.toString(copy)); // [2, 3, 4]

        // --- Other useful methods ---
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        System.out.println("\nArrays.equals: " + Arrays.equals(a1, a2)); // true
        System.out.println("Arrays.toString: " + Arrays.toString(a1));   // [1, 2, 3]
        System.out.println();
    }

    // ==================== COLLECTIONS UTILITY METHODS ====================

    /**
     * Demonstrates Collections utility methods commonly used in interviews.
     */
    public static void demoCollectionsUtility() {
        System.out.println("=== COLLECTIONS UTILITY METHODS ===\n");

        List<Integer> list = new ArrayList<>(Arrays.asList(5, 3, 8, 1, 2));

        // --- Collections.sort() ---
        Collections.sort(list);
        System.out.println("Sorted: " + list); // [1, 2, 3, 5, 8]

        // With custom comparator (descending)
        Collections.sort(list, Collections.reverseOrder());
        System.out.println("Descending: " + list); // [8, 5, 3, 2, 1]

        // --- Collections.reverse() ---
        Collections.reverse(list);
        System.out.println("Reversed: " + list); // [1, 2, 3, 5, 8]

        // --- Collections.swap() ---
        Collections.swap(list, 0, 4);
        System.out.println("Swapped(0,4): " + list); // [8, 2, 3, 5, 1]

        // --- Collections.min() / max() ---
        System.out.println("min: " + Collections.min(list)); // 1
        System.out.println("max: " + Collections.max(list)); // 8

        // --- Collections.frequency() ---
        List<Integer> withDups = Arrays.asList(1, 2, 2, 3, 3, 3);
        System.out.println("frequency(3): " + Collections.frequency(withDups, 3)); // 3

        // --- Collections.unmodifiableList() ---
        // Wrap a list to make it read-only
        List<Integer> readOnly = Collections.unmodifiableList(list);
        // readOnly.add(10); // Throws UnsupportedOperationException

        // --- Collections.singletonList() ---
        // Creates an immutable list with exactly one element
        List<String> single = Collections.singletonList("hello");
        System.out.println("singletonList: " + single); // [hello]

        // --- Collections.nCopies() ---
        List<Integer> zeros = Collections.nCopies(5, 0);
        System.out.println("nCopies(5, 0): " + zeros); // [0, 0, 0, 0, 0]
        System.out.println();
    }

    // ==================== STRING MANIPULATION ====================

    /**
     * Demonstrates String, StringBuilder, and Character methods for interviews.
     *
     * TIP: StringBuilder vs String concatenation:
     *   - String concatenation in a loop: O(n^2) — creates new String each time.
     *   - StringBuilder.append(): O(1) amortized — O(n) total.
     *   - ALWAYS use StringBuilder inside loops!
     */
    public static void demoStringManipulation() {
        System.out.println("=== STRING MANIPULATION ===\n");

        // --- StringBuilder ---
        System.out.println("--- StringBuilder ---");
        StringBuilder sb = new StringBuilder("Hello");
        sb.append(" World");                           // "Hello World"
        sb.insert(5, ",");                             // "Hello, World"
        sb.delete(5, 6);                               // "Hello World" (delete comma)
        sb.reverse();                                  // "dlroW olleH"
        System.out.println("reversed: " + sb.toString());
        sb.reverse();                                  // Back to "Hello World"
        System.out.println("charAt(0): " + sb.charAt(0));  // 'H'
        System.out.println("length: " + sb.length());      // 11
        sb.setCharAt(0, 'h');                          // "hello World"
        System.out.println("after setCharAt: " + sb);
        sb.deleteCharAt(sb.length() - 1);              // "hello Worl"
        System.out.println("after deleteCharAt: " + sb);

        // --- String methods ---
        System.out.println("\n--- String methods ---");
        String s = "Hello, World!";
        System.out.println("charAt(0): " + s.charAt(0));           // 'H'
        System.out.println("substring(0,5): " + s.substring(0, 5));// "Hello"
        System.out.println("indexOf('World'): " + s.indexOf("World")); // 7
        System.out.println("contains('World'): " + s.contains("World")); // true
        System.out.println("startsWith('Hello'): " + s.startsWith("Hello")); // true
        System.out.println("toLowerCase: " + s.toLowerCase());
        System.out.println("toUpperCase: " + s.toUpperCase());
        System.out.println("trim: '" + "  hi  ".trim() + "'");     // 'hi'
        System.out.println("replace: " + s.replace(',', ';'));     // "Hello; World!"

        // toCharArray — for in-place modification
        char[] chars = s.toCharArray();
        chars[0] = 'h';
        System.out.println("toCharArray modified: " + new String(chars)); // "hello, World!"

        // split
        String csv = "apple,banana,cherry";
        String[] parts = csv.split(",");
        System.out.println("split: " + Arrays.toString(parts)); // [apple, banana, cherry]

        // String.valueOf — convert other types to String
        System.out.println("valueOf(123): " + String.valueOf(123));
        System.out.println("valueOf(chars): " + String.valueOf(new char[]{'a', 'b', 'c'}));

        // --- Character methods ---
        System.out.println("\n--- Character methods ---");
        System.out.println("isLetterOrDigit('a'): " + Character.isLetterOrDigit('a'));   // true
        System.out.println("isLetterOrDigit('1'): " + Character.isLetterOrDigit('1'));   // true
        System.out.println("isLetterOrDigit(' '): " + Character.isLetterOrDigit(' '));   // false
        System.out.println("isLetter('a'): " + Character.isLetter('a'));                 // true
        System.out.println("isDigit('5'): " + Character.isDigit('5'));                   // true
        System.out.println("toLowerCase('A'): " + Character.toLowerCase('A'));           // 'a'
        System.out.println("toUpperCase('a'): " + Character.toUpperCase('a'));           // 'A'
        System.out.println("isUpperCase('A'): " + Character.isUpperCase('A'));           // true
        System.out.println("isLowerCase('a'): " + Character.isLowerCase('a'));           // true

        // TIP: Convert char digit to int
        char digit = '7';
        int val = digit - '0'; // 7
        System.out.println("'7' - '0' = " + val);

        // TIP: Convert char letter to 0-based index
        char letter = 'c';
        int index = letter - 'a'; // 2
        System.out.println("'c' - 'a' = " + index);
        System.out.println();
    }

    // ==================== COMMON GOTCHAS ====================

    /**
     * Demonstrates common gotchas that trip up interviewees.
     */
    public static void demoGotchas() {
        System.out.println("=== COMMON GOTCHAS ===\n");

        // --- Integer cache (-128 to 127) ---
        System.out.println("--- Integer cache ---");
        Integer a = 127, b = 127;
        System.out.println("127 == 127: " + (a == b));     // true (cached)
        Integer c = 200, d = 200;
        System.out.println("200 == 200: " + (c == d));     // false! (not cached)
        System.out.println("200.equals(200): " + c.equals(d)); // true (correct way)
        // TIP: ALWAYS use .equals() for Integer comparison!

        // --- Arrays.asList() returns fixed-size list ---
        System.out.println("\n--- Arrays.asList() ---");
        List<Integer> fixedList = Arrays.asList(1, 2, 3);
        // fixedList.add(4); // Throws UnsupportedOperationException!
        List<Integer> mutableList = new ArrayList<>(Arrays.asList(1, 2, 3));
        mutableList.add(4); // Works!
        System.out.println("Mutable list: " + mutableList); // [1, 2, 3, 4]

        // --- Comparator overflow ---
        System.out.println("\n--- Comparator overflow ---");
        // BAD: (a, b) -> a - b can overflow when a=Integer.MAX_VALUE, b=-1
        // GOOD: Integer.compare(a, b)
        int x = Integer.MAX_VALUE, y = -1;
        System.out.println("MAX_VALUE - (-1) = " + (x - y)); // Overflow! Negative number
        System.out.println("Integer.compare: " + Integer.compare(x, y)); // 1 (correct)

        // --- List.of() is immutable (Java 9+) ---
        // List<Integer> immutable = List.of(1, 2, 3);
        // immutable.add(4); // UnsupportedOperationException

        // --- String equality ---
        System.out.println("\n--- String equality ---");
        String s1 = "hello";
        String s2 = "hello";
        String s3 = new String("hello");
        System.out.println("s1 == s2: " + (s1 == s2));       // true (string pool)
        System.out.println("s1 == s3: " + (s1 == s3));       // false (new object)
        System.out.println("s1.equals(s3): " + s1.equals(s3)); // true (correct way)
        System.out.println();
    }

    // ==================== MAIN — DEMONSTRATE ALL SECTIONS ====================

    /**
     * Runs all demonstrations showing each collection's usage patterns.
     */
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║     JAVA COLLECTIONS CHEATSHEET FOR INTERVIEWS  ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        demoPriorityQueue();
        demoHashMap();
        demoTreeMap();
        demoArrayDeque();
        demoArraysUtility();
        demoCollectionsUtility();
        demoStringManipulation();
        demoGotchas();

        System.out.println("=== QUICK REFERENCE ===\n");
        System.out.println("PriorityQueue: offer O(log n) | poll O(log n) | peek O(1) | remove(obj) O(n)");
        System.out.println("HashMap:       put O(1)       | remove O(1)   | get O(1)  | containsKey O(1)");
        System.out.println("TreeMap:       put O(log n)   | remove O(logn)| get O(logn)| floor/ceiling O(logn)");
        System.out.println("ArrayDeque:    push/offer O(1)| pop/poll O(1) | peek O(1) | contains O(n)");
        System.out.println("HashSet:       add O(1)       | remove O(1)   | contains O(1)");
        System.out.println("TreeSet:       add O(log n)   | remove O(logn)| contains O(logn) | floor/ceiling O(logn)");
    }
}
