// Loan account where balance tracks outstanding principal owed up to loanLimit
public class LoanAccount extends Account {
    private final double loanLimit;
    private final double interestRate;

    public LoanAccount(String accountNumber, String memberName, double initialLoanAmount, double loanLimit, double interestRate) {
        super(accountNumber, memberName, initialLoanAmount);
        this.loanLimit = loanLimit;
        this.interestRate = interestRate;
    }

    public double getLoanLimit() {
        return loanLimit;
    }

    public double getInterestRate() {
        return interestRate;
    }

    // Deposits reduce the outstanding loan balance
    @Override
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Repayment amount must be greater than KSh 0.00.");
            return;
        }
        if (amount > getBalance()) {
            System.out.printf("Repayment exceeds outstanding loan of KSh %,.2f.%n", getBalance());
            return;
        }
        setBalance(getBalance() - amount);
        addTransaction("LOAN_REPAYMENT", amount);
    }

    // Withdrawals disburse additional loan funds up to the approved loanLimit
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            System.out.println("Loan draw amount must be greater than KSh 0.00.");
            return;
        }
        if (getBalance() + amount > loanLimit) {
            throw new InsufficientFundsException(
                String.format("Loan denied. Exceeds maximum loan limit of KSh %,.2f.", loanLimit)
            );
        }
        setBalance(getBalance() + amount);
        addTransaction("LOAN_DISBURSEMENT", amount);
    }

    @Override
    public double calculateInterest() {
        return getBalance() * (interestRate / 100.0);
    }

    public void applyLoanInterest() {
        double interest = calculateInterest();
        if (interest > 0) {
            setBalance(getBalance() + interest);
            addTransaction("LOAN_INTEREST", interest);
        }
    }
}