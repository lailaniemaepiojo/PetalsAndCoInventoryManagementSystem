// For objects that can be saved as a CSV row
// Bonus: Interfaces. Common contract for CSV export across domain models
public interface Exportable {
    // Converts the object into one CSV line
    String toCsvRow();
}