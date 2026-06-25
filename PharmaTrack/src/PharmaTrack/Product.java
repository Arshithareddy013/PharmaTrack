package PharmaTrack;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Product {
    public String id;
    public String name;
    public String category;
    public int quantity;
    public double price;
    public LocalDate expiryDate;
    public Map<String, String> customFields = new HashMap<>();

    public Product(String id, String name, String category, int quantity, double price, LocalDate expiry) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.expiryDate = expiry;
    }

    @Override
    public String toString() {
        return String.format("ID: %s | %s | %s | Qty: %d | ₹%.2f | Expiry: %s",
                id, name, category, quantity, price, expiryDate);
    }
}