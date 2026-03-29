import model.Account;
import model.Transaction;
import model.User;
import service.BankService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Main console application for the Banking System.
 * Handles user interface and input validation.
 * Separate from business logic (BankService) for clean separation of concerns.
 */
public class Main {
    private static BankService bankService;
    private static Scanner scanner;

    public static void main(String[] args) {
        System.out.println("=== Welcome to the Banking System ===");
        System.out.println("=====================================");

        // Initialize services
        bankService = new BankService();
        scanner = new Scanner(System.in);

        // Main application loop
        boolean running = true;
        while (running) {
            displayMainMenu();
            String choice = getUserInput("Enter your choice: ");

            switch (choice) {
                case "1":
                    createAccount();
                    break;
                case "2":
                    deposit();
                    break;
                case "3":
                    withdraw();
                    break;
                case "4":
                    checkBalance();
                    break;
                case "5":
                    viewTransactionHistory();
                    break;
                case "6":
                    searchAccounts();
                    break;
                case "7":
                    showBankStatistics();
                    break;
                case "8":
                    running = false;
                    System.out.println("\nThank you for using the Banking System. Goodbye!");
                    break;
                default:
                    System.out.println("[ERROR] Invalid option. Please try again.");
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine(); // Wait for user input
            }
        }

        scanner.close();
    }

    private static void displayMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Create New Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Check Balance");
        System.out.println("5. View Transaction History");
        System.out.println("6. Search Accounts");
        System.out.println("7. Bank Statistics");
        System.out.println("8. Exit");
    }

    private static void createAccount() {
        System.out.println("\n=== Create New Account ===");

        try {
            // Get user information
            String fullName = getUserInput("Enter full name: ");
            String email = getUserInput("Enter email: ");
            String phone = getUserInput("Enter phone number: ");

            // Get initial deposit
            double initialDeposit = getPositiveDouble("Enter initial deposit amount: $");

            // Create user and account
            User user = new User(fullName, email, phone);
            Account account = bankService.createAccount(user, initialDeposit);

            System.out.println("\n[SUCCESS] Account created successfully!");
            System.out.println("Account Number: " + account.getAccountNumber());
            System.out.println("Initial Balance: $" + String.format("%.2f", account.getBalance()));
            System.out.println("\nPlease save your account number for future reference.");

        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] Unexpected error: " + e.getMessage());
        }
    }

    private static void deposit() {
        System.out.println("\n=== Deposit Money ===");

        try {
            String accountNumber = getUserInput("Enter account number: ");
            double amount = getPositiveDouble("Enter amount to deposit: $");

            bankService.deposit(accountNumber, amount);

            double newBalance = bankService.checkBalance(accountNumber);
            System.out.println("\n[SUCCESS] Deposit successful!");
            System.out.println("New balance: $" + String.format("%.2f", newBalance));

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void withdraw() {
        System.out.println("\n=== Withdraw Money ===");

        try {
            String accountNumber = getUserInput("Enter account number: ");
            double amount = getPositiveDouble("Enter amount to withdraw: $");

            bankService.withdraw(accountNumber, amount);

            double newBalance = bankService.checkBalance(accountNumber);
            System.out.println("\n[SUCCESS] Withdrawal successful!");
            System.out.println("New balance: $" + String.format("%.2f", newBalance));

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void checkBalance() {
        System.out.println("\n=== Check Balance ===");

        try {
            String accountNumber = getUserInput("Enter account number: ");
            double balance = bankService.checkBalance(accountNumber);

            Optional<Account> account = bankService.findAccount(accountNumber);

            System.out.println("\n[ACCOUNT INFORMATION]");
            System.out.println("Account Number: " + accountNumber);
            System.out.println("Account Holder: " + account.get().getUser().getFullName());
            System.out.println("Current Balance: $" + String.format("%.2f", balance));
            System.out.println("Status: " + (account.get().isActive() ? "Active" : "Closed"));

        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void viewTransactionHistory() {
        System.out.println("\n=== Transaction History ===");

        try {
            String accountNumber = getUserInput("Enter account number: ");
            List<Transaction> transactions = bankService.getTransactionHistory(accountNumber);

            if (transactions.isEmpty()) {
                System.out.println("No transactions found for this account.");
            } else {
                System.out.println("\nTransaction History (Newest First):");
                System.out.println("----------------------------------------");
                for (int i = 0; i < transactions.size(); i++) {
                    System.out.println((i + 1) + ". " + transactions.get(i));
                }
            }

        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void searchAccounts() {
        System.out.println("\n=== Search Accounts ===");

        String searchTerm = getUserInput("Enter name to search for: ");
        List<Account> accounts = bankService.searchAccountsByName(searchTerm);

        if (accounts.isEmpty()) {
            System.out.println("No accounts found matching: " + searchTerm);
        } else {
            System.out.println("\nFound " + accounts.size() + " account(s):");
            System.out.println("----------------------------------------");
            for (Account account : accounts) {
                System.out.println("Account: " + account.getAccountNumber());
                System.out.println("Holder: " + account.getUser().getFullName());
                System.out.println("Balance: $" + String.format("%.2f", account.getBalance()));
                System.out.println("Status: " + (account.isActive() ? "Active" : "Closed"));
                System.out.println("----------------------------------------");
            }
        }
    }

    private static void showBankStatistics() {
        System.out.println("\n=== Bank Statistics ===");

        int totalAccounts = bankService.getAllAccounts().size();
        double totalAssets = bankService.getTotalBankAssets();
        int activeAccounts = (int) bankService.getAllAccounts().values().stream()
                .filter(Account::isActive)
                .count();

        System.out.println("Banking System Overview:");
        System.out.println("Total Accounts: " + totalAccounts);
        System.out.println("Active Accounts: " + activeAccounts);
        System.out.println("Total Bank Assets: $" + String.format("%.2f", totalAssets));
        System.out.println("Average Balance: $" +
                String.format("%.2f", totalAccounts > 0 ? totalAssets / totalAccounts : 0));
    }

    // Utility methods for input validation
    private static String getUserInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static double getPositiveDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value <= 0) {
                    System.out.println("Please enter a positive amount.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }
}