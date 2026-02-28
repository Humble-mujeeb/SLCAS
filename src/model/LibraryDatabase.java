package model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

/**
 * LibraryDatabase is the central data store for the entire system.
 * It holds all items, users, and manages the key data structures required
 * by the project brief:
 *
 *  - ArrayList  : stores all library items and users
 *  - Queue      : reservation/waitlist when an item is unavailable
 *  - Stack      : legacy undo support for item removal
 *  - Array      : fixed-size cache of the 5 most recently accessed items
 */
public class LibraryDatabase {

    // ==================== DATA STRUCTURES ====================

    // ArrayList - dynamic list, grows as items/users are added
    private List<LibraryItem> allItems;
    private List<UserAccount> allUsers;

    // Queue (LinkedList) - FIFO structure for reservation waitlist
    // First user to join the queue is first to receive the item when returned
    private Queue<String> reservationQueue;

    // Stack - LIFO structure for legacy undo (kept for reference)
    // Most recent deletion is on top and restored first
    private Stack<LibraryItem> undoStack;

    // Array - fixed-size cache storing the 5 most recently borrowed items
    // New items are inserted at the front; older items shift right and fall off
    private LibraryItem[] frequentCache;
    private static final int CACHE_SIZE = 5; // maximum cache capacity

    /**
     * Constructor - initialises all data structures.
     */
    public LibraryDatabase() {
        allItems         = new ArrayList<>();
        allUsers         = new ArrayList<>();
        reservationQueue = new LinkedList<>(); // LinkedList implements Queue
        undoStack        = new Stack<>();
        frequentCache    = new LibraryItem[CACHE_SIZE];
    }

    // ==================== ITEM METHODS ====================

    /**
     * Adds a new library item to the main ArrayList.
     */
    public void addItem(LibraryItem item) {
        allItems.add(item);
        System.out.println("Added: " + item.getTitle());
    }

    /**
     * Removes an item by ID and pushes it onto the legacy undo stack.
     * Used by the old undo system - the new UndoManager handles this differently.
     */
    public void removeItem(String itemId) {
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getItemId().equals(itemId)) {
                LibraryItem removed = allItems.remove(i);
                undoStack.push(removed); // save to stack for possible undo
                System.out.println("Removed: " + removed.getTitle());
                return;
            }
        }
        System.out.println("Item not found.");
    }

    /**
     * Removes an item directly without touching the undo stack.
     * Used by UndoManager when undoing an ADD action (we don't want to double-record).
     */
    public void removeItemDirectly(String itemId) {
        allItems.removeIf(item -> item.getItemId().equals(itemId));
    }

    /**
     * Legacy undo - pops the last deleted item off the stack and restores it.
     * Replaced by UndoManager but kept for compatibility.
     */
    public void undoLastRemoval() {
        if (!undoStack.isEmpty()) {
            LibraryItem restored = undoStack.pop();
            allItems.add(restored);
            System.out.println("Restored: " + restored.getTitle());
        } else {
            System.out.println("Nothing to undo.");
        }
    }

    /**
     * Returns the full list of all library items.
     */
    public List<LibraryItem> getAllItems() {
        return allItems;
    }

    // ==================== USER METHODS ====================

    /**
     * Adds a new user to the system.
     */
    public void addUser(UserAccount user) {
        allUsers.add(user);
        System.out.println("User added: " + user.getName());
    }

    /**
     * Searches for a user by their ID.
     * Returns the UserAccount if found, or null if not.
     */
    public UserAccount findUserById(String userId) {
        for (UserAccount user : allUsers) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null; // not found
    }

    /**
     * Returns the full list of all registered users.
     */
    public List<UserAccount> getAllUsers() {
        return allUsers;
    }

    /**
     * Removes a user from the system by their ID.
     */
    public void removeUser(String userId) {
        allUsers.removeIf(user -> user.getUserId().equals(userId));
        System.out.println("User " + userId + " removed.");
    }

    // ==================== QUEUE METHODS ====================

    /**
     * Adds a user to the reservation queue (waitlist) for an item.
     * Uses Queue's add() method - new entries go to the back (FIFO).
     */
    public void addToReservationQueue(String userId) {
        reservationQueue.add(userId);
        System.out.println("User " + userId + " added to waitlist.");
    }

    /**
     * Removes and returns the next user in the queue (the one waiting longest).
     * Uses Queue's poll() method - returns null if queue is empty.
     */
    public String getNextInQueue() {
        if (!reservationQueue.isEmpty()) {
            return reservationQueue.poll(); // removes and returns the front
        }
        return null;
    }

    /**
     * Returns the reservation queue without removing anything.
     * Used for display and reporting.
     */
    public Queue<String> getReservationQueue() {
        return reservationQueue;
    }

    // ==================== CACHE METHODS ====================

    /**
     * Updates the frequently accessed items cache (array-based).
     * When an item is borrowed, it gets added to the front of the array.
     * All existing entries shift right by one position.
     * The oldest entry (index 4) gets pushed off and lost.
     *
     * This is an array-based shift operation — demonstrates use of arrays.
     */
    public void updateCache(LibraryItem item) {
        // Shift all items one position to the right
        for (int i = CACHE_SIZE - 1; i > 0; i--) {
            frequentCache[i] = frequentCache[i - 1];
        }
        // Place the newest item at the front
        frequentCache[0] = item;
    }

    /**
     * Returns the fixed-size cache array of recently accessed items.
     * Some entries may be null if fewer than 5 items have been borrowed.
     */
    public LibraryItem[] getFrequentCache() {
        return frequentCache;
    }
}
