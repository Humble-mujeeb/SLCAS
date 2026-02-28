package model;

public class Journal extends LibraryItem implements Borrowable {

    private String researchField;
    private String borrowedByUserId;

    public Journal(String itemId, String title, String author, int year, String researchField) {
        super(itemId, title, author, year);
        this.researchField = researchField;
        this.borrowedByUserId = null;
    }

    public String getResearchField() { return researchField; }
    public String getBorrowedByUserId() { return borrowedByUserId; }

    @Override
    public String getItemType() {
        return "Journal";
    }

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

    public void setResearchField(String researchField) { this.researchField = researchField; }
}