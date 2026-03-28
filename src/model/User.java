package model;

import java.io.Serializable;

/**
 * Represents the account holder's personal information.
 * Separated from Account to follow Single Responsibility Principle.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String userId;
    private String fullName;
    private String email;
    private String phoneNumber;

    public User(String fullName, String email, String phoneNumber) {
        this.userId = generateUserId();
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    private String generateUserId() {
        return "USR" + System.currentTimeMillis() +
                String.format("%03d", (int)(Math.random() * 1000));
    }

    // Getters
    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }

    // Setters with validation
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty");
        }
        this.fullName = fullName.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty");
        }
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return String.format("User: %s (ID: %s)\nEmail: %s\nPhone: %s",
                fullName, userId, email, phoneNumber);
    }

    // For file storage
    public String toFileString() {
        return String.format("%s|%s|%s|%s",
                userId, fullName, email, phoneNumber);
    }

    public static User fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid user data format");
        }

        User user = new User(parts[1], parts[2], parts[3]);
        // Note: userId is generated in constructor, so we'd need to set it
        // In a full implementation, consider adding a builder pattern
        return user;
    }
}