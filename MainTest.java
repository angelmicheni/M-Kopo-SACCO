public class MainTest {
    public static void main(String[] args) {
        LoanAccount loan = new LoanAccount("LN-001", "Angel Mukami", 5000.0, 20000.0, 10.0);

        try {
            loan.withdraw(3000.0); // Borrow KSh 3,000 more (total owed: 8,000)
            loan.deposit(2000.0);  // Repay KSh 2,000 (total owed: 6,000)
            System.out.printf("Remaining loan balance: KSh %,.2f%n", loan.getBalance());

            loan.withdraw(15000.0); // Should exceed KSh 20,000 limit
        } catch (InsufficientFundsException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }
    }
}