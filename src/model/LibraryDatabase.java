package model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

public class LibraryDatabase {

    // --- Main Storage ---
    private List<LibraryItem> allItems;        // ArrayList storing every item
    private List<UserAccount> allUsers;        // ArrayList storing every user

    // --- Queue: Reservation/Waitlist ---
    private Queue<String> reservationQueue;    // stores userIds waiting for an item

    // --- Stack: Undo last admin action ---
    private Stack<LibraryItem> undoStack;      // stores recently deleted items

    // --- Array: Fixed-size cache for most accessed items ---
    private LibraryItem[] frequentCache;
    private static final int CACHE_SIZE = 5;

    // Constructor
    public LibraryDatabase() {
        allItems         = new ArrayList<>();
        allUsers         = new ArrayList<>();
        reservationQueue = new LinkedList<>();
        undoStack        = new Stack<>();
        frequentCache    = new LibraryItem[CACHE_SIZE];
    }

    // ==================== ITEM METHODS ====================

    // Add a new item to the library
    public void addItem(LibraryItem item) {
        allItems.add(item);
        System.out.println("Added: " + item.getTitle());
    }

    // Remove an item (and save to undo stack)
    public void removeItem(String itemId) {
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getItemId().equals(itemId)) {
                LibraryItem removed = allItems.remove(i);
                undoStack.push(removed);  // save for undo
                System.out.println("Removed: " + removed.getTitle());
                return;
            }
        }
        System.out.println("Item not found.");
    }

    // Undo last removal
    public void undoLastRemoval() {
        if (!undoStack.isEmpty()) {
            LibraryItem restored = undoStack.pop();
            allItems.add(restored);
            System.out.println("Restored: " + restored.getTitle());
        } else {
            System.out.println("Nothing to undo.");
        }
    }

    // Get all items
    public List<LibraryItem> getAllItems() {
        return allItems;
    }

    // ==================== USER METHODS ====================

    // Add a new user
    public void addUser(UserAccount user) {
        allUsers.add(user);
        System.out.println("User added: " + user.getName());
    }

    // Find user by ID
    public UserAccount findUserById(String userId) {
        for (UserAccount user : allUsers) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null; // not found
    }

    // Get all users
    public List<UserAccount> getAllUsers() {
        return allUsers;
    }

    // ==================== QUEUE METHODS ====================

    // Add user to reservation queue
    public void addToReservationQueue(String userId) {
        reservationQueue.add(userId);
        System.out.println("User " + userId + " added to waitlist.");
    }

    // Get next user in queue
    public String getNextInQueue() {
        if (!reservationQueue.isEmpty()) {
            return reservationQueue.poll(); // removes and returns front
        }
        return null;
    }

    // View queue without removing
    public Queue<String> getReservationQueue() {
        return reservationQueue;
    }

    // ==================== CACHE METHODS ====================

    // Add item to frequent access cache
    public void updateCache(LibraryItem item) {
        // Shift everything right, add new item at front
        for (int i = CACHE_SIZE - 1; i > 0; i--) {
            frequentCache[i] = frequentCache[i - 1];
        }
        frequentCache[0] = item;
    }

    // Get the cache
    public LibraryItem[] getFrequentCache() {
        return frequentCache;
    }

    // Remove item without touching undo stack (used by UndoManager)
    public void removeItemDirectly(String itemId) {
        allItems.removeIf(item -> item.getItemId().equals(itemId));
    }

    public void removeUser(String userId) {
        allUsers.removeIf(user -> user.getUserId().equals(userId));
        System.out.println("User " + userId + " removed.");
    }
}