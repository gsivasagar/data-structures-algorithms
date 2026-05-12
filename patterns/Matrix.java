/*
 * ============================================================================
 * MATRIX PATTERNS — Coding Interview Templates
 * ============================================================================
 *
 * Matrix problems are extremely common in interviews. They fall into:
 *   1. Traversal patterns (spiral, diagonal, etc.)
 *   2. In-place transformation (rotate, set zeroes)
 *   3. Search (binary search on sorted matrices)
 *   4. Graph traversal on grids (DFS, BFS — island problems)
 *
 * KEY CONCEPTS:
 *   - Rows = matrix.length, Cols = matrix[0].length
 *   - Cell (r, c) maps to neighbors via direction arrays
 *   - Bounds checking: 0 <= r < rows && 0 <= c < cols
 *
 * Direction Arrays (fundamental building block for grid problems):
 *   4-directional: int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0}};
 *   8-directional: add diagonals {1,1},{1,-1},{-1,1},{-1,-1}
 *
 * Patterns covered:
 *   - Spiral Order Traversal   (LC 54)
 *   - Rotate Image 90°         (LC 48)
 *   - Set Matrix Zeroes         (LC 73)
 *   - Search 2D Matrix          (LC 74)
 *   - Search 2D Matrix II       (LC 240)
 *   - Number of Islands (DFS)   (LC 200)
 *   - Max Area of Island (DFS)  (LC 695)
 *   - Shortest Path in Grid     (LC 1091)
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Matrix pattern templates for coding interviews.
 *
 * <p>Complexity Summary:
 * <ul>
 *   <li>Spiral Order:        O(m*n) time, O(1) extra space</li>
 *   <li>Rotate Image:        O(n^2) time, O(1) space (in-place)</li>
 *   <li>Set Matrix Zeroes:   O(m*n) time, O(1) space (in-place markers)</li>
 *   <li>Search 2D Matrix:    O(log(m*n)) time, O(1) space</li>
 *   <li>Search 2D Matrix II: O(m+n) time, O(1) space</li>
 *   <li>DFS on Grid:         O(m*n) time, O(m*n) space (recursion stack)</li>
 *   <li>BFS on Grid:         O(m*n) time, O(m*n) space (queue)</li>
 * </ul>
 */
public class Matrix {

    // ==================== DIRECTION ARRAYS ====================

    /**
     * 4-directional movement: right, left, down, up.
     * Used for most grid DFS/BFS problems.
     */
    static final int[][] DIRS_4 = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    /**
     * 8-directional movement: includes diagonals.
     * Used for problems like Shortest Path in Binary Matrix (LC 1091).
     */
    static final int[][] DIRS_8 = {
        {0, 1}, {0, -1}, {1, 0}, {-1, 0},
        {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    // ==================== SPIRAL ORDER (LC 54) ====================

    /**
     * Returns all elements of the matrix in spiral order.
     *
     * <p>Algorithm: Maintain four boundaries (top, bottom, left, right).
     * Traverse right → down → left → up, shrinking boundaries each time.
     *
     * <p>Applies to: LC 54 — Spiral Matrix, LC 59 — Spiral Matrix II
     *
     * @param matrix m x n matrix
     * @return elements in spiral order
     *
     * Time:  O(m * n) — visit every element once
     * Space: O(1) extra — output list not counted
     */
    public static List<Integer> spiralOrder(int[][] matrix) {
        List<Integer> result = new ArrayList<>();
        if (matrix == null || matrix.length == 0) return result;

        int top = 0, bottom = matrix.length - 1;
        int left = 0, right = matrix[0].length - 1;

        while (top <= bottom && left <= right) {
            // Traverse RIGHT along the top row
            for (int col = left; col <= right; col++) {
                result.add(matrix[top][col]);
            }
            top++; // Shrink top boundary

            // Traverse DOWN along the right column
            for (int row = top; row <= bottom; row++) {
                result.add(matrix[row][right]);
            }
            right--; // Shrink right boundary

            // Traverse LEFT along the bottom row (if still valid)
            if (top <= bottom) {
                for (int col = right; col >= left; col--) {
                    result.add(matrix[bottom][col]);
                }
                bottom--; // Shrink bottom boundary
            }

            // Traverse UP along the left column (if still valid)
            if (left <= right) {
                for (int row = bottom; row >= top; row--) {
                    result.add(matrix[row][left]);
                }
                left++; // Shrink left boundary
            }
        }

        return result;
    }

    // ==================== ROTATE IMAGE 90° (LC 48) ====================

    /**
     * Rotates an n x n matrix 90 degrees clockwise IN-PLACE.
     *
     * <p>Algorithm (two-step):
     * 1. Transpose the matrix (swap matrix[i][j] with matrix[j][i])
     * 2. Reverse each row
     *
     * <p>Why this works:
     * - Transpose maps (i,j) → (j,i)
     * - Reversing rows then maps (j,i) → (j, n-1-i)
     * - Combined: (i,j) → (j, n-1-i), which is 90° clockwise rotation.
     *
     * <p>TIP: For 90° counter-clockwise: transpose + reverse each COLUMN
     *      (or reverse each row first, then transpose).
     *
     * <p>Applies to: LC 48 — Rotate Image
     *
     * @param matrix n x n matrix to rotate in-place
     *
     * Time:  O(n^2) — touch every element
     * Space: O(1) — in-place swaps
     */
    public static void rotate(int[][] matrix) {
        int n = matrix.length;

        // Step 1: Transpose — swap across the main diagonal
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) { // j starts at i+1 to avoid double-swap
                int temp = matrix[i][j];
                matrix[i][j] = matrix[j][i];
                matrix[j][i] = temp;
            }
        }

        // Step 2: Reverse each row
        for (int i = 0; i < n; i++) {
            int lo = 0, hi = n - 1;
            while (lo < hi) {
                int temp = matrix[i][lo];
                matrix[i][lo] = matrix[i][hi];
                matrix[i][hi] = temp;
                lo++;
                hi--;
            }
        }
    }

    // ==================== SET MATRIX ZEROES (LC 73) ====================

    /**
     * Sets entire row and column to 0 if an element is 0. Uses O(1) space
     * by leveraging the first row and first column as markers.
     *
     * <p>Algorithm:
     * 1. Use a boolean to track if the first row/col should be zeroed.
     * 2. Use first row and first col as markers for other rows/cols.
     * 3. Zero out cells based on markers (iterate in reverse to preserve markers).
     * 4. Finally zero out the first row/col if needed.
     *
     * <p>Applies to: LC 73 — Set Matrix Zeroes
     *
     * @param matrix m x n matrix to modify in-place
     *
     * Time:  O(m * n) — scan matrix twice
     * Space: O(1) — use first row/col as markers
     */
    public static void setZeroes(int[][] matrix) {
        int m = matrix.length, n = matrix[0].length;
        boolean firstRowZero = false;
        boolean firstColZero = false;

        // Step 1: Check if first row or first column has any zeros
        for (int j = 0; j < n; j++) {
            if (matrix[0][j] == 0) { firstRowZero = true; break; }
        }
        for (int i = 0; i < m; i++) {
            if (matrix[i][0] == 0) { firstColZero = true; break; }
        }

        // Step 2: Use first row/col to mark which rows/cols should be zeroed
        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                if (matrix[i][j] == 0) {
                    matrix[i][0] = 0; // Mark the row
                    matrix[0][j] = 0; // Mark the column
                }
            }
        }

        // Step 3: Zero out cells based on markers (skip first row/col)
        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                if (matrix[i][0] == 0 || matrix[0][j] == 0) {
                    matrix[i][j] = 0;
                }
            }
        }

        // Step 4: Zero out first row and first col if needed
        if (firstRowZero) {
            for (int j = 0; j < n; j++) matrix[0][j] = 0;
        }
        if (firstColZero) {
            for (int i = 0; i < m; i++) matrix[i][0] = 0;
        }
    }

    // ==================== SEARCH 2D MATRIX (LC 74) ====================

    /**
     * Searches for a target in a matrix where:
     * - Each row is sorted in ascending order.
     * - The first integer of each row is greater than the last integer of the previous row.
     *
     * <p>Algorithm: Treat the entire matrix as a flattened sorted array.
     * Use binary search with index mapping: row = mid / cols, col = mid % cols.
     *
     * <p>Applies to: LC 74 — Search a 2D Matrix
     *
     * @param matrix m x n sorted matrix
     * @param target value to search for
     * @return true if target exists in the matrix
     *
     * Time:  O(log(m * n)) — single binary search
     * Space: O(1)
     */
    public static boolean searchMatrix(int[][] matrix, int target) {
        if (matrix == null || matrix.length == 0) return false;

        int m = matrix.length, n = matrix[0].length;
        int lo = 0, hi = m * n - 1;

        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            // TIP: Convert 1D index back to 2D coordinates
            int val = matrix[mid / n][mid % n];

            if (val == target) return true;
            else if (val < target) lo = mid + 1;
            else hi = mid - 1;
        }

        return false;
    }

    // ==================== SEARCH 2D MATRIX II (LC 240) ====================

    /**
     * Searches for a target in a matrix where:
     * - Each row is sorted in ascending order.
     * - Each column is sorted in ascending order.
     * (But NOT necessarily globally sorted like LC 74.)
     *
     * <p>Algorithm (Staircase Search):
     * Start from the TOP-RIGHT corner (or bottom-left).
     * - If current == target → found.
     * - If current > target → move left (eliminate column).
     * - If current < target → move down (eliminate row).
     *
     * <p>Why top-right? It's the only corner where moving in one direction
     * increases and the other decreases, allowing binary-search-like elimination.
     *
     * <p>Applies to: LC 240 — Search a 2D Matrix II
     *
     * @param matrix m x n matrix with sorted rows and columns
     * @param target value to search for
     * @return true if target exists in the matrix
     *
     * Time:  O(m + n) — at most m + n steps
     * Space: O(1)
     */
    public static boolean searchMatrixII(int[][] matrix, int target) {
        if (matrix == null || matrix.length == 0) return false;

        int m = matrix.length, n = matrix[0].length;
        int row = 0, col = n - 1; // Start at top-right corner

        while (row < m && col >= 0) {
            if (matrix[row][col] == target) {
                return true;
            } else if (matrix[row][col] > target) {
                col--; // Too big — eliminate this column
            } else {
                row++; // Too small — eliminate this row
            }
        }

        return false;
    }

    // ==================== DFS ON GRID — NUMBER OF ISLANDS (LC 200) ====================

    /**
     * Counts the number of islands in a 2D grid.
     * An island is surrounded by water ('0') and is formed by connecting
     * adjacent land cells ('1') horizontally or vertically.
     *
     * <p>Algorithm: Iterate through the grid. When a '1' is found, trigger DFS
     * to mark all connected land cells as visited (set to '0'), and increment count.
     *
     * <p>Applies to: LC 200 — Number of Islands
     *
     * @param grid 2D char grid of '1' (land) and '0' (water)
     * @return number of islands
     *
     * Time:  O(m * n) — each cell visited at most once
     * Space: O(m * n) — recursion stack in worst case (all land)
     */
    public static int numIslands(char[][] grid) {
        if (grid == null || grid.length == 0) return 0;

        int count = 0;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == '1') {
                    count++;
                    dfsMarkIsland(grid, i, j);
                }
            }
        }

        return count;
    }

    /**
     * DFS helper to mark all connected land cells as visited.
     * Modifies the grid in-place by setting visited cells to '0'.
     *
     * @param grid the character grid
     * @param r    current row
     * @param c    current column
     */
    private static void dfsMarkIsland(char[][] grid, int r, int c) {
        // Bounds check + water check
        if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length || grid[r][c] == '0') {
            return;
        }

        grid[r][c] = '0'; // Mark as visited by sinking the island

        // Explore 4 directions
        for (int[] dir : DIRS_4) {
            dfsMarkIsland(grid, r + dir[0], c + dir[1]);
        }
    }

    // ==================== DFS ON GRID — MAX AREA OF ISLAND (LC 695) ====================

    /**
     * Finds the maximum area of an island in the grid.
     *
     * <p>Algorithm: Same DFS approach as number of islands, but return the
     * count of cells visited in each DFS call.
     *
     * <p>Applies to: LC 695 — Max Area of Island
     *
     * @param grid 2D int grid of 1 (land) and 0 (water)
     * @return maximum area of an island (0 if no island)
     *
     * Time:  O(m * n) — each cell visited at most once
     * Space: O(m * n) — recursion stack
     */
    public static int maxAreaOfIsland(int[][] grid) {
        if (grid == null || grid.length == 0) return 0;

        int maxArea = 0;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == 1) {
                    maxArea = Math.max(maxArea, dfsArea(grid, i, j));
                }
            }
        }

        return maxArea;
    }

    /**
     * DFS helper that returns the area of the island containing cell (r, c).
     *
     * @param grid the integer grid
     * @param r    current row
     * @param c    current column
     * @return area of the connected island component
     */
    private static int dfsArea(int[][] grid, int r, int c) {
        if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length || grid[r][c] == 0) {
            return 0;
        }

        grid[r][c] = 0; // Mark as visited
        int area = 1;    // Count this cell

        for (int[] dir : DIRS_4) {
            area += dfsArea(grid, r + dir[0], c + dir[1]);
        }

        return area;
    }

    // ==================== BFS ON GRID — SHORTEST PATH (LC 1091) ====================

    /**
     * Finds the length of the shortest clear path in a binary matrix.
     * A clear path goes from top-left (0,0) to bottom-right (n-1, n-1),
     * moving in 8 directions, only through cells with value 0.
     *
     * <p>Algorithm: Standard BFS from (0,0) using 8-directional movement.
     * BFS guarantees the shortest path in an unweighted grid.
     *
     * <p>TIP: BFS = shortest path in unweighted graph/grid.
     *      DFS = NOT suitable for shortest path (use for connectivity/counting).
     *
     * <p>Applies to: LC 1091 — Shortest Path in Binary Matrix
     *
     * @param grid n x n binary grid (0 = clear, 1 = blocked)
     * @return length of shortest clear path, or -1 if none exists
     *
     * Time:  O(n^2) — each cell visited at most once
     * Space: O(n^2) — for the BFS queue
     */
    public static int shortestPathBinaryMatrix(int[][] grid) {
        int n = grid.length;
        if (grid[0][0] == 1 || grid[n - 1][n - 1] == 1) return -1;

        Queue<int[]> queue = new LinkedList<>();
        queue.offer(new int[]{0, 0});
        grid[0][0] = 1; // Mark as visited (reuse grid to save space)
        int pathLen = 1;

        while (!queue.isEmpty()) {
            int size = queue.size(); // Process level by level

            for (int i = 0; i < size; i++) {
                int[] cell = queue.poll();
                int r = cell[0], c = cell[1];

                // Check if we reached the destination
                if (r == n - 1 && c == n - 1) return pathLen;

                // Explore 8 directions
                for (int[] dir : DIRS_8) {
                    int nr = r + dir[0], nc = c + dir[1];

                    // Bounds check + check if cell is clear (0)
                    if (nr >= 0 && nr < n && nc >= 0 && nc < n && grid[nr][nc] == 0) {
                        queue.offer(new int[]{nr, nc});
                        grid[nr][nc] = 1; // Mark as visited
                    }
                }
            }
            pathLen++;
        }

        return -1; // No path found
    }

    // ==================== UTILITY: PRINT MATRIX ====================

    /**
     * Prints a matrix in a formatted grid layout.
     *
     * @param label  label for the output
     * @param matrix the matrix to print
     */
    private static void printMatrix(String label, int[][] matrix) {
        System.out.println(label + ":");
        for (int[] row : matrix) {
            System.out.println("  " + Arrays.toString(row));
        }
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all matrix patterns with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== MATRIX PATTERNS ==========\n");

        // --- Spiral Order (LC 54) ---
        System.out.println("--- Spiral Order (LC 54) ---");
        int[][] spiralMatrix = {
            {1,  2,  3,  4},
            {5,  6,  7,  8},
            {9, 10, 11, 12}
        };
        printMatrix("Input", spiralMatrix);
        System.out.println("Spiral: " + spiralOrder(spiralMatrix));
        // Expected: [1, 2, 3, 4, 8, 12, 11, 10, 9, 5, 6, 7]
        System.out.println();

        // --- Rotate Image (LC 48) ---
        System.out.println("--- Rotate Image 90° Clockwise (LC 48) ---");
        int[][] rotateMatrix = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };
        printMatrix("Before", rotateMatrix);
        rotate(rotateMatrix);
        printMatrix("After", rotateMatrix);
        // Expected: [[7,4,1],[8,5,2],[9,6,3]]
        System.out.println();

        // --- Set Matrix Zeroes (LC 73) ---
        System.out.println("--- Set Matrix Zeroes (LC 73) ---");
        int[][] zeroMatrix = {
            {1, 1, 1},
            {1, 0, 1},
            {1, 1, 1}
        };
        printMatrix("Before", zeroMatrix);
        setZeroes(zeroMatrix);
        printMatrix("After", zeroMatrix);
        // Expected: [[1,0,1],[0,0,0],[1,0,1]]
        System.out.println();

        // --- Search 2D Matrix (LC 74) ---
        System.out.println("--- Search 2D Matrix (LC 74) ---");
        int[][] searchMat = {
            {1,  3,  5,  7},
            {10, 11, 16, 20},
            {23, 30, 34, 60}
        };
        System.out.println("Search for 3: " + searchMatrix(searchMat, 3));   // true
        System.out.println("Search for 13: " + searchMatrix(searchMat, 13)); // false
        System.out.println();

        // --- Search 2D Matrix II (LC 240) ---
        System.out.println("--- Search 2D Matrix II (LC 240) ---");
        int[][] searchMat2 = {
            {1,  4,  7, 11, 15},
            {2,  5,  8, 12, 19},
            {3,  6,  9, 16, 22},
            {10, 13, 14, 17, 24},
            {18, 21, 23, 26, 30}
        };
        System.out.println("Search for 5: " + searchMatrixII(searchMat2, 5));   // true
        System.out.println("Search for 20: " + searchMatrixII(searchMat2, 20)); // false
        System.out.println();

        // --- Number of Islands (LC 200) ---
        System.out.println("--- Number of Islands (LC 200) ---");
        char[][] islandGrid = {
            {'1', '1', '0', '0', '0'},
            {'1', '1', '0', '0', '0'},
            {'0', '0', '1', '0', '0'},
            {'0', '0', '0', '1', '1'}
        };
        System.out.println("Number of islands: " + numIslands(islandGrid));
        // Expected: 3
        System.out.println();

        // --- Max Area of Island (LC 695) ---
        System.out.println("--- Max Area of Island (LC 695) ---");
        int[][] areaGrid = {
            {0, 0, 1, 0, 0},
            {0, 1, 1, 1, 0},
            {0, 0, 1, 0, 0},
            {1, 1, 0, 0, 0}
        };
        System.out.println("Max area: " + maxAreaOfIsland(areaGrid));
        // Expected: 5
        System.out.println();

        // --- Shortest Path in Binary Matrix (LC 1091) ---
        System.out.println("--- Shortest Path in Binary Matrix (LC 1091) ---");
        int[][] binaryGrid = {
            {0, 0, 0},
            {1, 1, 0},
            {1, 1, 0}
        };
        System.out.println("Shortest path length: " + shortestPathBinaryMatrix(binaryGrid));
        // Expected: 4
    }
}
