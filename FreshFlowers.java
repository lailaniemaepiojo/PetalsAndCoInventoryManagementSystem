import java.time.LocalDate; //Bonus: Expiry and Warranty Alerts 

// Product category for fresh flowers
public class FreshFlowers extends Product implements Discountable { //Bonus: Interfaces

    private String flowerType;
    private String color;

    // Constructor
    public FreshFlowers(String id, String name, double unitPrice, int quantity, int reorderLevel,
                        String flowerType, String color, LocalDate expiryDate) { // Bonus: Expiry and Warranty Alerts 
        super(id, name, unitPrice, quantity, reorderLevel, expiryDate); // Bonus: Expiry and Warranty Alerts 
        setFlowerType(flowerType);
        setColor(color);
    }

    // Getters and setters (setters reject invalid values)
    public String getFlowerType() {
        return flowerType;
    }

    public void setFlowerType(String flowerType) {
        if (flowerType != null && !flowerType.isBlank()) {
            this.flowerType = flowerType.trim();
        } else {
            throw new IllegalArgumentException("Flower type cannot be null or blank.");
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

    // Promo discount of this category
    @Override
    public double getPromotionalDiscountRate() { // Bonus: Interfaces & Point-of-Sale Module 
        return 0.05; // 5% promo discount on fresh flowers
    }

    // Price used at checkout
    @Override
    public double getEffectiveUnitPrice() { // Bonus: Point-of-Sale Module 
        return getUnitPrice() * (1.0 - getPromotionalDiscountRate());
    }

    // Name of the category
    @Override
    public String getCategoryName() {
        return "Flowers";
    }

    // Category-specific detail for display
    @Override
    public String getProductVariant() {
        return "Flower: " + flowerType;
    }

    // Color of the product
    @Override
    public String getProductColor() {
        return color;
    }

    // Detail value saved to file
    @Override
    public String getRawCategoryDetail() { // Bonus: File Persistence 
        return flowerType;
    }

    // Updates the type and optional color (Type|Color)
    @Override
    public void updateCategoryDetails(String newValue) {
        if (newValue == null || newValue.isBlank()) {
            throw new IllegalArgumentException("Flower details cannot be null or blank.");
        }
        String[] parts = newValue.split("\\|", 2);
        setFlowerType(parts[0]);
        if (parts.length == 2 && !parts[1].isBlank()) {
            setColor(parts[1]);
        }
    }
}