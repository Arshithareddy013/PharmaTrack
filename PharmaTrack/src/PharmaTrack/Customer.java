package PharmaTrack;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    public String id;
    public String name;
    public String phone;
    public String email;
    public double totalSpent;
    public List<String> orderHistory = new ArrayList<>();

    public Customer(String id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.totalSpent = 0;
    }

    @Override
    public String toString() {
        return String.format("ID: %s | %s | %s | ₹%.2f spent", id, name, phone, totalSpent);
    }
}