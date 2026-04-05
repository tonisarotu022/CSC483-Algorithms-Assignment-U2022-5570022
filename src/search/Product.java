// Q1B.1 - Product class for TechMart catalogue
// ============================================================
package search;

// This class represents a single product in the TechMart online store catalogue.
// All attributes are private (encapsulation) and accessed through getter methods.
// Q1B.1 requires: productId, productName, category, price, stockQuantity
public class Product {

    // all five required attributes, all private so they can't be changed externally
    private int    productId; // unique identifier for this product
    private String productName; // the display name of the product
    private String category; // what category this product belongs to
    private double price;  // price of the product in whatever currency
    private int    stockQuantity; // how many units are currently in stock

    // constructor - takes all five fields and assigns them to the instance variables
    public Product(int productId, String productName, String category, double price, int stockQuantity) {
        this.productId     = productId;
        this.productName   = productName;
        this.category      = category;
        this.price         = price;
        this.stockQuantity = stockQuantity;
    }

    // getter methods below - these are the only way external code can read the fields

    // returns the unique product ID
    public int getProductId() { return productId; }

    // returns the product name
    public String getProductName() { return productName; }

    // returns the product category
    public String getCategory() { return category; }

    // returns the product price
    public double getPrice() { return price; }

    // returns how many of this product are in stock
    public int getStockQuantity() { return stockQuantity; }

    // toString is useful for debugging and printing product information
    @Override
    public String toString() {
        // we use String.format to align the output nicely in a table-like format
        return String.format(
            "Product[id=%-6d name=%-30s category=%-15s price=%8.2f stock=%d]",
            productId, productName, category, price, stockQuantity
        );
    }
}
