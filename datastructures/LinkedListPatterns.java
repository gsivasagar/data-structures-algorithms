/*
 * ============================================================================
 * LinkedListPatterns.java — Essential Linked List Interview Patterns
 * ============================================================================
 *
 * Overview:
 *   This file contains the most frequently tested linked list patterns in
 *   coding interviews. Linked lists are a fundamental data structure where
 *   elements (nodes) are connected via pointers/references rather than
 *   contiguous memory.
 *
 * When to use Linked Lists:
 *   - When you need O(1) insertions/deletions at known positions
 *   - When the size of the collection is highly dynamic
 *   - When you don't need random access (no indexing)
 *   - When implementing stacks, queues, or LRU caches
 *
 * Key Techniques Covered:
 *   1. Reversal (iterative + recursive)             — LC 206
 *   2. Cycle detection (Floyd's algorithm)          — LC 141, LC 142
 *   3. Finding the middle node (slow-fast pointers) — LC 876
 *   4. Merging two sorted lists                     — LC 21
 *   5. Removing Nth node from end                   — LC 19
 *   6. Palindrome check                             — LC 234
 *
 * TIP: The two-pointer (slow/fast) technique is the single most important
 *      concept for linked list problems. Master it thoroughly.
 *
 * TIP: Always consider edge cases: empty list, single node, two nodes,
 *      and cycles when applicable.
 * ============================================================================
 */

package datastructures;

/**
 * A collection of essential linked list patterns for coding interviews.
 *
 * <p>Complexity summary of key operations:
 * <ul>
 *   <li>Reverse list:          O(n) time, O(1) space (iterative)</li>
 *   <li>Detect cycle:          O(n) time, O(1) space</li>
 *   <li>Find middle:           O(n) time, O(1) space</li>
 *   <li>Merge two sorted:      O(n + m) time, O(1) space</li>
 *   <li>Remove Nth from end:   O(n) time, O(1) space</li>
 *   <li>Palindrome check:      O(n) time, O(1) space</li>
 * </ul>
 */
public class LinkedListPatterns {

    // ==================== NODE DEFINITION ====================

    /**
     * Standard singly linked list node.
     *
     * <p>TIP: In interviews, this is usually given to you. If not, write it
     * exactly like this — keep it simple with public fields (no getters/setters
     * needed in interview settings).
     */
    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
            this.next = null;
        }

        ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }
    }

    // ==================== PATTERN 1: REVERSE A LINKED LIST ====================

    /**
     * Reverses a singly linked list iteratively.
     *
     * <p>Pattern: Three-pointer technique (prev, curr, next).
     * Walk through the list, flipping each node's next pointer to point
     * backward instead of forward.
     *
     * <p>Applicable problems: LC 206 (Reverse Linked List),
     * LC 92 (Reverse Linked List II), LC 25 (Reverse Nodes in k-Group)
     *
     * <pre>
     * Before: 1 -> 2 -> 3 -> 4 -> null
     * After:  4 -> 3 -> 2 -> 1 -> null
     * </pre>
     *
     * @param head the head of the linked list to reverse
     * @return the new head of the reversed list (was the tail)
     *
     * Time:  O(n) — single pass through all nodes
     * Space: O(1) — only three pointers used
     */
    public static ListNode reverseIterative(ListNode head) {
        ListNode prev = null;
        ListNode curr = head;

        while (curr != null) {
            ListNode next = curr.next; // Save next before we overwrite
            curr.next = prev;          // Reverse the pointer
            prev = curr;               // Advance prev
            curr = next;               // Advance curr
        }

        // TIP: prev is now the new head (curr is null at this point)
        return prev;
    }

    /**
     * Reverses a singly linked list recursively.
     *
     * <p>Intuition: Recursively reverse the rest of the list, then fix the
     * pointers. The base case is when we reach the last node (which becomes
     * the new head).
     *
     * <p>Applicable problems: LC 206 (Reverse Linked List)
     *
     * @param head the head of the linked list to reverse
     * @return the new head of the reversed list
     *
     * Time:  O(n) — visits each node once
     * Space: O(n) — recursion stack depth equals list length
     *
     * TIP: Interviewers may ask you to do both iterative and recursive.
     *      Know both, but prefer iterative for O(1) space.
     */
    public static ListNode reverseRecursive(ListNode head) {
        // Base case: empty list or single node
        if (head == null || head.next == null) {
            return head;
        }

        // Recursively reverse the rest of the list
        ListNode newHead = reverseRecursive(head.next);

        // head.next is the last node of the reversed sublist;
        // make it point back to head
        head.next.next = head;
        head.next = null; // Prevent cycle — this node is now the tail

        return newHead;
    }

    // ==================== PATTERN 2: CYCLE DETECTION (FLOYD'S ALGORITHM) ====================

    /**
     * Detects whether a linked list contains a cycle using Floyd's
     * Tortoise and Hare algorithm.
     *
     * <p>Intuition: Two pointers move at different speeds. If there's a cycle,
     * the fast pointer will eventually lap the slow pointer and they'll meet.
     * If there's no cycle, the fast pointer reaches null.
     *
     * <p>Applicable problems: LC 141 (Linked List Cycle)
     *
     * @param head the head of the linked list
     * @return true if the list contains a cycle, false otherwise
     *
     * Time:  O(n) — fast pointer traverses at most 2n steps before meeting slow
     * Space: O(1) — only two pointers
     */
    public static boolean hasCycle(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;

        while (fast != null && fast.next != null) {
            slow = slow.next;       // Move 1 step
            fast = fast.next.next;  // Move 2 steps

            if (slow == fast) {
                return true; // They met — cycle exists
            }
        }

        // Fast reached the end — no cycle
        return false;
    }

    /**
     * Finds the starting node of a cycle in a linked list.
     *
     * <p>Algorithm (Floyd's extended):
     * <ol>
     *   <li>Detect cycle using slow/fast pointers.</li>
     *   <li>Once they meet, reset one pointer to head.</li>
     *   <li>Move both pointers one step at a time — they meet at the cycle start.</li>
     * </ol>
     *
     * <p>Why this works (mathematical proof):
     * Let L = distance from head to cycle start, C = cycle length,
     * K = distance from cycle start to meeting point.
     * When slow and fast meet: slow traveled L + K, fast traveled L + K + nC.
     * Since fast moves 2x speed: 2(L + K) = L + K + nC → L = nC - K.
     * So moving L steps from the meeting point lands at the cycle start,
     * which is the same as moving L steps from the head.
     *
     * <p>Applicable problems: LC 142 (Linked List Cycle II),
     * LC 287 (Find the Duplicate Number — uses same concept on array)
     *
     * @param head the head of the linked list
     * @return the node where the cycle begins, or null if no cycle
     *
     * Time:  O(n) — at most two full traversals
     * Space: O(1) — only two pointers
     */
    public static ListNode detectCycleStart(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;

        // Phase 1: Detect cycle (find meeting point)
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;

            if (slow == fast) {
                // Phase 2: Find cycle start
                // Reset one pointer to head, keep the other at the meeting point
                ListNode pointer = head;
                while (pointer != slow) {
                    pointer = pointer.next;
                    slow = slow.next;
                }
                return pointer; // Both pointers meet at cycle start
            }
        }

        return null; // No cycle
    }

    // ==================== PATTERN 3: FIND MIDDLE NODE ====================

    /**
     * Finds the middle node of a linked list using the slow-fast pointer technique.
     *
     * <p>When slow moves 1 step and fast moves 2 steps, by the time fast
     * reaches the end, slow is at the middle.
     *
     * <p>For even-length lists, this returns the SECOND middle node.
     * Example: 1 -> 2 -> 3 -> 4 returns node 3 (second middle).
     *
     * <p>Applicable problems: LC 876 (Middle of the Linked List),
     * LC 234 (Palindrome Linked List — uses this as a subroutine),
     * LC 148 (Sort List — uses this for merge sort split)
     *
     * @param head the head of the linked list
     * @return the middle node (second middle for even-length lists)
     *
     * Time:  O(n) — fast pointer traverses full list in n/2 iterations
     * Space: O(1) — only two pointers
     *
     * TIP: To get the FIRST middle for even-length lists, change the while
     *      condition to: while (fast.next != null && fast.next.next != null)
     */
    public static ListNode findMiddle(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;

        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        return slow;
    }

    // ==================== PATTERN 4: MERGE TWO SORTED LISTS ====================

    /**
     * Merges two sorted linked lists into one sorted linked list.
     *
     * <p>Uses a dummy head node to simplify edge case handling. Compare the
     * current nodes of both lists and attach the smaller one to the result.
     *
     * <p>Applicable problems: LC 21 (Merge Two Sorted Lists),
     * LC 23 (Merge k Sorted Lists — uses this as building block),
     * LC 148 (Sort List — merge step of merge sort)
     *
     * @param l1 head of the first sorted linked list
     * @param l2 head of the second sorted linked list
     * @return head of the merged sorted linked list
     *
     * Time:  O(n + m) — where n, m are lengths of l1 and l2
     * Space: O(1) — reuses existing nodes, only a few pointers
     *
     * TIP: The dummy node technique eliminates special-case logic for the
     *      first node. Use it whenever you're building a new list.
     */
    public static ListNode mergeTwoSorted(ListNode l1, ListNode l2) {
        // Dummy node simplifies the code — we return dummy.next at the end
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;

        while (l1 != null && l2 != null) {
            if (l1.val <= l2.val) {
                tail.next = l1;
                l1 = l1.next;
            } else {
                tail.next = l2;
                l2 = l2.next;
            }
            tail = tail.next;
        }

        // Attach the remaining nodes (only one of these can be non-null)
        tail.next = (l1 != null) ? l1 : l2;

        return dummy.next;
    }

    // ==================== PATTERN 5: REMOVE NTH NODE FROM END ====================

    /**
     * Removes the Nth node from the end of a linked list in a single pass.
     *
     * <p>Two-pointer gap technique: advance the fast pointer N steps ahead,
     * then move both pointers together. When fast reaches the end, slow is
     * just before the node to remove.
     *
     * <p>Applicable problems: LC 19 (Remove Nth Node From End of List)
     *
     * <pre>
     * Example: list = 1->2->3->4->5, n = 2
     *   Fast moves 2 ahead: fast at 3
     *   Both move: fast at 5, slow at 3
     *   Fast.next is null: slow.next (4) is the target
     *   Remove: 1->2->3->5
     * </pre>
     *
     * @param head the head of the linked list
     * @param n    the position from the end (1-indexed) of the node to remove
     * @return the head of the modified list
     *
     * Time:  O(L) — where L is the length of the list (single pass)
     * Space: O(1) — only two pointers
     *
     * TIP: Use a dummy node to handle the edge case where we need to remove
     *      the head node itself (e.g., single-element list with n=1).
     */
    public static ListNode removeNthFromEnd(ListNode head, int n) {
        // Dummy node handles edge case of removing the head
        ListNode dummy = new ListNode(0);
        dummy.next = head;

        ListNode fast = dummy;
        ListNode slow = dummy;

        // Advance fast pointer n+1 steps so the gap between fast and slow is n
        for (int i = 0; i <= n; i++) {
            fast = fast.next;
        }

        // Move both until fast reaches the end
        while (fast != null) {
            fast = fast.next;
            slow = slow.next;
        }

        // slow is now just before the target node — skip it
        slow.next = slow.next.next;

        return dummy.next;
    }

    // ==================== PATTERN 6: PALINDROME CHECK ====================

    /**
     * Checks if a linked list is a palindrome.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>Find the middle of the list (slow-fast pointer).</li>
     *   <li>Reverse the second half.</li>
     *   <li>Compare the first half with the reversed second half.</li>
     *   <li>(Optional) Restore the list by reversing the second half again.</li>
     * </ol>
     *
     * <p>Applicable problems: LC 234 (Palindrome Linked List)
     *
     * @param head the head of the linked list
     * @return true if the linked list is a palindrome
     *
     * Time:  O(n) — finding middle + reversing + comparing = O(n) each
     * Space: O(1) — in-place reversal, no extra data structures
     *
     * TIP: An alternative O(n) space approach uses a stack or converts to
     *      an array. The interviewer usually wants the O(1) space approach.
     */
    public static boolean isPalindrome(ListNode head) {
        if (head == null || head.next == null) {
            return true;
        }

        // Step 1: Find the middle (for odd-length, slow stops at center)
        ListNode slow = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        // Step 2: Reverse the second half (starting from slow.next)
        ListNode secondHalf = reverseIterative(slow.next);
        // Disconnect first half from second half to avoid issues
        slow.next = null;

        // Step 3: Compare both halves
        ListNode p1 = head;
        ListNode p2 = secondHalf;
        boolean result = true;
        while (p2 != null) { // Second half is shorter or equal
            if (p1.val != p2.val) {
                result = false;
                break;
            }
            p1 = p1.next;
            p2 = p2.next;
        }

        // Step 4 (optional): Restore the list
        slow.next = reverseIterative(secondHalf);

        return result;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Creates a linked list from an array of values.
     *
     * @param values the array of values
     * @return the head of the created linked list
     *
     * Time:  O(n)
     * Space: O(n)
     */
    public static ListNode createList(int[] values) {
        if (values == null || values.length == 0) return null;

        ListNode dummy = new ListNode(0);
        ListNode curr = dummy;
        for (int val : values) {
            curr.next = new ListNode(val);
            curr = curr.next;
        }
        return dummy.next;
    }

    /**
     * Converts a linked list to a string for display.
     *
     * @param head the head of the linked list
     * @return string representation like "1 -> 2 -> 3 -> null"
     *
     * Time:  O(n)
     * Space: O(n) for the string
     */
    public static String listToString(ListNode head) {
        StringBuilder sb = new StringBuilder();
        ListNode curr = head;
        while (curr != null) {
            sb.append(curr.val).append(" -> ");
            curr = curr.next;
        }
        sb.append("null");
        return sb.toString();
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all linked list patterns with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== LINKED LIST PATTERNS ==========\n");

        // --- Pattern 1: Reverse ---
        System.out.println("--- Pattern 1: Reverse Linked List ---");
        ListNode list1 = createList(new int[]{1, 2, 3, 4, 5});
        System.out.println("Original:         " + listToString(list1));
        list1 = reverseIterative(list1);
        System.out.println("Reversed (iter):  " + listToString(list1));
        list1 = reverseRecursive(list1);
        System.out.println("Reversed back:    " + listToString(list1));
        System.out.println();

        // --- Pattern 2: Cycle Detection ---
        System.out.println("--- Pattern 2: Cycle Detection (Floyd's) ---");
        ListNode noCycleList = createList(new int[]{1, 2, 3, 4});
        System.out.println("Has cycle (no cycle list): " + hasCycle(noCycleList));

        // Create a list with a cycle: 1 -> 2 -> 3 -> 4 -> back to 2
        ListNode cycleHead = new ListNode(1);
        ListNode cycleNode = new ListNode(2);
        cycleHead.next = cycleNode;
        cycleNode.next = new ListNode(3);
        cycleNode.next.next = new ListNode(4);
        cycleNode.next.next.next = cycleNode; // Cycle back to node 2
        System.out.println("Has cycle (cycle list):    " + hasCycle(cycleHead));
        ListNode cycleStart = detectCycleStart(cycleHead);
        System.out.println("Cycle starts at node val:  " + (cycleStart != null ? cycleStart.val : "N/A"));
        System.out.println();

        // --- Pattern 3: Find Middle ---
        System.out.println("--- Pattern 3: Find Middle Node ---");
        ListNode list3 = createList(new int[]{1, 2, 3, 4, 5});
        System.out.println("List:   " + listToString(list3));
        System.out.println("Middle: " + findMiddle(list3).val); // Expected: 3
        ListNode list3even = createList(new int[]{1, 2, 3, 4});
        System.out.println("List:   " + listToString(list3even));
        System.out.println("Middle: " + findMiddle(list3even).val); // Expected: 3 (second middle)
        System.out.println();

        // --- Pattern 4: Merge Two Sorted Lists ---
        System.out.println("--- Pattern 4: Merge Two Sorted Lists ---");
        ListNode l1 = createList(new int[]{1, 3, 5, 7});
        ListNode l2 = createList(new int[]{2, 4, 6, 8});
        System.out.println("List 1: " + listToString(l1));
        System.out.println("List 2: " + listToString(l2));
        ListNode merged = mergeTwoSorted(l1, l2);
        System.out.println("Merged: " + listToString(merged));
        System.out.println();

        // --- Pattern 5: Remove Nth from End ---
        System.out.println("--- Pattern 5: Remove Nth Node from End ---");
        ListNode list5 = createList(new int[]{1, 2, 3, 4, 5});
        System.out.println("Original:        " + listToString(list5));
        list5 = removeNthFromEnd(list5, 2);
        System.out.println("Remove 2nd end:  " + listToString(list5)); // Remove 4
        System.out.println();

        // --- Pattern 6: Palindrome Check ---
        System.out.println("--- Pattern 6: Palindrome Check ---");
        ListNode palindrome = createList(new int[]{1, 2, 3, 2, 1});
        System.out.println("List: " + listToString(palindrome));
        System.out.println("Is palindrome: " + isPalindrome(palindrome)); // true
        ListNode notPalindrome = createList(new int[]{1, 2, 3, 4});
        System.out.println("List: " + listToString(notPalindrome));
        System.out.println("Is palindrome: " + isPalindrome(notPalindrome)); // false
    }
}
