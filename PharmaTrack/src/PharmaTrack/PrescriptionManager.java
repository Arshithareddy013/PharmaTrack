package PharmaTrack;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class PrescriptionManager {
    private final Map<String, Prescription> prescriptions = new HashMap<>();
    private static final String PRESCRIPTIONS_CSV = "prescriptions.csv";

    public PrescriptionManager() {
        loadPrescriptions();
    }

    private void loadPrescriptions() {
        File f = new File(PRESCRIPTIONS_CSV);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 7) continue;
                Prescription p = new Prescription(
                    parts[0], parts[1], parts[2], parts[3],
                    Integer.parseInt(parts[4]),
                    LocalDate.parse(parts[5]),
                    LocalDate.parse(parts[6])
                );
                if (parts.length > 7) p.status = parts[7];
                prescriptions.put(p.id, p);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addPrescription(Prescription p) {
        prescriptions.put(p.id, p);
        savePrescriptions();
    }

    public Prescription getPrescription(String id) {
        return prescriptions.get(id);
    }

    public List<Prescription> getPendingPrescriptions() {
        List<Prescription> pending = new ArrayList<>();
        for (Prescription p : prescriptions.values()) {
            if (p.status.equals("PENDING") && !p.expiryDate.isBefore(LocalDate.now())) {
                pending.add(p);
            }
        }
        return pending;
    }

    public boolean fulfillPrescription(String prescriptionId, InventoryManager inv, OrderList orders) {
        Prescription p = getPrescription(prescriptionId);
        if (p == null || !p.status.equals("PENDING")) return false;
        if (p.expiryDate.isBefore(LocalDate.now())) {
            p.status = "EXPIRED";
            savePrescriptions();
            return false;
        }

        Product product = inv.getProduct(p.productId);
        if (product == null || product.quantity < p.quantity) return false;

        product.quantity -= p.quantity;
        String orderId = "ORD-" + System.currentTimeMillis();

        orders.addOrder(orderId, p.productId, product.name, p.patientName, p.quantity, product.price, 0);

        p.status = "FULFILLED";
        savePrescriptions();
        inv.saveToCSV();

        orders.printBill(orderId);
        return true;
    }

    private void savePrescriptions() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PRESCRIPTIONS_CSV))) {
            pw.println("id,patientName,doctorName,productId,quantity,issueDate,expiryDate,status");
            for (Prescription p : prescriptions.values()) {
                pw.printf("%s,%s,%s,%s,%d,%s,%s,%s%n",
                    p.id, p.patientName, p.doctorName, p.productId,
                    p.quantity, p.issueDate, p.expiryDate, p.status);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Prescription> getAllPrescriptions() {
        return new ArrayList<>(prescriptions.values());
    }
}