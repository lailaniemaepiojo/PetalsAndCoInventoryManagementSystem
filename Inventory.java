import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Inventory {

    private final List<Product> products = new ArrayList<>();
    private final List<StockTransaction> transactions = new ArrayList<>();
    private int transactionSequence = 0;

    private void recordTransaction(String type, String productId, int quantity) {
        transactionSequence++;
        transactions.add(new StockTransaction(transactionSequence, type, productId, quantity));
    }

    public boolean addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (findProductById(product.getId()) != null) {
            return false;
        }
        products.add(product);
        recordTransaction("ADD", product.getId(), product.getQuantity());
        return true;
    }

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

    public boolean updateProduct(String id, String name, double unitPrice, int reorderLevel, String categoryDetails) {
        Product p = findProductById(id);
        if (p == null) {
            return false;
        }
        p.setName(name);
        p.setUnitPrice(unitPrice);
        p.setReorderLevel(reorderLevel);
        p.updateCategoryDetails(categoryDetails);
        recordTransaction("UPDATE", p.getId(), p.getQuantity());
        return true;
    }

    public boolean deleteProduct(String id) {
        Product p = findProductById(id);
        if (p == null) {
            return false;
        }
        int removedQty = p.getQuantity();
        products.remove(p);
        recordTransaction("DELETE", id.trim(), removedQty);
        return true;
    }

    public boolean stockIn(String id, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock-in quantity must be positive.");
        }
        Product p = findProductById(id);
        if (p == null) {
            return false;
        }
        p.setQuantity(p.getQuantity() + amount);
        recordTransaction("STOCK_IN", p.getId(), amount);
        return true;
    }

    public boolean stockOut(String id, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock-out quantity must be positive.");
        }
        Product p = findProductById(id);
        if (p == null || amount > p.getQuantity()) {
            return false;
        }
        p.setQuantity(p.getQuantity() - amount);
        recordTransaction("STOCK_OUT", p.getId(), amount);
        return true;
    }

    public boolean isLowStock(Product p) {
        return p != null && p.getQuantity() <= p.getReorderLevel();
    }

    public List<Product> getLowStockProducts() {
        List<Product> lowStockList = new ArrayList<>();
        for (Product p : products) {
            if (isLowStock(p)) {
                lowStockList.add(p);
            }
        }
        return lowStockList;
    }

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

    public int sumUnitsRecursive(int index) {
        if (index >= products.size()) {
            return 0;
        }
        return products.get(index).getQuantity() + sumUnitsRecursive(index + 1);
    }

    public double sumInventoryValueRecursive(int index) {
        if (index >= products.size()) {
            return 0.0;
        }
        return products.get(index).getInventoryValue() + sumInventoryValueRecursive(index + 1);
    }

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

    public Map<String, Double> sumCategoryValuesRecursive(int index, Map<String, Double> totals) {
        if (index >= products.size()) {
            return totals;
        }
        Product p = products.get(index);
        String category = p.getCategoryName();
        totals.put(category, totals.getOrDefault(category, 0.0) + p.getInventoryValue());
        return sumCategoryValuesRecursive(index + 1, totals);
    }

    public Map<String, Object> buildSummaryReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalProducts", products.size());
        report.put("totalUnits", sumUnitsRecursive(0));
        report.put("totalValue", sumInventoryValueRecursive(0));
        report.put("categoryCounts", tallyCategoriesRecursive(0, new LinkedHashMap<String, int[]>()));
        report.put("categoryValues", sumCategoryValuesRecursive(0, new LinkedHashMap<String, Double>()));
        report.put("lowStock", getLowStockProducts());
        return report;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public List<StockTransaction> getTransactions() {
        return new ArrayList<>(transactions);
    }
}