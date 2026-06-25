package PharmaTrack;

import java.io.*;
import java.util.*;

public class CustomerManager {
    private final Map<String, Customer> customers = new HashMap<>();
    private static final String CUSTOMERS_CSV = "customers.csv";

    public CustomerManager() {
        loadCustomers();
    }

    private void loadCustomers() {
        File f = new File(CUSTOMERS_CSV);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 4) continue;
                Customer c = new Customer(parts[0], parts[1], parts[2], parts[3]);
                if (parts.length > 4) c.totalSpent = Double.parseDouble(parts[4]);
                customers.put(c.id, c);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addCustomer(Customer c) {
        customers.put(c.id, c);
        saveCustomers();
    }

    public Customer getCustomer(String id) {
        return customers.get(id);
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }

    public void updateSpent(String customerId, double amount) {
        Customer c = customers.get(customerId);
        if (c != null) {
            c.totalSpent += amount;
            saveCustomers();
        }
    }

    private void saveCustomers() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CUSTOMERS_CSV))) {
            pw.println("id,name,phone,email,totalSpent");
            for (Customer c : customers.values()) {
                pw.printf("%s,%s,%s,%s,%.2f%n", c.id, c.name, c.phone, c.email, c.totalSpent);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}