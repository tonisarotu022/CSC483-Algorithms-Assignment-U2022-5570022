// Q1B.3 + Q1C - driver and benchmark for Q1
// ============================================================
package search;

import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

// This is the main driver class for Question 1.
// It generates 100,000 products, benchmarks sequential vs binary search,
// and also demos the hybrid index for name searches and insertions.
// Run with: java -cp src search.SearchBenchmark
public class SearchBenchmark {

    // total number of products in the dataset
    static final int TOTAL_PRODUCTS = 100_000;

    // how many times we run each operation to get an average time
    static final int BENCHMARK_RUNS = 5;

    // fixed seed so results are reproducible every run
    static final Random RNG = new Random(42);

    // the five product categories used to assign categories to generated products
    static final String[] CATEGORIES = {
        "Electronics", "Laptops", "Phones", "Tablets", "Accessories"
    };

    public static void main(String[] args) {

        // ---- Step 1: Generate the dataset ----
        // We create all integers from 1 to 200,000, shuffle them,
        // and take the first 100,000. This guarantees unique IDs with no retry loop.
        Integer[] allPossibleIds = new Integer[200_000];
        for (int i = 0; i < allPossibleIds.length; i++) {
            allPossibleIds[i] = i + 1; // IDs from 1 to 200,000
        }
        Collections.shuffle(Arrays.asList(allPossibleIds), RNG);

        // build the product array from the first TOTAL_PRODUCTS shuffled IDs
        Product[] products = new Product[TOTAL_PRODUCTS];
        for (int i = 0; i < TOTAL_PRODUCTS; i++) {
            int id = allPossibleIds[i];
            products[i] = new Product(
                id,
                "Product_" + id,
                CATEGORIES[i % CATEGORIES.length],
                10.0 + RNG.nextDouble() * 990.0, // price between 10 and 1000
                RNG.nextInt(100)                 // stock between 0 and 99
            );
        }

        // sort by productId - required precondition for binary search
        Arrays.sort(products, (a, b) -> Integer.compare(a.getProductId(), b.getProductId()));

        // ---- Step 2: Print header ----
        System.out.println("================================================================");
        System.out.printf("TECHMART SEARCH PERFORMANCE ANALYSIS (n = %,d products)%n", TOTAL_PRODUCTS);
        System.out.println("================================================================\n");

        // ---- Sequential Search benchmarks ----
        System.out.println("SEQUENTIAL SEARCH:");

        // best case: the target is at index 0
        double seqBest = getAverageTime(
            () -> SearchAlgorithms.sequentialSearchById(products, products[0].getProductId())
        );
        System.out.printf("  Best Case  (ID at index 0):   %8.3f ms%n", seqBest);

        // average case: target is somewhere around the middle
        double seqAvg = getAverageTime(
            () -> SearchAlgorithms.sequentialSearchById(products, products[TOTAL_PRODUCTS / 2].getProductId())
        );
        System.out.printf("  Average Case (ID at middle):  %8.3f ms%n", seqAvg);

        // worst case: target does not exist so every element must be checked
        double seqWorst = getAverageTime(
            () -> SearchAlgorithms.sequentialSearchById(products, -1)
        );
        System.out.printf("  Worst Case (ID not found):    %8.3f ms%n%n", seqWorst);

        // ---- Binary Search benchmarks ----
        System.out.println("BINARY SEARCH:");

        // best case: target is exactly at the middle (found in 1 comparison)
        double binBest = getAverageTime(
            () -> SearchAlgorithms.binarySearchById(products, products[TOTAL_PRODUCTS / 2].getProductId())
        );
        System.out.printf("  Best Case  (ID at middle):    %8.3f ms%n", binBest);

        // average case: target is somewhere not at the middle
        double binAvg = getAverageTime(
            () -> SearchAlgorithms.binarySearchById(products, products[TOTAL_PRODUCTS / 4].getProductId())
        );
        System.out.printf("  Average Case (random pos):    %8.3f ms%n", binAvg);

        // worst case: target not present, binary search runs full log(n) path
        double binWorst = getAverageTime(
            () -> SearchAlgorithms.binarySearchById(products, -1)
        );
        System.out.printf("  Worst Case (ID not found):    %8.3f ms%n%n", binWorst);

        // compute and print speedup ratio
        double speedup = (seqAvg > 0 && binAvg > 0) ? seqAvg / binAvg : Double.NaN;
        System.out.printf("PERFORMANCE IMPROVEMENT: Binary search is ~%.0fx faster on average%n%n", speedup);

        // ---- Hybrid Name Search benchmarks (Q1C) ----
        System.out.println("HYBRID NAME SEARCH:");

        // bulk-load from the already-sorted product array into the hybrid index
        HybridIndex hybrid = new HybridIndex();
        hybrid.bulkLoad(products);

        // time a name search (should be O(1) via HashMap)
        String nameToFind = products[TOTAL_PRODUCTS / 2].getProductName();
        double nameSearchTime = getAverageTime(() -> hybrid.searchByName(nameToFind));
        System.out.printf("  Average search time (by name): %8.6f ms%n", nameSearchTime);

        // time 100 individual insertions (each is O(n) due to ArrayList shifting)
        Product[] newProducts = new Product[100];
        for (int i = 0; i < 100; i++) {
            int id = allPossibleIds[TOTAL_PRODUCTS + i]; // IDs not already in the index
            newProducts[i] = new Product(id, "NewProduct_" + id, "New Category", 50.0, 10);
        }

        long totalInsertTime = 0;
        for (Product p : newProducts) {
            long startTime = System.nanoTime();
            hybrid.addProduct(p);
            totalInsertTime += System.nanoTime() - startTime;
        }
        double avgInsertMs = totalInsertTime / (double) newProducts.length / 1_000_000.0;
        System.out.printf("  Average insert time (addProduct): %8.3f ms%n", avgInsertMs);

        System.out.println("\n================================================================");

        // ---- Small array demo for addProduct (Q1B.3) ----
        System.out.println("\nDEMO: addProduct on a small sorted array");
        Product[] smallArray = {
            new Product(10, "Alpha",   "A", 9.99,  5),
            new Product(30, "Charlie", "C", 29.99, 2),
            new Product(50, "Echo",    "E", 49.99, 8)
        };
        Product newItem = new Product(20, "Bravo", "B", 19.99, 3);

        // extract just the IDs for printing
        int[] beforeIds = Arrays.stream(smallArray).mapToInt(Product::getProductId).toArray();
        System.out.println("  Before: " + Arrays.toString(beforeIds));

        smallArray = SearchAlgorithms.addProduct(smallArray, newItem);

        int[] afterIds = Arrays.stream(smallArray).mapToInt(Product::getProductId).toArray();
        System.out.println("  After:  " + Arrays.toString(afterIds));
        System.out.println("================================================================");
    }

    // helper method: runs the given operation BENCHMARK_RUNS times and returns average ms
    static double getAverageTime(Runnable operation) {
        long totalNano = 0;
        for (int run = 0; run < BENCHMARK_RUNS; run++) {
            long startNano = System.nanoTime();
            operation.run();
            totalNano += System.nanoTime() - startNano;
        }
        // convert from nanoseconds to milliseconds and divide by number of runs
        return totalNano / (double) BENCHMARK_RUNS / 1_000_000.0;
    }
}

