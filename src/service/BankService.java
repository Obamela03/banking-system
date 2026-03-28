package service;

import model.Account;
import model.Transaction;
import model.User;
import util.FileHandler;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core banking service that handles all business operations.
 * Manages accounts, transactions, and business rules.
 */
public class BankService {
    private Map<String, Account> accounts; // accountNumber -> Account
    private final FileHandler fileHandler;

    public BankService() {
        this.accounts = new HashMap<>();
        this.fileHandler = new FileHandler();
        loadData(); // Load existing accounts on startup
    }

    /**
     * Creates a new bank account
     * @param user The account holder
     * @param initialDeposit Initial deposit amount
     * @return The created account
     */
    public Account createAccount(User user, double initialDeposit) {
        // Validate input
        if (user == null) {
            throw new IllegalArgumentException("User information is required");
        }

        if (initialDeposit < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative");
        }

        // Create account
        Account account = new Account(user, initialDeposit);
        accounts.put(account.getAccountNumber(), account);

        // Persist immediately
        saveData();

        return account;
    }

    /**
     * Finds an account by account number
     * @param accountNumber The account number to search for
     * @return Optional containing the account if found
     */
    public Optional<Account> findAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return Optional.empty();
        }

        Account account = accounts.get(accountNumber);
        return Optional.ofNullable(account);
    }

    /**
     * Deposits money into an account
     * @param accountNumber Target account
     * @param amount Amount to deposit
     * @return true if deposit was successful
     */
    public boolean deposit(String accountNumber, double amount) {
        Optional<Account> accountOpt = findAccount(accountNumber);

        if (!accountOpt.isPresent()) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        Account account = accountOpt.get();

        if (!account.isActive()) {
            throw new IllegalStateException("Account is closed. Cannot perform transactions.");
        }

        try {
            account.deposit(amount);
            saveData(); // Persist after transaction
            return true;
        } catch (IllegalArgumentException e) {
            throw e;
        }
    }

    /**
     * Withdraws money from an account
     * @param accountNumber Source account
     * @param amount Amount to withdraw
     * @return true if withdrawal was successful
     */
    public boolean withdraw(String accountNumber, double amount) {
        Optional<Account> accountOpt = findAccount(accountNumber);

        if (!accountOpt.isPresent()) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        Account account = accountOpt.get();

        if (!account.isActive()) {
            throw new IllegalStateException("Account is closed. Cannot perform transactions.");
        }

        try {
            account.withdraw(amount);
            saveData(); // Persist after transaction
            return true;
        } catch (IllegalArgumentException e) {
            throw e;
        }
    }

    /**
     * Checks balance for an account
     * @param accountNumber Account to check
     * @return Current balance
     */
    public double checkBalance(String accountNumber) {
        Optional<Account> accountOpt = findAccount(accountNumber);

        if (!accountOpt.isPresent()) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        return accountOpt.get().getBalance();
    }

    /**
     * Gets transaction history for an account
     * @param accountNumber Account to view
     * @return List of transactions (newest first)
     */
    public List<Transaction> getTransactionHistory(String accountNumber) {
        Optional<Account> accountOpt = findAccount(accountNumber);

        if (!accountOpt.isPresent()) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        return accountOpt.get().getTransactionHistory();
    }

    /**
     * Gets all accounts (for administrative purposes)
     * @return Map of all accounts
     */
    public Map<String, Account> getAllAccounts() {
        return Collections.unmodifiableMap(accounts);
    }

    /**
     * Search accounts by user name (case-insensitive partial match)
     * @param namePart Part of the user's name to search for
     * @return List of matching accounts
     */
    public List<Account> searchAccountsByName(String namePart) {
        if (namePart == null || namePart.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String searchTerm = namePart.toLowerCase().trim();

        return accounts.values().stream()
                .filter(account -> account.getUser().getFullName().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());
    }

    /**
     * Gets total bank assets (sum of all balances)
     * @return Total assets
     */
    public double getTotalBankAssets() {
        return accounts.values().stream()
                .mapToDouble(Account::getBalance)
                .sum();
    }

    /**
     * Loads data from file storage
     */
    private void loadData() {
        try {
            Map<String, Account> loadedAccounts = fileHandler.loadAccounts();
            if (loadedAccounts != null) {
                this.accounts = loadedAccounts;
                System.out.println("✅ Loaded " + accounts.size() + " accounts from storage");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Could not load existing data: " + e.getMessage());
            // Initialize with empty map if loading fails
            this.accounts = new HashMap<>();
        }
    }

    /**
     * Saves current state to file storage
     */
    private void saveData() {
        try {
            fileHandler.saveAccounts(accounts);
        } catch (Exception e) {
            System.err.println("❌ Failed to save data: " + e.getMessage());
        }
    }

    /**
     * Closes an account (marks as inactive, doesn't delete)
     * @param accountNumber Account to close
     */
    public void closeAccount(String accountNumber) {
        Optional<Account> accountOpt = findAccount(accountNumber);

        if (!accountOpt.isPresent()) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        Account account = accountOpt.get();

        if (!account.isActive()) {
            throw new IllegalStateException("Account is already closed");
        }

        // Check if balance is zero before closing
        if (account.getBalance() > 0) {
            throw new IllegalStateException(
                    "Cannot close account with positive balance. Please withdraw funds first.");
        }

        account.closeAccount();
        saveData();
    }
}