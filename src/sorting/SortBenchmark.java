// Q2C - benchmark driver for the three sorting algorithms
// ============================================================
package sorting;

import java.util.Random;

// This is the driver class for Question 2C.
// It benchmarks Insertion Sort, Merge Sort, and Quick Sort across all
// five dataset types and four input sizes. Results are printed in a table.
// Run with: java -cp src sorting.SortBenchmark
public class SortBenchmark {

    // number of runs per configuration - we average across these for stability
    static final int RUNS = 5;

    // the four input sizes to test
    static final int[] SIZES = {100, 1_000, 10_000, 100_000};

    // fixed random seed so results are reproducible
    static final Random RNG = new Random(42);

    // the five dataset types to test
    static final String[] DATASET_TYPES = {
        "Random", "Sorted", "Reverse Sorted", "Nearly Sorted", "Many Duplicates"
    };

    public static void main(String[] args) {

        System.out.println("================================================================");
        System.out.println("SORTING ALGORITHMS COMPARISON");
        System.out.println("Algorithms: Insertion Sort, Merge Sort, Quick Sort");
        System.out.printf("Runs per configuration: %d%n", RUNS);
        System.out.println("================================================================");

        for (String datasetType : DATASET_TYPES) {
            System.out.println("\n--- " + datasetType.toUpperCase() + " DATA ---");
            printTableHeader();

            for (int n : SIZES) {
                // generate the base dataset for this type and size
                int[] baseData = buildDataset(datasetType, n);

                // check if we should skip Insertion Sort for this config
                // we skip it at n=100,000 for slow cases to keep the benchmark practical
                boolean skipInsertion = n >= 100_000 &&
                    (datasetType.equals("Random") ||
                     datasetType.equals("Reverse Sorted") ||
                     datasetType.equals("Many Duplicates"));

                if (skipInsertion) {
                    System.out.printf(
                        "  %-16s %8d  %-12s  %-12s  %-14s  %s%n",
                        "Insertion", n, "N/A", "N/A", "N/A", "N/A"
                    );
                } else {
                    runBenchmark("Insertion", baseData, n, "insertion");
                }
                runBenchmark("Merge", baseData, n, "merge");
                runBenchmark("Quick", baseData, n, "quick");

                System.out.println(); // blank line between sizes
            }
        }

        System.out.println("================================================================");
    }

    // runs the specified algorithm RUNS times on a copy of baseData and prints one result row
    static void runBenchmark(String algorithmName, int[] baseData, int n, String key) {
        double[] timeResults = new double[RUNS];
        long lastComparisons = 0;
        long lastSwapsOrAssigns = 0;

        for (int run = 0; run < RUNS; run++) {
            SortAlgorithms.SortResult result;
            if (key.equals("insertion")) {
                result = SortAlgorithms.insertionSort(baseData);
            } else if (key.equals("merge")) {
                result = SortAlgorithms.mergeSort(baseData);
            } else {
                result = SortAlgorithms.quickSort(baseData);
            }
            timeResults[run]   = result.timeMs;
            lastComparisons    = result.comparisons;
            lastSwapsOrAssigns = result.swapsOrAssigns;
        }

        double meanTime = calculateMean(timeResults);
        double stdTime  = calculateStdDev(timeResults, meanTime);

        System.out.printf(
            "  %-16s %8d  %-12.3f  %-12.3f  %-14d  %d%n",
            algorithmName, n, meanTime, stdTime, lastComparisons, lastSwapsOrAssigns
        );
    }

    static void printTableHeader() {
        System.out.printf(
            "  %-16s %8s  %-12s  %-12s  %-14s  %s%n",
            "Algorithm", "n", "Mean (ms)", "StdDev (ms)", "Comparisons", "Swaps/Assigns"
        );
        System.out.println("  " + "-".repeat(85));
    }

    // calculate arithmetic mean of an array of doubles
    static double calculateMean(double[] values) {
        double sum = 0.0;
        for (double v : values) sum += v;
        return sum / values.length;
    }

    // calculate population standard deviation
    static double calculateStdDev(double[] values, double mean) {
        double sumSquaredDiffs = 0.0;
        for (double v : values) {
            double diff = v - mean;
            sumSquaredDiffs += diff * diff;
        }
        return Math.sqrt(sumSquaredDiffs / values.length);
    }

    // generates a dataset of the given type and size
    static int[] buildDataset(String type, int n) {
        int[] data = new int[n];

        switch (type) {
            case "Random":
                for (int i = 0; i < n; i++) data[i] = RNG.nextInt(n * 10);
                break;
            case "Sorted":
                for (int i = 0; i < n; i++) data[i] = i;
                break;
            case "Reverse Sorted":
                for (int i = 0; i < n; i++) data[i] = n - i;
                break;
            case "Nearly Sorted":
                for (int i = 0; i < n; i++) data[i] = i; // start sorted
                int numSwaps = Math.max(1, n / 10);       // swap about 10%
                for (int i = 0; i < numSwaps; i++) {
                    int a = RNG.nextInt(n);
                    int b = RNG.nextInt(n);
                    int temp = data[a]; data[a] = data[b]; data[b] = temp;
                }
                break;
            case "Many Duplicates":
                for (int i = 0; i < n; i++) data[i] = RNG.nextInt(10); // only 10 distinct values
                break;
        }

        return data;
    }
}
