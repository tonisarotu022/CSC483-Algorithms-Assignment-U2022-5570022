// Q1C: Hybrid search index using ArrayList + HashMap
// ============================================================
package search;

import java.util.ArrayList;
import java.util.HashMap;

// Q1C: HybridIndex is the implementation of the hybrid search approach.
// Internally it uses two separate data structures:
//   1. An ArrayList sorted by productId, allowing binary search (O(log n) by ID)
//   2. A HashMap keyed by productName for O(1) average-case name lookups
//
// This way we get fast searches by both ID and name at the cost of O(n) insertions.
public class HybridIndex {

    // internal sorted list - always kept sorted by productId
    // this allows us to apply binary search for ID-based lookups
    private final ArrayList<Product> sortedList = new ArrayList<>();

    // hash map for name-based lookups
    // maps productName string -> Product object for O(1) average lookup
    private final HashMap<String, Product> nameMap = new HashMap<>();

    // bulkLoad - load all products at once from a pre-sorted array
    // This is O(n) because we just append in order rather than inserting one by one
    // which would be O(n²) total for n insertions
    public void bulkLoad(Product[] alreadySorted) {
        // since the input is already sorted, we can just append each product in sequence
        for (int i = 0; i < alreadySorted.length; i++) {
            Product currentProduct = alreadySorted[i];
            sortedList.add(currentProduct);           // append to sorted list: O(1) amortised
            nameMap.put(currentProduct.getProductName(), currentProduct); // add to name map: O(1)
        }
    }

    // addProduct - insert a single new product into the existing index
    // This is O(log n) to find the insert position + O(n) to shift, so overall O(n)
    public void addProduct(Product p) {
        // first find where in the sorted list this product should go
        int position = findInsertPosition(p.getProductId());

        // insert at that position in the sorted list
        // ArrayList.add(index, element) shifts everything from that index right by 1
        sortedList.add(position, p);

        // also add to the name map so name lookups stay up to date
        nameMap.put(p.getProductName(), p);
    }

    // findInsertPosition - binary search to find where a new ID should be inserted
    // Returns the index at which the new product should be placed to maintain sorted order
    // Time: O(log n)
    private int findInsertPosition(int targetId) {
        int low  = 0;
        int high = sortedList.size() - 1;

        while (low <= high) {
            int mid = (low + high) / 2;
            int midId = sortedList.get(mid).getProductId();

            if (midId < targetId) {
                low = mid + 1; // go right
            } else {
                high = mid - 1; // go left
            }
        }

        // low is now the correct insertion index
        return low;
    }

    // searchByName - look up a product by its name using the HashMap
    // This is O(1) average time because HashMap hashes the key directly
    // Returns null if no product with that name exists
    public Product searchByName(String name) {
        return nameMap.get(name);
    }

    // searchById - binary search on the sorted ArrayList for an ID
    // Time: O(log n)
    public Product searchById(int targetId) {
        int low  = 0;
        int high = sortedList.size() - 1;

        while (low <= high) {
            int mid = (low + high) / 2;
            Product midProduct = sortedList.get(mid);

            if (midProduct.getProductId() == targetId) {
                return midProduct; // found it
            } else if (midProduct.getProductId() < targetId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return null; // not found
    }

    // returns how many products are currently stored in this index
    public int size() { return sortedList.size(); }
}