// Q2C - implementations of three sorting algorithms
// ============================================================
package sorting;

import java.util.Arrays;

// This class contains the three sorting algorithm implementations required for Q2C.
// Each method takes an int[] input array, copies it internally so the original
// is not modified (important for reusing the same dataset across multiple runs),
// and returns a SortResult containing timing, comparisons, and swaps/assignments.
public class SortAlgorithms {

    // SortResult is a simple container that holds the metrics from one sort run
    public static class SortResult {
        public final long comparisons; // number of element comparisons made
        public final long swapsOrAssigns; // swaps for insertion/quick, assignments for merge
        public final double timeMs; // total time taken in milliseconds

        SortResult(long comparisons, long swapsOrAssigns, double timeMs) {
            this.comparisons = comparisons;
            this.swapsOrAssigns = swapsOrAssigns;
            this.timeMs = timeMs;
        }
    }

    // -----------------------------------------------------------------------
    // INSERTION SORT
    // Best: O(n) | Average: O(n²) | Worst: O(n²) | Space: O(1) | Stable: yes
    // Works by building a sorted subarray on the left and inserting each
    // new element into its correct position by shifting larger elements right.
    // -----------------------------------------------------------------------
    public static SortResult insertionSort(int[] input) {
        // work on a copy so we don't destroy the original
        int[] arr = Arrays.copyOf(input, input.length);

        // counters stored in arrays so lambda/helper methods can increment them
        long[] compCounter = {0};
        long[] swapCounter = {0};

        long startTime = System.nanoTime();

        // start from index 1 because index 0 is trivially "sorted"
        for (int i = 1; i < arr.length; i++) {
            int keyValue = arr[i]; // the element we are trying to place correctly
            int j = i - 1;

            // shift elements that are greater than keyValue one position to the right
            while (j >= 0) {
                compCounter[0]++; // we are about to compare arr[j] with keyValue
                if (arr[j] > keyValue) {
                    arr[j + 1] = arr[j]; // shift right
                    swapCounter[0]++;
                    j--;
                } else {
                    break; // found the correct position
                }
            }
            arr[j + 1] = keyValue; // place keyValue in its correct sorted position
        }

        double elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0;
        return new SortResult(compCounter[0], swapCounter[0], elapsedMs);
    }

    // -----------------------------------------------------------------------
    // MERGE SORT
    // Best: O(n log n) | Average: O(n log n) | Worst: O(n log n) | Space: O(n) | Stable: yes
    // Divides array in half recursively until subarrays are size 1,
    // then merges them back together in sorted order.
    // Counts array assignments rather than swaps since it uses an auxiliary array.
    // -----------------------------------------------------------------------
    public static SortResult mergeSort(int[] input) {
        int[] arr = Arrays.copyOf(input, input.length);
        long[] compCounter   = {0};
        long[] assignCounter = {0};

        long startTime = System.nanoTime();
        doMergeSort(arr, 0, arr.length - 1, compCounter, assignCounter);
        double elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0;

        return new SortResult(compCounter[0], assignCounter[0], elapsedMs);
    }

    // recursive helper that divides the array and then merges the halves
    private static void doMergeSort(int[] arr, int left, int right, long[] comps, long[] assigns) {
        if (left >= right) return; // base case: subarray of size 0 or 1 is already sorted

        int mid = (left + right) / 2;

        // sort the left half
        doMergeSort(arr, left, mid, comps, assigns);

        // sort the right half
        doMergeSort(arr, mid + 1, right, comps, assigns);

        // merge the two sorted halves back together
        doMerge(arr, left, mid, right, comps, assigns);
    }

    // merges two adjacent sorted subarrays arr[left..mid] and arr[mid+1..right]
    private static void doMerge(int[] arr, int left, int mid, int right, long[] comps, long[] assigns) {
        // create a temporary array to hold the merged result
        int[] temp = new int[right - left + 1];

        int i = left;      // pointer into left half
        int j = mid + 1;   // pointer into right half
        int k = 0;         // pointer into temp

        // pick the smaller of the two front elements and copy it to temp
        while (i <= mid && j <= right) {
            comps[0]++; // comparing arr[i] against arr[j]
            if (arr[i] <= arr[j]) {
                temp[k++] = arr[i++];
            } else {
                temp[k++] = arr[j++];
            }
            assigns[0]++;
        }

        // copy any remaining elements from the left half
        while (i <= mid)   { temp[k++] = arr[i++]; assigns[0]++; }

        // copy any remaining elements from the right half
        while (j <= right) { temp[k++] = arr[j++]; assigns[0]++; }

        // copy the merged temp array back into the original array
        for (int x = 0; x < temp.length; x++) {
            arr[left + x] = temp[x];
            assigns[0]++;
        }
    }

    // -----------------------------------------------------------------------
    // QUICK SORT
    // Best: O(n log n) | Average: O(n log n) | Worst: O(n²) | Space: O(log n) | Stable: no
    // Picks a pivot, partitions elements around it, then recurses on each partition.
    // Uses a randomized pivot to avoid O(n²) worst case on sorted/reverse-sorted data.
    // -----------------------------------------------------------------------
    public static SortResult quickSort(int[] input) {
        int[] arr = Arrays.copyOf(input, input.length);
        long[] compCounter = {0};
        long[] swapCounter = {0};

        long startTime = System.nanoTime();
        doQuickSort(arr, 0, arr.length - 1, compCounter, swapCounter);
        double elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0;

        return new SortResult(compCounter[0], swapCounter[0], elapsedMs);
    }

    // recursive helper
    private static void doQuickSort(int[] arr, int low, int high, long[] comps, long[] swaps) {
        if (low >= high) return;
        int pivotIndex = partition(arr, low, high, comps, swaps);
        doQuickSort(arr, low,           pivotIndex - 1, comps, swaps);
        doQuickSort(arr, pivotIndex + 1, high,          comps, swaps);
    }

    // partition: rearranges arr[low..high] so elements <= pivot are left of pivot
    // returns the final index of the pivot element
    private static int partition(int[] arr, int low, int high, long[] comps, long[] swaps) {
        // randomize pivot choice to prevent O(n²) on already-sorted input
        int randomPos = low + (int) (Math.random() * (high - low + 1));
        doSwap(arr, randomPos, high, swaps); // move pivot to the end temporarily

        int pivotValue = arr[high];
        int boundary   = low - 1; // boundary tracks the last position with a value <= pivot

        for (int current = low; current < high; current++) {
            comps[0]++; // comparing arr[current] against the pivot
            if (arr[current] <= pivotValue) {
                boundary++;
                doSwap(arr, boundary, current, swaps); // bring this element to the left partition
            }
        }

        // place the pivot in its correct final sorted position
        doSwap(arr, boundary + 1, high, swaps);
        return boundary + 1;
    }

    // helper to swap two elements in the array
    private static void doSwap(int[] arr, int indexA, int indexB, long[] swaps) {
        if (indexA == indexB) return; // no point swapping an element with itself
        int temp = arr[indexA];
        arr[indexA] = arr[indexB];
        arr[indexB] = temp;
        swaps[0]++;
    }
}
