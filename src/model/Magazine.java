package model;

public class Magazine extends LibraryItem implements Borrowable {

    private int issueNumber;
    private String borrowedByUserId;

    public Magazine(String itemId, String title, String author, int year, int issueNumber) {
        super(itemId, title, author, year);
        this.issueNumber = issueNumber;
        this.borrowedByUserId = null;
    }

    public int getIssueNumber() { return issueNumber; }
    public String getBorrowedByUserId() { return borrowedByUserId; }

    @Override
    public String getItemType() {
        return "Magazine";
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

    public void setIssueNumber(int issueNumber) { this.issueNumber = issueNumber; }
}