import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Manages SACCO accounts using ArrayList, HashMap, and HashSet plus CSV/TXT persistence
public class SaccoManager {
    private static final String ACCOUNTS_CSV = "accounts.csv";
    private static final String TRANSACTIONS_CSV = "transactions.csv";
    private static final String TRANSACTIONS_LOG = "transactions.txt";

    private final List<Account> accounts;
    private final Map<String, Account> accountByNumber;
    private final Set<String> registeredAccountIds;

    public SaccoManager() {
        this.accounts = new ArrayList<>();
        this.accountByNumber = new HashMap<>();
        this.registeredAccountIds = new HashSet<>();
        loadAccountsFromCsv();
        loadTransactionsFromCsv();
    }

    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    // Appends human-readable audit entries to transactions.txt using try-with-resources
    public void logToFile(String entry) {
        if (entry == null || entry.isBlank()) {
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTIONS_LOG, true))) {
            writer.write(entry);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error writing to transaction log: " + e.getMessage());
        }
    }

    public boolean addAccount(Account account) {
        if (account == null || account.getAccountNumber() == null || account.getAccountNumber().isBlank()) {
            System.out.println("Invalid account details provided.");
            return false;
        }
        String key = account.getAccountNumber().trim().toUpperCase();
        // HashSet prevents duplicate account IDs
        if (!registeredAccountIds.add(key)) {
            System.out.println("Account number " + account.getAccountNumber() + " already exists.");
            return false;
        }
        accounts.add(account);
        accountByNumber.put(key, account);
        String message = "Account " + account.getAccountNumber() + " created for " + account.getMemberName() + ".";
        System.out.println(message);
        logToFile(message);
        return true;
    }

    // O(1) account lookup via HashMap
    public Account findAccount(String accountNumber) {
        if (accountNumber == null) {
            return null;
        }
        return accountByNumber.get(accountNumber.trim().toUpperCase());
    }

    public void displayAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts registered in M-Kopo SACCO yet.");
            return;
        }
        System.out.println("\n--- M-Kopo SACCO Registered Accounts ---");
        for (Account acc : accounts) {
            String type = (acc instanceof SavingsAccount) ? "Savings" : "Loan";
            System.out.printf("%s | %s (%s) | Balance: KSh %,.2f%n",
                acc.getAccountNumber(), acc.getMemberName(), type, acc.getBalance());
        }
    }

    public void printStatement(String accountNumber) {
        Account acc = findAccount(accountNumber);
        if (acc == null) {
            System.out.println("Account not found: " + accountNumber);
            return;
        }
        System.out.println("\n--- Statement for " + acc.getMemberName() + " (" + acc.getAccountNumber() + ") ---");
        if (acc.getTransactions().isEmpty()) {
            System.out.println("No transactions recorded yet.");
        } else {
            for (Transaction txn : acc.getTransactions()) {
                System.out.println(txn);
            }
        }
        System.out.printf("Current Balance: KSh %,.2f%n", acc.getBalance());
    }

    // Persists both account states and full transaction histories to CSV files
    public void saveAllData() {
        saveAccountsToCsv();
        saveTransactionsToCsv();
    }

    public void saveAccountsToCsv() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ACCOUNTS_CSV))) {
            writer.write("type,accountNumber,memberName,balance,rateOrLimit,interestRate");
            writer.newLine();

            for (Account acc : accounts) {
                if (acc instanceof SavingsAccount sa) {
                    writer.write(String.join(",",
                        "SAVINGS",
                        escapeCsv(sa.getAccountNumber()),
                        escapeCsv(sa.getMemberName()),
                        String.valueOf(sa.getBalance()),
                        String.valueOf(sa.getInterestRate()),
                        "0.0"
                    ));
                    writer.newLine();
                } else if (acc instanceof LoanAccount la) {
                    writer.write(String.join(",",
                        "LOAN",
                        escapeCsv(la.getAccountNumber()),
                        escapeCsv(la.getMemberName()),
                        String.valueOf(la.getBalance()),
                        String.valueOf(la.getLoanLimit()),
                        String.valueOf(la.getInterestRate())
                    ));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts to CSV: " + e.getMessage());
        }
    }

    public void saveTransactionsToCsv() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTIONS_CSV))) {
            writer.write("accountNumber,transactionId,type,amount,timestamp");
            writer.newLine();

            for (Account acc : accounts) {
                for (Transaction txn : acc.getTransactions()) {
                    writer.write(String.join(",",
                        escapeCsv(acc.getAccountNumber()),
                        escapeCsv(txn.getTransactionId()),
                        escapeCsv(txn.getType()),
                        String.valueOf(txn.getAmount()),
                        escapeCsv(txn.getTimestamp().toString())
                    ));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving transactions to CSV: " + e.getMessage());
        }
    }

    public void loadAccountsFromCsv() {
        File file = new File(ACCOUNTS_CSV);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (isFirstLine) {
                    isFirstLine = false;
                    if (line.toLowerCase().startsWith("type,")) {
                        continue;
                    }
                }

                List<String> parts = parseCsvLine(line);
                if (parts.size() < 5) {
                    continue;
                }

                String type = parts.get(0).trim().toUpperCase();
                String accNumber = parts.get(1).trim();
                String memberName = parts.get(2).trim();
                double balance = Double.parseDouble(parts.get(3).trim());
                double rateOrLimit = Double.parseDouble(parts.get(4).trim());

                String key = accNumber.toUpperCase();
                if (!registeredAccountIds.add(key)) {
                    continue;
                }

                Account account = null;
                if ("SAVINGS".equals(type)) {
                    account = new SavingsAccount(accNumber, memberName, balance, rateOrLimit);
                } else if ("LOAN".equals(type)) {
                    double interestRate = (parts.size() >= 6) ? Double.parseDouble(parts.get(5).trim()) : 12.0;
                    account = new LoanAccount(accNumber, memberName, balance, rateOrLimit, interestRate);
                }

                if (account != null) {
                    accounts.add(account);
                    accountByNumber.put(key, account);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading accounts from CSV: " + e.getMessage());
        }
    }

    public void loadTransactionsFromCsv() {
        File file = new File(TRANSACTIONS_CSV);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (isFirstLine) {
                    isFirstLine = false;
                    if (line.toLowerCase().startsWith("accountnumber,")) {
                        continue;
                    }
                }

                List<String> parts = parseCsvLine(line);
                if (parts.size() < 5) {
                    continue;
                }

                String accNumber = parts.get(0).trim();
                String txnId = parts.get(1).trim();
                String type = parts.get(2).trim();
                double amount = Double.parseDouble(parts.get(3).trim());
                LocalDateTime timestamp = LocalDateTime.parse(parts.get(4).trim());

                Account acc = findAccount(accNumber);
                if (acc != null) {
                    acc.restoreTransaction(new Transaction(txnId, type, amount, timestamp));
                    Transaction.syncIdCounter(txnId);
                }
            }
        } catch (IOException | NumberFormatException | DateTimeParseException e) {
            System.out.println("Error loading transactions from CSV: " + e.getMessage());
        }
    }

    // Wraps fields containing commas or quotes in double quotes for valid CSV output
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // Splits a CSV line while respecting quoted commas and escaped double quotes
    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}