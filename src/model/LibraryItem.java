package model;

/**
 * LibraryItem is the BASE CLASS for all items in the library.
 * It is ABSTRACT - meaning you cannot create a LibraryItem directly.
 * Instead, you create a Book, Magazine, or Journal (which all extend this class).
 *
 * This demonstrates INHERITANCE and ABSTRACTION in OOP.
 */
public abstract class LibraryItem {

    // Private fields - can only be accessed through getters/setters below
    // This is ENCAPSULATION - hiding data from direct outside access
    private String itemId;      // Unique ID e.g. "BK001", "MAG002"
    private String title;       // Title of the item
    private String author;      // Author or publisher
    private int year;           // Year of publication
    private boolean isAvailable; // true = can be borrowed, false = already borrowed

    /**
     * Constructor - called automatically when a Book/Magazine/Journal is created.
     * All items start as available by default.
     */
    public LibraryItem(String itemId, String title, String author, int year) {
        this.itemId = itemId;
        this.title = title;
        this.author = author;
        this.year = year;
        this.isAvailable = true; // all items start as available
    }

    // ==================== GETTERS ====================
    // Getters allow other classes to READ private fields safely

    public String getItemId()    { return itemId; }
    public String getTitle()     { return title; }
    public String getAuthor()    { return author; }
    public int getYear()         { return year; }
    public boolean isAvailable() { return isAvailable; }

    // ==================== SETTERS ====================
    // Setters allow other classes to MODIFY private fields safely

    public void setAvailable(boolean available) { this.isAvailable = available; }
    public void setTitle(String title)           { this.title = title; }
    public void setAuthor(String author)         { this.author = author; }
    public void setYear(int year)                { this.year = year; }

    /**
     * Abstract method - every subclass (Book, Magazine, Journal) MUST implement this.
     * It returns the type of the item as a String e.g. "Book", "Magazine", "Journal".
     * This is POLYMORPHISM - each subclass returns its own type name.
     */
    public abstract String getItemType();

    /**
     * toString - provides a readable summary of the item.
     * Called automatically when you print a LibraryItem object.
     */
    @Override
    public String toString() {
        return "[" + getItemType() + "] " + title + " by " + author + " (" + year + ")";
    }
}
