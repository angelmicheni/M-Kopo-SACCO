import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Represents a single immutable financial transaction with timestamp and unique ID
public class Transaction {
    private static int idCounter = 1000;

    private final String transactionId;
    private final String type;
    private final double amount;
    private final LocalDateTime timestamp;

    public Transaction(String type, double amount) {
        idCounter++;
        this.transactionId = "TXN-" + idCounter;
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    // Restores an existing transaction record when loading from CSV
    public Transaction(String transactionId, String type, double amount, LocalDateTime timestamp) {
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    // Keeps auto-generated IDs ahead of any IDs loaded from disk
    public static void syncIdCounter(String transactionId) {
        if (transactionId != null && transactionId.startsWith("TXN-")) {
            try {
                int num = Integer.parseInt(transactionId.substring(4).trim());
                if (num > idCounter) {
                    idCounter = num;
                }
            } catch (NumberFormatException ignored) {
                // Ignore non-numeric suffixes
            }
        }
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String formatAmount() {
        return String.format("KSh %,.2f", amount);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "[" + timestamp.format(formatter) + "] " + transactionId + " | " + type + " | " + formatAmount();
    }
}