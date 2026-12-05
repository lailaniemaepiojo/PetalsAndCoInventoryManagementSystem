// Error for not enough stock
// Bonus: Custom Exceptions. Thrown when stock deduction exceeds available stock
public class InsufficientStockException extends Exception {
    // Constructor
    public InsufficientStockException(String message) {
        super(message);
    }
}