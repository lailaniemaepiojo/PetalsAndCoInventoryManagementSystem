import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class InventoryApp {

    private static final Inventory inventory = new Inventory();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadSampleInventory();
        System.out.println("=======================================================");
        System.out.println("      PETALS & CO. FLOWER SHOP - INVENTORY SYSTEM");
        System.out.println("=======================================================");

        int choice;
        do {
            showMenu();
            choice = promptIntInRange("Enter your choice (1-12): ", 1, 12);
            routeChoice(choice);
        } while (choice != 12);

        System.out.println("Closing Petals & Co. Inventory System. Goodbye!");
    }

    private static void showMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1. Add Product");
        System.out.println("2. View All Products");
        System.out.println("3. Search Product");
        System.out.println("4. Update Product");
        System.out.println("5. Delete Product");
        System.out.println("6. Stock In");
        System.out.println("7. Stock Out");
        System.out.println("8. Low-Stock Alerts");
        System.out.println("9. Sort Products");
        System.out.println("10. Summary Report");
        System.out.println("11. Transaction History");
        System.out.println("12. Exit");
    }

    private static void routeChoice(int choice) {
        switch (choice) {
            case 1:
                handleAddProduct();
                break;
            case 2:
                printProductTable(inventory.getAllProducts());
                break;
            case 3:
                handleSearchProduct();
                break;
            case 4:
                handleUpdateProduct();
                break;
            case 5:
                handleDeleteProduct();
                break;
            case 6:
                handleStockIn();
                break;
            case 7:
                handleStockOut();
                break;
            case 8:
                handleLowStockAlerts();
                break;
            case 9:
                handleSortProducts();
                break;
            case 10:
                handleSummaryReport();
                break;
            case 11:
                handleTransactionHistory();
                break;
            case 12:
                break;
            default:
                System.out.println("Invalid selection.");
                break;
        }
    }

    private static void handleAddProduct() {
        System.out.println("\nSelect Category:");
        System.out.println("1. Fresh Flowers");
        System.out.println("2. Wrapping Supplies");
        System.out.println("3. Bouquet Accessories/Add-ons");
        int categoryChoice = promptIntInRange("Category (1-3): ", 1, 3);

        try {
            String id = promptNonEmpty("Product ID: ");
            if (inventory.findProductById(id) != null) {
                System.out.println("Error: Duplicate product ID '" + id + "'.");
                return;
            }
            String name = promptNonEmpty("Product Name: ");
            double price = promptNonNegativeDouble("Unit Price: ");
            int qty = promptNonNegativeInt("Quantity: ");
            int reorder = promptNonNegativeInt("Reorder Level: ");
            String color = promptNonEmpty("Color: ");

            Product product;
            switch (categoryChoice) {
                case 1:
                    product = new FreshFlowers(
                            id, name, price, qty, reorder,
                            promptNonEmpty("Type of Fresh Flower (e.g., Roses, Peonies, Lilies): "),
                            color
                    );
                    break;
                case 2:
                    product = new WrappingSupplies(
                            id, name, price, qty, reorder,
                            promptNonEmpty("Wrapping Type (Matte / Satin / Kraft): "),
                            color
                    );
                    break;
                default:
                    product = new BouquetAccessories(
                            id, name, price, qty, reorder,
                            promptNonEmpty("Accessory Type (Fairy Lights / Chocolates / Small Teddy): "),
                            color
                    );
                    break;
            }

            if (inventory.addProduct(product)) {
                System.out.println("Product added successfully.");
            } else {
                System.out.println("Failed to add product.");
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid input: " + ex.getMessage());
        }
    }

    private static void printProductTable(List<Product> items) {
        if (items.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.println("\n----------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-18s | %-17s | %8s | %3s | %7s | %-16s | %-9s%n",
                "ID", "Name", "Category", "Price", "Qty", "Reorder", "Variant", "Color");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (Product p : items) {
            System.out.printf("%-6s | %-18s | %-17s | %8.2f | %3d | %7d | %-16s | %-9s%n",
                    fitText(p.getId(), 6),
                    fitText(p.getName(), 18),
                    fitText(p.getCategoryName(), 17),
                    p.getUnitPrice(),
                    p.getQuantity(),
                    p.getReorderLevel(),
                    fitText(p.getProductVariant(), 16),
                    fitText(p.getProductColor(), 9));
        }
        System.out.println("----------------------------------------------------------------------------------------------------");
    }

    private static void handleSearchProduct() {
        System.out.println("\nSearch Options:\n1. Search by Exact ID\n2. Search by Name (case-insensitive, partial)");
        int mode = promptIntInRange("Choose (1-2): ", 1, 2);

        if (mode == 1) {
            String id = promptNonEmpty("Enter Product ID: ");
            Product found = inventory.findProductById(id);
            if (found == null) {
                System.out.println("No product found with ID '" + id + "'.");
            } else {
                printProductTable(Collections.singletonList(found));
            }
        } else {
            String keyword = promptNonEmpty("Enter name keyword: ");
            List<Product> matches = inventory.searchProductsByName(keyword);
            if (matches.isEmpty()) {
                System.out.println("No products found matching '" + keyword + "'.");
            } else {
                printProductTable(matches);
            }
        }
    }

    private static void handleUpdateProduct() {
        String id = promptNonEmpty("Enter Product ID to update: ");
        Product current = inventory.findProductById(id);
        if (current == null) {
            System.out.println("Product ID '" + id + "' not found.");
            return;
        }

        try {
            String newName = promptNonEmpty("New Name (" + current.getName() + "): ");
            double newPrice = promptNonNegativeDouble("New Unit Price (" + current.getUnitPrice() + "): ");
            int newReorder = promptNonNegativeInt("New Reorder Level (" + current.getReorderLevel() + "): ");
            String newDetails = promptNonEmpty(
                    "New Category Details [Type/Finish/Add-on | Color] (Current: "
                            + current.getProductVariant() + ", " + current.getProductColor() + "): "
            );

            if (inventory.updateProduct(id, newName, newPrice, newReorder, newDetails)) {
                System.out.println("Product updated successfully:");
                printProductTable(Collections.singletonList(inventory.findProductById(id)));
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("Update error: " + ex.getMessage());
        }
    }

    private static void handleDeleteProduct() {
        String id = promptNonEmpty("Enter Product ID to delete: ");
        Product target = inventory.findProductById(id);
        if (target == null) {
            System.out.println("Product ID '" + id + "' not found.");
            return;
        }
        printProductTable(Collections.singletonList(target));
        String confirm = promptYesNo("Are you sure you want to delete this product (Y/N)? ");
        if (confirm.equalsIgnoreCase("Y")) {
            inventory.deleteProduct(id);
            System.out.println("Product removed.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static void handleStockIn() {
        String id = promptNonEmpty("Enter Product ID for Stock In: ");
        Product p = inventory.findProductById(id);
        if (p == null) {
            System.out.println("Product ID '" + id + "' not found.");
            return;
        }
        int qty = promptPositiveInt("Enter quantity to add: ");
        if (inventory.stockIn(id, qty)) {
            System.out.println("Stock increased. Updated quantity: " + p.getQuantity());
        }
    }

    private static void handleStockOut() {
        String id = promptNonEmpty("Enter Product ID for Stock Out: ");
        Product p = inventory.findProductById(id);
        if (p == null) {
            System.out.println("Product ID '" + id + "' not found.");
            return;
        }
        int qty = promptPositiveInt("Enter quantity to deduct (Available: " + p.getQuantity() + "): ");
        if (qty > p.getQuantity()) {
            System.out.println("Refused: Cannot deduct " + qty + " when only " + p.getQuantity() + " available.");
            return;
        }
        if (inventory.stockOut(id, qty)) {
            System.out.println("Stock deducted. Remaining quantity: " + p.getQuantity());
            if (inventory.isLowStock(p)) {
                System.out.println("WARNING: '" + p.getName() + "' (ID: " + p.getId()
                        + ") is now at or below reorder level (" + p.getQuantity() + " <= " + p.getReorderLevel() + ").");
            }
        }
    }

    private static void handleLowStockAlerts() {
        System.out.println("\n--- LOW-STOCK ALERTS ---");
        List<Product> lowStock = inventory.getLowStockProducts();
        if (lowStock.isEmpty()) {
            System.out.println("No products are at or below their reorder level.");
        } else {
            printProductTable(lowStock);
        }
    }

    private static void handleSortProducts() {
        System.out.println("\nSort By:\n1. Name\n2. Price\n3. Quantity");
        int fieldChoice = promptIntInRange("Select field (1-3): ", 1, 3);
        String field;
        switch (fieldChoice) {
            case 1:
                field = "name";
                break;
            case 2:
                field = "price";
                break;
            default:
                field = "quantity";
                break;
        }

        System.out.println("Order:\n1. Ascending\n2. Descending");
        boolean asc = promptIntInRange("Select order (1-2): ", 1, 2) == 1;

        printProductTable(inventory.getSortedProducts(field, asc));
    }

    @SuppressWarnings("unchecked")
    private static void handleSummaryReport() {
        Map<String, Object> report = inventory.buildSummaryReport();
        System.out.println("\n================= PETALS & CO. SUMMARY REPORT =================");
        System.out.println("Total Products        : " + report.get("totalProducts"));
        System.out.println("Total Units           : " + report.get("totalUnits"));
        System.out.printf("Total Inventory Value : %.2f%n", (Double) report.get("totalValue"));

        System.out.println("\n--- Breakdown by Category ---");
        Map<String, int[]> counts = (Map<String, int[]>) report.get("categoryCounts");
        Map<String, Double> values = (Map<String, Double>) report.get("categoryValues");
        for (String cat : counts.keySet()) {
            int[] cu = counts.get(cat);
            double val = values.getOrDefault(cat, 0.0);
            System.out.printf("%-22s | Products: %-3d | Units: %-4d | Value: %.2f%n",
                    cat, cu[0], cu[1], val);
        }

        System.out.println("\n--- Low-Stock Products ---");
        List<Product> lowStock = (List<Product>) report.get("lowStock");
        if (lowStock.isEmpty()) {
            System.out.println("None.");
        } else {
            printProductTable(lowStock);
        }
        System.out.println("===============================================================");
    }

    private static void handleTransactionHistory() {
        System.out.println("\n--- TRANSACTION HISTORY ---");
        List<StockTransaction> txList = inventory.getTransactions();
        if (txList.isEmpty()) {
            System.out.println("No transactions recorded.");
            return;
        }
        for (StockTransaction tx : txList) {
            System.out.println(tx);
        }
    }

    private static void loadSampleInventory() {
        inventory.addProduct(new FreshFlowers("FL-01", "Classic Red Rose Bundle", 480.00, 24, 8, "Roses", "Red"));
        inventory.addProduct(new FreshFlowers("FL-02", "Golden Sunflower Bunch", 310.00, 7, 10, "Sunflowers", "Yellow"));
        inventory.addProduct(new FreshFlowers("FL-03", "Pastel Tulip Stem Set", 350.00, 16, 6, "Tulips", "Pink"));

        inventory.addProduct(new WrappingSupplies("WR-01", "Velvet Matte Bouquet Sheet", 35.00, 50, 15, "Matte", "Dusty Rose"));
        inventory.addProduct(new WrappingSupplies("WR-02", "Glossy Satin Ribbon Roll", 55.00, 10, 12, "Satin", "Ivory"));
        inventory.addProduct(new WrappingSupplies("WR-03", "Eco Kraft Wrapping Roll", 25.00, 75, 20, "Kraft", "Natural Brown"));

        inventory.addProduct(new BouquetAccessories("AC-01", "Warm LED Fairy Lights", 125.00, 28, 8, "Fairy Lights", "Warm White"));
        inventory.addProduct(new BouquetAccessories("AC-02", "Assorted Chocolate Box", 240.00, 4, 6, "Chocolates", "Brown"));
        inventory.addProduct(new BouquetAccessories("AC-03", "Mini Plush Teddy Bear", 190.00, 15, 5, "Small Teddy", "Cream"));
    }

    private static String promptNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (input != null && !input.trim().isEmpty()) {
                return input.trim();
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static String promptYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("Y") || input.equalsIgnoreCase("N")) {
                return input;
            }
            System.out.println("Please enter Y or N.");
        }
    }

    private static int promptIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = promptInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a choice between " + min + " and " + max + ".");
        }
    }

    private static int promptPositiveInt(String prompt) {
        while (true) {
            int value = promptInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than 0.");
        }
    }

    private static int promptNonNegativeInt(String prompt) {
        while (true) {
            int value = promptInt(prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Please enter 0 or a positive whole number.");
        }
    }

    private static int promptInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private static double promptNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value >= 0) {
                    return value;
                }
                System.out.println("Price cannot be negative. Please try again.");
            } catch (NumberFormatException ex) {
                System.out.println("Invalid decimal/number. Please try again.");
            }
        }
    }

    private static String fitText(String value, int maxWidth) {
        if (value.length() <= maxWidth) {
            return value;
        }
        return value.substring(0, maxWidth - 3) + "...";
    }
}