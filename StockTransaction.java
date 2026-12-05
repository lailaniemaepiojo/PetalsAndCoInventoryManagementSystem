import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Record of one inventory change
public class StockTransaction implements Exportable { // Bonus: Interfaces

    private final int sequenceNumber;
    private final String type;
    private final String productId;
    private final int quantity;
    private final String timestamp;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Constructor
    public StockTransaction(int sequenceNumber, String type, String productId, int quantity) {
        this(sequenceNumber, type, productId, quantity, LocalDateTime.now().format(FORMATTER)); // Bonus: File Persistence
    }

    // Bonus: File Persistence - Constructor used when restoring transactions from CSV
    public StockTransaction(int sequenceNumber, String type, String productId, int quantity, String timestamp) {
        this.sequenceNumber = sequenceNumber;
        this.type = type;
        this.productId = productId;
        this.quantity = quantity;
        this.timestamp = timestamp;
    }

    // Getters
    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public String getType() {
        return type;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getTimestamp() {
        return timestamp;
    }

    // Converts the object into one CSV line
    @Override
    public String toCsvRow() { // Bonus: File Persistence & Interfaces
        return String.join(",",
                String.valueOf(sequenceNumber),
                type,
                productId,
                String.valueOf(quantity),
                timestamp);
    }

    // Text shown in the transaction history
    @Override
    public String toString() {
        return String.format("#%-4d | %-10s | ID: %-8s | Qty: %-5d | %s",
                sequenceNumber, type, productId, quantity, timestamp);
    }
}