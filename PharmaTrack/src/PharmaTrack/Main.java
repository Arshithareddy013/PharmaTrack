package PharmaTrack;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static UserManager userManager;
    private static InventoryManager invManager;
    private static Dashboard dashboard;
    private static RouteOptimizer routeOptimizer;
    private static String currentUser = null;
    private static String currentRole = null;

    public static void main(String[] args) {
        // 🔍 Print the working directory – this is where CSV files are written
        System.out.println("Working Directory = " + System.getProperty("user.dir"));

        try {
            userManager = new UserManager();
            invManager = new InventoryManager();
            dashboard = new Dashboard(invManager);
            routeOptimizer = new RouteOptimizer();
            routeOptimizer.initializeDefaultRoutes();

            while (true) {
                if (currentUser == null) {
                    showLoginMenu();
                } else {
                    showMainMenu();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Press Enter to exit...");
            sc.nextLine();
        }
    }

    // ---------- Safe integer input (no crashes on letters) ----------
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number.");
            }
        }
    }

    private static void showLoginMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║         PHARMATRACK - PHARMA CARE        ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("1. Login");
        System.out.println("2. Signup");
        System.out.println("3. Exit");

        int choice = readInt("Choose: ");
        switch (choice) {
            case 1 -> login();
            case 2 -> signup();
            case 3 -> {
                System.out.println("Goodbye! Stay healthy!");
                System.exit(0);
            }
            default -> System.out.println("Invalid option.");
        }
    }

    private static void login() {
        System.out.print("Username: ");
        String u = sc.nextLine();
        System.out.print("Password: ");
        String p = sc.nextLine();
        String role = userManager.login(u, p);
        if (role != null) {
            currentUser = u;
            currentRole = role;
            System.out.println("🎉 Welcome, " + u + " (" + role + ")");
        } else {
            System.out.println("❌ Invalid credentials.");
        }
    }

    private static void signup() {
        System.out.print("Username: ");
        String u = sc.nextLine();
        if (u.isEmpty()) return;
        System.out.print("Password: ");
        String p = sc.nextLine();
        System.out.print("Role (Admin/Pharmacist/Distributor): ");
        String r = sc.nextLine();
        System.out.print("Email: ");
        String e = sc.nextLine();
        if (userManager.signup(u, p, r, e)) {
            System.out.println("✅ Signup successful. Please login.");
        } else {
            System.out.println("❌ Username already exists.");
        }
    }

    private static void showMainMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║         PHARMATRACK - MAIN MENU          ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("Welcome, " + currentUser + " (" + currentRole + ")");
        System.out.println("──────────────────────────────────────────");
        System.out.println("1.  📊 Dashboard");
        System.out.println("2.  📦 View All Products");
        System.out.println("3.  🔍 Search Product");
        System.out.println("4.  🧾 Place Order");
        System.out.println("5.  📋 Recent Orders");
        System.out.println("6.  ⏰ Expiry Alerts");
        System.out.println("7.  🚚 Delivery Route Optimizer");

        if (currentRole.equals("Admin")) {
            System.out.println("8.  👤 Customer Management");
            System.out.println("9.  📊 Sales Analytics");
            System.out.println("10. 📝 Add Custom Field");
            System.out.println("11. 🆕 Add Product");
            System.out.println("12. 📉 Low Stock Report");
            System.out.println("13. 💊 Prescription Management");
        }

        System.out.println("99. 🚪 Logout");

        int choice = readInt("Choose: ");

        switch (choice) {
            case 1 -> dashboard.show();
            case 2 -> viewProducts();
            case 3 -> searchProductMenu();
            case 4 -> placeOrderMenu();
            case 5 -> viewRecentOrders();
            case 6 -> invManager.showExpiryAlerts(30);
            case 7 -> routeOptimizerMenu();
            case 8 -> {
                if (currentRole.equals("Admin")) customerMenu();
                else System.out.println("❌ Access denied.");
            }
            case 9 -> {
                if (currentRole.equals("Admin")) salesAnalytics();
                else System.out.println("❌ Access denied.");
            }
            case 10 -> {
                if (currentRole.equals("Admin")) addCustomField();
                else System.out.println("❌ Access denied.");
            }
            case 11 -> {
                if (currentRole.equals("Admin")) addProduct();
                else System.out.println("❌ Access denied.");
            }
            case 12 -> {
                if (currentRole.equals("Admin")) lowStockReport();
                else System.out.println("❌ Access denied.");
            }
            case 13 -> {
                if (currentRole.equals("Admin")) prescriptionMenu();
                else System.out.println("❌ Access denied.");
            }
            case 99 -> {
                currentUser = null;
                currentRole = null;
                System.out.println("👋 Logged out successfully.");
            }
            default -> System.out.println("❌ Invalid option.");
        }
    }

    // ---------- Product Views ----------
    private static void viewProducts() {
        List<Product> products = invManager.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products in inventory.");
        } else {
            System.out.println("\n📦 --- All Products ---");
            for (Product p : products) {
                System.out.println(p);
            }
            System.out.println("Total: " + products.size() + " products.");
        }
    }

    private static void searchProductMenu() {
        System.out.println("\n🔍 Search Options:");
        System.out.println("1. By ID");
        System.out.println("2. By Name (Autocomplete)");
        System.out.println("3. By Category & Price Range");
        int choice = readInt("Choose: ");

        switch (choice) {
            case 1 -> searchById();
            case 2 -> autocomplete();
            case 3 -> searchWithFilters();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void searchById() {
        System.out.print("Product ID: ");
        String id = sc.nextLine();
        Product p = invManager.getProduct(id);
        System.out.println(p != null ? p : "❌ Not found.");
    }

    private static void autocomplete() {
        System.out.print("Enter prefix: ");
        String prefix = sc.nextLine();
        List<String> ids = invManager.autocomplete(prefix);
        if (ids.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        for (String id : ids) {
            System.out.println(invManager.getProduct(id));
        }
    }

    private static void searchWithFilters() {
        System.out.print("Category (or 'all'): ");
        String category = sc.nextLine();
        if (category.equals("all")) category = null;

        double min = readDouble("Min Price: ");
        double max = readDouble("Max Price: ");

        List<Product> results = invManager.searchWithFilters(category, min, max);
        if (results.isEmpty()) {
            System.out.println("No products found.");
        } else {
            for (Product p : results) {
                System.out.println(p);
            }
        }
    }

    // ---------- Safe double input ----------
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number.");
            }
        }
    }

    // ---------- Orders ----------
    private static void placeOrderMenu() {
        System.out.print("Customer ID: ");
        String customerId = sc.nextLine();

        System.out.print("Product ID: ");
        String productId = sc.nextLine();

        int qty = readInt("Quantity: ");
        double discount = readDouble("Discount (%): ");

        invManager.placeOrder(productId, qty, customerId, discount);
    }

    private static void viewRecentOrders() {
        int n = readInt("How many recent orders? ");
        System.out.println("\n📋 Recent Orders:");
        invManager.showRecentOrders(n);
    }

    // ---------- Customer Menu ----------
    private static void customerMenu() {
        System.out.println("\n👤 Customer Management:");
        System.out.println("1. Add Customer");
        System.out.println("2. View All Customers");
        int choice = readInt("Choose: ");

        switch (choice) {
            case 1 -> addCustomer();
            case 2 -> viewCustomers();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void addCustomer() {
        System.out.print("ID: ");
        String id = sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Phone: ");
        String phone = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();

        Customer c = new Customer(id, name, phone, email);
        invManager.getCustomerManager().addCustomer(c);
        System.out.println("✅ Customer added successfully!");
    }

    private static void viewCustomers() {
        List<Customer> customers = invManager.getCustomerManager().getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers registered.");
        } else {
            System.out.println("\n📋 All Customers:");
            for (Customer c : customers) {
                System.out.println(c);
            }
        }
    }

    // ---------- Route Optimizer ----------
    private static void routeOptimizerMenu() {
        System.out.println("\n🚚 Delivery Route Optimizer");
        System.out.print("From (Warehouse, City Hospital, Downtown Pharmacy, North Pharmacy, South Pharmacy): ");
        String from = sc.nextLine();
        System.out.print("To: ");
        String to = sc.nextLine();

        List<String> route = routeOptimizer.findShortestRoute(from, to);
        System.out.println("✅ Shortest route: " + String.join(" → ", route));
    }

    // ---------- Analytics ----------
    private static void salesAnalytics() {
        System.out.println("\n📊 Sales Analytics:");
        System.out.printf("💰 Today's Revenue: ₹%.2f%n", invManager.getDailyRevenue());
        System.out.println("\n🏆 Top Selling Products:");
        List<Product> top = invManager.getTopSellingProducts(5);
        for (Product p : top) {
            System.out.println("   • " + p.name + " (Stock: " + p.quantity + ")");
        }
    }

    // ---------- Admin Tools ----------
    private static void addCustomField() {
        System.out.print("New field name: ");
        String f = sc.nextLine();
        invManager.addCustomField(f);
        System.out.println("✅ Field added: " + f);
    }

    private static void addProduct() {
        System.out.print("ID: ");
        String id = sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Category: ");
        String category = sc.nextLine();
        int qty = readInt("Quantity: ");
        double price = readDouble("Price: ");
        System.out.print("Expiry (yyyy-MM-dd): ");
        LocalDate expiry = LocalDate.parse(sc.nextLine(), DateTimeFormatter.ISO_LOCAL_DATE);

        Product p = new Product(id, name, category, qty, price, expiry);
        invManager.addProduct(p);
        invManager.saveToCSV();
        System.out.println("✅ Product added successfully!");
    }

    private static void lowStockReport() {
        int threshold = readInt("Stock threshold: ");
        List<Product> lowStock = invManager.getLowStockReport(threshold);

        if (lowStock.isEmpty()) {
            System.out.println("✅ All products are well-stocked!");
        } else {
            System.out.println("\n⚠️ Low Stock Products:");
            for (Product p : lowStock) {
                System.out.println("   • " + p.name + " (Qty: " + p.quantity + ")");
            }
        }
    }

    // ---------- Prescription Management ----------
    private static void prescriptionMenu() {
        System.out.println("\n💊 Prescription Management:");
        System.out.println("1. Issue New Prescription");
        System.out.println("2. View All Prescriptions");
        System.out.println("3. View Pending Prescriptions");
        System.out.println("4. Fulfill a Prescription (Pharmacist can do this)");
        int choice = readInt("Choose: ");

        switch (choice) {
            case 1 -> issuePrescription();
            case 2 -> viewAllPrescriptions();
            case 3 -> viewPendingPrescriptions();
            case 4 -> fulfillPrescription();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void issuePrescription() {
        System.out.print("Prescription ID: ");
        String id = sc.nextLine();
        System.out.print("Patient Name: ");
        String patient = sc.nextLine();
        System.out.print("Doctor Name: ");
        String doctor = sc.nextLine();
        System.out.print("Product ID: ");
        String productId = sc.nextLine();
        int qty = readInt("Quantity: ");
        System.out.print("Issue Date (yyyy-MM-dd): ");
        LocalDate issue = LocalDate.parse(sc.nextLine(), DateTimeFormatter.ISO_LOCAL_DATE);
        System.out.print("Expiry Date (yyyy-MM-dd): ");
        LocalDate expiry = LocalDate.parse(sc.nextLine(), DateTimeFormatter.ISO_LOCAL_DATE);

        Prescription p = new Prescription(id, patient, doctor, productId, qty, issue, expiry);
        invManager.getPrescriptionManager().addPrescription(p);
        System.out.println("✅ Prescription issued.");
    }

    private static void viewAllPrescriptions() {
        List<Prescription> list = invManager.getPrescriptionManager().getAllPrescriptions();
        if (list.isEmpty()) {
            System.out.println("No prescriptions.");
        } else {
            for (Prescription p : list) System.out.println(p);
        }
    }

    private static void viewPendingPrescriptions() {
        List<Prescription> pending = invManager.getPrescriptionManager().getPendingPrescriptions();
        if (pending.isEmpty()) {
            System.out.println("No pending prescriptions.");
        } else {
            System.out.println("Pending prescriptions:");
            for (Prescription p : pending) System.out.println(p);
        }
    }

    private static void fulfillPrescription() {
        System.out.print("Enter Prescription ID to fulfill: ");
        String id = sc.nextLine();
        boolean success = invManager.getPrescriptionManager().fulfillPrescription(id, invManager, invManager.getOrderList());
        if (success) {
            System.out.println("✅ Prescription fulfilled. Bill printed and saved.");
        } else {
            System.out.println("❌ Cannot fulfill. Invalid, expired, or out of stock.");
        }
    }
}