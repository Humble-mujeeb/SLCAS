package model;

public abstract class LibraryItem {

    // These are the fields (like Python's self.title, self.author)
    private String itemId;
    private String title;
    private String author;
    private int year;
    private boolean isAvailable;

    // Constructor - runs when an object is created
    public LibraryItem(String itemId, String title, String author, int year) {
        this.itemId = itemId;
        this.title = title;
        this.author = author;
        this.year = year;
        this.isAvailable = true; // all items start as available
    }

    // Getters - ways to READ the private fields from outside
    public String getItemId()  { return itemId; }
    public String getTitle()   { return title; }
    public String getAuthor()  { return author; }
    public int getYear()       { return year; }
    public boolean isAvailable() { return isAvailable; }

    // Setters - ways to CHANGE the private fields from outside
    public void setAvailable(boolean available) { this.isAvailable = available; }
    public void setTitle(String title)   { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setYear(int year)        { this.year = year; }

    // Abstract method - every subclass MUST implement this
    // (like a required method in Python's ABC)
    public abstract String getItemType();

    // toString - like Python's __str__., prints nicely
    @Override
    public String toString() {
        return "[" + getItemType() + "] " + title + " by " + author + " (" + year + ")";
    }
}