// Contract requiring implementing classes to record audit messages
public interface Auditable {
    void logTransaction(String message);
}