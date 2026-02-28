package model;

public class Book extends LibraryItem implements Borrowable {

    private String genre;
    private String borrowedByUserId; // tracks who borrowed it

    // Constructor
    public Book(String itemId, String title, String author, int year, String genre) {
        super(itemId, title, author, year); // calls LibraryItem's constructor
        this.genre = genre;
        this.borrowedByUserId = null;
    }

    // Getter for genre
    public String getGenre() { return genre; }
    public String getBorrowedByUserId() { return borrowedByUserId; }

    // We MUST implement getItemType() because LibraryItem made it abstract
    @Override
    public String getItemType() {
        return "Book";
    }

    // We MUST implement these 3 because of the Borrowable interface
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

    @Override
    public void returnItem() {
        setAvailable(true);
        this.borrowedByUserId = null;
        System.out.println(getTitle() + " has been returned.");
    }

    @Override
    public boolean checkAvailability() {
        return isAvailable();
    }

    public void setGenre(String genre) { this.genre = genre; }
}