package PharmaTrack;

import java.time.LocalDate;

public class Prescription {
    public String id;
    public String patientName;
    public String doctorName;
    public String productId;
    public int quantity;
    public LocalDate issueDate;
    public LocalDate expiryDate;
    public String status; // PENDING, FULFILLED, EXPIRED

    public Prescription(String id, String patientName, String doctorName,
                        String productId, int quantity, LocalDate issueDate, LocalDate expiryDate) {
        this.id = id;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.productId = productId;
        this.quantity = quantity;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
        this.status = "PENDING";
    }

    @Override
    public String toString() {
        return String.format("%s | Patient: %s | Doctor: %s | Product: %s | Qty: %d | Status: %s",
                id, patientName, doctorName, productId, quantity, status);
    }
}