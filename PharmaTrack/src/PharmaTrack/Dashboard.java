package PharmaTrack;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Dashboard {
    private final InventoryManager inventory;

    public Dashboard(InventoryManager inventory) {
        this.inventory = inventory;
    }

    public void show() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║          PHARMATRACK DASHBOARD          ║");
        System.out.println("╚══════════════════════════════════════════╝");

        List<Product> allProducts = inventory.getAllProducts();

        System.out.println("📦 Total Products    : " + allProducts.size());

        double totalValue = allProducts.stream()
                .mapToDouble(p -> p.quantity * p.price)
                .sum();
        System.out.printf("💰 Total Stock Value : ₹%.2f%n", totalValue);

        long lowStock = allProducts.stream()
                .filter(p -> p.quantity < 10)
                .count();
        System.out.println("⚠️  Low Stock Items   : " + lowStock);

        LocalDate now = LocalDate.now();
        long expiringSoon = allProducts.stream()
                .filter(p -> ChronoUnit.DAYS.between(now, p.expiryDate) <= 30 &&
                            ChronoUnit.DAYS.between(now, p.expiryDate) > 0)
                .count();
        System.out.println("⏰ Expiring in 30 days: " + expiringSoon);

        long expired = allProducts.stream()
                .filter(p -> p.expiryDate.isBefore(now))
                .count();
        System.out.println("❌ Expired Products  : " + expired);

        Map<String, Long> categoryCount = allProducts.stream()
                .collect(Collectors.groupingBy(p -> p.category, Collectors.counting()));
        System.out.println("\n📊 Categories:");
        categoryCount.forEach((cat, count) ->
            System.out.println("   • " + cat + ": " + count + " products"));

        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("     ✅ System Healthy & Running");
        System.out.println("╚══════════════════════════════════════════╝\n");
    }
}