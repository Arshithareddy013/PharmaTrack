package PharmaTrack;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderList {
    private static class OrderNode {
        String orderId;
        String productId;
        String productName;
        String customerName;
        int quantity;
        double price;
        double discount;
        double subtotal;
        double total;
        LocalDateTime timestamp;
        OrderNode prev, next;
    }

    private OrderNode head, tail;

    public void addOrder(String orderId, String productId, String productName,
                         String customerName, int quantity, double unitPrice, double discount) {
        OrderNode node = new OrderNode();
        node.orderId = orderId;
        node.productId = productId;
        node.productName = productName;
        node.customerName = customerName;
        node.quantity = quantity;
        node.price = unitPrice;
        node.discount = discount;
        node.subtotal = unitPrice * quantity;
        node.total = node.subtotal * (1 - discount / 100);
        node.timestamp = LocalDateTime.now();

        if (head == null) {
            head = tail = node;
        } else {
            node.next = head;
            head.prev = node;
            head = node;
        }

        BillGenerator.generateBill(orderId, customerName, productName, quantity, unitPrice, discount);
    }

    public void printRecent(int n) {
        OrderNode cur = head;
        int count = 0;
        while (cur != null && count < n) {
            System.out.printf("Order %s | %s | %s x %d | ₹%.2f | %s%n",
                    cur.orderId, cur.customerName, cur.productName, cur.quantity,
                    cur.total, cur.timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            cur = cur.next;
            count++;
        }
    }

    public void printBill(String orderId) {
        OrderNode cur = head;
        while (cur != null && !cur.orderId.equals(orderId)) {
            cur = cur.next;
        }
        if (cur == null) {
            System.out.println("Order not found.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║          PHARMATRACK INVOICE            ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("Order ID    : " + cur.orderId);
        System.out.println("Date        : " + cur.timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("Customer    : " + cur.customerName);
        System.out.println("──────────────────────────────────────────");
        System.out.printf("Product     : %s%n", cur.productName);
        System.out.printf("Quantity    : %d%n", cur.quantity);
        System.out.printf("Unit Price  : ₹%.2f%n", cur.price);
        System.out.printf("Subtotal    : ₹%.2f%n", cur.subtotal);
        if (cur.discount > 0) {
            System.out.printf("Discount    : %.0f%% (₹%.2f)%n", cur.discount, cur.subtotal * cur.discount / 100);
        }
        System.out.println("──────────────────────────────────────────");
        System.out.printf("TOTAL       : ₹%.2f%n", cur.total);
        System.out.println("══════════════════════════════════════════");
        System.out.println("    ✅ Bill saved to bills/ folder");
        System.out.println("    Thank you for your purchase!");
        System.out.println("══════════════════════════════════════════\n");
    }

    public double getTotalRevenue() {
        double revenue = 0;
        OrderNode cur = head;
        while (cur != null) {
            revenue += cur.total;
            cur = cur.next;
        }
        return revenue;
    }
}