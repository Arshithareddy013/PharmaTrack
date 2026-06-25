package PharmaTrack;

import java.time.LocalDate;
import java.util.PriorityQueue;

public class MinHeap {
    private final PriorityQueue<Product> heap = new PriorityQueue<>(
            (p1, p2) -> p1.expiryDate.compareTo(p2.expiryDate)
    );
    public void add(Product p) { heap.offer(p); }
    public Product peekEarliest() { return heap.peek(); }
    public Product pollEarliest() { return heap.poll(); }
    public boolean isEmpty() { return heap.isEmpty(); }
}