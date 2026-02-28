package model;

/**
 * Journal represents an academic journal in the library.
 * Extends LibraryItem and implements Borrowable.
 * Has an extra field: researchField (e.g. "Computer Science").
 *
 * This demonstrates INHERITANCE - Journal reuses all fields from LibraryItem
 * and only adds what's unique to a journal.
 */
public class Journal extends LibraryItem implements Borrowable {

    private String researchField;    // The academic field this journal covers
    private String borrowedByUserId; // Tracks who currently has this journal

    /**
     * Constructor - creates a new Journal.
     * Calls LibraryItem's constructor for the shared fields.
     */
    public Journal(String itemId, String title, String author, int year, String researchField) {
        super(itemId, title, author, year);
        this.researchField = researchField;
        this.borrowedByUserId = null; // not borrowed yet
    }

    // ==================== GETTERS & SETTERS ====================

    public String getResearchField()                        { return researchField; }
    public String getBorrowedByUserId()                     { return borrowedByUserId; }
    public void setResearchField(String researchField)      { this.researchField = researchField; }

    /**
     * Returns "Journal" as the item type.
     */
    @Override
    public String getItemType() {
        return "Journal";
    }

    // ==================== BORROWABLE INTERFACE METHODS ====================

    /**
     * Marks this journal as borrowed by the given user.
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
     * Marks this journal as returned and available again.
     */
    @Override
    public void returnItem() {
        setAvailable(true);
        this.borrowedByUserId = null;
        System.out.println(getTitle() + " has been returned.");
    }

    /**
     * Returns true if this journal is available to borrow.
     */
    @Override
    public boolean checkAvailability() {
        return isAvailable();
    }
}
