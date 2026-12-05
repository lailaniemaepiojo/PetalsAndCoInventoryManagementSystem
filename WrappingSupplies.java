import java.time.LocalDate; // Bonus: Expiry and Warranty Alerts

// Product category for wrapping supplies
public class WrappingSupplies extends Product {

    private String wrapType;
    private String color;

    // Constructor
    public WrappingSupplies(String id, String name, double unitPrice, int quantity, int reorderLevel,
                            String wrapType, String color, LocalDate warrantyEndDate) { // Bonus: Expiry and Warranty Alerts
        super(id, name, unitPrice, quantity, reorderLevel, warrantyEndDate); // Bonus: Expiry and Warranty Alerts
        setWrapType(wrapType);
        setColor(color);
    }

    // Getters and setters (setters reject invalid values)
    public String getWrapType() {
        return wrapType;
    }

    public void setWrapType(String wrapType) {
        if (wrapType != null && !wrapType.isBlank()) {
            this.wrapType = wrapType.trim();
        } else {
            throw new IllegalArgumentException("Wrapping type cannot be null or blank.");
        }
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color != null && !color.isBlank()) {
            this.color = color.trim();
        } else {
            throw new IllegalArgumentException("Color cannot be null or blank.");
        }
    }

    // Name of the category
    @Override
    public String getCategoryName() {
        return "Wrapping Supplies";
    }

    // Category-specific detail for display
    @Override
    public String getProductVariant() {
        return "Wrap: " + wrapType;
    }

    // Color of the product
    @Override
    public String getProductColor() {
        return color;
    }

    // Detail value saved to file
    @Override
    public String getRawCategoryDetail() { // Bonus: File Persistence
        return wrapType;
    }

    // Updates the type and optional color (Type|Color)
    @Override
    public void updateCategoryDetails(String newValue) {
        if (newValue == null || newValue.isBlank()) {
            throw new IllegalArgumentException("Wrapping details cannot be null or blank.");
        }
        String[] parts = newValue.split("\\|", 2);
        setWrapType(parts[0]);
        if (parts.length == 2 && !parts[1].isBlank()) {
            setColor(parts[1]);
        }
    }
}