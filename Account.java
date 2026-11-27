import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Abstract base class enforcing encapsulation and polymorphic account operations
public abstract class Account implements Auditable {
    private final String accountNumber;
    private final String memberName;
    private double balance;
    private final List<Transaction> transactions;

    public Account(String accountNumber, String memberName, double initialBalance) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number cannot be blank.");
        }
        if (memberName == null || memberName.isBlank()) {
            throw new IllegalArgumentException("Member name cannot be blank.");
        }
        this.accountNumber = accountNumber.trim();
        this.memberName = memberName.trim();
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getMemberName() {
        return memberName;
    }

    public double getBalance() {
        return balance;
    }

    // Returns an unmodifiable view to protect internal transaction history
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // Controlled balance updater for subclasses
    protected void setBalance(double newBalance) {
        this.balance = newBalance;
    }

    // Records a new transaction in memory and triggers audit logging
    protected void addTransaction(String type, double amount) {
        Transaction txn = new Transaction(type, amount);
        transactions.add(txn);
        logTransaction(accountNumber + " | " + txn);
    }

    // Re-attaches a saved transaction during CSV startup load
    protected void restoreTransaction(Transaction transaction) {
        if (transaction != null) {
            transactions.add(transaction);
        }
    }

    public abstract void deposit(double amount);

    public abstract void withdraw(double amount) throws InsufficientFundsException;

    public abstract double calculateInterest();

    @Override
    public void logTransaction(String message) {
        System.out.println("[AUDIT] " + message);
    }
}