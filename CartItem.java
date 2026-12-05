//One item inside the shopping cart
//Bonus: Point-of-Sale Module 
public class CartItem {
    private final Product product;
    private int quantity;

    // Constructor
    public CartItem(Product product, int quantity) {
        if (product == null || quantity <= 0) {
            throw new IllegalArgumentException("Invalid cart item.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    // Getters and setters
    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    // Adds more quantity to this cart item
    public void addQuantity(int extra) {
        if (extra > 0) {
            this.quantity += extra;
        }
    }

    // Total price of this cart item
    public double getLineTotal() {
        return product.getEffectiveUnitPrice() * quantity;
    }
}