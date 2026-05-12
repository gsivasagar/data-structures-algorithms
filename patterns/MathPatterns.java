/*
 * ============================================================================
 * MATH PATTERNS — Coding Interview Templates
 * ============================================================================
 *
 * Math problems in interviews test number theory fundamentals and
 * efficient computation techniques. Key areas:
 *   1. GCD / LCM — Euclidean algorithm
 *   2. Prime numbers — Sieve of Eratosthenes, O(√n) check
 *   3. Fast exponentiation — binary exponentiation with modular arithmetic
 *   4. Modular arithmetic — properties, modular inverse
 *   5. Combinatorics — factorial, nCr with modular arithmetic
 *   6. Digit manipulation — happy number, digit sum
 *
 * KEY MODULAR ARITHMETIC RULES:
 *   (a + b) % m = ((a % m) + (b % m)) % m
 *   (a * b) % m = ((a % m) * (b % m)) % m
 *   (a - b) % m = ((a % m) - (b % m) + m) % m   ← add m to avoid negative
 *   (a / b) % m = (a * modInverse(b, m)) % m     ← use modular inverse
 *
 * TIP: In Java, the % operator can return negative values for negative
 *      operands. Always add MOD and take % again: ((x % MOD) + MOD) % MOD
 *
 * Patterns covered:
 *   - GCD and LCM               (Euclidean algorithm)
 *   - Sieve of Eratosthenes     (LC 204)
 *   - Fast Exponentiation        (LC 50)
 *   - Modular Arithmetic         (common in competitive programming)
 *   - Factorial and nCr          (modular combinatorics)
 *   - Primality Check            (O(√n))
 *   - Happy Number               (LC 202)
 *
 * ============================================================================
 */

import java.util.*;

/**
 * Math pattern templates for coding interviews.
 *
 * <p>Complexity Summary:
 * <ul>
 *   <li>GCD:                 O(log(min(a,b))) time, O(1) space</li>
 *   <li>Sieve:               O(n log log n) time, O(n) space</li>
 *   <li>Fast Exponentiation: O(log n) time, O(1) space</li>
 *   <li>Primality Check:     O(√n) time, O(1) space</li>
 *   <li>nCr (precomputed):   O(n) preprocess, O(1) per query</li>
 *   <li>Happy Number:        O(log n) per step, terminates</li>
 * </ul>
 */
public class MathPatterns {

    /** Standard modulus used in competitive programming / interview problems. */
    static final long MOD = 1_000_000_007L;

    // ==================== GCD AND LCM ====================

    /**
     * Computes the Greatest Common Divisor using Euclidean algorithm.
     *
     * <p>The Euclidean algorithm is based on: gcd(a, b) = gcd(b, a % b).
     * It terminates when b becomes 0, and a holds the GCD.
     *
     * <p>Applies to: Many problems involving fractions, ratios, or coprime checks.
     *
     * @param a first number
     * @param b second number
     * @return GCD of a and b
     *
     * Time:  O(log(min(a, b))) — each step reduces the larger number by at least half
     * Space: O(1) — iterative version
     */
    public static long gcd(long a, long b) {
        // Ensure positive values
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    /**
     * Computes the Least Common Multiple using the GCD relationship:
     * LCM(a, b) = |a * b| / GCD(a, b)
     *
     * <p>TIP: Compute a / gcd first to avoid overflow: lcm = (a / gcd(a,b)) * b
     *
     * @param a first number
     * @param b second number
     * @return LCM of a and b
     *
     * Time:  O(log(min(a, b))) — dominated by GCD
     * Space: O(1)
     */
    public static long lcm(long a, long b) {
        if (a == 0 || b == 0) return 0;
        // Divide first to avoid potential overflow
        return Math.abs(a / gcd(a, b) * b);
    }

    // ==================== SIEVE OF ERATOSTHENES (LC 204) ====================

    /**
     * Counts the number of primes less than n using the Sieve of Eratosthenes.
     *
     * <p>Algorithm:
     * 1. Create a boolean array of size n, initialized to true (isPrime).
     * 2. Starting from 2, mark all multiples of each prime as not prime.
     * 3. Optimization: start marking from i*i (smaller multiples already marked).
     * 4. Only iterate up to √n.
     *
     * <p>Applies to: LC 204 — Count Primes
     *
     * @param n upper limit (exclusive)
     * @return number of primes less than n
     *
     * Time:  O(n log log n) — classic sieve complexity
     * Space: O(n)
     */
    public static int countPrimes(int n) {
        if (n <= 2) return 0;

        boolean[] isComposite = new boolean[n]; // false = prime initially
        // 0 and 1 are not prime
        isComposite[0] = true;
        isComposite[1] = true;

        // Only need to sieve up to √n
        for (int i = 2; (long) i * i < n; i++) {
            if (!isComposite[i]) {
                // Mark all multiples of i starting from i*i
                // (multiples less than i*i are already marked by smaller primes)
                for (int j = i * i; j < n; j += i) {
                    isComposite[j] = true;
                }
            }
        }

        // Count primes
        int count = 0;
        for (int i = 2; i < n; i++) {
            if (!isComposite[i]) count++;
        }

        return count;
    }

    /**
     * Returns a list of all primes up to n (inclusive) using the Sieve.
     *
     * @param n upper limit (inclusive)
     * @return list of primes ≤ n
     *
     * Time:  O(n log log n)
     * Space: O(n)
     */
    public static List<Integer> listPrimes(int n) {
        List<Integer> primes = new ArrayList<>();
        if (n < 2) return primes;

        boolean[] isComposite = new boolean[n + 1];
        for (int i = 2; (long) i * i <= n; i++) {
            if (!isComposite[i]) {
                for (int j = i * i; j <= n; j += i) {
                    isComposite[j] = true;
                }
            }
        }

        for (int i = 2; i <= n; i++) {
            if (!isComposite[i]) primes.add(i);
        }

        return primes;
    }

    // ==================== PRIMALITY CHECK ====================

    /**
     * Checks if a number is prime using O(√n) trial division.
     *
     * <p>Optimizations:
     * 1. Handle small cases (n < 2, even numbers) first.
     * 2. Only check odd divisors up to √n.
     * 3. Check divisibility by 2 and 3 first, then check 6k ± 1.
     *
     * @param n the number to check
     * @return true if n is prime
     *
     * Time:  O(√n)
     * Space: O(1)
     */
    public static boolean isPrime(long n) {
        if (n < 2) return false;
        if (n < 4) return true;            // 2 and 3 are prime
        if (n % 2 == 0 || n % 3 == 0) return false;

        // Check divisors of form 6k ± 1 up to √n
        // All primes > 3 are of the form 6k ± 1
        for (long i = 5; i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) {
                return false;
            }
        }

        return true;
    }

    // ==================== FAST EXPONENTIATION (LC 50) ====================

    /**
     * Computes x^n efficiently using binary exponentiation (iterative).
     *
     * <p>Algorithm (Exponentiation by Squaring):
     * - If n is even: x^n = (x^2)^(n/2)
     * - If n is odd:  x^n = x * x^(n-1)
     * Process bits of n from LSB to MSB, squaring the base each step.
     *
     * <p>Applies to: LC 50 — Pow(x, n)
     *
     * @param x the base
     * @param n the exponent (can be negative)
     * @return x raised to the power n
     *
     * Time:  O(log n) — halve n each iteration
     * Space: O(1)
     */
    public static double myPow(double x, long n) {
        // Handle negative exponent: x^(-n) = 1 / x^n
        if (n < 0) {
            x = 1.0 / x;
            n = -n;
        }

        double result = 1.0;

        while (n > 0) {
            if ((n & 1) == 1) { // n is odd — multiply result by current base
                result *= x;
            }
            x *= x;     // Square the base
            n >>= 1;    // Halve n (right shift = divide by 2)
        }

        return result;
    }

    /**
     * Computes (base^exp) % mod using modular binary exponentiation.
     * Essential for problems involving large numbers and modular arithmetic.
     *
     * <p>TIP: This is the foundation for modular inverse when mod is prime:
     *      modInverse(a, p) = modPow(a, p - 2, p) (by Fermat's little theorem)
     *
     * @param base the base
     * @param exp  the exponent (non-negative)
     * @param mod  the modulus
     * @return (base^exp) % mod
     *
     * Time:  O(log exp)
     * Space: O(1)
     */
    public static long modPow(long base, long exp, long mod) {
        long result = 1;
        base %= mod;

        // TIP: Ensure base is non-negative
        if (base < 0) base += mod;

        while (exp > 0) {
            if ((exp & 1) == 1) {
                result = (result * base) % mod;
            }
            base = (base * base) % mod;
            exp >>= 1;
        }

        return result;
    }

    // ==================== MODULAR ARITHMETIC ====================

    /**
     * Computes modular addition: (a + b) % mod, handling potential overflow.
     *
     * @param a   first operand
     * @param b   second operand
     * @param mod the modulus
     * @return (a + b) % mod
     */
    public static long modAdd(long a, long b, long mod) {
        return ((a % mod) + (b % mod)) % mod;
    }

    /**
     * Computes modular multiplication: (a * b) % mod.
     *
     * @param a   first operand
     * @param b   second operand
     * @param mod the modulus
     * @return (a * b) % mod
     */
    public static long modMul(long a, long b, long mod) {
        return ((a % mod) * (b % mod)) % mod;
    }

    /**
     * Computes modular subtraction: (a - b) % mod, ensuring non-negative result.
     *
     * <p>TIP: Java's % can return negative values. Always add mod and take % again.
     *
     * @param a   first operand
     * @param b   second operand
     * @param mod the modulus
     * @return (a - b) % mod (always non-negative)
     */
    public static long modSub(long a, long b, long mod) {
        return ((a % mod) - (b % mod) + mod) % mod;
    }

    /**
     * Computes modular inverse of a under modulus mod.
     * Requires mod to be prime (uses Fermat's little theorem).
     *
     * <p>Fermat's Little Theorem: a^(p-1) ≡ 1 (mod p) for prime p
     * Therefore: a^(-1) ≡ a^(p-2) (mod p)
     *
     * @param a   the number to find the inverse of
     * @param mod a prime modulus
     * @return modular inverse of a under mod
     *
     * Time:  O(log mod)
     * Space: O(1)
     */
    public static long modInverse(long a, long mod) {
        return modPow(a, mod - 2, mod);
    }

    // ==================== FACTORIAL AND NCR ====================

    /**
     * Precomputes factorials and inverse factorials for efficient nCr queries.
     * Use this when you need to compute many combinations with the same modulus.
     *
     * <p>nCr(n, r) = n! / (r! * (n-r)!)
     * With modular arithmetic: nCr = fact[n] * invFact[r] * invFact[n-r] % MOD
     *
     * @param maxN maximum value of n (size of precomputed arrays)
     * @return array where [0] = factorials, [1] = inverse factorials
     *
     * Time:  O(maxN) for precomputation
     * Space: O(maxN)
     */
    public static long[][] precomputeFactorials(int maxN) {
        long[] fact = new long[maxN + 1];
        long[] invFact = new long[maxN + 1];

        // Compute factorials
        fact[0] = 1;
        for (int i = 1; i <= maxN; i++) {
            fact[i] = fact[i - 1] * i % MOD;
        }

        // Compute inverse factorials using Fermat's little theorem
        // invFact[maxN] = modPow(fact[maxN], MOD - 2, MOD)
        // Then work backwards: invFact[i] = invFact[i+1] * (i+1) % MOD
        invFact[maxN] = modPow(fact[maxN], MOD - 2, MOD);
        for (int i = maxN - 1; i >= 0; i--) {
            invFact[i] = invFact[i + 1] * (i + 1) % MOD;
        }

        return new long[][]{fact, invFact};
    }

    /**
     * Computes nCr (n choose r) using precomputed factorials.
     *
     * @param n       total items
     * @param r       items to choose
     * @param fact    precomputed factorials array
     * @param invFact precomputed inverse factorials array
     * @return nCr % MOD
     *
     * Time:  O(1) per query (after O(n) precomputation)
     * Space: O(1) per query
     */
    public static long nCr(int n, int r, long[] fact, long[] invFact) {
        if (r < 0 || r > n) return 0;
        return fact[n] % MOD * invFact[r] % MOD * invFact[n - r] % MOD;
    }

    /**
     * Computes nCr without precomputation — useful for one-off queries.
     * Uses the multiplicative formula to avoid computing full factorials.
     *
     * <p>nCr = n * (n-1) * ... * (n-r+1) / (r * (r-1) * ... * 1)
     *
     * @param n total items
     * @param r items to choose
     * @return nCr % MOD
     *
     * Time:  O(r * log MOD) — r multiplications + r modular inverses
     * Space: O(1)
     */
    public static long nCrDirect(int n, int r) {
        if (r < 0 || r > n) return 0;
        if (r > n - r) r = n - r; // Optimization: nCr(n,r) = nCr(n, n-r)

        long result = 1;
        for (int i = 0; i < r; i++) {
            result = result * ((n - i) % MOD) % MOD;
            result = result * modInverse(i + 1, MOD) % MOD;
        }

        return result;
    }

    // ==================== HAPPY NUMBER (LC 202) ====================

    /**
     * Determines if a number is a "happy number".
     * A happy number is defined by: starting with any positive integer,
     * replace the number by the sum of the squares of its digits.
     * Repeat until the number equals 1, or it loops endlessly in a cycle.
     *
     * <p>Algorithm: Use Floyd's cycle detection (slow/fast pointers)
     * on the digit-square-sum sequence. If slow == fast and it's 1 → happy.
     * If slow == fast and it's not 1 → cycle detected, not happy.
     *
     * <p>Applies to: LC 202 — Happy Number
     *
     * @param n the number to check
     * @return true if n is a happy number
     *
     * Time:  O(log n) per step; the sequence always reaches a cycle
     * Space: O(1) — Floyd's cycle detection uses no extra space
     */
    public static boolean isHappy(int n) {
        int slow = n;
        int fast = getDigitSquareSum(n);

        // Floyd's cycle detection
        while (fast != 1 && slow != fast) {
            slow = getDigitSquareSum(slow);          // Move 1 step
            fast = getDigitSquareSum(getDigitSquareSum(fast)); // Move 2 steps
        }

        return fast == 1;
    }

    /**
     * Alternative approach using a HashSet to detect cycles.
     * Easier to understand but uses O(k) space where k = cycle length.
     *
     * @param n the number to check
     * @return true if n is a happy number
     *
     * Time:  O(log n) per step
     * Space: O(k) where k is the number of unique values before cycle/1
     */
    public static boolean isHappyHashSet(int n) {
        Set<Integer> seen = new HashSet<>();

        while (n != 1 && !seen.contains(n)) {
            seen.add(n);
            n = getDigitSquareSum(n);
        }

        return n == 1;
    }

    /**
     * Computes the sum of squares of digits of n.
     * Example: 19 → 1^2 + 9^2 = 82
     *
     * @param n the number
     * @return sum of squares of its digits
     *
     * Time:  O(log n) — number of digits
     * Space: O(1)
     */
    private static int getDigitSquareSum(int n) {
        int sum = 0;
        while (n > 0) {
            int digit = n % 10;    // Extract last digit
            sum += digit * digit;  // Add its square
            n /= 10;              // Remove last digit
        }
        return sum;
    }

    // ==================== MAIN — USAGE EXAMPLES ====================

    /**
     * Demonstrates all math patterns with example inputs.
     */
    public static void main(String[] args) {
        System.out.println("========== MATH PATTERNS ==========\n");

        // --- GCD and LCM ---
        System.out.println("--- GCD and LCM ---");
        System.out.println("GCD(12, 18) = " + gcd(12, 18));     // 6
        System.out.println("GCD(48, 36) = " + gcd(48, 36));     // 12
        System.out.println("LCM(12, 18) = " + lcm(12, 18));     // 36
        System.out.println("LCM(4, 6) = " + lcm(4, 6));         // 12
        System.out.println();

        // --- Sieve of Eratosthenes (LC 204) ---
        System.out.println("--- Sieve of Eratosthenes (LC 204) ---");
        System.out.println("Count primes < 30: " + countPrimes(30)); // 10
        System.out.println("Primes up to 30: " + listPrimes(30));
        // [2, 3, 5, 7, 11, 13, 17, 19, 23, 29]
        System.out.println();

        // --- Primality Check ---
        System.out.println("--- Primality Check ---");
        int[] testNums = {1, 2, 3, 4, 17, 25, 97, 100};
        for (int num : testNums) {
            System.out.println("isPrime(" + num + ") = " + isPrime(num));
        }
        System.out.println();

        // --- Fast Exponentiation (LC 50) ---
        System.out.println("--- Fast Exponentiation (LC 50) ---");
        System.out.println("2.0^10 = " + myPow(2.0, 10));       // 1024.0
        System.out.println("2.0^(-2) = " + myPow(2.0, -2));     // 0.25
        System.out.println("modPow(2, 10, 1000000007) = " + modPow(2, 10, MOD)); // 1024
        System.out.println();

        // --- Modular Arithmetic ---
        System.out.println("--- Modular Arithmetic ---");
        long a = 1_000_000_000L, b = 1_000_000_000L;
        System.out.println("modAdd(" + a + ", " + b + ", MOD) = " + modAdd(a, b, MOD));
        System.out.println("modMul(" + a + ", " + b + ", MOD) = " + modMul(a, b, MOD));
        System.out.println("modSub(5, 8, 7) = " + modSub(5, 8, 7)); // 4
        System.out.println("modInverse(3, MOD) = " + modInverse(3, MOD));
        System.out.println("Verify: 3 * modInverse(3, MOD) % MOD = " + (3 * modInverse(3, MOD) % MOD));
        // Should be 1
        System.out.println();

        // --- Factorial and nCr ---
        System.out.println("--- Factorial and nCr ---");
        long[][] precomp = precomputeFactorials(20);
        long[] fact = precomp[0], invFact = precomp[1];
        System.out.println("5! = " + fact[5]);                   // 120
        System.out.println("10! = " + fact[10]);                 // 3628800
        System.out.println("nCr(10, 3) = " + nCr(10, 3, fact, invFact));   // 120
        System.out.println("nCr(20, 10) = " + nCr(20, 10, fact, invFact)); // 184756
        System.out.println("nCrDirect(10, 3) = " + nCrDirect(10, 3));      // 120
        System.out.println();

        // --- Happy Number (LC 202) ---
        System.out.println("--- Happy Number (LC 202) ---");
        int[] happyTests = {19, 2, 7, 4};
        for (int num : happyTests) {
            System.out.println("isHappy(" + num + ") = " + isHappy(num)
                + " (HashSet: " + isHappyHashSet(num) + ")");
        }
        // 19 → true (19 → 82 → 68 → 100 → 1)
        // 2 → false, 7 → true, 4 → false
    }
}
