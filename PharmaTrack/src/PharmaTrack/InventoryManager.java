package PharmaTrack;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

public class InventoryManager {
    private final BTree<String, Product> btree = new BTree<>();
    private final Trie trie = new Trie();
    private final MinHeap expiryHeap = new MinHeap();
    private final OrderList orders = new OrderList();
    private final List<String> customFieldNames = new ArrayList<>();
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final CustomerManager customerManager = new CustomerManager();
    private final PrescriptionManager prescriptionManager = new PrescriptionManager();

    private static final List<DateTimeFormatter> DATE_FORMATTERS = Arrays.asList(
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("M/d/yyyy"),
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),
        DateTimeFormatter.ofPattern("d/M/yyyy"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy")
    );

    public InventoryManager() {
        loadFromCSV();
    }

    // 🔧 STRONGER cleanField – removes ALL leading/trailing quotes
    private String cleanField(String field) {
        if (field == null) return "";
        field = field.trim();
        // Remove leading and trailing single/double quotes repeatedly
        while (field.startsWith("\"") || field.startsWith("'")) {
            field = field.substring(1);
        }
        while (field.endsWith("\"") || field.endsWith("'")) {
            field = field.substring(0, field.length() - 1);
        }
        return field.trim();
    }

    private void loadFromCSV() {
        File f = new File("products.csv");
        if (!f.exists()) {
            createSampleData();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String header = br.readLine();
            if (header == null) return;
            String[] cols = header.split(",");
            for (int i = 6; i < cols.length; i++) {
                customFieldNames.add(cleanField(cols[i]));
            }
            String line;
            int lineNumber = 1;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                String[] parts = line.split(",");
                if (parts.length < 6) {
                    System.err.println("⚠️ Line " + lineNumber + " skipped: not enough columns");
                    continue;
                }
                try {
                    String id = cleanField(parts[0]);
                    String name = cleanField(parts[1]);
                    String category = cleanField(parts[2]);
                    int qty = Integer.parseInt(cleanField(parts[3]));
                    double price = Double.parseDouble(cleanField(parts[4]));

                    String dateStr = cleanField(parts[5]);
                    LocalDate expiry = null;
                    for (DateTimeFormatter fmt : DATE_FORMATTERS) {
                        try {
                            expiry = LocalDate.parse(dateStr, fmt);
                            break;
                        } catch (DateTimeParseException ignored) {}
                    }
                    if (expiry == null) {
                        System.err.println("⚠️ Line " + lineNumber + " skipped: invalid date format – " + dateStr);
                        continue;
                    }

                    Product p = new Product(id, name, category, qty, price, expiry);
                    for (int i = 6; i < Math.min(parts.length, cols.length); i++) {
                        p.customFields.put(cleanField(cols[i]), cleanField(parts[i]));
                    }
                    addProduct(p);
                } catch (NumberFormatException e) {
                    System.err.println("⚠️ Line " + lineNumber + " skipped: invalid number – " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("⚠️ Line " + lineNumber + " skipped: " + e.getMessage());
                }
            }
            System.out.println("✅ Loaded " + btree.getAll().size() + " products from CSV.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void createSampleData() {
        System.out.println("📦 Creating sample products.csv with 20 products.");
        addProduct(new Product("P001", "Paracetamol", "Painkiller", 100, 5.99, LocalDate.of(2027, 12, 31)));
        addProduct(new Product("P002", "Ibuprofen", "Painkiller", 50, 8.49, LocalDate.of(2026, 6, 30)));
        addProduct(new Product("P003", "Amoxicillin", "Antibiotic", 30, 12.75, LocalDate.of(2025, 10, 15)));
        addProduct(new Product("P004", "Cetirizine", "Antihistamine", 75, 4.50, LocalDate.of(2026, 9, 20)));
        addProduct(new Product("P005", "Loratadine", "Antihistamine", 60, 6.25, LocalDate.of(2027, 1, 10)));
        addProduct(new Product("P006", "Omeprazole", "Acid Reducer", 40, 9.99, LocalDate.of(2026, 11, 5)));
        addProduct(new Product("P007", "Metformin", "Diabetes", 80, 7.50, LocalDate.of(2027, 3, 15)));
        addProduct(new Product("P008", "Atorvastatin", "Cholesterol", 45, 14.25, LocalDate.of(2026, 7, 1)));
        addProduct(new Product("P009", "Amlodipine", "Blood Pressure", 55, 8.75, LocalDate.of(2027, 2, 28)));
        addProduct(new Product("P010", "Losartan", "Blood Pressure", 60, 10.50, LocalDate.of(2026, 8, 12)));
        addProduct(new Product("P011", "Azithromycin", "Antibiotic", 25, 18.99, LocalDate.of(2025, 12, 1)));
        addProduct(new Product("P012", "Ciprofloxacin", "Antibiotic", 35, 15.30, LocalDate.of(2026, 4, 20)));
        addProduct(new Product("P013", "Pantoprazole", "Acid Reducer", 70, 11.20, LocalDate.of(2027, 5, 10)));
        addProduct(new Product("P014", "Clopidogrel", "Blood Thinner", 20, 22.50, LocalDate.of(2026, 9, 15)));
        addProduct(new Product("P015", "Levothyroxine", "Thyroid", 90, 12.75, LocalDate.of(2027, 11, 1)));
        addProduct(new Product("P016", "Metoprolol", "Blood Pressure", 65, 9.30, LocalDate.of(2026, 10, 25)));
        addProduct(new Product("P017", "Losartan + HCTZ", "Blood Pressure", 40, 13.80, LocalDate.of(2027, 1, 15)));
        addProduct(new Product("P018", "Tramadol", "Painkiller", 15, 16.50, LocalDate.of(2025, 8, 30)));
        addProduct(new Product("P019", "Diazepam", "Anti-anxiety", 10, 19.90, LocalDate.of(2026, 3, 20)));
        addProduct(new Product("P020", "Aspirin", "Painkiller", 200, 3.99, LocalDate.of(2028, 12, 31)));
        saveToCSV();
    }

    // ---------- All other methods remain unchanged ----------
    // (addProduct, getProduct, autocomplete, showExpiryAlerts, placeOrder,
    // showRecentOrders, saveToCSV, addCustomField, getAllProducts,
    // getDailyRevenue, getTopSellingProducts, getLowStockReport,
    // searchWithFilters, getCustomerManager, getPrescriptionManager, getOrderList)

    // I'll include them here for completeness (same as before)
    // ...

    public void addProduct(Product p) {
        btree.insert(p.id, p);
        trie.insert(p.name, p.id);
        expiryHeap.add(p);
    }

    public Product getProduct(String id) {
        return btree.search(id);
    }

    public List<String> autocomplete(String prefix) {
        return trie.searchPrefix(prefix);
    }

    public void showExpiryAlerts(int days) {
        LocalDate now = LocalDate.now();
        while (!expiryHeap.isEmpty()) {
            Product p = expiryHeap.peekEarliest();
            if (p.expiryDate.isAfter(now.plusDays(days))) break;
            System.out.println("⚠️ Expiring soon: " + p);
            expiryHeap.pollEarliest();
        }
    }

    public void placeOrder(String productId, int qty, String customerId, double discount) {
        Product p = getProduct(productId);
        if (p == null || p.quantity < qty) {
            System.out.println("❌ Insufficient stock.");
            return;
        }
        Customer customer = customerManager.getCustomer(customerId);
        if (customer == null) {
            System.out.println("❌ Customer not found. Please register customer first.");
            return;
        }
        p.quantity -= qty;
        String orderId = "ORD-" + System.currentTimeMillis();
        orders.addOrder(orderId, productId, p.name, customer.name, qty, p.price, discount);
        double total = p.price * qty * (1 - discount / 100);
        customerManager.updateSpent(customerId, total);
        saveToCSV();
        orders.printBill(orderId);
    }

    public void showRecentOrders(int n) {
        orders.printRecent(n);
    }

    public void saveToCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("products.csv"))) {
            StringBuilder header = new StringBuilder("id,name,category,quantity,price,expiry");
            for (String cf : customFieldNames) header.append(",").append(cf);
            pw.println(header);
            for (Product p : btree.getAll()) {
                StringBuilder sb = new StringBuilder();
                sb.append(p.id).append(",")
                  .append(p.name).append(",")
                  .append(p.category).append(",")
                  .append(p.quantity).append(",")
                  .append(p.price).append(",")
                  .append(p.expiryDate.format(dateFmt));
                for (String cf : customFieldNames) {
                    sb.append(",").append(p.customFields.getOrDefault(cf, ""));
                }
                pw.println(sb);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addCustomField(String fieldName) {
        customFieldNames.add(fieldName);
        saveToCSV();
    }

    public List<Product> getAllProducts() {
        return btree.getAll();
    }

    public double getDailyRevenue() {
        return orders.getTotalRevenue();
    }

    public List<Product> getTopSellingProducts(int limit) {
        return btree.getAll().stream()
                .sorted(Comparator.comparingInt(p -> p.quantity))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<Product> getLowStockReport(int threshold) {
        return btree.getAll().stream()
                .filter(p -> p.quantity < threshold)
                .collect(Collectors.toList());
    }

    public List<Product> searchWithFilters(String category, double minPrice, double maxPrice) {
        return btree.getAll().stream()
                .filter(p -> (category == null || p.category.equalsIgnoreCase(category)))
                .filter(p -> p.price >= minPrice && p.price <= maxPrice)
                .collect(Collectors.toList());
    }

    public CustomerManager getCustomerManager() {
        return customerManager;
    }

    public PrescriptionManager getPrescriptionManager() {
        return prescriptionManager;
    }

    public OrderList getOrderList() {
        return orders;
    }
}