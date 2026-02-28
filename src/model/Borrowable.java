package model;

/**
 * Borrowable is an INTERFACE - it defines a CONTRACT.
 * Any class that implements Borrowable MUST provide all 3 methods below.
 *
 * This is used to enforce that only borrowable items (Book, Magazine, Journal)
 * can be lent out. If a class doesn't implement these methods, Java will give an error.
 *
 * This demonstrates the use of INTERFACES in OOP.
 */
public interface Borrowable {

    /**
     * Called when a user borrows this item.
     * @param userId - the ID of the user borrowing the item
     */
    void borrowItem(String userId);

    /**
     * Called when a user returns this item.
     * Marks the item as available again.
     */
    void returnItem();

    /**
     * Returns true if the item is available to borrow, false if already borrowed.
     */
    boolean checkAvailability();
}
