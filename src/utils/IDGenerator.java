package utils;

public class IDGenerator {

    private static int bookCounter = 1;
    private static int userCounter = 1;
    private static int magazineCounter = 1;
    private static int journalCounter = 1;

    // Generates IDs like "BK001", "BK002" etc.
    public static String generateBookId() {
        return String.format("BK%03d", bookCounter++);
    }

    // Generates IDs like "USR001", "USR002" etc.
    public static String generateUserId() {
        return String.format("USR%03d", userCounter++);
    }

    // Generates IDs like "MAG001", "MAG002" etc.
    public static String generateMagazineId() {
        return String.format("MAG%03d", magazineCounter++);
    }

    // Generates IDs like "JRN001", "JRN002" etc.
    public static String generateJournalId() {
        return String.format("JRN%03d", journalCounter++);
    }
}