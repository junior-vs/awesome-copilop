package legacy;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** Anti-example: effects mixed with rules, mutation, hidden clock, string status, exceptions as outcomes. */
public class PaymentServiceBefore {

    public static class LegacyOrder {
        private Long id;
        private String status;
        private Instant paidAt;
        private String transactionId;

        public LegacyOrder(Long id, String status) { this.id = id; this.status = status; }
        public Long getId() { return id; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
        public Instant getPaidAt() { return paidAt; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        public String getTransactionId() { return transactionId; }
    }

    private final Map<Long, LegacyOrder> repository = new HashMap<>();

    public void put(LegacyOrder order) { repository.put(order.getId(), order); }

    public LegacyOrder pay(Long id, String txId) {
        LegacyOrder order = repository.get(id);
        if (order == null) {
            throw new IllegalArgumentException("order not found");
        }
        if (txId == null || txId.isBlank()) {
            throw new IllegalArgumentException("transaction id is required");
        }
        if (order.getStatus().equals("PAID")) {
            throw new IllegalStateException("order already paid");
        } else if (order.getStatus().equals("CANCELED")) {
            throw new IllegalStateException("order canceled");
        } else {
            order.setStatus("PAID");
            order.setPaidAt(Instant.now());
            order.setTransactionId(txId);
            repository.put(id, order);
            System.out.println("order paid " + id);
            return order;
        }
    }
}
