# 📚 Data Structures & Algorithms — Interview Preparation (Java)

A battle-tested collection of **24 self-contained Java template files** covering every major data structure, algorithm, and pattern you'll face in coding interviews. Each file is documented to the teeth — Javadoc, complexity analysis, inline tips, and runnable examples — so you spend less time searching and more time solving.

---

## 🎯 What Makes This Repo Different

Every file follows a strict format designed for **speed during prep**:

| Feature                        | What it looks like                                                     |
|--------------------------------|------------------------------------------------------------------------|
| **Javadoc on every method**    | `@param`, `@return`, Time/Space complexity                             |
| **`// TIP:` annotations**     | Interview gotchas flagged right where they matter                      |
| **`Pattern: LC XXX` labels**  | Know exactly which LeetCode problems use each template                 |
| **Comparison tables**          | "When to use X vs Y" decision guides (BFS vs Dijkstra, Kahn's vs DFS) |
| **`main()` with examples**    | Compile & run any file to see every pattern in action                  |
| **Copy-paste ready**           | Each method is self-contained — grab only what you need                |

---

## 📂 Repository Map

```
data-structures-algorithms/
│
├── cheatsheet/                    ← Start here
│   └── JavaCollections.java          PQ, HashMap, TreeMap, ArrayDeque, gotchas
│
├── datastructures/                ← Core building blocks
│   ├── LinkedListPatterns.java       Reverse, Floyd's cycle, merge, Nth from end
│   ├── MonotonicStructures.java      Next greater, sliding max, histogram
│   ├── Trie.java                     Insert, search, wildcard, autocomplete
│   ├── UnionFind.java                Union by rank, path compression, components
│   └── SegmentTree.java              Range query, point update, lazy propagation
│
├── algorithms/                    ← Algorithmic techniques
│   ├── BinarySearch.java             Lower/upper bound, rotated array, search-on-answer
│   ├── TwoPointers.java              Opposite ends, same direction, fast-slow
│   ├── SlidingWindow.java            Fixed window, variable window, HashMap window
│   ├── Sorting.java                  Quick Select, merge sort LL, Dutch Flag
│   ├── Backtracking.java             Permutations, combinations, subsets, N-Queens
│   ├── DynamicProgramming.java       1D/2D DP, knapsack, LCS, LIS, edit distance
│   ├── Greedy.java                   Interval scheduling, jump game, gas station
│   └── BitManipulation.java          Get/set/clear bits, XOR tricks, bitmask subsets
│
├── graph/                         ← Graph algorithms
│   ├── GraphTraversal.java           BFS, DFS, cycle detection, components, grids
│   ├── ShortestPath.java             Dijkstra, Bellman-Ford, K-stops variant
│   ├── TopologicalSort.java          Kahn's, DFS topo, Alien Dictionary
│   └── MinimumSpanningTree.java      Kruskal's (Union-Find), Prim's (PQ)
│
├── tree/                          ← Tree algorithms
│   ├── TreeTraversals.java           In/pre/post (recursive+iterative), BFS, Morris
│   └── TreePatterns.java             LCA, diameter, validate BST, serialize, construct
│
└── patterns/                      ← Cross-cutting problem patterns
    ├── Intervals.java                Merge, insert, intersect, meeting rooms
    ├── Matrix.java                   Spiral, rotate, search 2D, grid BFS/DFS
    ├── StringPatterns.java           KMP, Rabin-Karp, palindromes, anagrams
    └── MathPatterns.java             GCD, sieve, fast power, combinatorics
```

---

## 🚀 Quick Start

### Run any file

Every file is standalone. No build tools required — just `javac` and `java`:

```bash
# From the repo root:
javac graph/GraphTraversal.java && java GraphTraversal
javac algorithms/DynamicProgramming.java && java DynamicProgramming
javac tree/TreePatterns.java && java TreePatterns
```

### Use as a template

1. Open the file for your topic.
2. Find the method matching your problem's pattern (search for `LC XXX`).
3. Read the Javadoc to understand the approach.
4. Copy the method into your solution and adapt.

---

## 📂 Full Repository Index

### 🧱 Data Structures — [`datastructures/`](datastructures/)
*Custom structures Java doesn't give you out of the box.*

| File | Key Patterns | LeetCode |
|------|-------------|----------|
| [`LinkedListPatterns.java`](datastructures/LinkedListPatterns.java) | Reverse, cycle detection (Floyd's), find middle, merge sorted, remove Nth from end, palindrome check | 206, 141, 142, 876, 21, 19, 234 |
| [`MonotonicStructures.java`](datastructures/MonotonicStructures.java) | Next/prev greater/smaller element, sliding window max, largest rectangle in histogram | 496, 503, 739, 239, 84 |
| [`Trie.java`](datastructures/Trie.java) | Insert, search, prefix match, wildcard search, autocomplete | 208, 211, 212, 648 |
| [`UnionFind.java`](datastructures/UnionFind.java) | Union by rank, path compression, connected components, component size | 200, 547, 684, 721, 1971 |
| [`SegmentTree.java`](datastructures/SegmentTree.java) | Sum/min/max range queries, point update, lazy propagation for range updates | 307, 315 |

### ⚙️ Algorithms — [`algorithms/`](algorithms/)
*Reusable algorithmic templates.*

| File | Key Patterns | LeetCode |
|------|-------------|----------|
| [`BinarySearch.java`](algorithms/BinarySearch.java) | Standard, lower/upper bound, rotated array, search on answer, peak element | 704, 34, 33, 81, 153, 875, 162 |
| [`TwoPointers.java`](algorithms/TwoPointers.java) | Opposite ends, same direction, fast-slow, merge sorted | 167, 11, 125, 15, 26, 283, 88, 202 |
| [`SlidingWindow.java`](algorithms/SlidingWindow.java) | Fixed window, variable window (longest/shortest), window with HashMap | 643, 3, 76, 340, 567, 424, 209 |
| [`Sorting.java`](algorithms/Sorting.java) | Quick Select, merge sort for linked list, Dutch National Flag, counting sort, custom comparators | 215, 148, 75, 274, 179 |
| [`Backtracking.java`](algorithms/Backtracking.java) | Permutations, combinations, subsets (with/without dups), N-Queens, word search | 46, 47, 77, 39, 40, 78, 90, 51, 131, 79 |
| [`DynamicProgramming.java`](algorithms/DynamicProgramming.java) | 1D DP, 2D DP, 0/1 knapsack, unbounded knapsack, LCS, LIS, edit distance, space optimization | 70, 198, 322, 300, 62, 72, 1143, 416 |
| [`Greedy.java`](algorithms/Greedy.java) | Interval scheduling, jump game, task scheduler, gas station | 435, 253, 55, 45, 621, 134, 455 |
| [`BitManipulation.java`](algorithms/BitManipulation.java) | Get/set/clear bits, count set bits, single number (XOR), subsets via bitmask | 191, 136, 137, 260, 338 |

### 🔗 Graph — [`graph/`](graph/)

| File | Key Patterns | LeetCode |
|------|-------------|----------|
| [`GraphTraversal.java`](graph/GraphTraversal.java) | BFS (shortest path, multi-source, level order), DFS (recursive, iterative, cycle detection directed/undirected, connected components) | 200, 994, 127, 133, 207, 695 |
| [`ShortestPath.java`](graph/ShortestPath.java) | Dijkstra (PriorityQueue), Bellman-Ford, path reconstruction, cheapest flights within K stops | 743, 787, 1514 |
| [`TopologicalSort.java`](graph/TopologicalSort.java) | Kahn's (BFS), DFS-based, Course Schedule, Alien Dictionary | 207, 210, 269 |
| [`MinimumSpanningTree.java`](graph/MinimumSpanningTree.java) | Kruskal (with UnionFind), Prim (with PriorityQueue), Min Cost Connect Points | 1584, 1135 |

### 🌳 Tree — [`tree/`](tree/)

| File | Key Patterns | LeetCode |
|------|-------------|----------|
| [`TreeTraversals.java`](tree/TreeTraversals.java) | Inorder, preorder, postorder (recursive + iterative), level order, zigzag, Morris traversal | 94, 144, 145, 102, 103 |
| [`TreePatterns.java`](tree/TreePatterns.java) | Max depth, diameter, balanced, LCA (binary tree + BST), path sum, validate BST, Kth smallest, serialize/deserialize, construct from traversals | 104, 100, 572, 226, 110, 543, 112, 113, 236, 235, 98, 230, 297, 105 |

### 🧩 Common Patterns — [`patterns/`](patterns/)

| File | Key Patterns | LeetCode |
|------|-------------|----------|
| [`Intervals.java`](patterns/Intervals.java) | Merge, insert, intersection, non-overlapping, meeting rooms | 56, 57, 986, 435, 252, 253 |
| [`Matrix.java`](patterns/Matrix.java) | Spiral order, rotate 90°, set zeroes, search 2D matrix, DFS/BFS on grid | 54, 48, 73, 74, 240, 200, 695, 1091 |
| [`StringPatterns.java`](patterns/StringPatterns.java) | KMP, Rabin-Karp, palindromes, group anagrams, longest common prefix, atoi | 28, 5, 125, 49, 14, 8 |
| [`MathPatterns.java`](patterns/MathPatterns.java) | GCD/LCM, sieve of Eratosthenes, fast power, modular arithmetic, nCr, happy number | 204, 50, 202 |

### 📋 Cheatsheet — [`cheatsheet/`](cheatsheet/)

| File | What's Inside |
|------|---------------|
| [`JavaCollections.java`](cheatsheet/JavaCollections.java) | PriorityQueue, HashMap/HashSet, TreeMap/TreeSet, ArrayDeque, Arrays/Collections utilities, String manipulation, complexity table, common gotchas |

---

## 🧭 How to Effectively Use This Repository

### Strategy 1: "I have an interview in N weeks"

<details>
<summary><b>📅 5-Week Structured Study Plan</b></summary>

| Week | Focus | Files | Daily Target |
|------|-------|-------|-------------|
| **1** | Foundations | `JavaCollections` → `BinarySearch` → `TwoPointers` → `SlidingWindow` | 1 file/day + 3 LC problems |
| **2** | Core DS | `LinkedListPatterns` → `MonotonicStructures` → `Trie` → `UnionFind` | 1 file/day + 3 LC problems |
| **3** | Algorithms | `Sorting` → `Backtracking` → `DynamicProgramming` → `Greedy` | 1 file/day + 2-3 LC problems |
| **4** | Graphs & Trees | `TreeTraversals` → `TreePatterns` → `GraphTraversal` → `ShortestPath` → `TopologicalSort` | 1 file/day + 2 LC problems |
| **5** | Patterns & Polish | `Intervals` → `Matrix` → `StringPatterns` → `MathPatterns` → `BitManipulation` → `SegmentTree` | 1 file/day + review weak areas |

**Daily routine:**
1. **Morning (30 min)** — Read one template file. Run `main()`. Understand every method.
2. **Afternoon (60-90 min)** — Solve 2-3 LC problems listed in that file *without* looking at the template.
3. **Evening (20 min)** — Compare your solution to the template. Note what you missed.

</details>

<details>
<summary><b>⚡ 2-Week Crash Plan (Top 50 patterns only)</b></summary>

| Day | Topic | File | Must-Solve LeetCode |
|-----|-------|------|---------------------|
| 1 | Binary Search | `BinarySearch.java` | 704, 33, 875 |
| 2 | Two Pointers + Sliding Window | `TwoPointers.java`, `SlidingWindow.java` | 15, 3, 76 |
| 3 | Linked Lists | `LinkedListPatterns.java` | 206, 141, 21 |
| 4 | Trees I | `TreeTraversals.java` | 94, 102, 103 |
| 5 | Trees II | `TreePatterns.java` | 104, 226, 236, 98 |
| 6 | Backtracking | `Backtracking.java` | 46, 78, 39 |
| 7 | **Review Day** | Re-solve any you struggled with | — |
| 8 | Graph BFS/DFS | `GraphTraversal.java` | 200, 994, 207 |
| 9 | Shortest Path + Topo Sort | `ShortestPath.java`, `TopologicalSort.java` | 743, 210 |
| 10 | Dynamic Programming | `DynamicProgramming.java` | 70, 322, 300, 1143 |
| 11 | Greedy + Intervals | `Greedy.java`, `Intervals.java` | 55, 56, 435 |
| 12 | Stacks + Tries | `MonotonicStructures.java`, `Trie.java` | 739, 84, 208 |
| 13 | Matrix + Strings | `Matrix.java`, `StringPatterns.java` | 54, 48, 49 |
| 14 | **Mock Interview Day** | Timed random problems | — |

</details>

### Strategy 2: "I'm stuck on a specific problem"

Use this **pattern recognition flowchart**:

```
What does the problem ask for?
│
├── Shortest path / minimum steps?
│   ├── Unweighted graph? → BFS (GraphTraversal.java)
│   ├── Weighted, no negatives? → Dijkstra (ShortestPath.java)
│   └── Negative weights / K edges? → Bellman-Ford (ShortestPath.java)
│
├── All combinations / permutations / subsets?
│   └── Backtracking.java
│
├── Optimal substructure + overlapping subproblems?
│   └── DynamicProgramming.java
│
├── Sorted array → find target / boundary?
│   └── BinarySearch.java
│
├── Substring / subarray with constraint?
│   ├── Fixed size? → SlidingWindow.java (fixed)
│   └── Variable size? → SlidingWindow.java (variable)
│
├── Tree property (depth, path, LCA)?
│   ├── Traversal order matters? → TreeTraversals.java
│   └── Property computation? → TreePatterns.java
│
├── Connected components / cycle detection?
│   ├── DFS/BFS based? → GraphTraversal.java
│   └── Efficiently merge sets? → UnionFind.java
│
├── Ordering with dependencies?
│   └── TopologicalSort.java
│
├── Next greater / smaller element?
│   └── MonotonicStructures.java
│
├── Intervals (merge, overlap, schedule)?
│   └── Intervals.java
│
└── Pattern matching / string search?
    └── StringPatterns.java
```

### Strategy 3: "I want to master one topic deeply"

For each file, follow this **four-pass method**:

| Pass | Goal | How |
|------|------|-----|
| **1. Read** | Understand the template | Read the header comment, then each method's Javadoc. Run `main()`. |
| **2. Trace** | Build intuition | Pick one method. Trace it by hand on the example input. Draw the state at each step. |
| **3. Solve blind** | Test your understanding | Solve 3-5 LC problems listed in the file **without** looking at the template. |
| **4. Compare** | Fill gaps | Compare your solution to the template. Did you miss an edge case? A TIP? Note it. |

---

## 🔀 Cross-Reference: "Which file do I need?"

### By LeetCode Problem Number

<details>
<summary><b>Click to expand full LeetCode → File mapping (100+ problems)</b></summary>

| LC # | Problem | File |
|------|---------|------|
| 3 | Longest Substring Without Repeating | `SlidingWindow.java` |
| 5 | Longest Palindromic Substring | `StringPatterns.java` |
| 8 | String to Integer (atoi) | `StringPatterns.java` |
| 11 | Container With Most Water | `TwoPointers.java` |
| 14 | Longest Common Prefix | `StringPatterns.java` |
| 15 | 3Sum | `TwoPointers.java` |
| 19 | Remove Nth Node From End | `LinkedListPatterns.java` |
| 21 | Merge Two Sorted Lists | `LinkedListPatterns.java` |
| 26 | Remove Duplicates from Sorted Array | `TwoPointers.java` |
| 28 | Find the Index of First Occurrence | `StringPatterns.java` |
| 33 | Search in Rotated Sorted Array | `BinarySearch.java` |
| 34 | Find First and Last Position | `BinarySearch.java` |
| 39 | Combination Sum | `Backtracking.java` |
| 40 | Combination Sum II | `Backtracking.java` |
| 45 | Jump Game II | `Greedy.java` |
| 46 | Permutations | `Backtracking.java` |
| 47 | Permutations II | `Backtracking.java` |
| 48 | Rotate Image | `Matrix.java` |
| 49 | Group Anagrams | `StringPatterns.java` |
| 50 | Pow(x, n) | `MathPatterns.java` |
| 51 | N-Queens | `Backtracking.java` |
| 54 | Spiral Matrix | `Matrix.java` |
| 55 | Jump Game | `Greedy.java` |
| 56 | Merge Intervals | `Intervals.java` |
| 57 | Insert Interval | `Intervals.java` |
| 62 | Unique Paths | `DynamicProgramming.java` |
| 70 | Climbing Stairs | `DynamicProgramming.java` |
| 72 | Edit Distance | `DynamicProgramming.java` |
| 73 | Set Matrix Zeroes | `Matrix.java` |
| 74 | Search a 2D Matrix | `Matrix.java` |
| 75 | Sort Colors | `Sorting.java` |
| 76 | Minimum Window Substring | `SlidingWindow.java` |
| 77 | Combinations | `Backtracking.java` |
| 78 | Subsets | `Backtracking.java` |
| 79 | Word Search | `Backtracking.java` |
| 81 | Search in Rotated Sorted Array II | `BinarySearch.java` |
| 84 | Largest Rectangle in Histogram | `MonotonicStructures.java` |
| 88 | Merge Sorted Array | `TwoPointers.java` |
| 90 | Subsets II | `Backtracking.java` |
| 94 | Binary Tree Inorder Traversal | `TreeTraversals.java` |
| 98 | Validate Binary Search Tree | `TreePatterns.java` |
| 100 | Same Tree | `TreePatterns.java` |
| 102 | Binary Tree Level Order Traversal | `TreeTraversals.java` |
| 103 | Zigzag Level Order Traversal | `TreeTraversals.java` |
| 104 | Maximum Depth of Binary Tree | `TreePatterns.java` |
| 105 | Construct from Preorder + Inorder | `TreePatterns.java` |
| 110 | Balanced Binary Tree | `TreePatterns.java` |
| 112 | Path Sum | `TreePatterns.java` |
| 113 | Path Sum II | `TreePatterns.java` |
| 125 | Valid Palindrome | `TwoPointers.java` |
| 127 | Word Ladder | `GraphTraversal.java` |
| 131 | Palindrome Partitioning | `Backtracking.java` |
| 133 | Clone Graph | `GraphTraversal.java` |
| 134 | Gas Station | `Greedy.java` |
| 136 | Single Number | `BitManipulation.java` |
| 137 | Single Number II | `BitManipulation.java` |
| 141 | Linked List Cycle | `LinkedListPatterns.java` |
| 142 | Linked List Cycle II | `LinkedListPatterns.java` |
| 144 | Binary Tree Preorder Traversal | `TreeTraversals.java` |
| 145 | Binary Tree Postorder Traversal | `TreeTraversals.java` |
| 148 | Sort List | `Sorting.java` |
| 153 | Find Minimum in Rotated Sorted Array | `BinarySearch.java` |
| 162 | Find Peak Element | `BinarySearch.java` |
| 167 | Two Sum II | `TwoPointers.java` |
| 179 | Largest Number | `Sorting.java` |
| 191 | Number of 1 Bits | `BitManipulation.java` |
| 198 | House Robber | `DynamicProgramming.java` |
| 200 | Number of Islands | `GraphTraversal.java`, `Matrix.java`, `UnionFind.java` |
| 202 | Happy Number | `TwoPointers.java`, `MathPatterns.java` |
| 204 | Count Primes | `MathPatterns.java` |
| 206 | Reverse Linked List | `LinkedListPatterns.java` |
| 207 | Course Schedule | `GraphTraversal.java`, `TopologicalSort.java` |
| 208 | Implement Trie | `Trie.java` |
| 209 | Minimum Size Subarray Sum | `SlidingWindow.java` |
| 210 | Course Schedule II | `TopologicalSort.java` |
| 211 | Design Add and Search Words | `Trie.java` |
| 212 | Word Search II | `Trie.java` |
| 215 | Kth Largest Element | `Sorting.java` |
| 226 | Invert Binary Tree | `TreePatterns.java` |
| 230 | Kth Smallest Element in a BST | `TreePatterns.java` |
| 234 | Palindrome Linked List | `LinkedListPatterns.java` |
| 235 | LCA of a BST | `TreePatterns.java` |
| 236 | LCA of a Binary Tree | `TreePatterns.java` |
| 239 | Sliding Window Maximum | `MonotonicStructures.java` |
| 240 | Search a 2D Matrix II | `Matrix.java` |
| 252 | Meeting Rooms | `Intervals.java` |
| 253 | Meeting Rooms II | `Intervals.java`, `Greedy.java` |
| 260 | Single Number III | `BitManipulation.java` |
| 269 | Alien Dictionary | `TopologicalSort.java` |
| 274 | H-Index | `Sorting.java` |
| 283 | Move Zeroes | `TwoPointers.java` |
| 297 | Serialize and Deserialize Binary Tree | `TreePatterns.java` |
| 300 | Longest Increasing Subsequence | `DynamicProgramming.java` |
| 307 | Range Sum Query - Mutable | `SegmentTree.java` |
| 315 | Count of Smaller Numbers After Self | `SegmentTree.java` |
| 322 | Coin Change | `DynamicProgramming.java` |
| 338 | Counting Bits | `BitManipulation.java` |
| 340 | Longest Substring with At Most K Distinct | `SlidingWindow.java` |
| 416 | Partition Equal Subset Sum | `DynamicProgramming.java` |
| 424 | Longest Repeating Character Replacement | `SlidingWindow.java` |
| 435 | Non-overlapping Intervals | `Intervals.java`, `Greedy.java` |
| 455 | Assign Cookies | `Greedy.java` |
| 496 | Next Greater Element I | `MonotonicStructures.java` |
| 503 | Next Greater Element II | `MonotonicStructures.java` |
| 543 | Diameter of Binary Tree | `TreePatterns.java` |
| 547 | Number of Provinces | `UnionFind.java` |
| 567 | Permutation in String | `SlidingWindow.java` |
| 572 | Subtree of Another Tree | `TreePatterns.java` |
| 621 | Task Scheduler | `Greedy.java` |
| 643 | Maximum Average Subarray I | `SlidingWindow.java` |
| 648 | Replace Words | `Trie.java` |
| 684 | Redundant Connection | `UnionFind.java` |
| 695 | Max Area of Island | `GraphTraversal.java`, `Matrix.java` |
| 704 | Binary Search | `BinarySearch.java` |
| 721 | Accounts Merge | `UnionFind.java` |
| 739 | Daily Temperatures | `MonotonicStructures.java` |
| 743 | Network Delay Time | `ShortestPath.java` |
| 787 | Cheapest Flights Within K Stops | `ShortestPath.java` |
| 875 | Koko Eating Bananas | `BinarySearch.java` |
| 876 | Middle of the Linked List | `LinkedListPatterns.java` |
| 986 | Interval List Intersections | `Intervals.java` |
| 994 | Rotting Oranges | `GraphTraversal.java` |
| 1091 | Shortest Path in Binary Matrix | `Matrix.java` |
| 1135 | Connecting Cities With Min Cost | `MinimumSpanningTree.java` |
| 1143 | Longest Common Subsequence | `DynamicProgramming.java` |
| 1514 | Path with Maximum Probability | `ShortestPath.java` |
| 1584 | Min Cost to Connect All Points | `MinimumSpanningTree.java` |
| 1971 | Find if Path Exists in Graph | `UnionFind.java` |

</details>

### By Technique Needed

| If you need to... | Go to |
|---|---|
| Search in sorted data | `BinarySearch.java` |
| Shrink/expand a window over an array | `SlidingWindow.java` |
| Move two pointers inward / same direction | `TwoPointers.java` |
| Enumerate all possibilities | `Backtracking.java` |
| Optimize overlapping subproblems | `DynamicProgramming.java` |
| Make locally optimal choices | `Greedy.java` |
| Sort with special criteria | `Sorting.java` |
| Manipulate bits / XOR tricks | `BitManipulation.java` |
| Traverse / search a graph | `GraphTraversal.java` |
| Find shortest weighted path | `ShortestPath.java` |
| Order tasks by dependencies | `TopologicalSort.java` |
| Connect all nodes cheaply | `MinimumSpanningTree.java` |
| Traverse / analyze a tree | `TreeTraversals.java` + `TreePatterns.java` |
| Merge/check overlapping intervals | `Intervals.java` |
| Traverse / search a 2D grid | `Matrix.java` |
| Match prefixes / autocomplete | `Trie.java` |
| Track connected groups dynamically | `UnionFind.java` |
| Answer range queries fast | `SegmentTree.java` |
| Find next/prev greater element | `MonotonicStructures.java` |
| Match/search string patterns | `StringPatterns.java` |
| Do modular math / number theory | `MathPatterns.java` |
| Remember Java API syntax | `JavaCollections.java` |

---

## 🧠 Pattern Recognition Cheat Sheet

Use this table when you see certain **keywords** in a problem statement:

| Keywords in Problem | Likely Pattern | File |
|---|---|---|
| "shortest path", "minimum steps", "nearest" | BFS / Dijkstra | `GraphTraversal.java` / `ShortestPath.java` |
| "number of islands", "connected components" | DFS / BFS / Union-Find | `GraphTraversal.java` / `UnionFind.java` |
| "all permutations", "all combinations", "all subsets" | Backtracking | `Backtracking.java` |
| "minimum cost", "maximum profit", "number of ways" | DP | `DynamicProgramming.java` |
| "sorted array", "find target", "minimum that satisfies" | Binary Search | `BinarySearch.java` |
| "longest substring", "smallest window", "at most K" | Sliding Window | `SlidingWindow.java` |
| "merge intervals", "overlapping", "meeting rooms" | Interval patterns | `Intervals.java` |
| "prerequisites", "build order", "course schedule" | Topological Sort | `TopologicalSort.java` |
| "next greater", "next smaller", "stock span" | Monotonic Stack | `MonotonicStructures.java` |
| "prefix", "dictionary", "autocomplete" | Trie | `Trie.java` |
| "lowest common ancestor", "depth", "diameter" | Tree DFS | `TreePatterns.java` |
| "level order", "zigzag", "right side view" | Tree BFS | `TreeTraversals.java` |
| "rotate matrix", "spiral order", "in-place" | Matrix manipulation | `Matrix.java` |
| "palindrome", "anagram", "pattern matching" | String patterns | `StringPatterns.java` |
| "MST", "connect all", "minimum spanning" | MST | `MinimumSpanningTree.java` |

---

## 🤖 AI Tutor — Supercharge Your Prep

Use AI (ChatGPT, Claude, Gemini, etc.) as a **study partner** alongside this repository. Below are **ready-to-paste prompt templates** designed to work with the code in this repo. Copy a template method, paste it into your AI tool, and use these prompts.

### Workflow 1: Generate Visual Diagrams

Paste any method from this repo and ask the AI to produce a **Mermaid diagram**, **ASCII visualization**, or **step-by-step state drawing** so you can *see* the algorithm in action.

<details>
<summary><b>📋 Prompt Templates</b></summary>

**Mermaid graph diagram:**
```
Here is my Dijkstra's implementation:
[paste dijkstra() from ShortestPath.java]

Generate a Mermaid diagram showing the algorithm running on this graph:
  0 --(1)--> 1 --(3)--> 3
  |          |
 (4)       (1)
  |          |
  2 --(5)--> 3

Show the priority queue state and dist[] array at each step.
```

**Tree traversal visualization:**
```
Here is my inorder traversal:
[paste inorderIterative() from TreeTraversals.java]

Draw an ASCII art binary tree for [1,2,3,4,5,null,6] and show the
stack state + output list after each iteration of the while loop.
```

**DP table visualization:**
```
Here is my LCS implementation:
[paste lcs() from DynamicProgramming.java]

Generate a filled DP table for inputs "abcde" and "ace".
Highlight the cells that contribute to the final answer.
Show arrows for the path reconstruction.
```

**Graph algorithm animation:**
```
Here is my BFS implementation:
[paste bfsWithLevelTracking() from GraphTraversal.java]

For this graph: 0--1--3, 0--2, 1--4
Create a step-by-step Mermaid diagram sequence showing:
- Which node is being processed (highlighted)
- Queue contents
- Visited set
- Current level number
One diagram per BFS step.
```

</details>

### Workflow 2: Step-by-Step Tracing (Socratic Mode)

Instead of just reading the code, have the AI **walk you through execution** interactively — it asks *you* what happens next.

<details>
<summary><b>📋 Prompt Templates</b></summary>

**Interactive trace:**
```
I'm studying this cycle detection algorithm:
[paste hasCycleDirected() from GraphTraversal.java]

Walk me through it Socratically on this graph: edges = [[0,1],[1,2],[2,0]].
At each step, ask ME what the color array looks like and what happens next.
Don't give the answer — let me try first, then correct me.
```

**Predict the output:**
```
Here is a Bellman-Ford variant:
[paste cheapestFlightsWithinKStops() from ShortestPath.java]

Input: n=4, flights=[[0,1,100],[1,2,100],[0,2,500],[2,3,100]], src=0, dst=3, k=1

Don't tell me the answer. Ask me to predict the dist[] array after
each iteration and explain WHY we copy the array before each round.
```

</details>

### Workflow 3: Mock Interviewer

Have the AI act as an interviewer who gives you a problem, lets you code, and then **critiques your solution** against the template.

<details>
<summary><b>📋 Prompt Templates</b></summary>

**Full mock interview:**
```
Act as a senior software engineer conducting a 45-minute coding interview.

Give me a medium-difficulty graph problem (similar to LC 200, 994, or 207).
Let me solve it step by step. After I'm done:
1. Compare my approach to optimal BFS/DFS approaches.
2. Point out any edge cases I missed.
3. Analyze my time/space complexity.
4. Rate my solution out of 10 and explain why.

Don't give hints unless I'm stuck for more than 2 minutes.
Start with the problem statement now.
```

**Topic-specific mock:**
```
Give me a tree problem that tests the "diameter of binary tree" or
"lowest common ancestor" pattern. Let me solve it, then compare my
solution to these reference implementations:

[paste diameterOfBinaryTree() from TreePatterns.java]
[paste lowestCommonAncestor() from TreePatterns.java]

Score me on: correctness, complexity, code clarity, edge cases.
```

</details>

### Workflow 4: Test Case Generator & Edge Case Finder

Use AI to **stress-test** your solutions and find edge cases you haven't considered.

<details>
<summary><b>📋 Prompt Templates</b></summary>

**Generate adversarial test cases:**
```
Here is my binary search implementation:
[paste your solution]

And here is the reference template:
[paste from BinarySearch.java]

Generate 10 edge case inputs that would expose bugs, including:
- Empty arrays
- Single element
- All duplicates
- Target at boundaries
- Very large arrays
Predict the output for each test case using both implementations.
```

**Fuzz test a DP solution:**
```
Here is my coin change solution:
[paste your solution]

Generate 20 random test cases with varying:
- Number of coins (1 to 10)
- Coin values (1 to 100)
- Target amounts (0 to 1000)
- Include impossible cases

For each, compute the expected answer and flag any where my solution
might give a wrong answer. Pay special attention to amount=0 and
when no combination is possible.
```

</details>

### Workflow 5: Complexity Analysis Coach

Struggling with Big-O? Paste your code and have the AI **teach you** how to derive the complexity.

<details>
<summary><b>📋 Prompt Templates</b></summary>

**Derive complexity step-by-step:**
```
Here is Kruskal's MST algorithm:
[paste kruskal() from MinimumSpanningTree.java]

Don't just tell me the time complexity. Walk me through HOW to derive it:
1. What's the cost of sorting the edges?
2. How many times do we call union/find?
3. What's the amortized cost of each union/find with path compression?
4. What dominates the total runtime?
Show the math at each step.
```

**Compare complexities:**
```
Here are two approaches to topological sort:
[paste kahnsAlgorithm() from TopologicalSort.java]
[paste dfsTopologicalSort() from TopologicalSort.java]

Compare their time and space complexity. Are they the same Big-O?
What about constant factors and cache behavior?
When would one be practically faster than the other despite same Big-O?
```

</details>

### Workflow 6: Solution Comparison & Improvement

Solved a problem your own way? Paste both versions and have the AI do a **code review**.

<details>
<summary><b>📋 Prompt Templates</b></summary>

**Compare and learn:**
```
I solved LC 236 (Lowest Common Ancestor) like this:
[paste your solution]

Here is the reference template approach:
[paste lowestCommonAncestor() from TreePatterns.java]

Compare the two solutions:
1. Which is more readable and why?
2. Are there edge cases one handles that the other doesn't?
3. Which would an interviewer prefer and why?
4. What can I learn from the differences?
```

**Optimize my solution:**
```
My sliding window solution works but is O(n²):
[paste your brute force]

Here is the O(n) template:
[paste from SlidingWindow.java]

Explain exactly what transformation converts my approach into the
optimal one. What mental model should I use to see this pattern
in future problems?
```

</details>

### Workflow 7: Concept Explainer (ELI5 to Deep Dive)

When a template's Javadoc isn't clicking, ask the AI to explain it at your level.

<details>
<summary><b>📋 Prompt Templates</b></summary>

**Explain like I'm 5:**
```
Explain Morris Traversal (from TreeTraversals.java) like I'm 5 years old.
Use a real-world analogy. Then gradually increase the complexity of
the explanation until you reach the actual implementation level.
```

**Deep conceptual dive:**
```
I understand basic Dijkstra's but I don't get why it fails with
negative weights. Using this implementation:
[paste dijkstra() from ShortestPath.java]

1. Construct a small graph where Dijkstra gives a WRONG answer.
2. Trace through the algorithm step-by-step showing where it goes wrong.
3. Explain why Bellman-Ford fixes this — what's fundamentally different?
4. Draw a Mermaid diagram showing the counterexample.
```

**Pattern connection:**
```
I notice that Dijkstra's, Prim's, and BFS all use a queue/priority queue
and a visited/processed set. Using these implementations:
[paste from ShortestPath.java and MinimumSpanningTree.java]

What is the deep structural similarity between these algorithms?
Are they all instances of the same abstract algorithm? Explain the
"generic graph search" framework that unifies them.
```

</details>

### 🚫 AI Anti-Patterns — What NOT To Do

| ❌ Don't | ✅ Do Instead |
|----------|--------------|
| Ask AI to solve a LC problem for you | Solve it yourself first, THEN compare with AI |
| Copy AI solutions without understanding | Trace through every line — use Workflow 2 |
| Skip the template and just ask AI | Templates are curated & battle-tested; AI may hallucinate |
| Use AI during a mock interview | Practice recall without AI, then use AI for post-review |
| Trust AI complexity analysis blindly | Verify against the complexity docs in each template file |
| Ask vague questions ("explain graphs") | Ask specific questions tied to a specific method in a specific file |

> **The golden rule:** AI is a *tutor*, not a *crutch*. If you can't solve it without AI, you can't solve it in an interview. Use AI to **deepen understanding** of patterns you've already attempted, not to skip the struggle.

---

## 💡 Tips for Maximum Effectiveness

### During study

- **Don't just read — run the code.** Every file has a `main()`. Step through it in a debugger.
- **Cover the template, solve the LC problem, then compare.** This builds recall, not recognition.
- **Pay attention to `// TIP:` comments.** They flag the exact traps interviewers set.
- **Read the comparison tables** in `ShortestPath.java`, `TopologicalSort.java`, and `MinimumSpanningTree.java`. Interviewers love asking "why did you pick this algorithm?"

### During an interview

- **Identify the pattern first** (use the flowchart above), then recall the template.
- **State the time/space complexity** — every method in this repo documents it.
- **Mention edge cases** — the `// TIP:` comments highlight the ones that trip people up.
- **If stuck**, think about which data structure transforms the brute force:
  - HashMap → O(n²) to O(n)
  - Heap → O(n log n) selection
  - Monotonic Stack → O(n) for next-greater problems
  - Trie → prefix matching

### Common mistakes to avoid

| Mistake | Where it's addressed |
|---------|---------------------|
| Dijkstra with negative weights | `ShortestPath.java` header comment |
| Not copying `dist[]` in K-stops Bellman-Ford | `ShortestPath.java` — `cheapestFlightsWithinKStops()` |
| Checking `visited` before push vs after pop in DFS | `GraphTraversal.java` — `dfsIterative()` |
| Using `int` bounds for BST validation | `TreePatterns.java` — `isValidBST()` uses `long` |
| Forgetting to backtrack in path problems | `TreePatterns.java` — `pathSumHelper()`, `Backtracking.java` |
| Confusing "parent" check vs "GRAY" check for cycles | `GraphTraversal.java` — undirected vs directed cycle detection |
| Off-by-one in binary search boundaries | `BinarySearch.java` — all variants document `lo`/`hi` bounds |

---

## 📊 Complexity Quick Reference

| Algorithm | Time | Space | File |
|---|---|---|---|
| Binary Search | O(log n) | O(1) | `BinarySearch.java` |
| Two Pointers | O(n) | O(1) | `TwoPointers.java` |
| Sliding Window | O(n) | O(k) | `SlidingWindow.java` |
| BFS / DFS | O(V + E) | O(V) | `GraphTraversal.java` |
| Dijkstra | O((V+E) log V) | O(V) | `ShortestPath.java` |
| Bellman-Ford | O(V · E) | O(V) | `ShortestPath.java` |
| Topological Sort | O(V + E) | O(V) | `TopologicalSort.java` |
| Kruskal's MST | O(E log E) | O(V) | `MinimumSpanningTree.java` |
| Prim's MST | O(E log V) | O(V) | `MinimumSpanningTree.java` |
| Union-Find | O(α(n)) ≈ O(1) | O(n) | `UnionFind.java` |
| Trie operations | O(L) | O(Σ·L) | `Trie.java` |
| Segment Tree | O(log n) query/update | O(n) | `SegmentTree.java` |
| Merge Sort | O(n log n) | O(n) | `Sorting.java` |
| Quick Select | O(n) avg | O(1) | `Sorting.java` |
| Backtracking | O(k · n^k) varies | O(k) | `Backtracking.java` |
| DP (1D) | O(n) to O(n²) | O(n) | `DynamicProgramming.java` |
| KMP | O(n + m) | O(m) | `StringPatterns.java` |
| Morris Traversal | O(n) | O(1) | `TreeTraversals.java` |

---

## 📝 License

Personal interview preparation material. Good luck! 🍀
