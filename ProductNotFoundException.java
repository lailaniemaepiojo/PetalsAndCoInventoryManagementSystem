// Error for a product ID that does not exist
// Bonus: Custom Exceptions & Thrown when a requested product ID is not found
public class ProductNotFoundException extends Exception {
    // Constructor
    public ProductNotFoundException(String message) {
        super(message);
    }
}