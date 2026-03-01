package model;

import java.util.ArrayList;
import java.util.List;

/**
 * UserAccount represents a registered library user.
 * Each user has a unique ID, name, email, and two lists:
 * - currentlyBorrowed: items the user has right now
 * - borrowingHistory:  every item the user has ever borrowed
 *
 * Uses ArrayList (a dynamic data structure) for both lists.
 */
public class UserAccount {

    private String userId;                  // Unique user ID e.g. "USR001"
    private String name;                    // Full name of the user
    private String email;                   // Email address
    private List<String> borrowingHistory;  // All item IDs ever borrowed (never removed)
    private List<String> currentlyBorrowed; // Item IDs the user currently has

    /**
     * Constructor - creates a new user with empty borrow lists.
     */
    public UserAccount(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.borrowingHistory  = new ArrayList<>(); // starts empty
        this.currentlyBorrowed = new ArrayList<>(); // starts empty
    }

    // ==================== GETTERS ====================

    public String getUserId()                        { return userId; }
    public String getName()                          { return name; }
    public String getEmail()                         { return email; }
    public List<String> getBorrowingHistory()        { return borrowingHistory; }
    public List<String> getCurrentlyBorrowed()       { return currentlyBorrowed; }

    /**
     * Called when this user borrows an item.
     * Adds the item ID to both lists - currentlyBorrowed and borrowingHistory.
     */
    public void borrowItem(String itemId) {
        currentlyBorrowed.add(itemId); // track current borrow
        borrowingHistory.add(itemId);  // also keep in full history
    }

    /**
     * Called when this user returns an item.
     * Removes it from currentlyBorrowed but keeps it in borrowingHistory.
     */
    public void returnItem(String itemId) {
        currentlyBorrowed.remove(itemId); // remove from active borrows only
    }

    /**
     * Returns how many items this user currently has borrowed.
     */
    public int getBorrowCount() {
        return currentlyBorrowed.size();
    }

    /**
     * Returns true if this user currently has the given item.
     * Used to validate return requests.
     */
    public boolean hasBorrowed(String itemId) {
        return currentlyBorrowed.contains(itemId);
    }

    /**
     * Readable summary of this user.
     */
    @Override
    public String toString() {
        return "User: " + name + " (ID: " + userId + ") | Currently borrowed: " + getBorrowCount();
    }
    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
}
