// Error for a product ID that is already used
// Bonus: Custom Exceptions. Thrown when adding a product with an existing ID
public class DuplicateProductException extends Exception {
    // Constructor
    public DuplicateProductException(String message) {
        super(message);
    }
}