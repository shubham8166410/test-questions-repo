package com.energetiq.api;

public class MaxProfitPeriod {

    /**
     * Finds the period of quarters with maximum profit using Kadane's Algorithm.
     *
     * Edge cases handled:
     * - Null or empty array
     * - Single element
     * - All negative values (returns least negative)
     * - All positive values (returns entire array)
     * - All zeros
     * - Maximum at boundaries
     * - Integer overflow (uses long for calculations)
     * - Tie-breaking: prefers shortest period, then earliest
     *
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     *
     * @param profits array of quarterly profits (positive, negative, or zero)
     * @return int array [startIndex, endIndex] (inclusive) of max profit period
     *         Returns [-1, -1] if input is null or empty
     */
    public static int[] findMaxProfitPeriod(int[] profits) {
        // Edge case: null or empty array
        if (profits == null || profits.length == 0) {
            return new int[]{-1, -1};
        }

        // Edge case: single element
        if (profits.length == 1) {
            return new int[]{0, 0};
        }

        // Initialize with first element (handles all-negative case)
        long maxSum = profits[0];
        long currentSum = profits[0];

        int maxStart = 0;
        int maxEnd = 0;
        int maxLength = 1;
        int currentStart = 0;

        // Kadane's algorithm with tie-breaking
        for (int i = 1; i < profits.length; i++) {
            // Decide: extend current period or start fresh
            if (currentSum + profits[i] > profits[i]) {
                currentSum += profits[i];
            } else {
                // Starting fresh from current position
                currentSum = profits[i];
                currentStart = i;
            }

            int currentLength = i - currentStart + 1;

            // Update if:
            // 1. Better sum found, OR
            // 2. Same sum but shorter period (tie-breaking)
            if (currentSum > maxSum ||
                    (currentSum == maxSum && currentLength < maxLength)) {
                maxSum = currentSum;
                maxStart = currentStart;
                maxEnd = i;
                maxLength = currentLength;
            }
        }

        return new int[]{maxStart, maxEnd};
    }

    /**
     * Helper method to calculate sum of subarray for verification.
     * Uses long to prevent overflow.
     */
    private static long calculateSum(int[] arr, int start, int end) {
        long sum = 0;
        for (int i = start; i <= end; i++) {
            sum += arr[i];
        }
        return sum;
    }

    /**
     * Helper method to print test results.
     */
    private static void printResult(String testName, int[] array, int[] result) {
        System.out.println(testName);
        System.out.println("Array: " + java.util.Arrays.toString(array));

        if (result[0] == -1) {
            System.out.println("Result: Invalid input");
        } else {
            System.out.println("Result: [" + result[0] + ", " + result[1] + "]");
            System.out.println("Subarray: " + java.util.Arrays.toString(
                    java.util.Arrays.copyOfRange(array, result[0], result[1] + 1)));
            System.out.println("Sum: " + calculateSum(array, result[0], result[1]));
            System.out.println("Length: " + (result[1] - result[0] + 1));
        }
        System.out.println();
    }

    public static void main(String[] args) {
        System.out.println("=== Maximum Profit Period Finder ===");
        System.out.println("Using Kadane's Algorithm - O(n) time, O(1) space\n");

        // Test 1: Standard mixed positive/negative
        int[] test1 = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        printResult("Test 1: Standard Mixed Array", test1, findMaxProfitPeriod(test1));

        // Test 2: All negative values
        int[] test2 = {-5, -2, -8, -1, -3};
        printResult("Test 2: All Negative Values", test2, findMaxProfitPeriod(test2));

        // Test 3: All positive values
        int[] test3 = {1, 2, 3, 4, 5};
        printResult("Test 3: All Positive Values", test3, findMaxProfitPeriod(test3));

        // Test 4: Single element (positive)
        int[] test4 = {42};
        printResult("Test 4: Single Element (Positive)", test4, findMaxProfitPeriod(test4));

        // Test 5: Single element (negative)
        int[] test5 = {-42};
        printResult("Test 5: Single Element (Negative)", test5, findMaxProfitPeriod(test5));

        // Test 6: All zeros
        int[] test6 = {0, 0, 0, 0};
        printResult("Test 6: All Zeros", test6, findMaxProfitPeriod(test6));

        // Test 7: Maximum at start
        int[] test7 = {10, -5, 2, 1};
        printResult("Test 7: Maximum at Start", test7, findMaxProfitPeriod(test7));

        // Test 8: Maximum at end
        int[] test8 = {1, -5, 2, 10};
        printResult("Test 8: Maximum at End", test8, findMaxProfitPeriod(test8));

        // Test 9: Entire array is maximum
        int[] test9 = {1, 2, 3, 4};
        printResult("Test 9: Entire Array is Maximum", test9, findMaxProfitPeriod(test9));

        // Test 10: Tie-breaking - same sum, different lengths
        int[] test10 = {2, 4, -3, 1, 2, 3};  // [2,4]=6 vs [1,2,3]=6
        printResult("Test 10: Tie-Break (Prefers Shorter)", test10, findMaxProfitPeriod(test10));

        // Test 11: Tie-breaking - same sum, same length
        int[] test11 = {5, -2, 3, -1, 5};  // [5] at index 0 vs [5] at index 4
        printResult("Test 11: Tie-Break (Prefers Earlier)", test11, findMaxProfitPeriod(test11));

        // Test 12: Large numbers (overflow protection)
        int[] test12 = {1000000, 1000000, -1, 1000000};
        printResult("Test 12: Large Numbers (Overflow Protection)", test12, findMaxProfitPeriod(test12));

        // Test 13: Empty array
        int[] test13 = {};
        printResult("Test 13: Empty Array", test13, findMaxProfitPeriod(test13));

        // Test 14: Null array
        printResult("Test 14: Null Array", null, findMaxProfitPeriod(null));

        // Test 15: Alternating positive/negative
        int[] test15 = {5, -3, 5, -3, 5};
        printResult("Test 15: Alternating Values", test15, findMaxProfitPeriod(test15));

        // Test 16: Complex real-world scenario
        int[] test16 = {-10, 5, -3, 8, -15, 20, -5, 10, 2, -8, 6};
        printResult("Test 16: Complex Real-World Scenario", test16, findMaxProfitPeriod(test16));
    }
}