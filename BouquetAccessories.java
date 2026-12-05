import java.time.LocalDate; //Bonus: Expiry and Warranty Alerts

// Product category for bouquet add-ons
public class BouquetAccessories extends Product implements Discountable { //Bonus: Interfaces

    private String accessoryType;
    private String color;

    // Constructor
    public BouquetAccessories(String id, String name, double unitPrice, int quantity, int reorderLevel,
                              String accessoryType, String color, LocalDate warrantyEndDate) { //Bonus: Expiry and Warranty Alerts
        super(id, name, unitPrice, quantity, reorderLevel, warrantyEndDate); //Bonus: Expiry and Warranty Alerts
        setAccessoryType(accessoryType);
        setColor(color);
    }

    // Getters and setters (setters reject invalid values)
    public String getAccessoryType() {
        return accessoryType;
    }

    public void setAccessoryType(String accessoryType) {
        if (accessoryType != null && !accessoryType.trim().isEmpty()) {
            this.accessoryType = accessoryType.trim();
        } else {
            throw new IllegalArgumentException("Accessory type cannot be null or blank.");
        }
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color != null && !color.trim().isEmpty()) {
            this.color = color.trim();
        } else {
            throw new IllegalArgumentException("Color cannot be null or blank.");
        }
    }

    //Promo discount of this category
    @Override
    public double getPromotionalDiscountRate() { //Bonus: Interfaces & Point-of-Sale Module
        return 0.03; //3% add-on bundle discount
    }

    // Price used at checkout
    @Override
    public double getEffectiveUnitPrice() { //Bonus: Point-of-Sale Module
        return getUnitPrice() * (1.0 - getPromotionalDiscountRate());
    }

    // Name of the category
    @Override
    public String getCategoryName() {
        return "Accessories";
    }

    // Category-specific detail for display
    @Override
    public String getProductVariant() {
        return "Add-on: " + accessoryType;
    }

    // Color of the product
    @Override
    public String getProductColor() {
        return color;
    }

    // Detail value saved to file
    @Override
    public String getRawCategoryDetail() { //Bonus: File Persistence
        return accessoryType;
    }

    // Updates the type and optional color (Type|Color)
    @Override
    public void updateCategoryDetails(String newValue) {
        if (newValue == null || newValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Accessory details cannot be null or blank.");
        }
        String[] parts = newValue.split("\\|", 2);
        setAccessoryType(parts[0]);
        if (parts.length == 2 && !parts[1].trim().isEmpty()) {
            setColor(parts[1]);
        }
    }
}