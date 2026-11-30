public class FreshFlowers extends Product {

    private String flowerType;
    private String color;

    public FreshFlowers(String id, String name, double unitPrice, int quantity, int reorderLevel,
                        String flowerType, String color) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setFlowerType(flowerType);
        setColor(color);
    }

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

    @Override
    public String getCategoryName() {
        return "Flowers";
    }

    @Override
    public String getProductVariant() {
        return "Flower: " + flowerType;
    }

    @Override
    public String getProductColor() {
        return color;
    }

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