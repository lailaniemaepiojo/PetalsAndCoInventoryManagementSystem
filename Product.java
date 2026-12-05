import java.time.LocalDate; // Bonus: Expiry and Warranty Alerts

// Base class for all products
public abstract class Product implements Exportable { // Bonus: Interfaces

    private String id;
    private String name;
    private double unitPrice;
    private int quantity;
    private int reorderLevel;
    private LocalDate trackingDate; // Bonus: Expiry and Warranty Alerts Expiry date for flowers; warranty end date for supplies/accessories

    // Constructor
    public Product(String id, String name, double unitPrice, int quantity, int reorderLevel, LocalDate trackingDate) { // Bonus: Expiry and Warranty Alerts
        setId(id);
        setName(name);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
        setReorderLevel(reorderLevel);
        setTrackingDate(trackingDate); // Bonus: Expiry and Warranty Alerts
    }

    // Getters and setters (setters reject invalid values)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id != null && !id.isBlank() && !id.contains(",")) {
            this.id = id.trim();
        } else {
            throw new IllegalArgumentException("ID cannot be blank or contain a comma.");
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name.trim();
        } else {
            throw new IllegalArgumentException("Name cannot be null or blank.");
        }
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (Double.isFinite(unitPrice) && unitPrice >= 0) {
            this.unitPrice = unitPrice;
        } else {
            throw new IllegalArgumentException("Unit price must be a valid non-negative number.");
        }
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity >= 0) {
            this.quantity = quantity;
        } else {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel >= 0) {
            this.reorderLevel = reorderLevel;
        } else {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
    }

    // Bonus: Expiry and Warranty Alerts Getter & setter for expiry / warranty date
    public LocalDate getTrackingDate() {
        return trackingDate;
    }

    public void setTrackingDate(LocalDate trackingDate) {
        if (trackingDate != null) {
            this.trackingDate = trackingDate;
        } else {
            throw new IllegalArgumentException("Expiry/warranty date cannot be null.");
        }
    }

    // Returns the expiry or warranty status
    // Bonus: Expiry and Warranty Alerts Flags expired/out-of-warranty or near-expiry (within 7 days) items
    public String getDateAlertStatus(LocalDate referenceDate) {
        if (trackingDate.isBefore(referenceDate)) {
            return "EXPIRED / OUT OF WARRANTY (" + trackingDate + ")";
        }
        if (!trackingDate.isAfter(referenceDate.plusDays(7))) {
            return "NEAR EXPIRY (" + trackingDate + ")";
        }
        return "OK (" + trackingDate + ")";
    }

    // True if expired or due within 7 days
    public boolean hasDateAlert(LocalDate referenceDate) {
        return trackingDate.isBefore(referenceDate) || !trackingDate.isAfter(referenceDate.plusDays(7));
    }

    // Price times quantity
    public double getInventoryValue() {
        return unitPrice * quantity;
    }

    // Price used at checkout
    // Bonus: Point-of-Sale Module & Interfaces Polymorphic unit price after category promo
    public double getEffectiveUnitPrice() {
        return unitPrice;
    }

    // Name of the category
    public abstract String getCategoryName();

    // Category-specific detail for display
    public abstract String getProductVariant();

    // Color of the product
    public abstract String getProductColor();

    // Detail value saved to file
    public abstract String getRawCategoryDetail();

    // Updates the type and optional color (Type|Color)
    public abstract void updateCategoryDetails(String newValue);

    // Converts the object into one CSV line
    @Override
    public String toCsvRow() { // Bonus: File Persistence & Interfaces
        return String.join(",",
                getClass().getSimpleName(),
                escapeCsv(id),
                escapeCsv(name),
                String.valueOf(unitPrice),
                String.valueOf(quantity),
                String.valueOf(reorderLevel),
                escapeCsv(getRawCategoryDetail()),
                escapeCsv(getProductColor()),
                trackingDate.toString()); // Bonus: Expiry and Warranty Alerts
    }

    // Adds quotes if the text has a comma or quote
    protected static String escapeCsv(String value) { // Bonus: File Persistence
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}