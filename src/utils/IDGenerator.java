package utils;

/**
 * IDGenerator creates unique IDs for every item and user added to the system.
 * Each type has its own counter that increments automatically.
 *
 * Format examples:
 *  - Books:     BK001, BK002, BK003 ...
 *  - Users:     USR001, USR002 ...
 *  - Magazines: MAG001, MAG002 ...
 *  - Journals:  JRN001, JRN002 ...
 *
 * Uses static counters so they persist across all calls without needing an object.
 */
public class IDGenerator {

    // Static counters - shared across all uses, increment each time an ID is generated
    private static int bookCounter     = 1;
    private static int userCounter     = 1;
    private static int magazineCounter = 1;
    private static int journalCounter  = 1;

    /**
     * Generates the next Book ID e.g. "BK001", "BK002".
     * %03d formats the number with leading zeros to always be 3 digits.
     */
    public static String generateBookId() {
        return String.format("BK%03d", bookCounter++);
    }

    /**
     * Generates the next User ID e.g. "USR001", "USR002".
     */
    public static String generateUserId() {
        return String.format("USR%03d", userCounter++);
    }

    /**
     * Generates the next Magazine ID e.g. "MAG001", "MAG002".
     */
    public static String generateMagazineId() {
        return String.format("MAG%03d", magazineCounter++);
    }

    /**
     * Generates the next Journal ID e.g. "JRN001", "JRN002".
     */
    public static String generateJournalId() {
        return String.format("JRN%03d", journalCounter++);
    }
}
