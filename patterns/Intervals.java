/*
 * ============================================================================
 * INTERVAL PATTERNS — Coding Interview Templates
 * ============================================================================
 *
 * Intervals are represented as int[][] where each interval is {start, end}.
 * Most interval problems follow a common strategy:
 *   1. Sort intervals by start time (or end time for greedy problems).
 *   2. Iterate and compare current interval with previous/result.
 *   3. Merge, insert, or count based on overlap conditions.
 *
 * KEY INSIGHT: Two intervals [a, b] and [c, d] overlap iff a <= d && c <= b.
 *              They do NOT overlap iff b < c || d < a.
 *
 * TIP: Always sort by start time first unless the problem specifically
 *      requires sorting by end time (e.g., greedy interval scheduling).
 *
 * Patterns covered:
 *   - Merge Intervals           (LC 56)
 *   - Insert Interval           (LC 57)
 *   - Interval Intersection     (LC 986)
 *   - Non-overlapping Intervals (LC 435)
 *   - Meeting Rooms             (LC 252)
 *   - Meeting Rooms II          (LC 253)
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Interval pattern templates for coding interviews.
 *
 * <p>Complexity Summary:
 * <ul>
 *   <li>Merge Intervals:           O(n log n) time, O(n) space</li>
 *   <li>Insert Interval:           O(n) time, O(n) space</li>
 *   <li>Interval Intersection:     O(m + n) time, O(m + n) space</li>
 *   <li>Non-overlapping Intervals: O(n log n) time, O(1) space</li>
 *   <li>Meeting Rooms:             O(n log n) time, O(1) space</li>
 *   <li>Meeting Rooms II:          O(n log n) time, O(n) space</li>
 * </ul>
 */
public class Intervals {

    // ==================== MERGE INTERVALS (LC 56) ====================

    /**
     * Merges all overlapping intervals and returns non-overlapping intervals
     * that cover all the intervals in the input.
     *
     * <p>Algorithm:
     * 1. Sort intervals by start time.
     * 2. Iterate: if current overlaps with last merged, extend the end.
     *    Otherwise, add current as a new interval.
     *
     * <p>Applies to: LC 56 — Merge Intervals
     *
     * @param intervals array of intervals [start, end]
     * @return merged non-overlapping intervals
     *
     * Time:  O(n log n) — dominated by sorting
     * Space: O(n) — for the result list
     */
    public static int[][] mergeIntervals(int[][] intervals) {
        if (intervals == null || intervals.length <= 1) return intervals;

        // TIP: Always sort by start time first
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
        // TIP: Use Integer.compare() instead of (a[0] - b[0]) to avoid overflow

        List<int[]> merged = new ArrayList<>();
        merged.add(intervals[0]);

        for (int i = 1; i < intervals.length; i++) {
            int[] last = merged.get(merged.size() - 1);
            int[] curr = intervals[i];

            if (curr[0] <= last[1]) {
                // Overlapping — extend the end of the last merged interval
                // Use max because curr's end might be inside last's range
                last[1] = Math.max(last[1], curr[1]);
            } else {
                // Non-overlapping — add as a new interval
                merged.add(curr);
            }
        }

        return merged.toArray(new int[merged.size()][]);
    }

    // ==================== INSERT INTERVAL (LC 57) ====================

    /**
     * Inserts a new interval into a sorted list of non-overlapping intervals,
     * merging if necessary. The input intervals are already sorted by start time.
     *
     * <p>Algorithm (3-phase approach):
     * 1. Add all intervals that come entirely BEFORE the new interval.
     * 2. Merge all overlapping intervals with the new interval.
     * 3. Add all intervals that come entirely AFTER the new interval.
     *
     * <p>Applies to: LC 57 — Insert Interval
     *
     * @param intervals sorted non-overlapping intervals
     * @param newInterval the interval to insert
     * @return merged result after insertion
     *
     * Time:  O(n) — single pass through intervals
     * Space: O(n) — for the result list
     */
    public static int[][] insertInterval(int[][] intervals, int[] newInterval) {
        List<int[]> result = new ArrayList<>();
        int i = 0;
        int n = intervals.length;

        // Phase 1: Add all intervals ending BEFORE newInterval starts
        while (i < n && intervals[i][1] < newInterval[0]) {
            result.add(intervals[i]);
            i++;
        }

        // Phase 2: Merge all overlapping intervals with newInterval
        // Overlap condition: intervals[i][0] <= newInterval[1]
        while (i < n && intervals[i][0] <= newInterval[1]) {
            newInterval[0] = Math.min(newInterval[0], intervals[i][0]);
            newInterval[1] = Math.max(newInterval[1], intervals[i][1]);
            i++;
        }
        result.add(newInterval); // Add the merged interval

        // Phase 3: Add all remaining intervals
        while (i < n) {
            result.add(intervals[i]);
            i++;
        }

        return result.toArray(new int[result.size()][]);
    }

    // ==================== INTERVAL INTERSECTION (LC 986) ====================

    /**
     * Finds the intersection of two lists of closed intervals.
     * Both lists are sorted by start time and are pairwise disjoint.
     *
     * <p>Algorithm (Two-pointer approach):
     * At each step, compute the overlap. Advance the pointer for the interval
     * that ends first (it can't intersect with anything else from the other list).
     *
     * <p>Applies to: LC 986 — Interval List Intersections
     *
     * @param firstList  first sorted list of intervals
     * @param secondList second sorted list of intervals
     * @return list of intersection intervals
     *
     * Time:  O(m + n) — each pointer advances at most m or n times
     * Space: O(m + n) — worst case all intervals intersect
     */
    public static int[][] intervalIntersection(int[][] firstList, int[][] secondList) {
        List<int[]> result = new ArrayList<>();
        int i = 0, j = 0;

        while (i < firstList.length && j < secondList.length) {
            // Compute the overlap: intersection is [maxStart, minEnd]
            int start = Math.max(firstList[i][0], secondList[j][0]);
            int end = Math.min(firstList[i][1], secondList[j][1]);

            if (start <= end) {
                // Valid intersection exists
                result.add(new int[]{start, end});
            }

            // Advance the pointer of the interval that ends first
            // The one that ends first cannot overlap with the next interval
            // in the other list
            if (firstList[i][1] < secondList[j][1]) {
                i++;
            } else {
                j++;
            }
        }

        return result.toArray(new int[result.size()][]);
    }

    // ==================== NON-OVERLAPPING INTERVALS (LC 435) ====================

    /**
     * Finds the minimum number of intervals to remove to make the rest
     * non-overlapping. This is a classic greedy interval scheduling problem.
     *
     * <p>Algorithm (Greedy — sort by end time):
     * Sort by end time. Always keep the interval that ends earliest (gives
     * the most room for subsequent intervals). Count intervals that overlap
     * with the currently kept interval's end.
     *
     * <p>Why sort by end time? Sorting by end time ensures we greedily keep
     * intervals that finish earliest, maximizing the number of non-overlapping
     * intervals we can fit. This is the classic "Activity Selection" approach.
     *
     * <p>Applies to: LC 435 — Non-overlapping Intervals
     *
     * @param intervals array of intervals [start, end]
     * @return minimum number of intervals to remove
     *
     * Time:  O(n log n) — dominated by sorting
     * Space: O(1) — sorting in-place (ignoring sort's internal space)
     */
    public static int eraseOverlapIntervals(int[][] intervals) {
        if (intervals == null || intervals.length <= 1) return 0;

        // Sort by END time for greedy interval scheduling
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]));

        int removals = 0;
        int prevEnd = intervals[0][1]; // Track the end of the last kept interval

        for (int i = 1; i < intervals.length; i++) {
            if (intervals[i][0] < prevEnd) {
                // Overlap detected — remove the current interval (skip it)
                // We keep the one ending earlier (which is prevEnd, already kept)
                removals++;
            } else {
                // No overlap — keep this interval, update prevEnd
                prevEnd = intervals[i][1];
            }
        }

        return removals;
    }

    // ==================== MEETING ROOMS (LC 252) ====================

    /**
     * Determines if a person can attend all meetings (no overlaps).
     *
     * <p>Algorithm:
     * Sort by start time. If any meeting starts before the previous one ends,
     * there is a conflict.
     *
     * <p>Applies to: LC 252 — Meeting Rooms
     *
     * @param intervals array of meeting time intervals [start, end]
     * @return true if a person can attend all meetings
     *
     * Time:  O(n log n) — dominated by sorting
     * Space: O(1) — sorting in-place
     */
    public static boolean canAttendMeetings(int[][] intervals) {
        if (intervals == null || intervals.length <= 1) return true;

        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));

        for (int i = 1; i < intervals.length; i++) {
            // If current meeting starts before previous meeting ends → conflict
            if (intervals[i][0] < intervals[i - 1][1]) {
                return false;
            }
        }

        return true;
    }

    // ==================== MEETING ROOMS II (LC 253) ====================

    /**
     * Finds the minimum number of conference rooms required to hold all meetings.
     *
     * <p>Algorithm (Min-Heap approach):
     * 1. Sort meetings by start time.
     * 2. Use a min-heap to track the earliest ending meeting.
     * 3. For each meeting:
     *    - If it starts after (or when) the earliest ending meeting, reuse that room.
     *    - Otherwise, allocate a new room.
     * 4. The heap size at the end = minimum rooms needed.
     *
     * <p>Alternative approach: Sweep line — separate start/end times into two
     * arrays, sort both, and use two pointers. Same complexity.
     *
     * <p>Applies to: LC 253 — Meeting Rooms II
     *
     * @param intervals array of meeting time intervals [start, end]
     * @return minimum number of meeting rooms required
     *
     * Time:  O(n log n) — sorting + heap operations
     * Space: O(n) — for the min-heap
     */
    public static int minMeetingRooms(int[][] intervals) {
        if (intervals == null || intervals.length == 0) return 0;

        // Sort by start time
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));

        // Min-heap stores the END times of ongoing meetings
        // The root = earliest ending meeting
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();

        for (int[] meeting : intervals) {
            // If current meeting starts after the earliest ending meeting,
            // we can reuse that room → remove the earliest ending
            if (!minHeap.isEmpty() && meeting[0] >= minHeap.peek()) {
                minHeap.poll();
            }
            // Add current meeting's end time to the heap
            minHeap.offer(meeting[1]);
        }

        // Heap size = number of rooms in use
        return minHeap.size();
    }

    /**
     * Alternative sweep-line approach for Meeting Rooms II.
     * Separates start and end events and processes them in chronological order.
     *
     * <p>Applies to: LC 253 — Meeting Rooms II
     *
     * @param intervals array of meeting time intervals [start, end]
     * @return minimum number of meeting rooms required
     *
     * Time:  O(n log n) — sorting two arrays
     * Space: O(n) — for the start and end arrays
     */
    public static int minMeetingRoomsSweepLine(int[][] intervals) {
        if (intervals == null || intervals.length == 0) return 0;

        int n = intervals.length;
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
                // New meeting starts before the earliest one ends → need new room
                rooms++;
            } else {
                // A meeting has ended, reuse its room
                endPtr++;
            }
        }

        return rooms;
    }

    // ==================== UTILITY: PRINT INTERVALS ====================

    /**
     * Prints an array of intervals in a readable format.
     *
     * @param label     label for the output
     * @param intervals array of intervals to print
     */
    private static void printIntervals(String label, int[][] intervals) {
        StringBuilder sb = new StringBuilder(label + ": [");
        for (int i = 0; i < intervals.length; i++) {
            sb.append("[").append(intervals[i][0]).append(",").append(intervals[i][1]).append("]");
            if (i < intervals.length - 1) sb.append(", ");
        }
        sb.append("]");
        System.out.println(sb.toString());
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all interval patterns with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== INTERVAL PATTERNS ==========\n");

        // --- Merge Intervals (LC 56) ---
        System.out.println("--- Merge Intervals (LC 56) ---");
        int[][] mergeInput = {{1, 3}, {2, 6}, {8, 10}, {15, 18}};
        printIntervals("Input", mergeInput);
        int[][] mergeResult = mergeIntervals(mergeInput);
        printIntervals("Merged", mergeResult);
        // Expected: [[1,6], [8,10], [15,18]]
        System.out.println();

        // --- Insert Interval (LC 57) ---
        System.out.println("--- Insert Interval (LC 57) ---");
        int[][] insertInput = {{1, 3}, {6, 9}};
        int[] newInterval = {2, 5};
        printIntervals("Input", insertInput);
        System.out.println("New: [" + newInterval[0] + "," + newInterval[1] + "]");
        int[][] insertResult = insertInterval(insertInput, newInterval);
        printIntervals("After insert", insertResult);
        // Expected: [[1,5], [6,9]]
        System.out.println();

        // --- Interval Intersection (LC 986) ---
        System.out.println("--- Interval Intersection (LC 986) ---");
        int[][] list1 = {{0, 2}, {5, 10}, {13, 23}, {24, 25}};
        int[][] list2 = {{1, 5}, {8, 12}, {15, 24}, {25, 26}};
        printIntervals("List1", list1);
        printIntervals("List2", list2);
        int[][] intersection = intervalIntersection(list1, list2);
        printIntervals("Intersection", intersection);
        // Expected: [[1,2],[5,5],[8,10],[15,23],[24,24],[25,25]]
        System.out.println();

        // --- Non-overlapping Intervals (LC 435) ---
        System.out.println("--- Non-overlapping Intervals (LC 435) ---");
        int[][] eraseInput = {{1, 2}, {2, 3}, {3, 4}, {1, 3}};
        printIntervals("Input", eraseInput);
        System.out.println("Minimum removals: " + eraseOverlapIntervals(eraseInput));
        // Expected: 1 (remove [1,3])
        System.out.println();

        // --- Meeting Rooms (LC 252) ---
        System.out.println("--- Meeting Rooms (LC 252) ---");
        int[][] meetings1 = {{0, 30}, {5, 10}, {15, 20}};
        printIntervals("Meetings", meetings1);
        System.out.println("Can attend all: " + canAttendMeetings(meetings1));
        // Expected: false
        int[][] meetings2 = {{7, 10}, {2, 4}};
        printIntervals("Meetings", meetings2);
        System.out.println("Can attend all: " + canAttendMeetings(meetings2));
        // Expected: true
        System.out.println();

        // --- Meeting Rooms II (LC 253) ---
        System.out.println("--- Meeting Rooms II (LC 253) ---");
        int[][] rooms = {{0, 30}, {5, 10}, {15, 20}};
        printIntervals("Meetings", rooms);
        System.out.println("Min rooms (heap):       " + minMeetingRooms(rooms));
        // Expected: 2

        int[][] rooms2 = {{0, 30}, {5, 10}, {15, 20}};
        System.out.println("Min rooms (sweep line): " + minMeetingRoomsSweepLine(rooms2));
        // Expected: 2
    }
}
