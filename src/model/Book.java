package model;

/**
 * Book represents a book in the library.
 * It EXTENDS LibraryItem (inherits all base fields like title, author, year)
 * and IMPLEMENTS Borrowable (meaning it can be borrowed and returned).
 *
 * This demonstrates INHERITANCE and INTERFACE IMPLEMENTATION in OOP.
 */
public class Book extends LibraryItem implements Borrowable {

    private String genre;            // The genre/subject of the book e.g. "Software Engineering"
    private String borrowedByUserId; // Tracks which user currently has this book (null if available)

    /**
     * Constructor - creates a new Book object.
     * Calls the parent class (LibraryItem) constructor first using super().
     */
    public Book(String itemId, String title, String author, int year, String genre) {
        super(itemId, title, author, year); // pass common fields up to LibraryItem
        this.genre = genre;
        this.borrowedByUserId = null; // no one has borrowed it yet
    }

    // ==================== GETTERS & SETTERS ====================

    public String getGenre()            { return genre; }
    public String getBorrowedByUserId() { return borrowedByUserId; }
    public void setGenre(String genre)  { this.genre = genre; }

    /**
     * Returns "Book" as the item type.
     * Required because LibraryItem declared getItemType() as abstract.
     */
    @Override
    public String getItemType() {
        return "Book";
    }

    // ==================== BORROWABLE INTERFACE METHODS ====================

    /**
     * Marks this book as borrowed by the given user.
     * Sets availability to false so no one else can borrow it.
     */
    @Override
    public void borrowItem(String userId) {
        if (isAvailable()) {
            setAvailable(false);           // mark as unavailable
            this.borrowedByUserId = userId; // record who borrowed it
            System.out.println(getTitle() + " borrowed by " + userId);
        } else {
            System.out.println(getTitle() + " is not available.");
        }
    }

    /**
     * Marks this book as returned.
     * Clears the borrower and makes it available again.
     */
    @Override
    public void returnItem() {
        setAvailable(true);          // mark as available again
        this.borrowedByUserId = null; // clear the borrower record
        System.out.println(getTitle() + " has been returned.");
    }

    /**
     * Returns true if this book is available to borrow.
     */
    @Override
    public boolean checkAvailability() {
        return isAvailable();
    }
}
