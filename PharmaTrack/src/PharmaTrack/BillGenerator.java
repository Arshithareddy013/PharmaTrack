package PharmaTrack;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BillGenerator {
    private static final String BILLS_FOLDER = "bills";

    static {
        new File(BILLS_FOLDER).mkdirs();
    }

    public static void generateBill(String orderId, String customerName,
                                   String productName, int quantity,
                                   double unitPrice, double discount) {
        double subtotal = unitPrice * quantity;
        double discountAmount = subtotal * (discount / 100);
        double total = subtotal - discountAmount;

        String filename = BILLS_FOLDER + "/bill_" + orderId + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("╔══════════════════════════════════════════╗");
            pw.println("║          PHARMATRACK INVOICE            ║");
            pw.println("╚══════════════════════════════════════════╝");
            pw.println("Order ID    : " + orderId);
            pw.println("Date        : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            pw.println("Customer    : " + customerName);
            pw.println("──────────────────────────────────────────");
            pw.printf("Product     : %s%n", productName);
            pw.printf("Quantity    : %d%n", quantity);
            pw.printf("Unit Price  : ₹%.2f%n", unitPrice);
            pw.printf("Subtotal    : ₹%.2f%n", subtotal);
            if (discount > 0) {
                pw.printf("Discount    : %.0f%% (₹%.2f)%n", discount, discountAmount);
            }
            pw.println("──────────────────────────────────────────");
            pw.printf("TOTAL       : ₹%.2f%n", total);
            pw.println("══════════════════════════════════════════");
            pw.println("    Thank you for your purchase!");
            pw.println("    Visit us again at PharmaTrack!");
            pw.println("══════════════════════════════════════════");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}