package model;

import java.util.ArrayList;
import java.util.List;

public class UserAccount {

    private String userId;
    private String name;
    private String email;
    private List<String> borrowingHistory; // stores itemIds of everything ever borrowed
    private List<String> currentlyBorrowed; // stores itemIds currently borrowed

    // Constructor
    public UserAccount(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.borrowingHistory = new ArrayList<>();
        this.currentlyBorrowed = new ArrayList<>();
    }

    // Getters
    public String getUserId()   { return userId; }
    public String getName()     { return name; }
    public String getEmail()    { return email; }
    public List<String> getBorrowingHistory()  { return borrowingHistory; }
    public List<String> getCurrentlyBorrowed() { return currentlyBorrowed; }

    // Called when user borrows an item
    public void borrowItem(String itemId) {
        currentlyBorrowed.add(itemId);
        borrowingHistory.add(itemId);
    }

    // Called when user returns an item
    public void returnItem(String itemId) {
        currentlyBorrowed.remove(itemId);
    }

    // How many items currently borrowed
    public int getBorrowCount() {
        return currentlyBorrowed.size();
    }

    // Check if user has borrowed a specific item
    public boolean hasBorrowed(String itemId) {
        return currentlyBorrowed.contains(itemId);
    }

    @Override
    public String toString() {
        return "User: " + name + " (ID: " + userId + ") | Currently borrowed: " + getBorrowCount();
    }
}