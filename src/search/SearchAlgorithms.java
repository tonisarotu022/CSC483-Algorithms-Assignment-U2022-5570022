// Q1B.2 - all three search methods + addProduct
// ============================================================
package search;

// This class contains all the static search methods required by Q1B.2 and Q1B.3.
// All methods are static, so we can call them like SearchAlgorithms.method()
// without needing to create a SearchAlgorithms object first.
public class SearchAlgorithms {

    // Q1B.2 - method 1: sequential search by product ID
    // This checks every element in the array from index 0 onwards until it finds
    // a product whose ID matches the target, or returns null if nothing matched.
    // Time complexity: O(1) best case, O(n) average and worst case.
    // This works on unsorted arrays because we check every element anyway.
    public static Product sequentialSearchById(Product[] products, int targetId) {
        // loop through every product in the array from left to right
        for (int index = 0; index < products.length; index++) {
            // check if the current product's ID matches what we are looking for
            if (products[index].getProductId() == targetId) {
                // found it! return this product immediately
                return products[index];
            }
        }
        // if we reach here we went through the whole array and found nothing
        return null;
    }

    // Q1B.2 - method 2: binary search by product ID
    // This is much faster than sequential search for large arrays, but it
    // REQUIRES that the array is already sorted by productId ascending.
    // Time complexity: O(1) best case, O(log n) average and worst case.
    public static Product binarySearchById(Product[] products, int targetId) {
        // we maintain two pointers - low is the start and high is the end of our search space
        int low  = 0;
        int high = products.length - 1;

        // keep looping as long as there is still a valid search space remaining
        while (low <= high) {
            // calculate the middle index - using (low + high) / 2
            int midIndex = (low + high) / 2;

            // get the ID of the product at the middle position
            int middleId = products[midIndex].getProductId();

            if (middleId == targetId) {
                // we found it at the middle position
                return products[midIndex];
            } else if (middleId < targetId) {
                // the middle ID is smaller than the target
                // so the target must be in the RIGHT half of the current search space
                low = midIndex + 1;
            } else {
                // the middle ID is larger than the target
                // so the target must be in the LEFT half of the current search space
                high = midIndex - 1;
            }
        }

        // search space exhausted without finding the target
        return null;
    }

    // Q1B.2 - method 3: sequential search by product name
    // We have to use sequential search here because product names are not sorted.
    // Binary search cannot be applied to unsorted data.
    // The comparison is case-insensitive using equalsIgnoreCase().
    // Time complexity: O(n) average and worst case.
    public static Product searchByName(Product[] products, String targetName) {
        // go through every product in the array
        for (int i = 0; i < products.length; i++) {
            // compare names ignoring case differences so "laptop" matches "Laptop"
            boolean nameMatches = products[i].getProductName().equalsIgnoreCase(targetName);
            if (nameMatches) {
                return products[i]; // found a match, return it
            }
        }
        // nothing found
        return null;
    }

    // Q1B.3 / Q1C - addProduct: insert a new product into a sorted array
    // Java arrays are fixed in size, so we have to create a new array that is one element larger.
    // We find the correct position to insert so the sorted order is preserved.
    // Time complexity: O(n) because we may need to shift all elements.
    public static Product[] addProduct(Product[] products, Product newProduct) {
        // create a new array that has one more slot than the original
        Product[] newArray = new Product[products.length + 1];

        // find the correct insertion position by scanning from the start
        // we copy elements with smaller IDs first, then insert, then copy the rest
        int insertPos = 0;

        // copy all products with IDs smaller than the new product's ID
        while (insertPos < products.length &&
               products[insertPos].getProductId() < newProduct.getProductId()) {
            newArray[insertPos] = products[insertPos];
            insertPos++;
        }

        // now insertPos is the correct position for the new product
        newArray[insertPos] = newProduct;

        // copy the remaining products (all with IDs larger than the new product)
        for (int i = insertPos; i < products.length; i++) {
            newArray[i + 1] = products[i];
        }

        // return the new larger array
        return newArray;
    }
}
