import java.io.IOException; // Bonus: File Persistence & Report Export 
import java.time.LocalDate; // Bonus: Expiry and Warranty Alerts 
import java.time.format.DateTimeParseException; // Bonus: Expiry and Warranty Alerts 
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Main class: menu and user input
public class InventoryApp {

    private static final String PRODUCTS_CSV = "inventory_products.csv"; // Bonus: File Persistence 
    private static final String TRANSACTIONS_CSV = "inventory_transactions.csv"; // Bonus: File Persistence 

    private static final Inventory inventory = new Inventory();
    private static final Scanner scanner = new Scanner(System.in);

    // Program starts here, menu repeats until exit
    public static void main(String[] args) {
        // Bonus: File Persistence. Load persisted data or fall back to sample data
        if (!inventory.loadFromFiles(PRODUCTS_CSV, TRANSACTIONS_CSV)) {
            System.out.println("No saved CSV found. Loading sample inventory...");
            loadSampleInventory();
        } else {
            System.out.println("Loaded saved inventory and transactions from CSV files.");
        }

        System.out.println("=======================================================");
        System.out.println("      PETALS & CO. FLOWER SHOP - INVENTORY SYSTEM");
        System.out.println("=======================================================");

        int choice;
        do {
            showMenu();
            choice = promptIntInRange("Enter your choice (1-15): ", 1, 15); // Bonus: Updated menu range for POS, Expiry/Warranty, and Report Export
            routeChoice(choice);
        } while (choice != 15);

        saveInventoryOnExit(); // Bonus: File Persistence 
        System.out.println("Closing Petals & Co. Inventory System. Goodbye!");
    }

    // Prints the menu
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
        System.out.println("12. Point-of-Sale (POS) Checkout"); // Bonus: Point-of-Sale Module
        System.out.println("13. Expiry & Warranty Alerts"); // Bonus: Expiry and Warranty Alerts 
        System.out.println("14. Export Reports (.txt / .csv)"); // Bonus: Report Export 
        System.out.println("15. Save & Exit"); // Bonus: File Persistence 
    }

    // Runs the selected menu option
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
                handlePointOfSale(); //Bonus: Point-of-Sale Module 
                break;
            case 13:
                handleExpiryAndWarrantyAlerts(); // Bonus: Expiry and Warranty Alerts 
                break;
            case 14:
                handleExportReport(); // Bonus: Report Export 
                break;
            case 15:
                break;
            default:
                System.out.println("Invalid selection.");
                break;
        }
    }

    // Menu: add a product
    private static void handleAddProduct() {
        System.out.println("\nSelect Category:");
        System.out.println("1. Fresh Flowers");
        System.out.println("2. Wrapping Supplies");
        System.out.println("3. Bouquet Accessories/Add-ons");
        int categoryChoice = promptIntInRange("Category (1-3): ", 1, 3);

        try {
            String id = promptNonEmpty("Product ID: ");
            if (inventory.findProductById(id) != null) {
                System.out.println("Error: Product ID '" + id + "' already exists.");
                return;
            }
            String name = promptNonEmpty("Product Name: ");
            double price = promptNonNegativeDouble("Unit Price: ");
            int qty = promptNonNegativeInt("Quantity: ");
            int reorder = promptNonNegativeInt("Reorder Level: ");
            String color = promptNonEmpty("Color: ");
            LocalDate trackingDate = promptDate( // Bonus: Expiry and Warranty Alerts 
                    categoryChoice == 1 ? "Expiration Date (YYYY-MM-DD): " : "Warranty End Date (YYYY-MM-DD): ");

            Product product;
            switch (categoryChoice) {
                case 1:
                    product = new FreshFlowers(
                            id, name, price, qty, reorder,
                            promptNonEmpty("Type of Fresh Flower (e.g., Roses, Peonies, Lilies): "),
                            color, trackingDate // Bonus: Expiry and Warranty Alerts
                    );
                    break;
                case 2:
                    product = new WrappingSupplies(
                            id, name, price, qty, reorder,
                            promptNonEmpty("Wrapping Type (Matte / Satin / Kraft): "),
                            color, trackingDate // Bonus: Expiry and Warranty Alerts 
                    );
                    break;
                default:
                    product = new BouquetAccessories(
                            id, name, price, qty, reorder,
                            promptNonEmpty("Accessory Type (Fairy Lights / Chocolates / Small Teddy): "),
                            color, trackingDate // Bonus: Expiry and Warranty Alerts 
                    );
                    break;
            }

            inventory.addProduct(product); // Bonus: Custom Exceptions 
            System.out.println("Product added successfully.");
        } catch (DuplicateProductException | IllegalArgumentException ex) { // Bonus: Custom Exceptions 
            System.out.println("Error: " + ex.getMessage());
        }
    }

    // Prints products in table form
    private static void printProductTable(List<Product> items) {
        if (items.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        LocalDate today = LocalDate.now(); // Bonus: Expiry and Warranty Alerts 
        System.out.println("\n------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-26s | %-17s | %8s | %3s | %7s | %-22s | %-13s | %-10s%n",
                "ID", "Name", "Category", "Price", "Qty", "Reorder", "Variant", "Color", "Exp/Warr");
        System.out.println("----------------------------------------------------------------------------------------------------------------------------------------");
        for (Product p : items) {
            System.out.printf("%-6s | %-26s | %-17s | %8.2f | %3d | %7d | %-22s | %-13s | %-10s%n",
                    fitText(p.getId(), 6),
                    fitText(p.getName(), 26),
                    fitText(p.getCategoryName(), 17),
                    p.getUnitPrice(),
                    p.getQuantity(),
                    p.getReorderLevel(),
                    fitText(p.getProductVariant(), 22),
                    fitText(p.getProductColor(), 13),
                    p.getTrackingDate().toString()); // Bonus: Expiry and Warranty Alerts 
        }
        System.out.println("----------------------------------------------------------------------------------------------------------------------------------------");
        for (Product p : items) { // Bonus: Expiry and Warranty Alerts 
            if (p.hasDateAlert(today)) {
                System.out.println("  -> Alert [" + p.getId() + "]: " + p.getDateAlertStatus(today));
            }
        }
    }

    // Menu: search a product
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

    // Menu: update a product
    private static void handleUpdateProduct() {
        try {
            String id = promptNonEmpty("Enter Product ID to update: ");
            Product current = inventory.requireProductById(id); // Bonus: Custom Exceptions 

            String newName = promptNonEmpty("New Name (" + current.getName() + "): ");
            double newPrice = promptNonNegativeDouble("New Unit Price (" + current.getUnitPrice() + "): ");
            int newReorder = promptNonNegativeInt("New Reorder Level (" + current.getReorderLevel() + "): ");
            String newDetails = promptNonEmpty(
                    "New Category Details [Type/Finish/Add-on | Color] (Current: "
                            + current.getProductVariant() + ", " + current.getProductColor() + "): "
            );
            LocalDate newDate = promptDate( // Bonus: Expiry and Warranty Alerts 
                    "New Expiry/Warranty Date (YYYY-MM-DD, Current: " + current.getTrackingDate() + "): ");

            inventory.updateProduct(id, newName, newPrice, newReorder, newDetails, newDate);//Bonus: Custom Exceptions & Expiry/Warranty 
            System.out.println("Product updated successfully:");
            printProductTable(Collections.singletonList(inventory.requireProductById(id)));
        } catch (ProductNotFoundException | IllegalArgumentException ex) { // Bonus: Custom Exceptions 
            System.out.println("Update error: " + ex.getMessage());
        }
    }

    // Menu: delete a product with confirmation
    private static void handleDeleteProduct() {
        try {
            String id = promptNonEmpty("Enter Product ID to delete: ");
            Product target = inventory.requireProductById(id); // Bonus: Custom Exceptions 
            printProductTable(Collections.singletonList(target));
            String confirm = promptYesNo("Are you sure you want to delete this product (Y/N)? ");
            if (confirm.equalsIgnoreCase("Y")) {
                inventory.deleteProduct(id); // Bonus: Custom Exceptions 
                System.out.println("Product removed.");
            } else {
                System.out.println("Deletion cancelled.");
            }
        } catch (ProductNotFoundException ex) { // Bonus: Custom Exceptions 
            System.out.println("Delete error: " + ex.getMessage());
        }
    }

    // Menu: stock in
    private static void handleStockIn() {
        try {
            String id = promptNonEmpty("Enter Product ID for Stock In: ");
            Product p = inventory.requireProductById(id); // Bonus: Custom Exceptions 
            int qty = promptPositiveInt("Enter quantity to add: ");
            inventory.stockIn(id, qty); // Bonus: Custom Exceptions 
            System.out.println("Stock increased. Updated quantity: " + p.getQuantity());
        } catch (ProductNotFoundException | IllegalArgumentException ex) { // Bonus: Custom Exceptions 
            System.out.println("Stock-in error: " + ex.getMessage());
        }
    }

    // Menu: stock out
    private static void handleStockOut() {
        try {
            String id = promptNonEmpty("Enter Product ID for Stock Out: ");
            Product p = inventory.requireProductById(id); // Bonus: Custom Exceptions
            int qty = promptPositiveInt("Enter quantity to deduct (Available: " + p.getQuantity() + "): ");
            inventory.stockOut(id, qty); //Bonus: Custom Exceptions 
            System.out.println("Stock deducted. Remaining quantity: " + p.getQuantity());
            if (inventory.isLowStock(p)) {
                System.out.println("WARNING: '" + p.getName() + "' (ID: " + p.getId()
                        + ") is now at or below reorder level (" + p.getQuantity() + " <= " + p.getReorderLevel() + ").");
            }
        } catch (ProductNotFoundException | InsufficientStockException | IllegalArgumentException ex) { // Bonus: Custom Exceptions 
            System.out.println("Stock-out error: " + ex.getMessage());
        }
    }

    // Menu: cart, discount, payment, and receipt
    // Bonus: Point-of-Sale Module. Full cart, discounts, stock deduction, receipt, and change
    private static void handlePointOfSale() {
        System.out.println("\n--- POINT-OF-SALE (POS) CHECKOUT ---");
        List<CartItem> cart = new ArrayList<>();

        while (true) {
            String id = promptNonEmpty("Enter Product ID to add to cart (or type DONE to checkout): ");
            if (id.equalsIgnoreCase("DONE")) {
                break;
            }
            try {
                Product p = inventory.requireProductById(id); // Bonus: Custom Exceptions 
                if (p.getQuantity() == 0) {
                    System.out.println("Out of stock: " + p.getName());
                    continue;
                }
                int alreadyInCart = getQueuedQty(cart, p.getId());
                int maxAddable = p.getQuantity() - alreadyInCart;
                if (maxAddable <= 0) {
                    System.out.println("All available stock (" + p.getQuantity() + ") is already in the cart.");
                    continue;
                }
                int qty = promptPositiveInt("Quantity (Available to add: " + maxAddable + "): ");
                if (qty > maxAddable) {
                    System.out.println("Cannot add " + qty + ". Only " + maxAddable + " remaining.");
                    continue;
                }
                addToCart(cart, p, qty);
                System.out.println("Added " + qty + " x " + p.getName() + " to cart.");
            } catch (ProductNotFoundException ex) { // Bonus: Custom Exceptions 
                System.out.println(ex.getMessage());
            }
        }

        if (cart.isEmpty()) {
            System.out.println("Cart is empty. Checkout cancelled.");
            return;
        }

        double subtotal = 0.0;
        for (CartItem item : cart) {
            subtotal += item.getLineTotal();
        }

        boolean loyalty = promptYesNo("Does the customer have a Loyalty Card (Y/N)? ").equalsIgnoreCase("Y");
        double discountRate = inventory.getDiscountRate(subtotal, loyalty);
        String discountLabel = inventory.getDiscountLabel(subtotal, loyalty);

        double discountAmount = subtotal * discountRate;
        double totalDue = inventory.roundToCents(subtotal - discountAmount);

        System.out.printf("Subtotal: %.2f | %s: -%.2f | Total Due: %.2f%n",
                subtotal, discountLabel, discountAmount, totalDue);

        double cash;
        while (true) {
            cash = promptNonNegativeDouble("Enter Cash Tendered: ");
            if (cash >= totalDue) {
                break;
            }
            System.out.printf("Insufficient cash. Total due is %.2f.%n", totalDue);
        }

        try {
            List<Product> lowStockTriggered = inventory.checkoutCart(cart);
            double change = cash - totalDue;

            System.out.println("\n================ PETALS & CO. RECEIPT ================");
            for (CartItem item : cart) {
                Product p = item.getProduct();
                System.out.printf("%-22s x%-3d @ %7.2f = %8.2f%n",
                        fitText(p.getName(), 22),
                        item.getQuantity(),
                        p.getEffectiveUnitPrice(),
                        item.getLineTotal());
            }
            System.out.println("------------------------------------------------------");
            System.out.printf("Subtotal                     : %10.2f%n", subtotal);
            System.out.printf("%-28s : -%9.2f%n", discountLabel, discountAmount);
            System.out.printf("TOTAL DUE                    : %10.2f%n", totalDue);
            System.out.printf("CASH TENDERED                : %10.2f%n", cash);
            System.out.printf("CHANGE                       : %10.2f%n", change);
            System.out.println("======================================================");

            for (Product low : lowStockTriggered) {
                System.out.println("LOW-STOCK WARNING: '" + low.getName() + "' (ID: " + low.getId()
                        + ") is now at " + low.getQuantity() + " (Reorder: " + low.getReorderLevel() + ").");
            }
        } catch (ProductNotFoundException | InsufficientStockException ex) { // Bonus: Custom Exceptions 
            System.out.println("Checkout failed: " + ex.getMessage());
        }
    }

    // Quantity of a product already in the cart
    private static int getQueuedQty(List<CartItem> cart, String productId) { // Bonus: Point-of-Sale Module 
        for (CartItem item : cart) {
            if (item.getProduct().getId().equalsIgnoreCase(productId)) {
                return item.getQuantity();
            }
        }
        return 0;
    }

    // Adds a product to the cart
    private static void addToCart(List<CartItem> cart, Product p, int qty) { // Bonus: Point-of-Sale Module 
        for (CartItem item : cart) {
            if (item.getProduct().getId().equalsIgnoreCase(p.getId())) {
                item.addQuantity(qty);
                return;
            }
        }
        cart.add(new CartItem(p, qty));
    }

    // Menu: show date alerts
    // Bonus: Expiry and Warranty Alerts. Displays expired, near-expiry, or out-of-warranty items
    private static void handleExpiryAndWarrantyAlerts() {
        System.out.println("\n--- EXPIRY & WARRANTY ALERTS ---");
        LocalDate today = LocalDate.now();
        List<Product> alerts = inventory.getDateAlertProducts(today);
        if (alerts.isEmpty()) {
            System.out.println("No expired, near-expiry, or out-of-warranty items found.");
            return;
        }
        for (Product p : alerts) {
            System.out.printf("[%s] %-18s (%s) -> %s%n",
                    p.getId(), p.getName(), p.getCategoryName(), p.getDateAlertStatus(today));
        }
    }


    // Menu: export a report
// Bonus: Report Export. Exports summary report or transaction history to .txt or .csv
    private static void handleExportReport() {
        System.out.println("\n--- EXPORT REPORT ---");
        System.out.println("1. Summary Report");
        System.out.println("2. Transaction History");
        int reportChoice = promptIntInRange("Select report (1-2): ", 1, 2);

        System.out.println("Format:\n1. Formatted .txt\n2. Comma-Separated .csv");
        boolean asCsv = promptIntInRange("Select format (1-2): ", 1, 2) == 2;
        String ext = asCsv ? ".csv" : ".txt";

        String baseName = reportChoice == 1 ? "summary_report" : "transaction_history";
        String fileName = promptNonEmpty("Enter output filename without extension (default '" + baseName + "'): ");
        if (!fileName.toLowerCase().endsWith(".txt") && !fileName.toLowerCase().endsWith(".csv")) {
            fileName += ext;
        }

        try {
            if (reportChoice == 1) {
                inventory.exportSummaryReport(fileName, asCsv);
            } else {
                inventory.exportTransactionHistory(fileName, asCsv);
            }
            System.out.println("Report exported successfully to '" + fileName + "'.");
        } catch (IOException ex) {
            System.out.println("Export error: " + ex.getMessage());
        }
    }

    // Menu: show low-stock products
    private static void handleLowStockAlerts() {
        System.out.println("\n--- LOW-STOCK ALERTS ---");
        List<Product> lowStock = inventory.getLowStockProducts();
        if (lowStock.isEmpty()) {
            System.out.println("No products are at or below their reorder level.");
        } else {
            printProductTable(lowStock);
        }
    }

    // Menu: sort products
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

    // Menu: show the summary report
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

        System.out.println("\n--- Expiry & Warranty Alerts ---"); // Bonus: Expiry and Warranty Alerts
        List<Product> dateAlerts = (List<Product>) report.get("dateAlerts");
        if (dateAlerts.isEmpty()) {
            System.out.println("None.");
        } else {
            for (Product p : dateAlerts) {
                System.out.println("- [" + p.getId() + "] " + p.getName() + ": " + p.getDateAlertStatus(LocalDate.now()));
            }
        }
        System.out.println("===============================================================");
    }

    // Menu: show the transaction history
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

    // Saves data before closing
    private static void saveInventoryOnExit() { // Bonus: File Persistence 
        try {
            inventory.saveToFiles(PRODUCTS_CSV, TRANSACTIONS_CSV);
            System.out.println("Saved '" + PRODUCTS_CSV + "' and '" + TRANSACTIONS_CSV + "'.");
        } catch (IOException ex) {
            System.out.println("Warning: Could not save files on exit (" + ex.getMessage() + ").");
        }
    }

    // Adds the sample products
    private static void loadSampleInventory() {
        LocalDate today = LocalDate.now(); // Bonus: Expiry and Warranty Alerts 
        try {
            inventory.addProduct(new FreshFlowers("FL-01", "Classic Red Rose Bundle", 480.00, 24, 8, "Roses", "Red", today.plusDays(4)));
            inventory.addProduct(new FreshFlowers("FL-02", "Golden Sunflower Bunch", 310.00, 7, 10, "Sunflowers", "Yellow", today.minusDays(1)));
            inventory.addProduct(new FreshFlowers("FL-03", "Pastel Tulip Stem Set", 350.00, 16, 6, "Tulips", "Pink", today.plusDays(14)));

            inventory.addProduct(new WrappingSupplies("WR-01", "Velvet Matte Bouquet Sheet", 35.00, 50, 15, "Matte", "Dusty Rose", today.plusMonths(6)));
            inventory.addProduct(new WrappingSupplies("WR-02", "Glossy Satin Ribbon Roll", 55.00, 10, 12, "Satin", "Ivory", today.minusDays(5)));
            inventory.addProduct(new WrappingSupplies("WR-03", "Eco Kraft Wrapping Roll", 25.00, 75, 20, "Kraft", "Natural Brown", today.plusMonths(12)));

            inventory.addProduct(new BouquetAccessories("AC-01", "Warm LED Fairy Lights", 125.00, 28, 8, "Fairy Lights", "Warm White", today.plusMonths(3)));
            inventory.addProduct(new BouquetAccessories("AC-02", "Assorted Chocolate Box", 240.00, 4, 6, "Chocolates", "Brown", today.plusDays(2)));
            inventory.addProduct(new BouquetAccessories("AC-03", "Mini Plush Teddy Bear", 190.00, 15, 5, "Small Teddy", "Cream", today.plusMonths(9)));
        } catch (DuplicateProductException ignored) { // [BONUS: Custom Exceptions (+3 pts)]
        }
    }

    // Reads one line of user input
    // Reads one line, if input is closed (Ctrl+D / Ctrl+Z), saves and exits instead of crashing
    private static String readLine() {
        if (!scanner.hasNextLine()) {
            System.out.println("\nInput closed. Saving and exiting...");
            saveInventoryOnExit();
            System.exit(0);
        }
        return scanner.nextLine();
    }

    // Asks until a valid date is entered
    // Bonus: Expiry and Warranty Alerts. Validates YYYY-MM-DD dates without crashing
    private static LocalDate promptDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine().trim();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }
    }

    // Asks until the input is not blank
    private static String promptNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLine();
            if (input != null && !input.trim().isEmpty()) {
                return input.trim();
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    // Asks until Y or N is entered
    private static String promptYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLine().trim();
            if (input.equalsIgnoreCase("Y") || input.equalsIgnoreCase("N")) {
                return input;
            }
            System.out.println("Please enter Y or N.");
        }
    }

    // Asks until the number is within range
    private static int promptIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = promptInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a choice between " + min + " and " + max + ".");
        }
    }

    // Asks until the number is above 0
    private static int promptPositiveInt(String prompt) {
        while (true) {
            int value = promptInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than 0.");
        }
    }

    // Asks until the number is 0 or higher
private static int promptNonNegativeInt(String prompt) {
        while (true) {
            int value = promptInt(prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Please enter 0 or a positive whole number.");
        }
    }

    // Asks until a whole number is entered
    private static int promptInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    // Asks until a valid non-negative number is entered
    private static double promptNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (Double.isFinite(value) && value >= 0) {
                    return value;
                }
                System.out.println("Please enter a valid non-negative number.");
            } catch (NumberFormatException ex) {
                System.out.println("Invalid decimal/number. Please try again.");
            }
        }
    }

    // Shortens text that is too long for the table
    private static String fitText(String value, int maxWidth) {
        if (value.length() <= maxWidth) {
            return value;
        }
        return value.substring(0, maxWidth - 3) + "...";
    }
}