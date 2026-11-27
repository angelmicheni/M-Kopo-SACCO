// Custom checked exception thrown when a withdrawal or loan draw violates account rules
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException() {
        super("Insufficient funds to complete the requested transaction.");
    }

    public InsufficientFundsException(String message) {
        super(message);
    }

    public InsufficientFundsException(String message, Throwable cause) {
        super(message, cause);
    }
}