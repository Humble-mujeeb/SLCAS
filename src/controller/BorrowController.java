package controller;

import model.LibraryDatabase;
import model.LibraryItem;
import model.UserAccount;
import model.Borrowable;

/**
 * BorrowController handles all borrow and return logic.
 * It validates requests, checks availability, updates user records,
 * and manages the reservation queue when items are unavailable.
 *
 * Sits between the GUI and the database - the GUI calls this,
 * and this talks to LibraryDatabase.
 */
public class BorrowController {

    private LibraryDatabase database; // reference to the main data store

    /**
     * Constructor - receives the database so it can read and update it.
     */
    public BorrowController(LibraryDatabase database) {
        this.database = database;
    }

    // ==================== BORROW ====================

    /**
     * Attempts to borrow an item for a user.
     * Steps:
     *  1. Find the user by ID
     *  2. Find the item by ID
     *  3. Check the item implements Borrowable
     *  4. Check the item is currently available
     *  5. If available: borrow it and update the cache
     *  6. If not available: add user to the reservation queue
     *
     * @param userId - ID of the user who wants to borrow
     * @param itemId - ID of the item to borrow
     * @return true if borrowed successfully, false otherwise
     */
    public boolean borrowItem(String userId, String itemId) {
        // Step 1: Find the user
        UserAccount user = database.findUserById(userId);
        if (user == null) {
            System.out.println("User not found.");
            return false;
        }

        // Step 2: Find the item
        LibraryItem item = findItemById(itemId);
        if (item == null) {
            System.out.println("Item not found.");
            return false;
        }

        // Step 3: Check if item supports borrowing (implements Borrowable interface)
        if (!(item instanceof Borrowable)) {
            System.out.println("This item cannot be borrowed.");
            return false;
        }

        // Step 4: Check if item is currently available
        if (!item.isAvailable()) {
            System.out.println(item.getTitle() + " is not available.");
            System.out.println("Adding " + user.getName() + " to waitlist...");
            database.addToReservationQueue(userId); // add to Queue
            return false;
        }

        // Step 5: Borrow the item - cast to Borrowable to call borrowItem()
        ((Borrowable) item).borrowItem(userId); // update item's availability
        user.borrowItem(itemId);                // update user's borrow lists
        database.updateCache(item);             // record in recently accessed cache
        System.out.println("Success! " + user.getName() + " borrowed " + item.getTitle());
        return true;
    }

    // ==================== RETURN ====================

    /**
     * Processes the return of an item by a user.
     * Steps:
     *  1. Validate user exists
     *  2. Confirm the user actually borrowed this item
     *  3. Find the item
     *  4. Mark item as returned
     *  5. Check if anyone is waiting in the queue — if so, auto-assign to them
     *
     * @param userId - ID of the user returning the item
     * @param itemId - ID of the item being returned
     * @return true if returned successfully, false otherwise
     */
    public boolean returnItem(String userId, String itemId) {
        // Step 1: Find the user
        UserAccount user = database.findUserById(userId);
        if (user == null) {
            System.out.println("User not found.");
            return false;
        }

        // Step 2: Confirm the user actually has this item
        if (!user.hasBorrowed(itemId)) {
            System.out.println("This user did not borrow this item.");
            return false;
        }

        // Step 3: Find the item
        LibraryItem item = findItemById(itemId);
        if (item == null) {
            System.out.println("Item not found.");
            return false;
        }

        // Step 4: Mark as returned - update both item and user records
        ((Borrowable) item).returnItem(); // sets item back to available
        user.returnItem(itemId);          // removes from user's currentlyBorrowed
        System.out.println("Success! " + user.getName() + " returned " + item.getTitle());

        // Step 5: Check the Queue - if someone is waiting, automatically lend to them
        String nextUserId = database.getNextInQueue();
        if (nextUserId != null) {
            System.out.println("Notifying next user in waitlist: " + nextUserId);
            borrowItem(nextUserId, itemId); // recursive call to borrow for next person
        }

        return true;
    }

    // ==================== HELPER ====================

    /**
     * Searches all items in the database for a matching ID.
     * Returns the item if found, or null if not.
     * Used throughout the system to look up items by ID.
     */
    public LibraryItem findItemById(String itemId) {
        for (LibraryItem item : database.getAllItems()) {
            if (item.getItemId().equals(itemId)) {
                return item;
            }
        }
        return null; // not found
    }
}
