package controller;

import model.LibraryDatabase;
import model.LibraryItem;
import model.UserAccount;
import model.Borrowable;

public class BorrowController {

    private LibraryDatabase database;

    // Constructor
    public BorrowController(LibraryDatabase database) {
        this.database = database;
    }

    // ==================== BORROW ====================

    public boolean borrowItem(String userId, String itemId) {
        // Find the user
        UserAccount user = database.findUserById(userId);
        if (user == null) {
            System.out.println("User not found.");
            return false;
        }

        // Find the item
        LibraryItem item = findItemById(itemId);
        if (item == null) {
            System.out.println("Item not found.");
            return false;
        }

        // Check if item is borrowable
        if (!(item instanceof Borrowable)) {
            System.out.println("This item cannot be borrowed.");
            return false;
        }

        // Check availability
        if (!item.isAvailable()) {
            System.out.println(item.getTitle() + " is not available.");
            System.out.println("Adding " + user.getName() + " to waitlist...");
            database.addToReservationQueue(userId);
            return false;
        }

        // Borrow the item
        ((Borrowable) item).borrowItem(userId);
        user.borrowItem(itemId);
        database.updateCache(item); // update frequent access cache
        System.out.println("Success! " + user.getName() + " borrowed " + item.getTitle());
        return true;
    }

    // ==================== RETURN ====================

    public boolean returnItem(String userId, String itemId) {
        // Find the user
        UserAccount user = database.findUserById(userId);
        if (user == null) {
            System.out.println("User not found.");
            return false;
        }

        // Check if user actually borrowed this item
        if (!user.hasBorrowed(itemId)) {
            System.out.println("This user did not borrow this item.");
            return false;
        }

        // Find the item
        LibraryItem item = findItemById(itemId);
        if (item == null) {
            System.out.println("Item not found.");
            return false;
        }

        // Return the item
        ((Borrowable) item).returnItem();
        user.returnItem(itemId);
        System.out.println("Success! " + user.getName() + " returned " + item.getTitle());

        // Check if anyone is waiting in the queue
        String nextUserId = database.getNextInQueue();
        if (nextUserId != null) {
            System.out.println("Notifying next user in waitlist: " + nextUserId);
            borrowItem(nextUserId, itemId); // automatically lend to next person
        }

        return true;
    }

    // ==================== HELPER ====================

    // Find item by ID from database
    public LibraryItem findItemById(String itemId) {
        for (LibraryItem item : database.getAllItems()) {
            if (item.getItemId().equals(itemId)) {
                return item;
            }
        }
        return null;
    }
}