public class WrappingSupplies extends Product {

    private String wrapType; 
    private String color;

    public WrappingSupplies(String id, String name, double unitPrice, int quantity, int reorderLevel,
                            String wrapType, String color) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setWrapType(wrapType);
        setColor(color);
    }

    public String getWrapType() {
        return wrapType;
    }

    public void setWrapType(String wrapType) {
        if (wrapType != null && !wrapType.isEmpty()) {
            this.wrapType = wrapType.trim();
        } else {
            throw new IllegalArgumentException("Wrapping type cannot be null or blank.");
        }
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color != null && !color.isEmpty()) {
            this.color = color.trim();
        } else {
            throw new IllegalArgumentException("Color cannot be null or blank.");
        }
    }

    @Override
    public String getCategoryName() {
        return "Wrapping Supplies";
    }

    @Override
    public String getProductVariant() {
        return "Wrap: " + wrapType;
    }

    @Override
    public String getProductColor() {
        return color;
    }

    @Override
    public void updateCategoryDetails(String newValue) {
        if (newValue == null || newValue.isEmpty()) {
            throw new IllegalArgumentException("Wrapping details cannot be null or blank.");
        }
        String[] parts = newValue.split("\\|", 2);
        setWrapType(parts[0]);
        if (parts.length == 2 && !parts[1].isEmpty()) {
            setColor(parts[1]);
        }
    }
}