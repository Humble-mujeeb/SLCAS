package utils;

import model.*;
import java.io.*;
import java.util.List;

public class FileHandler {

    private static final String ITEMS_FILE = "library_items.txt";
    private static final String USERS_FILE = "library_users.txt";

    // ==================== SAVE ====================

    public static void saveItems(List<LibraryItem> items) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ITEMS_FILE))) {
            for (LibraryItem item : items) {
                // Format: TYPE,ID,TITLE,AUTHOR,YEAR,EXTRA,AVAILABLE
                String extra = "";
                if (item instanceof Book) {
                    extra = ((Book) item).getGenre();
                } else if (item instanceof Magazine) {
                    extra = String.valueOf(((Magazine) item).getIssueNumber());
                } else if (item instanceof Journal) {
                    extra = ((Journal) item).getResearchField();
                }

                writer.write(item.getItemType() + "," +
                        item.getItemId()   + "," +
                        item.getTitle()    + "," +
                        item.getAuthor()   + "," +
                        item.getYear()     + "," +
                        extra              + "," +
                        item.isAvailable());
                writer.newLine();
            }
            System.out.println("Items saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving items: " + e.getMessage());
        }
    }

    public static void saveUsers(List<UserAccount> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (UserAccount user : users) {
                // Format: ID,NAME,EMAIL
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
                if (parts.length < 7) continue;

                String type      = parts[0];
                String id        = parts[1];
                String title     = parts[2];
                String author    = parts[3];
                int year         = Integer.parseInt(parts[4]);
                String extra     = parts[5];
                boolean available = Boolean.parseBoolean(parts[6]);

                LibraryItem item = null;

                switch (type) {
                    case "Book":
                        item = new Book(id, title, author, year, extra);
                        break;
                    case "Magazine":
                        item = new Magazine(id, title, author, year,
                                Integer.parseInt(extra));
                        break;
                    case "Journal":
                        item = new Journal(id, title, author, year, extra);
                        break;
                }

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
                if (parts.length < 3) continue;

                UserAccount user = new UserAccount(parts[0], parts[1], parts[2]);
                database.addUser(user);
            }
            System.out.println("Users loaded successfully.");
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }
    // Creates a flag file to mark that real user data exists
    public static void markUserDataExists() {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("user_data_exists.flag"))) {
            writer.write("true");
        } catch (IOException e) {
            System.out.println("Could not write flag: " + e.getMessage());
        }
    }

    // Checks if real user data has ever been saved
    public static boolean userDataExists() {
        return new java.io.File("user_data_exists.flag").exists();
    }
}