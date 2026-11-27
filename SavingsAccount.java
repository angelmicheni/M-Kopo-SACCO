// Savings account requiring a minimum balance of KSh 500.00
public class SavingsAccount extends Account {
    private static final double MINIMUM_BALANCE = 500.0;
    private final double interestRate;

    public SavingsAccount(String accountNumber, String memberName, double initialBalance, double interestRate) {
        super(accountNumber, memberName, initialBalance);
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    @Override
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be greater than KSh 0.00.");
            return;
        }
        setBalance(getBalance() + amount);
        addTransaction("DEPOSIT", amount);
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be greater than KSh 0.00.");
            return;
        }
        if (getBalance() - amount < MINIMUM_BALANCE) {
            throw new InsufficientFundsException(
                String.format("Withdrawal denied. Minimum balance of KSh %,.2f must remain.", MINIMUM_BALANCE)
            );
        }
        setBalance(getBalance() - amount);
        addTransaction("WITHDRAWAL", amount);
    }

    @Override
    public double calculateInterest() {
        return getBalance() * (interestRate / 100.0);
    }

    public void applyInterest() {
        double interest = calculateInterest();
        if (interest > 0) {
            setBalance(getBalance() + interest);
            addTransaction("INTEREST", interest);
        }
    }
}