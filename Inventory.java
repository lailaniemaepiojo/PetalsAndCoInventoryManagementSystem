import java.io.BufferedReader; // Bonus: File Persistence 
import java.io.BufferedWriter; // Bonus: File Persistence & Report Export 
import java.io.File; // Bonus: File Persistence 
import java.io.FileReader; // Bonus: File Persistence 
import java.io.FileWriter; // Bonus: File Persistence & Report Export 
import java.io.IOException; // Bonus: File Persistence & Report Export 
import java.nio.file.Files; // Bonus: File Persistence 
import java.nio.file.Path; // Bonus: File Persistence 
import java.nio.file.StandardCopyOption; // Bonus: File Persistence 
import java.time.LocalDate; // Bonus: Expiry and Warranty Alerts 
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Handles the inventory logic and data
public class Inventory {

    private final List<Product> products = new ArrayList<>();
    private final List<StockTransaction> transactions = new ArrayList<>();
    private int transactionSequence = 0;

    // Saves a new transaction to the history
    private void recordTransaction(String type, String productId, int quantity) {
        transactionSequence++;
        transactions.add(new StockTransaction(transactionSequence, type, productId, quantity));
    }

    // Adds a product. duplicate IDs are not allowed
    // Bonus: Custom Exceptions. Throws DuplicateProductException instead of returning false
    public void addProduct(Product product) throws DuplicateProductException {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (findProductById(product.getId()) != null) {
            throw new DuplicateProductException("Product ID '" + product.getId() + "' already exists.");
        }
        products.add(product);
        recordTransaction("ADD", product.getId(), product.getQuantity());
    }

    // Finds a product by ID. returns null if none
    public Product findProductById(String id) {
        if (id == null) {
            return null;
        }
        String cleaned = id.trim();
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(cleaned)) {
                return p;
            }
        }
        return null;
    }

    // Finds a product by ID. throws an error if none
    // Bonus: Custom Exceptions. Enforces product existence via custom exception
    public Product requireProductById(String id) throws ProductNotFoundException {
        Product p = findProductById(id);
        if (p == null) {
            throw new ProductNotFoundException("Product ID '" + id + "' was not found.");
        }
        return p;
    }

    // Partial, case-insensitive name search
    public List<Product> searchProductsByName(String keyword) {
        List<Product> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        String query = keyword.trim().toLowerCase();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(query)) {
                results.add(p);
            }
        }
        return results;
    }

    // Edits an existing product
    // Bonus: Expiry and Warranty Alerts & Custom Exceptions 
    public void updateProduct(String id, String name, double unitPrice, int reorderLevel,
                              String categoryDetails, LocalDate trackingDate) throws ProductNotFoundException {
        Product p = requireProductById(id);
        p.updateCategoryDetails(categoryDetails); // first, so invalid details change nothing
        p.setName(name);
        p.setUnitPrice(unitPrice);
        p.setReorderLevel(reorderLevel);
        p.setTrackingDate(trackingDate);
        recordTransaction("UPDATE", p.getId(), p.getQuantity());
    }

    // Removes a product
    // Bonus: Custom Exceptions 
    public void deleteProduct(String id) throws ProductNotFoundException {
        Product p = requireProductById(id);
        int removedQty = p.getQuantity();
        products.remove(p);
        recordTransaction("DELETE", p.getId(), removedQty);
    }

    // Adds stock
    // Bonus: Custom Exceptions 
    public void stockIn(String id, int amount) throws ProductNotFoundException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock-in quantity must be positive.");
        }
        Product p = requireProductById(id);
        p.setQuantity(p.getQuantity() + amount);
        recordTransaction("STOCK_IN", p.getId(), amount);
    }

    // Deducts stock if there is enough
    // Bonus: Custom Exceptions 
    public void stockOut(String id, int amount) throws ProductNotFoundException, InsufficientStockException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock-out quantity must be positive.");
        }
        Product p = requireProductById(id);
        if (amount > p.getQuantity()) {
            throw new InsufficientStockException(
                    "Cannot deduct " + amount + " units of '" + p.getName() + "' (Available: " + p.getQuantity() + ").");
        }
        p.setQuantity(p.getQuantity() - amount);
        recordTransaction("STOCK_OUT", p.getId(), amount);
    }

    // Checks stock, then deducts all cart items
    // Bonus: Point-of-Sale Module & Custom Exceptions. Deducts cart items and returns newly low-stock items
    public List<Product> checkoutCart(List<CartItem> cart)
            throws ProductNotFoundException, InsufficientStockException {
        for (CartItem item : cart) {
            Product p = requireProductById(item.getProduct().getId());
            if (item.getQuantity() > p.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for " + p.getName() + " (Requested: "
                                + item.getQuantity() + ", Available: " + p.getQuantity() + ").");
            }
        }

        List<Product> newlyLowStock = new ArrayList<>();
        for (CartItem item : cart) {
            Product p = item.getProduct();
            stockOut(p.getId(), item.getQuantity());
            if (isLowStock(p)) {
                newlyLowStock.add(p);
            }
        }
        return newlyLowStock;
    }

    // Bulk discount (1000 and up) or loyalty discount
    // Bonus: Point-of-Sale Module. Discount business rules
    public double getDiscountRate(double subtotal, boolean loyalty) {
        if (subtotal >= 1000.0) {
            return 0.10;
        }
        return loyalty ? 0.05 : 0.0;
    }

    // Name of the discount applied
    public String getDiscountLabel(double subtotal, boolean loyalty) {
        if (subtotal >= 1000.0) {
            return "Bulk Order Discount (10%)";
        }
        return loyalty ? "Loyalty Discount (5%)" : "None";
    }

    // Rounds money to 2 decimal places
    public double roundToCents(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    // True if quantity is at or below reorder level
    public boolean isLowStock(Product p) {
        return p != null && p.getQuantity() <= p.getReorderLevel();
    }

    // List of low-stock products
    public List<Product> getLowStockProducts() {
        List<Product> lowStockList = new ArrayList<>();
        for (Product p : products) {
            if (isLowStock(p)) {
                lowStockList.add(p);
            }
        }
        return lowStockList;
    }

    // List of products with date alerts
    // Bonus: Expiry and Warranty Alerts. Returns products expired, near expiry, or out of warranty
    public List<Product> getDateAlertProducts(LocalDate referenceDate) {
        List<Product> alerts = new ArrayList<>();
        for (Product p : products) {
            if (p.hasDateAlert(referenceDate)) {
                alerts.add(p);
            }
        }
        return alerts;
    }

    // Returns a sorted copy of the products
    public List<Product> getSortedProducts(String sortField, boolean ascending) {
        List<Product> sorted = new ArrayList<>(products);
        Comparator<Product> comparator;

        switch (sortField.toLowerCase()) {
            case "name":
                comparator = Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
                break;
            case "price":
                comparator = Comparator.comparingDouble(Product::getUnitPrice);
                break;
            case "quantity":
                comparator = Comparator.comparingInt(Product::getQuantity);
                break;
            default:
                throw new IllegalArgumentException("Unsupported sort field: " + sortField);
        }

        if (!ascending) {
            comparator = comparator.reversed();
        }
        sorted.sort(comparator);
        return sorted;
    }

    // Recursion: counts all units
    public int sumUnitsRecursive(int index) {
        if (index >= products.size()) {
            return 0;
        }
        return products.get(index).getQuantity() + sumUnitsRecursive(index + 1);
    }

    // Recursion: adds up the inventory value
    public double sumInventoryValueRecursive(int index) {
        if (index >= products.size()) {
            return 0.0;
        }
        return products.get(index).getInventoryValue() + sumInventoryValueRecursive(index + 1);
    }

    // Recursion: counts products and units per category
    public Map<String, int[]> tallyCategoriesRecursive(int index, Map<String, int[]> tally) {
        if (index >= products.size()) {
            return tally;
        }
        Product p = products.get(index);
        String category = p.getCategoryName();
        tally.putIfAbsent(category, new int[]{0, 0});
        tally.get(category)[0] += 1;
        tally.get(category)[1] += p.getQuantity();
        return tallyCategoriesRecursive(index + 1, tally);
    }

    // Recursion: adds up the value per category
    public Map<String, Double> sumCategoryValuesRecursive(int index, Map<String, Double> totals) {
        if (index >= products.size()) {
            return totals;
        }
        Product p = products.get(index);
        String category = p.getCategoryName();
        totals.put(category, totals.getOrDefault(category, 0.0) + p.getInventoryValue());
        return sumCategoryValuesRecursive(index + 1, totals);
    }

    // Collects all data for the summary report
    public Map<String, Object> buildSummaryReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalProducts", products.size());
        report.put("totalUnits", sumUnitsRecursive(0));
        report.put("totalValue", sumInventoryValueRecursive(0));
        report.put("categoryCounts", tallyCategoriesRecursive(0, new LinkedHashMap<String, int[]>()));
        report.put("categoryValues", sumCategoryValuesRecursive(0, new LinkedHashMap<String, Double>()));
        report.put("lowStock", getLowStockProducts());
        report.put("dateAlerts", getDateAlertProducts(LocalDate.now())); // [BONUS: Expiry and Warranty Alerts (+3 pts)]
        return report;
    }

    // Saves products and transactions to files
    // Bonus: File Persistence. Saves products and transactions to CSV files
    public void saveToFiles(String productFile, String transactionFile) throws IOException {
        try (BufferedWriter pw = new BufferedWriter(new FileWriter(productFile))) {
            pw.write("Class,ID,Name,UnitPrice,Quantity,ReorderLevel,Detail,Color,ExpiryOrWarrantyDate");
            pw.newLine();
            for (Product p : products) {
                pw.write(p.toCsvRow());
                pw.newLine();
            }
        }

        try (BufferedWriter tw = new BufferedWriter(new FileWriter(transactionFile))) {
            tw.write("Sequence,Type,ProductID,Quantity,Timestamp");
            tw.newLine();
            for (StockTransaction tx : transactions) {
                tw.write(tx.toCsvRow());
                tw.newLine();
            }
        }
    }

    // Loads saved data from files
    // Bonus: File Persistence. Loads products and transactions on startup; returns false if missing
    public boolean loadFromFiles(String productFile, String transactionFile) {
        File pFile = new File(productFile);
        if (!pFile.exists()) {
            return false;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(pFile))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] cols = parseCsvLine(line);
                if (cols.length < 9) {
                    continue;
                }
                String type = cols[0].trim();
                String id = cols[1].trim();
                String name = cols[2].trim();
                double price = Double.parseDouble(cols[3].trim());
                int qty = Integer.parseInt(cols[4].trim());
                int reorder = Integer.parseInt(cols[5].trim());
                String detail = cols[6].trim();
                String color = cols[7].trim();
                LocalDate date = LocalDate.parse(cols[8].trim()); // Bonus: Expiry and Warranty Alerts 

                Product loaded = createProductFromType(type, id, name, price, qty, reorder, detail, color, date);
                if (loaded != null) {
                    products.add(loaded);
                }
            }
        } catch (Exception ex) {
            System.out.println("Warning: Could not parse saved product file (" + ex.getMessage() + ").");
            products.clear();
            backupFile(productFile);
            backupFile(transactionFile);
            return false;
        }

        File tFile = new File(transactionFile);
        if (tFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(tFile))) {
                String line = br.readLine(); // skip header
                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] cols = line.split(",", -1);
                    if (cols.length < 5) {
                        continue;
                    }
                    int seq = Integer.parseInt(cols[0].trim());
                    String type = cols[1].trim();
                    String pid = cols[2].trim();
                    int qty = Integer.parseInt(cols[3].trim());
                    String ts = cols[4].trim();
                    transactions.add(new StockTransaction(seq, type, pid, qty, ts));
                    if (seq > transactionSequence) {
                        transactionSequence = seq;
                    }
                }
            } catch (Exception ex) {
                System.out.println("Warning: Could not parse transaction history (" + ex.getMessage() + ").");
            }
        }
        return true; // a valid saved file, even with no products
    }

    // Splits a CSV line into columns
    // Bonus: File Persistence. Splits a CSV line, keeping commas that are inside quotes
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted && c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                field.append('"');
                i++;
            } else if (c == '"' && (quoted || field.length() == 0)) {
                quoted = !quoted;
            } else if (c == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString());
        return fields.toArray(new String[0]);
    }

    // Makes a backup copy of a file
    // Bonus: File Persistence. Keeps a copy of unreadable data before it gets overwritten on exit
    private void backupFile(String fileName) {
        File source = new File(fileName);
        if (!source.exists()) {
            return;
        }
        try {
            Files.copy(source.toPath(), Path.of(fileName + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Backup saved: " + fileName + ".bak");
        } catch (IOException ex) {
            System.out.println("Warning: Could not back up " + fileName + " (" + ex.getMessage() + ").");
        }
    }

    // Rebuilds a product object from saved data
    // Bonus: File Persistence & Expiry and Warranty Alerts 
    private Product createProductFromType(String className, String id, String name, double price,
                                          int qty, int reorder, String detail, String color, LocalDate date) {
        switch (className) {
            case "FreshFlowers":
                return new FreshFlowers(id, name, price, qty, reorder, detail, color, date);
            case "WrappingSupplies":
                return new WrappingSupplies(id, name, price, qty, reorder, detail, color, date);
            case "BouquetAccessories":
                return new BouquetAccessories(id, name, price, qty, reorder, detail, color, date);
            default:
                return null;
        }
    }

    // Writes the summary report to a file
    // Bonus: Report Export. Exports summary report to .txt or .csv
    @SuppressWarnings("unchecked")
    public void exportSummaryReport(String fileName, boolean asCsv) throws IOException {
        Map<String, Object> report = buildSummaryReport();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            if (asCsv) {
                bw.write("Metric,Value");
                bw.newLine();
                bw.write("Total Products," + report.get("totalProducts"));
                bw.newLine();
                bw.write("Total Units," + report.get("totalUnits"));
                bw.newLine();
                bw.write(String.format("Total Inventory Value,%.2f", (Double) report.get("totalValue")));
                bw.newLine();
                bw.newLine();
                bw.write("Category,ProductCount,TotalUnits,InventoryValue");
                bw.newLine();
                Map<String, int[]> counts = (Map<String, int[]>) report.get("categoryCounts");
                Map<String, Double> values = (Map<String, Double>) report.get("categoryValues");
                for (String cat : counts.keySet()) {
                    int[] cu = counts.get(cat);
                    double val = values.getOrDefault(cat, 0.0);
                    bw.write(String.format("%s,%d,%d,%.2f", cat, cu[0], cu[1], val));
                    bw.newLine();
                }
            } else {
                bw.write("PETALS & CO. SUMMARY REPORT");
                bw.newLine();
                bw.write("==========================================");
                bw.newLine();
                bw.write("Total Products        : " + report.get("totalProducts"));
                bw.newLine();
                bw.write("Total Units           : " + report.get("totalUnits"));
                bw.newLine();
                bw.write(String.format("Total Inventory Value : %.2f", (Double) report.get("totalValue")));
                bw.newLine();
                bw.newLine();
                bw.write("Category Breakdown:");
                bw.newLine();
                Map<String, int[]> counts = (Map<String, int[]>) report.get("categoryCounts");
                Map<String, Double> values = (Map<String, Double>) report.get("categoryValues");
                for (String cat : counts.keySet()) {
                    int[] cu = counts.get(cat);
                    double val = values.getOrDefault(cat, 0.0);
                    bw.write(String.format("- %-20s | Products: %d | Units: %d | Value: %.2f",
                            cat, cu[0], cu[1], val));
                    bw.newLine();
                }
            }
        }
    }

    // Writes the transaction history to a file
    // Bonus: Report Export. Exports transaction history to .txt or .csv
    public void exportTransactionHistory(String fileName, boolean asCsv) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            if (asCsv) {
                bw.write("Sequence,Type,ProductID,Quantity,Timestamp");
                bw.newLine();
                for (StockTransaction tx : transactions) {
                    bw.write(tx.toCsvRow());
                    bw.newLine();
                }
            } else {
                bw.write("PETALS & CO. TRANSACTION HISTORY");
                bw.newLine();
                bw.write("==========================================");
                bw.newLine();
                for (StockTransaction tx : transactions) {
                    bw.write(tx.toString());
                    bw.newLine();
                }
            }
        }
    }

    // Returns a copy of the product list
    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    // Returns a copy of the transaction list
    public List<StockTransaction> getTransactions() {
        return new ArrayList<>(transactions);
    }
}