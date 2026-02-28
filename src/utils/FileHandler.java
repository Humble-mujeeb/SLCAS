package utils;

import model.*;
import java.io.*;
import java.util.List;

/**
 * FileHandler manages saving and loading all library data to/from text files.
 * This provides PERSISTENCE — data is not lost when the app is closed.
 *
 * Two files are used:
 *  - library_items.txt : stores all library items (books, magazines, journals)
 *  - library_users.txt : stores all registered users
 *
 * Format for items: TYPE,ID,TITLE,AUTHOR,YEAR,EXTRA,AVAILABLE
 * Format for users: ID,NAME,EMAIL
 *
 * A flag file (user_data_exists.flag) is used to prevent sample data
 * from reloading after the user has saved their own data.
 */
public class FileHandler {

    private static final String ITEMS_FILE = "library_items.txt";
    private static final String USERS_FILE = "library_users.txt";

    // ==================== SAVE ====================

    /**
     * Saves all library items to library_items.txt.
     * Each item is written as a single comma-separated line.
     * The "extra" field differs by type: genre (Book), issueNumber (Magazine), researchField (Journal).
     */
    public static void saveItems(List<LibraryItem> items) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ITEMS_FILE))) {
            for (LibraryItem item : items) {

                // Determine the extra field based on item type
                String extra = "";
                if (item instanceof Book) {
                    extra = ((Book) item).getGenre();
                } else if (item instanceof Magazine) {
                    extra = String.valueOf(((Magazine) item).getIssueNumber());
                } else if (item instanceof Journal) {
                    extra = ((Journal) item).getResearchField();
                }

                // Write one line per item: TYPE,ID,TITLE,AUTHOR,YEAR,EXTRA,AVAILABLE
                writer.write(item.getItemType() + "," +
                        item.getItemId()   + "," +
                        item.getTitle()    + "," +
                        item.getAuthor()   + "," +
                        item.getYear()     + "," +
                        extra              + "," +
                        item.isAvailable());
                writer.newLine(); // move to next line for next item
            }
            System.out.println("Items saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving items: " + e.getMessage());
        }
    }

    /**
     * Saves all users to library_users.txt.
     * Each user is written as: ID,NAME,EMAIL
     * Also creates the flag file to mark that real data has been saved.
     */
    public static void saveUsers(List<UserAccount> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (UserAccount user : users) {
                writer.write(user.getUserId() + "," +
                        user.getName()   + "," +
                        user.getEmail());
                writer.newLine();
            }
            System.out.println("Users saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    // ==================== LOAD ====================

    /**
     * Loads all library items from library_items.txt back into the database.
     * Splits each line by comma, reconstructs the correct subclass (Book/Magazine/Journal),
     * and restores the availability status.
     *
     * Skips any line that doesn't have at least 7 fields (malformed data).
     */
    public static void loadItems(model.LibraryDatabase database) {
        File file = new File(ITEMS_FILE);
        if (!file.exists()) {
            System.out.println("No saved items found.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 7) continue; // skip malformed lines

                // Parse each field from the comma-separated line
                String  type      = parts[0];
                String  id        = parts[1];
                String  title     = parts[2];
                String  author    = parts[3];
                int     year      = Integer.parseInt(parts[4]);
                String  extra     = parts[5];
                boolean available = Boolean.parseBoolean(parts[6]);

                // Reconstruct the correct item subclass based on type
                LibraryItem item = null;
                switch (type) {
                    case "Book":
                        item = new Book(id, title, author, year, extra);
                        break;
                    case "Magazine":
                        item = new Magazine(id, title, author, year, Integer.parseInt(extra));
                        break;
                    case "Journal":
                        item = new Journal(id, title, author, year, extra);
                        break;
                }

                // Restore availability (e.g. if it was borrowed when saved)
                if (item != null) {
                    item.setAvailable(available);
                    database.addItem(item);
                }
            }
            System.out.println("Items loaded successfully.");
        } catch (IOException e) {
            System.out.println("Error loading items: " + e.getMessage());
        }
    }

    /**
     * Loads all users from library_users.txt back into the database.
     * Each line is split by comma: ID, NAME, EMAIL.
     */
    public static void loadUsers(model.LibraryDatabase database) {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            System.out.println("No saved users found.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) continue; // skip malformed lines

                // Reconstruct the UserAccount from saved data
                UserAccount user = new UserAccount(parts[0], parts[1], parts[2]);
                database.addUser(user);
            }
            System.out.println("Users loaded successfully.");
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    // ==================== FLAG FILE ====================

    /**
     * Creates a small flag file to indicate that real user data has been saved.
     * This prevents sample data from being loaded again on the next app start.
     */
    public static void markUserDataExists() {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("user_data_exists.flag"))) {
            writer.write("true");
        } catch (IOException e) {
            System.out.println("Could not write flag: " + e.getMessage());
        }
    }

    /**
     * Checks if the flag file exists, meaning real data has been saved before.
     * If true, sample data will NOT be loaded on startup.
     */
    public static boolean userDataExists() {
        return new java.io.File("user_data_exists.flag").exists();
    }
}
