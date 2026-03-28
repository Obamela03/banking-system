package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a bank account with balance and transaction history.
 * Encapsulates account-related business rules (minimum balance, etc.)
 */
public class Account implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final double MINIMUM_BALANCE = 0.0;

    private final String accountNumber;
    private User user;
    private double balance;
    private List<Transaction> transactions;
    private boolean isActive;

    // Constructor for new accounts
    public Account(User user, double initialDeposit) {
        this.accountNumber = generateAccountNumber();
        this.user = user;
        this.balance = initialDeposit;
        this.transactions = new ArrayList<>();
        this.isActive = true;

        // Record initial deposit as a transaction if amount > 0
        if (initialDeposit > 0) {
            Transaction initialTransaction = new Transaction(
                    accountNumber,
                    Transaction.TransactionType.DEPOSIT,
                    initialDeposit,
                    "Initial deposit"
            );
            transactions.add(initialTransaction);
        }
    }

    private String generateAccountNumber() {
        // Using UUID for guaranteed uniqueness
        return "ACC" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // Business logic methods
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        this.balance += amount;
        Transaction depositTransaction = new Transaction(
                accountNumber,
                Transaction.TransactionType.DEPOSIT,
                amount
        );
        transactions.add(depositTransaction);
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        if (amount > this.balance) {
            throw new IllegalArgumentException("Insufficient funds. Available balance: $" +
                    String.format("%.2f", this.balance));
        }

        this.balance -= amount;
        Transaction withdrawalTransaction = new Transaction(
                accountNumber,
                Transaction.TransactionType.WITHDRAWAL,
                amount
        );
        transactions.add(withdrawalTransaction);
    }

    // Getters
    public String getAccountNumber() { return accountNumber; }
    public User getUser() { return user; }
    public double getBalance() { return balance; }
    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions); // Return copy for encapsulation
    }
    public boolean isActive() { return isActive; }

    // Setters with business rules
    public void setUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        this.user = user;
    }

    public void closeAccount() {
        this.isActive = false;
    }

    // View transaction history (sorted by date - newest first)
    public List<Transaction> getTransactionHistory() {
        List<Transaction> history = new ArrayList<>(transactions);
        history.sort((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()));
        return history;
    }

    @Override
    public String toString() {
        return String.format("Account[%s] - Balance: $%.2f - Status: %s\n%s",
                accountNumber, balance, isActive ? "Active" : "Closed", user.toString());
    }

    // For file storage
    public String toFileString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s|%.2f|%s|%s\n",
                accountNumber, balance, isActive, user.toFileString()));

        // Store transactions
        for (Transaction t : transactions) {
            sb.append("TRANSACTION:").append(t.toFileString()).append("\n");
        }

        return sb.toString();
    }
}