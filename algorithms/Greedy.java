/*
 * ============================================================================
 * GREEDY ALGORITHM TEMPLATES — Coding Interview Reference
 * ============================================================================
 *
 * A greedy algorithm makes the locally optimal choice at each step, hoping
 * that the local choices lead to the globally optimal solution.
 *
 * When Greedy Works:
 *   1. GREEDY CHOICE PROPERTY — A globally optimal solution can be arrived at
 *      by making locally optimal (greedy) choices.
 *   2. OPTIMAL SUBSTRUCTURE — An optimal solution to the problem contains
 *      optimal solutions to its subproblems.
 *
 * TIP: How to Identify if Greedy Works
 *   - Can you make a choice and never reconsider it? → likely greedy
 *   - Sorting the input often unlocks a greedy approach
 *   - "Maximum/minimum number of non-overlapping..." → interval greedy
 *   - If unsure, try to find a counterexample. If you can't, it might be greedy.
 *
 * TIP: Greedy vs DP — When Greedy Fails
 *   - Greedy fails when a locally optimal choice doesn't lead to global optimum
 *   - Classic example: Coin Change with denominations [1, 3, 4], amount = 6
 *     Greedy picks: 4 + 1 + 1 = 3 coins. Optimal: 3 + 3 = 2 coins.
 *   - If you need to consider MULTIPLE previous decisions → think DP
 *   - If you can commit to a single decision and move on → think Greedy
 *
 * Common Greedy Patterns:
 *   - Sort by start/end time for interval problems
 *   - Sort by ratio (value/weight) for fractional knapsack
 *   - Use a priority queue for scheduling and resource allocation
 *   - Scan left-to-right maintaining a greedy invariant
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Greedy algorithm templates for common interview problems.
 *
 * <p>Covers:
 * <ul>
 *   <li>Interval Scheduling: Max Non-Overlapping (LC 435), Min Meeting Rooms (LC 253)</li>
 *   <li>Jump Game I (LC 55) and II (LC 45)</li>
 *   <li>Task Scheduler (LC 621)</li>
 *   <li>Gas Station (LC 134)</li>
 *   <li>Assign Cookies (LC 455)</li>
 * </ul>
 */
public class Greedy {

    // ==================== INTERVAL SCHEDULING ====================

    /**
     * Find the minimum number of intervals to REMOVE so the rest are non-overlapping.
     * Equivalently: find the MAXIMUM number of non-overlapping intervals and subtract.
     * <p>Pattern: LC 435 — Non-overlapping Intervals / Activity Selection
     *
     * <p>Strategy (classic greedy):
     *   1. Sort intervals by END TIME (ascending).
     *   2. Greedily select the interval that ends earliest and doesn't overlap.
     *   3. Count how many we can keep → answer = total - kept.
     *
     * <p>WHY sort by end time? Ending early leaves the most room for future intervals.
     *
     * @param intervals array of [start, end] intervals
     * @return minimum number of intervals to remove for no overlap
     *
     * Time:  O(N log N) for sorting
     * Space: O(1) excluding sort space
     */
    public static int eraseOverlapIntervals(int[][] intervals) {
        if (intervals.length <= 1) return 0;

        // Sort by end time — the greedy key insight
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]));

        int kept = 1;                    // always keep the first interval
        int prevEnd = intervals[0][1];   // end time of the last kept interval

        for (int i = 1; i < intervals.length; i++) {
            if (intervals[i][0] >= prevEnd) {
                // No overlap — keep this interval
                kept++;
                prevEnd = intervals[i][1];
            }
            // else: overlap — discard this interval (greedy: keep the one ending earlier)
        }

        return intervals.length - kept;
    }

    /**
     * Find the maximum number of non-overlapping intervals (Activity Selection).
     * This is the complement of eraseOverlapIntervals.
     *
     * @param intervals array of [start, end] intervals
     * @return maximum number of non-overlapping intervals
     *
     * Time:  O(N log N)
     * Space: O(1)
     */
    public static int maxNonOverlapping(int[][] intervals) {
        if (intervals.length == 0) return 0;

        Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]));

        int count = 1;
        int prevEnd = intervals[0][1];

        for (int i = 1; i < intervals.length; i++) {
            if (intervals[i][0] >= prevEnd) {
                count++;
                prevEnd = intervals[i][1];
            }
        }
        return count;
    }

    /**
     * Find the minimum number of meeting rooms required to schedule all meetings.
     * <p>Pattern: LC 253 — Meeting Rooms II
     *
     * <p>Strategy (sweep line / chronological ordering):
     *   1. Separate all start times and end times.
     *   2. Sort both arrays independently.
     *   3. Use two pointers: when a meeting starts before one ends, we need
     *      another room. When a meeting ends, we free a room.
     *
     * <p>Alternative approach: Use a min-heap of end times. For each meeting,
     * if it starts after the earliest ending meeting, reuse that room.
     *
     * @param intervals array of [start, end] meeting times
     * @return minimum number of meeting rooms needed
     *
     * Time:  O(N log N) for sorting
     * Space: O(N)
     */
    public static int minMeetingRooms(int[][] intervals) {
        int n = intervals.length;
        if (n == 0) return 0;

        int[] starts = new int[n];
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) {
            starts[i] = intervals[i][0];
            ends[i] = intervals[i][1];
        }
        Arrays.sort(starts);
        Arrays.sort(ends);

        int rooms = 0, endPtr = 0;
        for (int i = 0; i < n; i++) {
            if (starts[i] < ends[endPtr]) {
                // New meeting starts before the earliest ending meeting — need a new room
                rooms++;
            } else {
                // A meeting has ended — reuse that room
                endPtr++;
            }
        }
        return rooms;
    }

    /**
     * Meeting Rooms II — priority queue approach.
     * More intuitive: simulate the process with a min-heap tracking end times.
     *
     * Time:  O(N log N)
     * Space: O(N)
     */
    public static int minMeetingRoomsPQ(int[][] intervals) {
        if (intervals.length == 0) return 0;

        // Sort meetings by start time
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));

        // Min-heap of end times — each entry represents a room in use
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        pq.offer(intervals[0][1]); // first meeting takes a room

        for (int i = 1; i < intervals.length; i++) {
            // If the earliest-ending meeting has ended before this one starts, reuse the room
            if (intervals[i][0] >= pq.peek()) {
                pq.poll(); // free the room
            }
            // Assign a room (new or reused) with this meeting's end time
            pq.offer(intervals[i][1]);
        }

        return pq.size(); // number of rooms in use = max concurrent meetings
    }

    // ==================== JUMP GAME ====================

    /**
     * Determine if you can reach the last index starting from index 0.
     * nums[i] = maximum jump length from position i.
     * <p>Pattern: LC 55 — Jump Game
     *
     * <p>Strategy: Track the farthest reachable index. If at any point
     * we're beyond the farthest reachable, we're stuck.
     *
     * @param nums array where nums[i] is the max jump from index i
     * @return true if we can reach the last index
     *
     * Time:  O(N)
     * Space: O(1)
     */
    public static boolean canJump(int[] nums) {
        int farthest = 0;

        for (int i = 0; i < nums.length; i++) {
            // If current index is beyond farthest reachable, we're stuck
            if (i > farthest) return false;

            farthest = Math.max(farthest, i + nums[i]);

            // Early termination: if we can already reach the end
            if (farthest >= nums.length - 1) return true;
        }
        return true;
    }

    /**
     * Find the minimum number of jumps to reach the last index.
     * Guaranteed that you can reach the end.
     * <p>Pattern: LC 45 — Jump Game II
     *
     * <p>Strategy (BFS-like greedy):
     * Think of it as BFS levels. Each "level" = one jump.
     *   - currentEnd: the farthest index reachable in the CURRENT jump
     *   - farthest:   the farthest index reachable in the NEXT jump
     *   - When we reach currentEnd, we MUST make another jump.
     *
     * @param nums array where nums[i] is the max jump from index i
     * @return minimum number of jumps to reach the last index
     *
     * Time:  O(N)
     * Space: O(1)
     */
    public static int jump(int[] nums) {
        int jumps = 0;
        int currentEnd = 0; // boundary of current BFS level
        int farthest = 0;   // farthest we can reach from current level

        // We don't need to jump AT the last index, so iterate to n-2
        for (int i = 0; i < nums.length - 1; i++) {
            farthest = Math.max(farthest, i + nums[i]);

            if (i == currentEnd) {
                // We've exhausted the current jump level — must jump
                jumps++;
                currentEnd = farthest;

                // If we can already reach the end, stop early
                if (currentEnd >= nums.length - 1) break;
            }
        }
        return jumps;
    }

    // ==================== TASK SCHEDULER ====================

    /**
     * Find the minimum number of intervals (including idles) to complete all tasks.
     * Same tasks must be separated by at least n intervals.
     * <p>Pattern: LC 621 — Task Scheduler
     *
     * <p>Strategy:
     *   1. Count frequency of each task.
     *   2. The most frequent task determines the frame structure.
     *   3. Frame: (maxFreq - 1) groups of (n + 1) slots + final partial group.
     *   4. Formula: result = (maxFreq - 1) * (n + 1) + countOfMaxFreqTasks
     *   5. But if total tasks > formula result, the answer is just total tasks
     *      (no idle time needed — tasks fill all slots).
     *
     * <p>Visual example: tasks = [A,A,A,B,B,B], n = 2
     *   Frame: A B _ | A B _ | A B  →  (3-1)*(2+1) + 2 = 8
     *   Actual: A B idle A B idle A B = 8 intervals
     *
     * @param tasks  array of task characters
     * @param n      cooldown period between same tasks
     * @return minimum intervals needed
     *
     * Time:  O(N) where N = tasks.length (counting sort on 26 chars is O(1))
     * Space: O(1) — fixed size frequency array
     */
    public static int leastInterval(char[] tasks, int n) {
        int[] freq = new int[26];
        for (char task : tasks) {
            freq[task - 'A']++;
        }

        // Find the maximum frequency
        int maxFreq = 0;
        for (int f : freq) maxFreq = Math.max(maxFreq, f);

        // Count how many tasks have the maximum frequency
        int maxCount = 0;
        for (int f : freq) {
            if (f == maxFreq) maxCount++;
        }

        // Formula: (maxFreq - 1) chunks of size (n + 1), plus the last partial chunk
        int formulaResult = (maxFreq - 1) * (n + 1) + maxCount;

        // The answer is at least tasks.length (when there's no idle time)
        return Math.max(tasks.length, formulaResult);
    }

    // ==================== GAS STATION ====================

    /**
     * Find the starting gas station index for a circular route, or -1 if impossible.
     * At station i you gain gas[i] and spend cost[i] to travel to station i+1.
     * <p>Pattern: LC 134 — Gas Station
     *
     * <p>Strategy:
     *   1. If total gas < total cost, it's impossible (not enough fuel overall).
     *   2. Otherwise, a valid start exists. Scan left to right:
     *      - Track current tank. If it goes negative, the start must be AFTER
     *        this station — reset start to i+1 and tank to 0.
     *
     * <p>WHY this works: If we can't reach station j from station i, then we
     * can't reach j from any station between i and j either (the deficit only
     * gets worse). So we skip all of them.
     *
     * @param gas  gas available at each station
     * @param cost gas needed to travel from station i to i+1
     * @return starting station index, or -1 if impossible
     *
     * Time:  O(N) — single pass
     * Space: O(1)
     */
    public static int canCompleteCircuit(int[] gas, int[] cost) {
        int totalTank = 0; // total surplus across all stations
        int currTank = 0;  // surplus from the current candidate start
        int start = 0;     // candidate starting station

        for (int i = 0; i < gas.length; i++) {
            int surplus = gas[i] - cost[i];
            totalTank += surplus;
            currTank += surplus;

            if (currTank < 0) {
                // Can't start from 'start' or any station before i
                // Try starting from the next station
                start = i + 1;
                currTank = 0;
            }
        }

        // If total gas >= total cost, the journey is possible from 'start'
        return totalTank >= 0 ? start : -1;
    }

    // ==================== ASSIGN COOKIES ====================

    /**
     * Maximize the number of content children by assigning cookies.
     * Child i is content if cookie size >= greed factor g[i].
     * Each child gets at most one cookie.
     * <p>Pattern: LC 455 — Assign Cookies
     *
     * <p>Strategy:
     *   1. Sort both arrays (greed factors and cookie sizes).
     *   2. Use two pointers: try to satisfy the least greedy child with
     *      the smallest sufficient cookie.
     *
     * <p>WHY sort? Pairing the smallest sufficient cookie with the least greedy
     * child is optimal — using a large cookie on an easy-to-please child wastes
     * potential for harder-to-please children.
     *
     * @param g greed factors of children
     * @param s sizes of cookies
     * @return maximum number of content children
     *
     * Time:  O(N log N + M log M) for sorting
     * Space: O(1)
     */
    public static int findContentChildren(int[] g, int[] s) {
        Arrays.sort(g); // sort greed factors (ascending)
        Arrays.sort(s); // sort cookie sizes (ascending)

        int child = 0; // pointer for children
        int cookie = 0; // pointer for cookies

        while (child < g.length && cookie < s.length) {
            if (s[cookie] >= g[child]) {
                // This cookie satisfies this child
                child++;
            }
            // Move to the next cookie regardless
            // (if cookie was too small, try a bigger one; if assigned, move on)
            cookie++;
        }
        return child; // number of satisfied children
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all greedy templates with sample inputs and expected outputs.
     */
    public static void main(String[] args) {
        System.out.println("========== GREEDY ALGORITHM TEMPLATES ==========\n");

        // --- Interval Scheduling ---
        System.out.println("===== INTERVAL SCHEDULING =====\n");

        System.out.println("--- Non-overlapping Intervals (LC 435) ---");
        int[][] intervals1 = {{1, 2}, {2, 3}, {3, 4}, {1, 3}};
        System.out.println("eraseOverlapIntervals([[1,2],[2,3],[3,4],[1,3]]) = "
                + eraseOverlapIntervals(intervals1)); // 1 (remove [1,3])
        System.out.println("maxNonOverlapping = " + maxNonOverlapping(
                new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}})); // 3

        System.out.println("\n--- Meeting Rooms II (LC 253) ---");
        int[][] meetings = {{0, 30}, {5, 10}, {15, 20}};
        System.out.println("minMeetingRooms([[0,30],[5,10],[15,20]]) = "
                + minMeetingRooms(meetings));   // 2
        System.out.println("minMeetingRoomsPQ([[0,30],[5,10],[15,20]]) = "
                + minMeetingRoomsPQ(new int[][]{{0, 30}, {5, 10}, {15, 20}})); // 2

        // --- Jump Game ---
        System.out.println("\n===== JUMP GAME =====\n");

        System.out.println("--- Jump Game I (LC 55) ---");
        System.out.println("canJump([2,3,1,1,4]) = "
                + canJump(new int[]{2, 3, 1, 1, 4})); // true
        System.out.println("canJump([3,2,1,0,4]) = "
                + canJump(new int[]{3, 2, 1, 0, 4})); // false

        System.out.println("\n--- Jump Game II (LC 45) ---");
        System.out.println("jump([2,3,1,1,4]) = "
                + jump(new int[]{2, 3, 1, 1, 4})); // 2 (0→1→4)

        // --- Task Scheduler ---
        System.out.println("\n===== TASK SCHEDULER (LC 621) =====\n");
        System.out.println("leastInterval([A,A,A,B,B,B], n=2) = "
                + leastInterval(new char[]{'A', 'A', 'A', 'B', 'B', 'B'}, 2)); // 8
        System.out.println("leastInterval([A,A,A,B,B,B], n=0) = "
                + leastInterval(new char[]{'A', 'A', 'A', 'B', 'B', 'B'}, 0)); // 6

        // --- Gas Station ---
        System.out.println("\n===== GAS STATION (LC 134) =====\n");
        System.out.println("canCompleteCircuit(gas=[1,2,3,4,5], cost=[3,4,5,1,2]) = "
                + canCompleteCircuit(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2})); // 3
        System.out.println("canCompleteCircuit(gas=[2,3,4], cost=[3,4,3]) = "
                + canCompleteCircuit(new int[]{2, 3, 4}, new int[]{3, 4, 3})); // -1

        // --- Assign Cookies ---
        System.out.println("\n===== ASSIGN COOKIES (LC 455) =====\n");
        System.out.println("findContentChildren(g=[1,2,3], s=[1,1]) = "
                + findContentChildren(new int[]{1, 2, 3}, new int[]{1, 1})); // 1
        System.out.println("findContentChildren(g=[1,2], s=[1,2,3]) = "
                + findContentChildren(new int[]{1, 2}, new int[]{1, 2, 3})); // 2
    }
}
