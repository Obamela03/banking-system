package util;

import model.Account;
import model.Transaction;
import model.User;

import java.io.*;
import java.util.*;

/**
 * Handles all file I/O operations for data persistence.
 * Uses simple text file format for easy debugging and portability.
 */
public class FileHandler {
    private static final String DATA_DIRECTORY = "data";
    private static final String ACCOUNTS_FILE = DATA_DIRECTORY + "/accounts.dat";
    private static final String TRANSACTIONS_FILE = DATA_DIRECTORY + "/transactions.dat";

    public FileHandler() {
        // Create data directory if it doesn't exist
        File dataDir = new File(DATA_DIRECTORY);
        if (!dataDir.exists()) {
            boolean created = dataDir.mkdirs();
            if (created) {
                System.out.println("[INFO] Created data directory: " + DATA_DIRECTORY);
            }
        }
    }

    /**
     * Saves all accounts to file
     * @param accounts Map of accounts to save
     * @throws IOException if file operations fail
     */
    public void saveAccounts(Map<String, Account> accounts) throws IOException {
        // Save accounts using serialization (simpler for objects)
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ACCOUNTS_FILE))) {
            oos.writeObject(accounts);
            System.out.println("[INFO] Saved " + accounts.size() + " accounts to file");
        } catch (IOException e) {
            System.err.println("Error saving accounts: " + e.getMessage());
            throw e;
        }

        // Also save transactions separately for backup/audit
        saveTransactions(accounts);
    }

    /**
     * Saves all transactions to a separate file for audit purposes
     */
    private void saveTransactions(Map<String, Account> accounts) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTIONS_FILE))) {
            for (Account account : accounts.values()) {
                for (Transaction transaction : account.getTransactions()) {
                    writer.write(transaction.toFileString());
                    writer.newLine();
                }
            }
            System.out.println("[INFO] Saved transaction log");
        }
    }

    /**
     * Loads accounts from file
     * @return Map of loaded accounts, or empty map if file doesn't exist
     * @throws IOException if file operations fail
     * @throws ClassNotFoundException if serialized data is corrupted
     */
    @SuppressWarnings("unchecked")
    public Map<String, Account> loadAccounts() throws IOException, ClassNotFoundException {
        File file = new File(ACCOUNTS_FILE);

        if (!file.exists()) {
            System.out.println("No existing data found. Starting with empty bank.");
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Map<String, Account> accounts = (Map<String, Account>) ois.readObject();
            System.out.println("[INFO] Loaded " + accounts.size() + " accounts from file");
            return accounts;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading accounts: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Backs up current data to a timestamped file
     */
    public void backupData(Map<String, Account> accounts) throws IOException {
        String timestamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String backupFile = DATA_DIRECTORY + "/backup_" + timestamp + ".dat";

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(backupFile))) {
            oos.writeObject(accounts);
            System.out.println("[INFO] Created backup: " + backupFile);
        }
    }

    /**
     * Checks if data directory exists and is writable
     */
    public boolean isStorageAccessible() {
        File dir = new File(DATA_DIRECTORY);
        return dir.exists() && dir.canWrite();
    }

    /**
     * Gets storage statistics
     */
    public Map<String, Object> getStorageStats() {
        Map<String, Object> stats = new HashMap<>();
        File accountsFile = new File(ACCOUNTS_FILE);
        File transactionsFile = new File(TRANSACTIONS_FILE);

        stats.put("accountsFileExists", accountsFile.exists());
        stats.put("accountsFileSize", accountsFile.exists() ? accountsFile.length() : 0);
        stats.put("transactionsFileExists", transactionsFile.exists());
        stats.put("transactionsFileSize", transactionsFile.exists() ? transactionsFile.length() : 0);

        return stats;
    }
}