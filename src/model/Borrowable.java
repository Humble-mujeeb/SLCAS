package model;

public interface Borrowable {

    // Any class that implements this MUST have these 3 methods
    // No code here - just the rules of the contract
    void borrowItem(String userId);
    void returnItem();
    boolean checkAvailability();
}