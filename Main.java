import java.util.InputMismatchException;
import java.util.Scanner;

// Console UI driver for M-Kopo SACCO Management System
public class Main {

    // Safely reads an integer menu option, clearing bad tokens on InputMismatchException
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine(); // Clear trailing newline
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Invalid option. Please enter a whole number (1-8).");
                scanner.nextLine(); // Discard invalid input token
            }
        }
    }

    // Safely reads a numeric amount, rejecting non-numeric text or NaN/Infinity
    private static Double readDouble(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine().trim().replace(",", "");
        try {
            double value = Double.parseDouble(raw);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                System.out.println("Invalid number entered.");
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Please enter digits only (e.g., 5000 or 5000.50).");
            return null;
        }
    }

    // Prompts until a non-blank text value is entered
    private static String readNonBlank(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This field cannot be blank. Please try again.");
        }
    }

    private static void logLatestTransaction(SaccoManager manager, Account account) {
        if (account != null && !account.getTransactions().isEmpty()) {
            Transaction latest = account.getTransactions().get(account.getTransactions().size() - 1);
            manager.logToFile(account.getAccountNumber() + " | " + latest);
        }
    }

    public static void main(String[] args) {
        SaccoManager manager = new SaccoManager();
        Scanner scanner = new Scanner(System.in);
        int choice;

        System.out.println("=== Welcome to M-Kopo SACCO Management System ===");

        do {
            System.out.println("\n1. Open Savings Account");
            System.out.println("2. Open Loan Account");
            System.out.println("3. Deposit / Repay Loan");
            System.out.println("4. Withdraw / Borrow Loan");
            System.out.println("5. Apply Interest to Account");
            System.out.println("6. View All Accounts");
            System.out.println("7. Print Account Statement");
            System.out.println("8. Exit");

            choice = readInt(scanner, "Choose an option: ");

            switch (choice) {
                case 1:
                    String savAccNo = readNonBlank(scanner, "Account Number (e.g., SAV-001): ");
                    String savName = readNonBlank(scanner, "Member Name: ");
                    Double initDeposit = readDouble(scanner, "Initial Deposit (KSh): ");
                    if (initDeposit == null || initDeposit < 500.0) {
                        System.out.println("Initial deposit must be at least KSh 500.00.");
                        break;
                    }
                    Double savRate = readDouble(scanner, "Annual Interest Rate (%): ");
                    if (savRate == null || savRate < 0) {
                        System.out.println("Interest rate cannot be negative.");
                        break;
                    }
                    if (manager.addAccount(new SavingsAccount(savAccNo, savName, initDeposit, savRate))) {
                        manager.saveAllData();
                    }
                    break;

                case 2:
                    String loanAccNo = readNonBlank(scanner, "Account Number (e.g., LN-001): ");
                    String loanName = readNonBlank(scanner, "Member Name: ");
                    Double initLoan = readDouble(scanner, "Initial Loan Amount (KSh): ");
                    if (initLoan == null || initLoan < 0) {
                        System.out.println("Initial loan amount cannot be negative.");
                        break;
                    }
                    Double loanLimit = readDouble(scanner, "Maximum Loan Limit (KSh): ");
                    if (loanLimit == null || loanLimit <= 0 || initLoan > loanLimit) {
                        System.out.println("Loan limit must be positive and at least the initial loan amount.");
                        break;
                    }
                    Double loanRate = readDouble(scanner, "Loan Interest Rate (%): ");
                    if (loanRate == null || loanRate < 0) {
                        System.out.println("Interest rate cannot be negative.");
                        break;
                    }
                    if (manager.addAccount(new LoanAccount(loanAccNo, loanName, initLoan, loanLimit, loanRate))) {
                        manager.saveAllData();
                    }
                    break;

                case 3:
                    String depAccNo = readNonBlank(scanner, "Account Number: ");
                    Account depAcc = manager.findAccount(depAccNo);
                    if (depAcc == null) {
                        System.out.println("Account not found.");
                    } else {
                        Double depAmt = readDouble(scanner, "Amount to Deposit / Repay (KSh): ");
                        if (depAmt == null) break;
                        int beforeDepCount = depAcc.getTransactions().size();
                        depAcc.deposit(depAmt);
                        if (depAcc.getTransactions().size() > beforeDepCount) {
                            logLatestTransaction(manager, depAcc);
                            manager.saveAllData();
                        }
                    }
                    break;

                case 4:
                    String witAccNo = readNonBlank(scanner, "Account Number: ");
                    Account witAcc = manager.findAccount(witAccNo);
                    if (witAcc == null) {
                        System.out.println("Account not found.");
                    } else {
                        Double witAmt = readDouble(scanner, "Amount to Withdraw / Borrow (KSh): ");
                        if (witAmt == null) break;
                        int beforeWitCount = witAcc.getTransactions().size();
                        try {
                            witAcc.withdraw(witAmt);
                            if (witAcc.getTransactions().size() > beforeWitCount) {
                                logLatestTransaction(manager, witAcc);
                                manager.saveAllData();
                            }
                        } catch (InsufficientFundsException e) {
                            System.out.println("Transaction failed: " + e.getMessage());
                        }
                    }
                    break;

                case 5:
                    String intAccNo = readNonBlank(scanner, "Account Number: ");
                    Account intAcc = manager.findAccount(intAccNo);
                    if (intAcc == null) {
                        System.out.println("Account not found.");
                    } else if (intAcc instanceof SavingsAccount sa) {
                        int beforeIntCount = intAcc.getTransactions().size();
                        sa.applyInterest();
                        if (intAcc.getTransactions().size() > beforeIntCount) {
                            logLatestTransaction(manager, intAcc);
                            manager.saveAllData();
                        }
                    } else if (intAcc instanceof LoanAccount la) {
                        int beforeLoanIntCount = intAcc.getTransactions().size();
                        la.applyLoanInterest();
                        if (intAcc.getTransactions().size() > beforeLoanIntCount) {
                            logLatestTransaction(manager, intAcc);
                            manager.saveAllData();
                        }
                    }
                    break;

                case 6:
                    manager.displayAllAccounts();
                    break;

                case 7:
                    String stmtAccNo = readNonBlank(scanner, "Account Number: ");
                    manager.printStatement(stmtAccNo);
                    break;

                case 8:
                    manager.saveAllData();
                    System.out.println("Thank you for using M-Kopo SACCO. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option. Please enter 1-8.");
            }
        } while (choice != 8);

        scanner.close();
    }
}