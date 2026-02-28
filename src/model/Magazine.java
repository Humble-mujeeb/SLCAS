package model;

/**
 * Magazine represents a magazine in the library.
 * Extends LibraryItem and implements Borrowable.
 * Has an extra field: issueNumber (e.g. Issue 101).
 *
 * This demonstrates INHERITANCE - Magazine reuses all fields from LibraryItem
 * and only adds what's unique to a magazine.
 */
public class Magazine extends LibraryItem implements Borrowable {

    private int issueNumber;         // The issue number of this magazine e.g. 101
    private String borrowedByUserId; // Tracks who currently has this magazine

    /**
     * Constructor - creates a new Magazine.
     * Calls LibraryItem's constructor for the shared fields.
     */
    public Magazine(String itemId, String title, String author, int year, int issueNumber) {
        super(itemId, title, author, year);
        this.issueNumber = issueNumber;
        this.borrowedByUserId = null; // not borrowed yet
    }

    // ==================== GETTERS & SETTERS ====================

    public int getIssueNumber()                    { return issueNumber; }
    public String getBorrowedByUserId()            { return borrowedByUserId; }
    public void setIssueNumber(int issueNumber)    { this.issueNumber = issueNumber; }

    /**
     * Returns "Magazine" as the item type.
     */
    @Override
    public String getItemType() {
        return "Magazine";
    }

    // ==================== BORROWABLE INTERFACE METHODS ====================

    /**
     * Marks this magazine as borrowed by the given user.
     */
    @Override
    public void borrowItem(String userId) {
        if (isAvailable()) {
            setAvailable(false);
            this.borrowedByUserId = userId;
            System.out.println(getTitle() + " borrowed by " + userId);
        } else {
            System.out.println(getTitle() + " is not available.");
        }
    }

    /**
     * Marks this magazine as returned and available again.
     */
    @Override
    public void returnItem() {
        setAvailable(true);
        this.borrowedByUserId = null;
        System.out.println(getTitle() + " has been returned.");
    }

    /**
     * Returns true if this magazine is available to borrow.
     */
    @Override
    public boolean checkAvailability() {
        return isAvailable();
    }
}
